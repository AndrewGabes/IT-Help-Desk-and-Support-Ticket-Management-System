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
        if (!status.isEmpty() && !status.equalsIgnoreCase("Open")
                && !status.equalsIgnoreCase("Pending") && !status.equalsIgnoreCase("Closed")) {
            throw new InvalidTicketException("Type Open, Pending, or Closed.");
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

        if (ticket.getStatus().equals("Closed")) {
            throw new InvalidTicketException("Closed tickets cannot be edited.");
        }

        // Check all fields before changing the saved ticket.
        validateTicketDetails(name, category, description);
        ticket.setRequesterName(name.trim());
        ticket.setCategory(category);
        ticket.setIssueDescription(description.trim());
    }

    public Technician[] getTechnicians() {
        return technicians.clone();
    }

    public Ticket assignTicket(String ticketId, String technicianId, String priority)
            throws InvalidTicketException {
        Ticket ticket = findTicketById(ticketId);

        if (!ticket.getStatus().equals("Open")) {
            throw new InvalidTicketException("Only an open ticket can be assigned.");
        }

        Technician technician = findTechnicianById(technicianId);

        if (!priority.equals("Low") && !priority.equals("Medium")
                && !priority.equals("High")) {
            throw new InvalidTicketException("Choose Low, Medium, or High priority.");
        }

        // Save the assignment only after both choices pass validation.
        ticket.setAssignedTechnician(technician);
        ticket.setPriority(priority);
        ticket.setStatus("Pending");

        return ticket;
    }

    public Ticket closeTicket(String ticketId, String reason) throws InvalidTicketException {
        Ticket ticket = findTicketById(ticketId);

        if (!ticket.getStatus().equals("Open") && !ticket.getStatus().equals("Pending")) {
            throw new InvalidTicketException("Only open or pending tickets can be closed.");
        }

        if (reason.trim().isEmpty()) {
            throw new InvalidTicketException("Enter a closing reason.");
        }

        // Save the reason before marking the ticket as closed.
        ticket.setResolutionNotes(reason.trim());
        ticket.setStatus("Closed");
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

    private Ticket findTicketById(String ticketId) throws InvalidTicketException {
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
