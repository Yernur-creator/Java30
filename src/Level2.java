import java.util.*;

/** 2-деңгей: он практикалық есеп. */
public class Level2 {
    /** №11. Санның жұптығы. */
    public static String task11(Scanner s) {
        int n=Input.integer(s,-1000000,1000000);
        if (n%2==0) return "Жұп";
        else return "Тақ";
    }

    /** №12. Үш санның ең үлкені. */
    public static String task12(Scanner s) {
        int a=Input.integer(s,-1000000,1000000);
        int b=Input.integer(s,-1000000,1000000);
        int c=Input.integer(s,-1000000,1000000);
        int max=a;
        if (b>max) max=b;
        if (c>max) max=c;
        return "Max="+max;
    }

    /** №13. Оқу ұпайын бағалау. */
    public static String task13(Scanner s) {
        int score=Input.integer(s,0,100);
        if (score>=90) return "Өте жақсы";
        else if (score>=75) return "Жақсы";
        else if (score>=50) return "Қанағаттанарлық";
        else return "Қанағаттанарлықсыз";
    }

    /** №14. Апта күнінің атауы. */
    public static String task14(Scanner s) {
        int day=Input.integer(s,1,7);
        switch (day) {
            case 1: return "Дүйсенбі";
            case 2: return "Сейсенбі";
            case 3: return "Сәрсенбі";
            case 4: return "Бейсенбі";
            case 5: return "Жұма";
            case 6: return "Сенбі";
            default: return "Жексенбі";
        }
    }

    /** №15. Қарапайым калькулятор. */
    public static String task15(Scanner s) {
        double a=Input.real(s,-1000000,1000000);
        String op=s.next();
        double b=Input.real(s,-1000000,1000000);
        double value;
        switch (op) {
            case "+": value=a+b; break;
            case "-": value=a-b; break;
            case "*": value=a*b; break;
            case "/":
                Input.require(b!=0,"Нөлге бөлуге болмайды");
                value=a/b; break;
            default: throw new IllegalArgumentException("Амал белгісіз");
        }
        return Input.f("Result=%.2f",value);
    }

    /** №16. Бірден n ге дейінгі қосынды. */
    public static String task16(Scanner s) {
        int n=Input.integer(s,1,100000);
        long sum=0;
        for (int i=1;i<=n;i++) sum+=i;
        return "Sum="+sum;
    }

    /** №17. Санның факториалы. */
    public static String task17(Scanner s) {
        int n=Input.integer(s,0,20);
        long fact=1;
        for (int i=2;i<=n;i++) fact*=i;
        return "Factorial="+fact;
    }

    /** №18. Цифрлар санын анықтау. */
    public static String task18(Scanner s) {
        int n=Input.integer(s,0,1000000000);
        int count=1;
        while (n>=10) { n/=10; count++; }
        return "Digits="+count;
    }

    /** №19. Нөлге дейінгі сандар қосындысы. */
    public static String task19(Scanner s) {
        long sum=0;
        int n,count=0;
        do {
            Input.require(count<1000,"1000 саннан артық");
            n=Input.integer(s,-1000000,1000000);
            count++; sum+=n;
        } while (n!=0);
        return "Sum="+sum;
    }

    /** №20. Жай санды анықтау. */
    public static String task20(Scanner s) {
        int n=Input.integer(s,2,1000000);
        for (int d=2;d*d<=n;d++) {
            if (n%d==0) return "Құрама";
        }
        return "Жай";
    }

}
