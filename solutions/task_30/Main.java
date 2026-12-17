import java.util.*;
public class Main {
 public static void main(String[] args) {
  try (Scanner s=new Scanner(System.in).useLocale(Locale.US)) { System.out.println(solve(s)); }
  catch (IllegalArgumentException e) { System.out.println("Қате: "+e.getMessage()); }
 }
 static String solve(Scanner s) {
int[] a=array(s);
int target=integer(s,-1000000,1000000);
for (int i=1;i<a.length;i++)
    require(a[i-1]<=a[i],"Массив сұрыпталмаған");
int left=0,right=a.length-1,found=-1;
while (left<=right) {
    int mid=left+(right-left)/2;
    if (a[mid]<target) left=mid+1;
    else {
        if (a[mid]==target) found=mid;
        right=mid-1;
    }
}
return "Index="+found;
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
