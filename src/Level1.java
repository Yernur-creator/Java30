import java.util.*;

/** 1-деңгей: он практикалық есеп. */
public class Level1 {
    /** №1. Тіктөртбұрыштың ауданы мен периметрі. */
    public static String task1(Scanner s) {
        double a=Input.real(s,0.001,1000000), b=Input.real(s,0.001,1000000);
        // Аудан — қабырғалар көбейтіндісі.
        return Input.f("S=%.2f; P=%.2f", a*b, 2*(a+b));
    }

    /** №2. Шеңбер ауданы мен ұзындығы. */
    public static String task2(Scanner s) {
        double r=Input.real(s,0.001,1000000);
        return Input.f("S=%.2f; L=%.2f", Math.PI*r*r, 2*Math.PI*r);
    }

    /** №3. Температураны түрлендіру. */
    public static String task3(Scanner s) {
        double c=Input.real(s,-273.15,1000000);
        return Input.f("F=%.2f", c*9.0/5+32);
    }

    /** №4. Үш санның орташа мәні. */
    public static String task4(Scanner s) {
        double a=Input.real(s,-1000000,1000000);
        double b=Input.real(s,-1000000,1000000);
        double c=Input.real(s,-1000000,1000000);
        return Input.f("Mean=%.2f", (a+b+c)/3.0);
    }

    /** №5. Секундты уақытқа айналдыру. */
    public static String task5(Scanner s) {
        int t=Input.integer(s,0,86399);
        return "h="+t/3600+"; m="+t%3600/60+"; s="+t%60;
    }

    /** №6. Үш таңбалы сан цифрларының қосындысы. */
    public static String task6(Scanner s) {
        int n=Input.integer(s,100,999);
        return "Sum="+(n/100+n/10%10+n%10);
    }

    /** №7. Сатып алу құны. */
    public static String task7(Scanner s) {
        double price=Input.real(s,0,1000000);
        int count=Input.integer(s,0,10000);
        return Input.f("Total=%.2f", price*count);
    }

    /** №8. Валюта сомасын есептеу. */
    public static String task8(Scanner s) {
        double usd=Input.real(s,0,1000000);
        double rate=Input.real(s,0.001,1000000);
        return Input.f("KZT=%.2f", usd*rate);
    }

    /** №9. Жол жүру уақыты. */
    public static String task9(Scanner s) {
        double d=Input.real(s,0,1000000);
        double v=Input.real(s,0.001,1000000);
        return Input.f("Hours=%.2f", d/v);
    }

    /** №10. Тікбұрышты параллелепипед. */
    public static String task10(Scanner s) {
        double a=Input.real(s,0.001,1000000);
        double b=Input.real(s,0.001,1000000);
        double c=Input.real(s,0.001,1000000);
        return Input.f("V=%.2f; S=%.2f", a*b*c,2*(a*b+a*c+b*c));
    }

}
