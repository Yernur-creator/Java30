import java.util.*;
public class Main {
 public static void main(String[] args) {
  try (Scanner s=new Scanner(System.in).useLocale(Locale.US)) { System.out.println(solve(s)); }
  catch (IllegalArgumentException e) { System.out.println("Қате: "+e.getMessage()); }
 }
 static String solve(Scanner s) {
double a=real(s,-1000000,1000000);
String op=s.next();
double b=real(s,-1000000,1000000);
double value;
switch (op) {
    case "+": value=a+b; break;
    case "-": value=a-b; break;
    case "*": value=a*b; break;
    case "/":
        require(b!=0,"Нөлге бөлуге болмайды");
        value=a/b; break;
    default: throw new IllegalArgumentException("Амал белгісіз");
}
return f("Result=%.2f",value);
 }

    public static void require(boolean ok,String message) {
        if (!ok) throw new IllegalArgumentException(message);
    }
    public static int integer(Scanner s,int min,int max) {
        require(s.hasNextInt(),"Бүтін сан қажет немесе дерек жеткіліксіз");
        int v=s.nextInt();
        require(v>=min&&v<=max,"Сан шектен тыс: "+min+".."+max);
        return v;
    }
    public static double real(Scanner s,double min,double max) {
        s.useLocale(Locale.US);
        require(s.hasNextDouble(),"Нақты сан қажет, бөлшекті нүктемен жазыңыз");
        double v=s.nextDouble();
        require(Double.isFinite(v)&&v>=min&&v<=max,"Сан шектен тыс немесе ақырлы емес");
        return v;
    }
    public static int[] array(Scanner s) {
        int n=integer(s,1,100);
        int[] a=new int[n];
        for (int i=0;i<n;i++) a[i]=integer(s,-1000000,1000000);
        return a;
    }
    public static String line(Scanner s) {
        String v=s.hasNextLine()?s.nextLine():"";
        require(v.length()<=200,"Мәтін 200 таңбадан ұзын");
        return v;
    }
    public static String f(String format,Object... values) {
        return String.format(Locale.US,format,values);
    }

}
