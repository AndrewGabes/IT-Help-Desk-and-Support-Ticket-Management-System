import java.util.*;
import model.*;
import service.*;

public class ConsoleApp {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        HelpDeskManager manager = new HelpDeskManager();

        while (true) {
            System.out.println("\nIT HELP DESK");
            System.out.println("1. Create ticket");
            System.out.println("0. Exit");
            System.out.print("Choose an option: ");

            String choice = sc.nextLine();

            if (choice.equals("0")) {
                System.out.println("Help desk closed.");
                break;
            }
            else if (choice.equals("1")) {
                System.out.print("Your name: ");
                String name = sc.nextLine();

                System.out.print("Category (Hardware, Software, Network, Account Access): ");
                String category = sc.nextLine().trim();

                System.out.print("Issue description: ");
                String description = sc.nextLine();

                try {
                    Ticket ticket = manager.createTicket(name, category, description);
                    System.out.println("Your ticket ID is " + ticket.getTicketId() + ".");
                    System.out.println("Status: " + ticket.getStatus());
                } catch (InvalidTicketException exception) {
                    System.out.println(exception.getMessage());
                }
            }
            else {
                System.out.println("That option is not available.");
            }
        }
    }
}