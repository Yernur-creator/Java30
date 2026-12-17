import java.util.*;
public class TaskChecks {
public static String[][] get(int id) { switch(id) {
case 1: return new String[][]{{"3 4","S=12.00; P=14.00"},{"2.5 4","S=10.00; P=13.00"},{"0 4","ERROR"}};
case 2: return new String[][]{{"1","S=3.14; L=6.28"},{"2","S=12.57; L=12.57"},{"-1","ERROR"}};
case 3: return new String[][]{{"0","F=32.00"},{"100","F=212.00"},{"-40","F=-40.00"}};
case 4: return new String[][]{{"3 6 9","Mean=6.00"},{"-3 0 3","Mean=0.00"},{"1 2 2","Mean=1.67"}};
case 5: return new String[][]{{"3661","h=1; m=1; s=1"},{"0","h=0; m=0; s=0"},{"86399","h=23; m=59; s=59"}};
case 6: return new String[][]{{"123","Sum=6"},{"900","Sum=9"},{"999","Sum=27"}};
case 7: return new String[][]{{"250 4","Total=1000.00"},{"19.5 2","Total=39.00"},{"100 0","Total=0.00"}};
case 8: return new String[][]{{"10 500","KZT=5000.00"},{"0 500","KZT=0.00"},{"2.5 480","KZT=1200.00"}};
case 9: return new String[][]{{"150 60","Hours=2.50"},{"0 80","Hours=0.00"},{"100 0","ERROR"}};
case 10: return new String[][]{{"2 3 4","V=24.00; S=52.00"},{"1 1 1","V=1.00; S=6.00"},{"0 2 3","ERROR"}};
case 11: return new String[][]{{"8","Жұп"},{"-3","Тақ"},{"0","Жұп"}};
case 12: return new String[][]{{"3 9 5","Max=9"},{"-5 -2 -8","Max=-2"},{"7 7 7","Max=7"}};
case 13: return new String[][]{{"90","Өте жақсы"},{"75","Жақсы"},{"49","Қанағаттанарлықсыз"}};
case 14: return new String[][]{{"1","Дүйсенбі"},{"7","Жексенбі"},{"8","ERROR"}};
case 15: return new String[][]{{"8 / 2","Result=4.00"},{"5 * -3","Result=-15.00"},{"7 / 0","ERROR"}};
case 16: return new String[][]{{"1","Sum=1"},{"10","Sum=55"},{"100000","Sum=5000050000"}};
case 17: return new String[][]{{"0","Factorial=1"},{"5","Factorial=120"},{"20","Factorial=2432902008176640000"}};
case 18: return new String[][]{{"0","Digits=1"},{"12345","Digits=5"},{"1000000000","Digits=10"}};
case 19: return new String[][]{{"2 3 0","Sum=5"},{"0","Sum=0"},{"-5 2 0","Sum=-3"}};
case 20: return new String[][]{{"2","Жай"},{"49","Құрама"},{"97","Жай"}};
case 21: return new String[][]{{"3 2 4 6","Sum=12; Mean=4.00"},{"1 -5","Sum=-5; Mean=-5.00"},{"3 -1 0 1","Sum=0; Mean=0.00"}};
case 22: return new String[][]{{"3 4 -2 9","Min=-2; Max=9"},{"1 7","Min=7; Max=7"},{"3 -5 -1 -8","Min=-8; Max=-1"}};
case 23: return new String[][]{{"4 2 7 7 9 7","Index=1"},{"3 1 2 3 5","Index=-1"},{"1 8 8","Index=0"}};
case 24: return new String[][]{{"4 3 1 2 1","[1, 1, 2, 3]"},{"1 5","[5]"},{"3 -1 -3 0","[-3, -1, 0]"}};
case 25: return new String[][]{{"4 1 2 3 4","[4, 3, 2, 1]"},{"1 9","[9]"},{"3 5 0 -2","[-2, 0, 5]"}};
case 26: return new String[][]{{"Hello World","Vowels=3"},{"AEIOU","Vowels=5"},{"","Vowels=0"}};
case 27: return new String[][]{{"Never odd or even","Палиндром"},{"Java","Палиндром емес"},{"   ","ERROR"}};
case 28: return new String[][]{{"Java is fun","Words=3"},{"  бір   екі  ","Words=2"},{"","Words=0"}};
case 29: return new String[][]{{"48 18","GCD=6"},{"0 7","GCD=7"},{"0 0","ERROR"}};
case 30: return new String[][]{{"5 1 3 3 7 9 3","Index=1"},{"3 1 2 4 5","Index=-1"},{"3 3 1 2 1","ERROR"}};
default:throw new IllegalArgumentException("Есеп нөмірі қате");
}}}