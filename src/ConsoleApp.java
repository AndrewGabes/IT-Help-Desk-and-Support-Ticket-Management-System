import java.util.*;

public class ConsoleApp {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        System.out.println("IT HELP DESK");
        System.out.println("0. Exit");
        System.out.print("Choose an option: ");

        String choice = sc.nextLine();

        if (choice.equals("0")) {
            System.out.println("Help desk closed.");
        }
        else {
            System.out.println("That option is not available.");
        }
    }
}