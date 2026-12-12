package service;

import java.util.*;
import model.*;

public class HelpDeskManager {
    private final ArrayList<Ticket> tickets = new ArrayList<>();
    private int nextTicketNumber = 1;

    public Ticket createTicket(String name, String category, String description)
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
}