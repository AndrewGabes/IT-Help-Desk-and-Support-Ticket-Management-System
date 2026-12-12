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
            System.out.println("5. Assign ticket");
            System.out.println("6. Close ticket");
            System.out.println("7. View details");
            System.out.println("8. Summary report");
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
            else if (choice.equals("5")) {
                System.out.print("Ticket ID to assign: ");
                String ticketId = sc.nextLine().trim();

                Technician[] technicians = manager.getTechnicians();
                for (int i = 0; i < technicians.length; i++) {
                    Technician technician = technicians[i];
                    System.out.println(technician.getTechId() + " - " + technician.getName());
                }

                System.out.print("Technician ID: ");
                String technicianId = sc.nextLine().trim();

                System.out.print("Priority (Low, Medium, High): ");
                String priority = sc.nextLine().trim();

                try {
                    Ticket ticket = manager.assignTicket(ticketId, technicianId, priority);
                    System.out.println(ticket.getTicketId() + " assigned to "
                            + ticket.getAssignedTechnician().getName() + ".");
                    System.out.println("Status: " + ticket.getStatus());
                } catch (InvalidTicketException exception) {
                    System.out.println(exception.getMessage());
                }
            }
            else if (choice.equals("6")) {
                System.out.print("Ticket ID to close: ");
                String ticketId = sc.nextLine().trim();

                System.out.print("Why are you closing this ticket? ");
                String reason = sc.nextLine();

                try {
                    Ticket ticket = manager.closeTicket(ticketId, reason);
                    System.out.println(ticket.getTicketId() + " closed.");
                    System.out.println("Closing reason: " + ticket.getResolutionNotes());
                } catch (InvalidTicketException exception) {
                    System.out.println(exception.getMessage());
                }
            }
            else if (choice.equals("7")) {
                System.out.print("Ticket ID to view: ");
                String ticketId = sc.nextLine().trim();

                try {
                    Ticket ticket = manager.findTicketById(ticketId);
                    showTicketDetails(ticket);
                } catch (InvalidTicketException exception) {
                    System.out.println(exception.getMessage());
                }
            }
            else if (choice.equals("8")) {
                try {
                    showSummaryReport(manager);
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

        System.out.println("ID | Name | Category | Description | Priority | Status | Technician");

        for (int i = 0; i < tickets.size(); i++) {
            Ticket ticket = tickets.get(i);

            System.out.println(ticket.getTicketId() + " | "
                    + ticket.getRequesterName() + " | "
                    + ticket.getCategory() + " | "
                    + ticket.getIssueDescription() + " | "
                    + ticket.getPriority() + " | "
                    + ticket.getStatus() + " | "
                    + getTechnicianName(ticket));
        }
    }

    private static void showTicketDetails(Ticket ticket) {
        System.out.println("Ticket ID: " + ticket.getTicketId());
        System.out.println("Name: " + ticket.getRequesterName());
        System.out.println("Category: " + ticket.getCategory());
        System.out.println("Description: " + ticket.getIssueDescription());
        System.out.println("Priority: " + ticket.getPriority());
        System.out.println("Status: " + ticket.getStatus());
        System.out.println("Technician: " + getTechnicianName(ticket));

        if (ticket.getStatus().equals("Closed")) {
            System.out.println("Closing reason: " + ticket.getResolutionNotes());
        }
    }

    private static String getTechnicianName(Ticket ticket) {
        Technician technician = ticket.getAssignedTechnician();
        if (technician == null) {
            return "Unassigned";
        }
        return technician.getName();
    }

    private static void showSummaryReport(HelpDeskManager manager)
            throws InvalidTicketException {
        System.out.println("\nTICKET SUMMARY");
        showReportGroup("Open", manager.searchTickets("", "Open"));
        showReportGroup("Pending", manager.searchTickets("", "Pending"));
        showReportGroup("Closed", manager.searchTickets("", "Closed"));
    }

    private static void showReportGroup(String status, ArrayList<Ticket> tickets) {
        System.out.println("\n" + status + " (" + tickets.size() + ")");

        if (tickets.isEmpty()) {
            System.out.println("No tickets.");
            return;
        }

        for (int i = 0; i < tickets.size(); i++) {
            Ticket ticket = tickets.get(i);
            String detail = ticket.getIssueDescription();

            if (status.equals("Closed")) {
                detail = ticket.getResolutionNotes();
            }

            System.out.println(ticket.getTicketId() + " | " + detail);
        }
    }
}
