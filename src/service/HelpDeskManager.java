package service;

import java.util.*;
import model.*;

public class HelpDeskManager {
    private final ArrayList<Ticket> tickets = new ArrayList<>();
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