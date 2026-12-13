package service;

import java.util.*;
import model.*;

public class HelpDeskManager {
    private final ArrayList<Ticket> tickets = new ArrayList<>();
    private final Technician[] technicians = {
        new Technician("TECH-001", "Jhunyz Dwyne", "Software", true),
        new Technician("TECH-002", "Lorenz Andrew", "Hardware", true),
        new Technician("TECH-003", "Jaewa Matt", "Network", true)
    };
    private int nextTicketNumber = 1;

    public Ticket createTicket(String name, String category, String description)
            throws InvalidTicketException {
        validateTicketDetails(name, category, description);

        // Assign an ID only after the ticket passes validation.
        String ticketId = "TICKET#" + nextTicketNumber;
        nextTicketNumber++;

        Ticket ticket = new Ticket(ticketId, name.trim(), description.trim(),
                category, "Not set", false);
        tickets.add(ticket);
        return ticket;
    }

    public ArrayList<Ticket> getAllTickets() {
        return new ArrayList<>(tickets);
    }

    public ArrayList<Ticket> searchTickets(String ticketId, String status)
            throws InvalidTicketException {
        if (!status.isEmpty() && !status.equalsIgnoreCase(Ticket.OPEN)
                && !status.equalsIgnoreCase(Ticket.PENDING) && !status.equalsIgnoreCase(Ticket.RESOLVED)) {
            throw new InvalidTicketException("Type Open, Pending, or Resolved.");
        }

        ArrayList<Ticket> matches = new ArrayList<>();

        for (int i = 0; i < tickets.size(); i++) {
            Ticket ticket = tickets.get(i);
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
        Ticket ticket = findTicketById(ticketId);

        // Check all fields before changing the saved ticket.
        validateTicketDetails(name, category, description);
        ticket.editDetails(name.trim(), category, description.trim());
    }

    public Technician[] getTechnicians() {
        return technicians.clone();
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
        for (int i = 0; i < technicians.length; i++) {
            Technician technician = technicians[i];

            if (technician.getTechId().equalsIgnoreCase(technicianId)) {
                return technician;
            }
        }

        throw new InvalidTicketException("Choose a technician ID from the list.");
    }

    public Ticket findTicketById(String ticketId) throws InvalidTicketException {
        for (int i = 0; i < tickets.size(); i++) {
            Ticket ticket = tickets.get(i);

            if (ticket.getTicketId().equalsIgnoreCase(ticketId)) {
                return ticket;
            }
        }

        throw new InvalidTicketException("Ticket ID not found.");
    }

    private void validateTicketDetails(String name, String category, String description)
            throws InvalidTicketException {
        if (name.trim().isEmpty()) {
            throw new InvalidTicketException("Enter your name.");
        }

        if (!category.equals("Hardware") && !category.equals("Software")
                && !category.equals("Network") && !category.equals("Account Access")) {
            throw new InvalidTicketException("Enter one of the listed categories.");
        }

        if (description.trim().isEmpty()) {
            throw new InvalidTicketException("Enter a description of the issue.");
        }
    }
}
