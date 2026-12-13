import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;
import model.InvalidTicketException;
import model.Technician;
import model.Ticket;
import service.HelpDeskManager;

public class ConsoleApp {
    private final Scanner input = new Scanner(System.in);
    private final HelpDeskManager manager = new HelpDeskManager();

    public static void main(String[] args) {
        new ConsoleApp().run();
    }

    private String read(String prompt) {
        System.out.print(prompt);
        return input.nextLine().strip();
    }

    private void run() {
        while (true) {
            System.out.println("\nIT HELP DESK");
            System.out.println("1. Create ticket");
            System.out.println("2. View all tickets");
            System.out.println("3. Search and filter tickets");
            System.out.println("4. Edit ticket");
            System.out.println("5. Assign ticket");
            System.out.println("6. Resolve ticket");
            System.out.println("7. View details");
            System.out.println("8. Summary report");
            System.out.println("0. Exit");

            try {
                switch (read("Choose an option: ")) {
                    case "1":
                        createTicket();
                        break;
                    case "2":
                        showTickets(manager.getAllTickets());
                        break;
                    case "3":
                        searchTickets();
                        break;
                    case "4":
                        editTicket();
                        break;
                    case "5":
                        assignTicket();
                        break;
                    case "6":
                        resolveTicket();
                        break;
                    case "7":
                        showTicketDetails(manager.findTicketById(read("Ticket ID to view: ")));
                        break;
                    case "8":
                        showSummaryReport();
                        break;
                    case "0":
                        System.out.println("Help desk closed.");
                        return;
                    default:
                        System.out.println("That option is not available.");
                }
            } catch (InvalidTicketException ex) {
                System.out.println(ex.getMessage());
            } catch (NoSuchElementException endOfInput) {
                // Input can end at any prompt, including in the middle of a form.
                return;
            }
        }
    }

    private void createTicket() throws InvalidTicketException {
        String name = read("Your name: ");
        String category = read("Category (" + String.join(", ", Ticket.CATEGORIES) + "): ");
        String description = read("Issue description: ");
        Ticket ticket = manager.createTicket(name, category, description);
        System.out.println("Your ticket ID is " + ticket.getTicketId() + ".");
        System.out.println("Status: " + ticket.getStatus());
    }

    private void searchTickets() throws InvalidTicketException {
        String id = read("Ticket number or ID (press Enter for all): ");
        String status = read("Status (" + String.join(", ", Ticket.STATUSES) + ", or Enter for all): ");
        showTickets(manager.searchTickets(id, status));
    }

    private void editTicket() throws InvalidTicketException {
        String id = read("Ticket ID to edit: ");
        String name = read("New requester name: ");
        String category = read("New category (" + String.join(", ", Ticket.CATEGORIES) + "): ");
        String description = read("New issue description: ");
        manager.editTicket(id, name, category, description);
        System.out.println("Ticket updated.");
    }

    private void assignTicket() throws InvalidTicketException {
        String id = read("Ticket ID to assign: ");
        Technician[] technicians = manager.getAssignmentOptions(id);
        System.out.println("Available technicians:");
        for (Technician technician : technicians) {
            System.out.println(technician.getTechId() + " - " + technician);
        }
        String technicianId = read("Technician ID: ");
        String priority = read("Priority (" + String.join(", ", Ticket.PRIORITIES) + "): ");
        Ticket ticket = manager.assignTicket(id, technicianId, priority);
        System.out.println(ticket.getTicketId() + " assigned to " + ticket.getTechnicianName() + ".");
        System.out.println("Status: " + ticket.getStatus());
    }

    private void resolveTicket() throws InvalidTicketException {
        String id = read("Ticket ID to resolve: ");
        manager.findTicketById(id).checkCanResolve();
        String notes = read("Resolution notes (how was the issue fixed?): ");
        Ticket ticket = manager.resolveTicket(id, notes);
        System.out.println(ticket.getTicketId() + " resolved.");
        System.out.println("Resolution notes: " + ticket.getResolutionNotes());
    }

    private void showTickets(List<Ticket> tickets) {
        if (tickets.isEmpty()) {
            System.out.println("No tickets found.");
            return;
        }
        System.out.println("ID | Name | Category | Description | Priority | Status | Technician");
        for (Ticket ticket : tickets) {
            System.out.println(ticket.getTicketId() + " | "
                    + ticket.getRequesterName() + " | "
                    + ticket.getCategory() + " | "
                    + ticket.getIssueDescription() + " | "
                    + ticket.getPriority() + " | "
                    + ticket.getStatus() + " | "
                    + ticket.getTechnicianName());
        }
    }

    private void showTicketDetails(Ticket ticket) {
        System.out.println("Ticket ID: " + ticket.getTicketId());
        System.out.println("Name: " + ticket.getRequesterName());
        System.out.println("Category: " + ticket.getCategory());
        System.out.println("Description: " + ticket.getIssueDescription());
        System.out.println("Priority: " + ticket.getPriority());
        System.out.println("Status: " + ticket.getStatus());
        System.out.println("Technician: " + ticket.getTechnicianName());
        if (Ticket.RESOLVED.equals(ticket.getStatus())) {
            System.out.println("Resolution notes: " + ticket.getResolutionNotes());
        }
    }

    private void showSummaryReport() throws InvalidTicketException {
        System.out.println("\nTICKET SUMMARY");
        for (String status : Ticket.STATUSES) {
            List<Ticket> tickets = manager.searchTickets("", status);
            System.out.println("\n" + status + " (" + tickets.size() + ")");
            if (tickets.isEmpty()) {
                System.out.println("No tickets.");
            }
            for (Ticket ticket : tickets) {
                System.out.println(ticket.getTicketId() + " | " + ticket.getReportDetail());
            }
        }
    }
}
