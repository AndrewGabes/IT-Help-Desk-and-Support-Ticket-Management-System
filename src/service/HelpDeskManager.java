package service;

import java.util.ArrayList;
import model.InvalidTicketException;
import model.Technician;
import model.Ticket;

public class HelpDeskManager {
    private static final String TICKET_PREFIX = "TICKET#";
    private final ArrayList<Ticket> tickets = new ArrayList<>();
    private final Technician[] technicians = {
        new Technician("TECH-001", "Lorenz Andrew Gabato", true),
        new Technician("TECH-002", "James Matt Cuesta", true),
        new Technician("TECH-003", "Jhunyz Dwyne Blancia", true),
        new Technician("TECH-004", "Charles Sven Obida", true),
        new Technician("TECH-005", "Eil Crisher Ngujo", true)
    };
    private int nextTicketNumber = 1;

    public Ticket createTicket(String name, String category, String description)
            throws InvalidTicketException {
        Ticket ticket = new Ticket(TICKET_PREFIX + nextTicketNumber, name, category, description);
        tickets.add(ticket);
        nextTicketNumber++;
        return ticket;
    }

    public ArrayList<Ticket> getAllTickets() {
        return new ArrayList<>(tickets);
    }

    // Expand a number like "12" to "TICKET#12" before comparing full IDs.
    private static String normalizeTicketId(String input) {
        String id = input == null ? "" : input.strip();
        if (id.matches("[0-9]+")) {
            return TICKET_PREFIX + id;
        }
        return id;
    }

    public ArrayList<Ticket> searchTickets(String ticketId, String status)
            throws InvalidTicketException {
        ticketId = normalizeTicketId(ticketId);
        status = status == null ? "" : status.strip();
        if (!status.isEmpty() && Ticket.STATUSES.stream().noneMatch(status::equalsIgnoreCase)) {
            throw new InvalidTicketException("Valid statuses are " + String.join(", ", Ticket.STATUSES) + ".");
        }

        ArrayList<Ticket> matches = new ArrayList<>();

        for (Ticket ticket : tickets) {
            boolean matchesId = ticketId.isEmpty()
                    || ticket.getTicketId().equalsIgnoreCase(ticketId);
            boolean matchesStatus = status.isEmpty()
                    || ticket.getStatus().equalsIgnoreCase(status);

            if (matchesId && matchesStatus) {
                matches.add(ticket);
            }
        }

        return matches;
    }

    public void editTicket(String ticketId, String name, String category, String description)
            throws InvalidTicketException {
        findTicketById(ticketId).editDetails(name, category, description);
    }

    public void cancelTicket(String ticketId) throws InvalidTicketException {
        findTicketById(ticketId).cancel();
    }

    public Technician[] getTechnicians() {
        return technicians.clone();
    }

    public Technician[] getAssignmentOptions(String ticketId) throws InvalidTicketException {
        findTicketById(ticketId).checkCanAssign();
        ArrayList<Technician> available = new ArrayList<>();
        for (Technician technician : technicians) {
            if (technician.isAvailable()) {
                available.add(technician);
            }
        }
        if (available.isEmpty()) {
            throw new InvalidTicketException("No technicians are available right now.");
        }
        return available.toArray(new Technician[0]);
    }

    public Ticket assignTicket(String ticketId, String technicianId, String priority)
            throws InvalidTicketException {
        Ticket ticket = findTicketById(ticketId);
        Technician technician = findTechnicianById(technicianId);
        ticket.assign(technician, priority);
        return ticket;
    }

    public Ticket resolveTicket(String ticketId, String notes) throws InvalidTicketException {
        Ticket ticket = findTicketById(ticketId);
        ticket.resolve(notes);
        return ticket;
    }

    private Technician findTechnicianById(String technicianId) throws InvalidTicketException {
        if (technicianId == null || technicianId.isBlank()) {
            throw new InvalidTicketException("Enter a technician ID.");
        }
        technicianId = technicianId.strip();
        for (Technician technician : technicians) {
            if (technician.getTechId().equalsIgnoreCase(technicianId)) {
                return technician;
            }
        }

        throw new InvalidTicketException("Choose a technician ID from the list.");
    }

    public Ticket findTicketById(String ticketId) throws InvalidTicketException {
        ticketId = normalizeTicketId(ticketId);
        if (ticketId.isEmpty()) {
            throw new InvalidTicketException("Enter a ticket ID.");
        }
        for (Ticket ticket : tickets) {
            if (ticket.getTicketId().equalsIgnoreCase(ticketId)) {
                return ticket;
            }
        }

        throw new InvalidTicketException("Ticket ID not found.");
    }
}
