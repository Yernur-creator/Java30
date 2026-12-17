import com.sun.source.tree.*;
import com.sun.source.util.*;
import javax.lang.model.element.*;
import java.util.*;

/** Редактор оқу есептеріне қажет Java құрылымдарын ғана қабылдайды. */
public final class SourceGuard extends TreePathScanner<Void,Void> {
    private final Trees trees;
    private int classes;
    private static final Set<String> TYPES=Set.of("Main","java.lang.Object","java.lang.String","java.lang.StringBuilder","java.lang.System","java.lang.Math","java.lang.Integer","java.lang.Long","java.lang.Double","java.lang.Float","java.lang.Short","java.lang.Byte","java.lang.Boolean","java.lang.Character","java.lang.Exception","java.lang.RuntimeException","java.lang.IllegalArgumentException","java.lang.ArithmeticException","java.lang.NumberFormatException","java.util.Scanner","java.util.Arrays","java.util.Locale","java.io.PrintStream");
    private static final Map<String,Set<String>> METHODS=Map.ofEntries(
      Map.entry("java.lang.String",Set.of("length","charAt","substring","indexOf","lastIndexOf","equals","equalsIgnoreCase","compareTo","toLowerCase","toUpperCase","trim","strip","isEmpty","isBlank","contains","startsWith","endsWith","toCharArray","valueOf","format","replace","concat","repeat","matches","split","replaceAll","replaceFirst")),
      Map.entry("java.lang.StringBuilder",Set.of("append","reverse","toString","length","charAt","setCharAt","deleteCharAt","insert")),
      Map.entry("java.util.Scanner",Set.of("next","nextLine","nextInt","nextLong","nextDouble","nextFloat","nextBoolean","hasNext","hasNextLine","hasNextInt","hasNextLong","hasNextDouble","useLocale","close")),
      Map.entry("java.io.PrintStream",Set.of("print","println","printf","format")),
      Map.entry("java.util.Arrays",Set.of("toString","sort","binarySearch","copyOf","copyOfRange","fill","equals")));
    public SourceGuard(Trees trees){this.trees=trees;}
    private void reject(String m){throw new IllegalArgumentException(m);}
    private String owner(Element e){return e==null?"":e.getEnclosingElement().toString();}
    private void symbol(){Element e=trees.getElement(getCurrentPath()); if(e instanceof TypeElement && !TYPES.contains(e.toString()))reject("Рұқсат етілмеген класс: "+e);}
    @Override public Void visitCompilationUnit(CompilationUnitTree t,Void v){if(t.getPackageName()!=null)reject("package қолданбаңыз: класс Main болуы керек");return super.visitCompilationUnit(t,v);}
    @Override public Void visitClass(ClassTree t,Void v){classes++;if(classes!=1||!t.getSimpleName().contentEquals("Main")||t.getKind()!=Tree.Kind.CLASS||t.getExtendsClause()!=null||!t.getImplementsClause().isEmpty())reject("Бір public class Main қолданыңыз");return super.visitClass(t,v);}
    @Override public Void visitMethod(MethodTree t,Void v){if(!t.getName().contentEquals("<init>")&&!t.getModifiers().getFlags().contains(Modifier.STATIC))reject("Осы редакторда әдістер static болуы керек");if(t.getModifiers().getFlags().contains(Modifier.NATIVE))reject("native қолданылмайды");return super.visitMethod(t,v);}
    @Override public Void visitIdentifier(IdentifierTree t,Void v){symbol();return super.visitIdentifier(t,v);}
    @Override public Void visitMemberSelect(MemberSelectTree t,Void v){symbol();Element e=trees.getElement(getCurrentPath());if(t.getIdentifier().contentEquals("class"))reject("Class және reflection қолданылмайды");if(e!=null&&(e.getKind()==ElementKind.FIELD||e.getKind()==ElementKind.ENUM_CONSTANT)){
      String o=owner(e),n=e.getSimpleName().toString();boolean ok=o.equals("Main")||(o.equals("java.lang.System")&&Set.of("in","out","err").contains(n))||(o.equals("java.lang.Math")&&Set.of("PI","E").contains(n))||(o.equals("java.util.Locale")&&Set.of("US","ROOT","UK","ENGLISH").contains(n))||(Set.of("java.lang.Integer","java.lang.Long","java.lang.Double","java.lang.Float","java.lang.Short","java.lang.Byte").contains(o)&&Set.of("MIN_VALUE","MAX_VALUE","NaN","POSITIVE_INFINITY","NEGATIVE_INFINITY").contains(n))||n.equals("length")&&o.equals("Array");if(!ok)reject("Бұл өріс қолданылмайды: "+e);
    }return super.visitMemberSelect(t,v);}
    @Override public Void visitMethodInvocation(MethodInvocationTree t,Void v){Element e=trees.getElement(new TreePath(getCurrentPath(),t.getMethodSelect()));String o=owner(e),n=e==null?"":e.getSimpleName().toString();boolean ok=o.equals("Main")||(o.equals("java.lang.Throwable")&&n.equals("getMessage"))||o.equals("java.lang.Math")||METHODS.getOrDefault(o,Set.of()).contains(n)||(Set.of("java.lang.Integer","java.lang.Long","java.lang.Double","java.lang.Float","java.lang.Short","java.lang.Byte","java.lang.Boolean","java.lang.Character").contains(o)&&!Set.of("getClass","getInteger","getLong","getBoolean","notify","notifyAll","wait").contains(n))||(o.equals("java.lang.Object")&&n.equals("<init>"));if(!ok)reject("Рұқсат етілмеген әдіс: "+o+"."+n);return super.visitMethodInvocation(t,v);}
    @Override public Void visitNewClass(NewClassTree t,Void v){Element e=trees.getElement(getCurrentPath());String o=owner(e);if(!Set.of("java.util.Scanner","java.lang.String","java.lang.StringBuilder","java.lang.Exception","java.lang.RuntimeException","java.lang.IllegalArgumentException","java.lang.ArithmeticException","java.lang.NumberFormatException").contains(o)||t.getClassBody()!=null)reject("Бұл объект жасалмайды: "+o);return super.visitNewClass(t,v);}
    @Override public Void visitLambdaExpression(LambdaExpressionTree t,Void v){reject("Lambda қолданылмайды");return null;}
    @Override public Void visitMemberReference(MemberReferenceTree t,Void v){reject("Әдіске сілтеме қолданылмайды");return null;}
    @Override public Void visitAnnotation(AnnotationTree t,Void v){reject("Annotation қолданылмайды");return null;}
}
