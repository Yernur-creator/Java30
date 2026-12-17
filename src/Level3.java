import java.util.*;

/** 3-деңгей: он практикалық есеп. */
public class Level3 {
    /** №21. Массивтің қосындысы мен орташа мәні. */
    public static String task21(Scanner s) {
        int[] a=Input.array(s);
        long sum=0;
        for (int x:a) sum+=x;
        return Input.f("Sum=%d; Mean=%.2f",sum,(double)sum/a.length);
    }

    /** №22. Массивтің ең кіші және үлкен мәндері. */
    public static String task22(Scanner s) {
        int[] a=Input.array(s);
        int min=a[0],max=a[0];
        for (int x:a) {
            if (x<min) min=x;
            if (x>max) max=x;
        }
        return "Min="+min+"; Max="+max;
    }

    /** №23. Массивтен сызықтық іздеу. */
    public static String task23(Scanner s) {
        int[] a=Input.array(s);
        int target=Input.integer(s,-1000000,1000000);
        for (int i=0;i<a.length;i++) {
            if (a[i]==target) return "Index="+i;
        }
        return "Index=-1";
    }

    /** №24. Массивті көпіршік әдісімен сұрыптау. */
    public static String task24(Scanner s) {
        int[] a=Input.array(s);
        for (int i=0;i<a.length-1;i++) {
            for (int j=0;j<a.length-1-i;j++) {
                if (a[j]>a[j+1]) {
                    int temp=a[j]; a[j]=a[j+1]; a[j+1]=temp;
                }
            }
        }
        return Arrays.toString(a);
    }

    /** №25. Массивті кері реттеу. */
    public static String task25(Scanner s) {
        int[] a=Input.array(s);
        int left=0,right=a.length-1;
        while (left<right) {
            int temp=a[left]; a[left]=a[right]; a[right]=temp;
            left++; right--;
        }
        return Arrays.toString(a);
    }

    /** №26. Ағылшын дауыстыларын санау. */
    public static String task26(Scanner s) {
        String text=Input.line(s).toLowerCase(Locale.ROOT);
        int count=0;
        for (int i=0;i<text.length();i++) {
            if ("aeiou".indexOf(text.charAt(i))>=0) count++;
        }
        return "Vowels="+count;
    }

    /** №27. Палиндромды тексеру. */
    public static String task27(Scanner s) {
        String text=Input.line(s);
        Input.require(text.matches("[A-Za-z ]+"),"Тек ағылшын әріптері");
        text=text.replace(" ","").toLowerCase(Locale.ROOT);
        Input.require(!text.isEmpty(),"Кемінде бір әріп керек");
        for (int l=0,r=text.length()-1;l<r;l++,r--) {
            if (text.charAt(l)!=text.charAt(r)) return "Палиндром емес";
        }
        return "Палиндром";
    }

    /** №28. Мәтіндегі сөздер саны. */
    public static String task28(Scanner s) {
        String text=Input.line(s).trim();
        if (text.isEmpty()) return "Words=0";
        String[] words=text.split("\\s+");
        return "Words="+words.length;
    }

    /** №29. Ең үлкен ортақ бөлгіш. */
    public static String task29(Scanner s) {
        int a=Input.integer(s,0,1000000);
        int b=Input.integer(s,0,1000000);
        Input.require(a!=0||b!=0,"Екі сан да нөл");
        return "GCD="+gcd(a,b);
    }

    /** №30. Сұрыпталған массивтен бинарлық іздеу. */
    public static String task30(Scanner s) {
        int[] a=Input.array(s);
        int target=Input.integer(s,-1000000,1000000);
        for (int i=1;i<a.length;i++)
            Input.require(a[i-1]<=a[i],"Массив сұрыпталмаған");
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

    /** Евклид алгоритмі. */
    private static int gcd(int a,int b) {
        while (b!=0) { int r=a%b; a=b; b=r; }
        return a;
    }
}
