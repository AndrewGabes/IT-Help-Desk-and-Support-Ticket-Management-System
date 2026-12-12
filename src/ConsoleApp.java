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
            System.out.println("2. View all tickets");
            System.out.println("3. Search and filter tickets");
            System.out.println("4. Edit ticket");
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
            else if (choice.equals("2")) {
                showTickets(manager.getAllTickets());
            }
            else if (choice.equals("3")) {
                System.out.print("Ticket ID (press Enter for all): ");
                String ticketId = sc.nextLine().trim();

                System.out.print("Status (Open, Pending, Closed, or Enter for all): ");
                String status = sc.nextLine().trim();

                try {
                    ArrayList<Ticket> matches = manager.searchTickets(ticketId, status);
                    showTickets(matches);
                } catch (InvalidTicketException exception) {
                    System.out.println(exception.getMessage());
                }
            }
            else if (choice.equals("4")) {
                System.out.print("Ticket ID to edit: ");
                String ticketId = sc.nextLine().trim();

                System.out.print("New requester name: ");
                String name = sc.nextLine();

                System.out.print("New category (Hardware, Software, Network, Account Access): ");
                String category = sc.nextLine().trim();

                System.out.print("New issue description: ");
                String description = sc.nextLine();

                try {
                    manager.editTicket(ticketId, name, category, description);
                    System.out.println("Ticket updated.");
                } catch (InvalidTicketException exception) {
                    System.out.println(exception.getMessage());
                }
            }
            else {
                System.out.println("That option is not available.");
            }
        }
    }

    private static void showTickets(ArrayList<Ticket> tickets) {
        if (tickets.isEmpty()) {
            System.out.println("No tickets found.");
            return;
        }

        System.out.println("ID | Name | Category | Description | Priority | Status");

        for (int i = 0; i < tickets.size(); i++) {
            Ticket ticket = tickets.get(i);

            System.out.println(ticket.getTicketId() + " | "
                    + ticket.getRequesterName() + " | "
                    + ticket.getCategory() + " | "
                    + ticket.getIssueDescription() + " | "
                    + ticket.getPriority() + " | "
                    + ticket.getStatus());
        }
    }
}