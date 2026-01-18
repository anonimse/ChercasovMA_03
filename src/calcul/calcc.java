package calcul;
import java.util.Scanner;

public class calcc {

    public static void main(String[] args) {
        System.out.println("Введите операцию: ");
        System.out.println("1. Сложение");
        System.out.println("2. Вычитание");
        System.out.println("3. Умножение");
        System.out.println("4. Деление");
        
        //Черкасов Матвей Александрович
        Scanner scanner = new Scanner(System.in);
        int res = scanner.nextInt();
        
        System.out.println("Введите первое число: ");
        int x = scanner.nextInt();
        System.out.println("Введите второе число: ");
        int y = scanner.nextInt();
        
        int result = 0;
        
        if (res == 1)
            result = x + y;
        else if (res == 2)
            result = x - y;
        else if (res == 3)
            result = x * y;
        else if (res == 4)
            result = x / y;
        
        System.out.println("Результат = " + result);
        System.out.println("Черкасов");
    }
}