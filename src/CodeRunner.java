import javax.tools.*;
import com.sun.source.util.*;
import com.sun.source.tree.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.io.*;
import java.util.*;
import java.util.concurrent.*;

/** Оқушының Main.java файлын компиляциялайды, бөлек JVM-де іске қосады. */
public final class CodeRunner {
    private static final int LIMIT=16384;
    private static final Semaphore SLOTS=new Semaphore(2);
    record Result(String state,String output,long timeMs){String json(){return "{\"state\":"+q(state)+",\"output\":"+q(output)+",\"timeMs\":"+timeMs+"}";}}
    public static String execute(String code,String input,int task,boolean check){
      if(!SLOTS.tryAcquire())return new Result("error","Сервер бос емес. Қайта көріңіз.",0).json();
      Path temp=null;
      try{
        if(code.length()>20000||input.length()>12000)throw new IllegalArgumentException("Код немесе кіріс тым ұзын");
        temp=Files.createTempDirectory("java30-");Path file=temp.resolve("Main.java");Files.writeString(file,code,StandardCharsets.UTF_8);
        JavaCompiler compiler=ToolProvider.getSystemJavaCompiler();if(compiler==null)throw new IllegalArgumentException("JDK орнатыңыз");
        DiagnosticCollector<JavaFileObject> diagnostics=new DiagnosticCollector<>();
        try(StandardJavaFileManager manager=compiler.getStandardFileManager(diagnostics,Locale.ROOT,StandardCharsets.UTF_8)){
          JavacTask compile=(JavacTask)compiler.getTask(null,manager,diagnostics,compilerOptions(temp),null,manager.getJavaFileObjects(file.toFile()));
          List<CompilationUnitTree> units=new ArrayList<>();compile.parse().forEach(units::add);compile.analyze();
          if(diagnostics.getDiagnostics().stream().anyMatch(d->d.getKind()==Diagnostic.Kind.ERROR))return new Result("compile_error",errors(diagnostics),0).json();
          SourceGuard guard=new SourceGuard(Trees.instance(compile));for(var u:units)guard.scan(u,null);compile.generate();
        } catch(IllegalArgumentException e){return new Result("compile_error",e.getMessage(),0).json();}
        if(!check)return run(temp,input).json();
        String[][] cases=TaskChecks.get(task);int passed=0;List<String> rows=new ArrayList<>();
        for(String[] t:cases){Result r=run(temp,t[0]);boolean ok=t[1].equals("ERROR")?(r.state.equals("runtime_error")||r.state.equals("ok")&&(r.output.startsWith("Қате")||r.output.strip().equals("ERROR"))):r.state.equals("ok")&&normalize(r.output).equals(normalize(t[1]));if(ok)passed++;rows.add("{\"input\":"+q(t[0])+",\"expected\":"+q(t[1])+",\"actual\":"+q(r.output)+",\"passed\":"+ok+"}");}
        return "{\"state\":\"checked\",\"passed\":"+passed+",\"total\":"+cases.length+",\"tests\":["+String.join(",",rows)+"]}";
      }catch(Exception e){return new Result("error",e.getMessage()==null?"Орындау қатесі":e.getMessage(),0).json();}
      finally{if(temp!=null)try(var paths=Files.walk(temp)){paths.sorted(Comparator.reverseOrder()).forEach(p->{try{Files.deleteIfExists(p);}catch(IOException ignored){}});}catch(IOException ignored){} SLOTS.release();}
    }
    private static List<String> compilerOptions(Path dir){
      List<String> options=new ArrayList<>(List.of("-proc:none","-encoding","UTF-8","-classpath",dir.toString(),"-d",dir.toString()));
      if(Files.exists(Path.of(System.getProperty("java.home"),"lib","ct.sym")))options.addAll(List.of("--release","17"));
      else options.addAll(List.of("-source","17","-target","17"));
      return options;
    }
    private static String normalize(String s){return s.replace("\r\n","\n").strip();}
    private static String errors(DiagnosticCollector<JavaFileObject> d){StringBuilder b=new StringBuilder();for(var x:d.getDiagnostics())if(x.getKind()==Diagnostic.Kind.ERROR)b.append("Жол ").append(x.getLineNumber()).append(", баған ").append(x.getColumnNumber()).append(": ").append(x.getMessage(Locale.ROOT)).append('\n');return b.toString();}
    private static Result run(Path dir,String data)throws Exception{
      long start=System.nanoTime();String java=Path.of(System.getProperty("java.home"),"bin",System.getProperty("os.name").startsWith("Windows")?"java.exe":"java").toString();
      ProcessBuilder builder=new ProcessBuilder(java,"-Xmx64m","-XX:MaxMetaspaceSize=64m","-XX:ReservedCodeCacheSize=32m","-XX:ActiveProcessorCount=1","-XX:+UseSerialGC","-XX:-UsePerfData","-Dfile.encoding=UTF-8","-Duser.language=en","-Duser.country=US","-cp",dir.toString(),"Main").directory(dir.toFile()).redirectErrorStream(true);
      for(String key:List.of("JAVA_TOOL_OPTIONS","JDK_JAVA_OPTIONS","_JAVA_OPTIONS"))builder.environment().remove(key);
      Process process=builder.start();ByteArrayOutputStream out=new ByteArrayOutputStream();boolean[] overflow={false};
      Thread reader=new Thread(()->{try(var stream=process.getInputStream()){byte[] buf=new byte[1024];int n;while((n=stream.read(buf))!=-1){int remaining=LIMIT-out.size();if(remaining>0)out.write(buf,0,Math.min(remaining,n));if(n>remaining){overflow[0]=true;process.destroyForcibly();break;}}}catch(IOException ignored){}});
      Thread writer=new Thread(()->{try(var stream=process.getOutputStream()){stream.write(data.getBytes(StandardCharsets.UTF_8));}catch(IOException ignored){}});
      reader.setDaemon(true);writer.setDaemon(true);reader.start();writer.start();boolean done=process.waitFor(3,TimeUnit.SECONDS);if(!done){process.destroyForcibly();process.waitFor();}reader.join(1000);writer.join(1000);
      String state=!done?"timeout":overflow[0]?"output_limit":process.exitValue()==0?"ok":"runtime_error";String text=out.toString(StandardCharsets.UTF_8);if(state.equals("timeout"))text="Орындау уақыты 3 секундтан асты. Циклді тексеріңіз.";if(state.equals("output_limit"))text+="\nШығыс 16 КБ шегінен асты.";
      return new Result(state,text,TimeUnit.NANOSECONDS.toMillis(System.nanoTime()-start));
    }
    public static String q(String s){StringBuilder b=new StringBuilder("\"");for(char c:s.toCharArray())switch(c){case '"':b.append("\\\"");break;case '\\':b.append("\\\\");break;case '\n':b.append("\\n");break;case '\r':b.append("\\r");break;case '\t':b.append("\\t");break;default:if(c<32)b.append(String.format("\\u%04x",(int)c));else b.append(c);}return b.append('"').toString();}
}
