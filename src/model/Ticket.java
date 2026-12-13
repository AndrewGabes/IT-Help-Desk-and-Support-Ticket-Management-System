package model;

import java.time.LocalDate;
import java.util.List;

public class Ticket {
    public static final String OPEN = "Open";
    public static final String PENDING = "Pending";
    public static final String RESOLVED = "Resolved";
    public static final String CANCELLED = "Cancelled";
    public static final List<String> STATUSES = List.of(OPEN, PENDING, RESOLVED, CANCELLED);
    public static final List<String> CATEGORIES = List.of("Hardware", "Software", "Network", "Account Access");
    public static final List<String> PRIORITIES = List.of("Low", "Medium", "High");

    private final String ticketId;
    private String requesterName;
    private String issueDescription;
    private String category;
    private String priority = "Not set";
    private String status = OPEN;
    private Technician assignedTechnician;
    private String resolutionNotes = "";
    private final String createdDate = LocalDate.now().toString();

    public Ticket(String ticketId, String name, String category, String description)
            throws InvalidTicketException {
        this.ticketId = ticketId;
        setDetails(name, category, description);
    }

    // Accept console input like " network " and store the same spelling as the dropdown.
    private static String matchChoice(String input, List<String> choices) {
        if (input == null) {
            return null;
        }
        String value = input.strip();
        for (String choice : choices) {
            if (choice.equalsIgnoreCase(value)) {
                return choice;
            }
        }
        return null;
    }

    // Validate every field before changing the ticket so a failed edit leaves it intact.
    private void setDetails(String name, String category, String description)
            throws InvalidTicketException {
        if (name == null || name.isBlank()) {
            throw new InvalidTicketException("Enter your name.");
        }
        if (name.codePoints().noneMatch(Character::isLetter)) {
            throw new InvalidTicketException("Enter a name with at least one letter.");
        }
        String matchedCategory = matchChoice(category, CATEGORIES);
        if (matchedCategory == null) {
            throw new InvalidTicketException("Choose a category from the list.");
        }
        if (description == null || description.isBlank()) {
            throw new InvalidTicketException("Enter a description of the issue.");
        }
        requesterName = name.strip();
        this.category = matchedCategory;
        issueDescription = description.strip();
    }

    public void editDetails(String requesterName, String category, String issueDescription)
            throws InvalidTicketException {
        checkNotCancelled();
        if (RESOLVED.equals(status)) {
            throw new InvalidTicketException("Resolved tickets cannot be edited.");
        }
        setDetails(requesterName, category, issueDescription);
    }

    public void checkCanAssign() throws InvalidTicketException {
        checkNotCancelled();
        if (RESOLVED.equals(status)) {
            throw new InvalidTicketException("Resolved tickets cannot be reassigned.");
        }
        if (!OPEN.equals(status)) {
            throw new InvalidTicketException("This ticket already has a technician.");
        }
    }

    public void assign(Technician technician, String priority) throws InvalidTicketException {
        checkCanAssign();
        if (technician == null) {
            throw new InvalidTicketException("Choose a technician.");
        }
        // Availability can change after the user opens the assignment dialog.
        if (!technician.isAvailable()) {
            throw new InvalidTicketException(technician.getName() + " is unavailable. Choose another technician.");
        }
        String matchedPriority = matchChoice(priority, PRIORITIES);
        if (matchedPriority == null) {
            throw new InvalidTicketException("Choose Low, Medium, or High priority.");
        }
        assignedTechnician = technician;
        this.priority = matchedPriority;
        status = PENDING;
        // Each technician can handle one pending ticket at a time.
        assignedTechnician.setAvailable(false);
    }

    public void checkCanResolve() throws InvalidTicketException {
        checkNotCancelled();
        if (RESOLVED.equals(status)) {
            throw new InvalidTicketException("This ticket has already been resolved.");
        }
        if (!PENDING.equals(status) || assignedTechnician == null || !PRIORITIES.contains(priority)) {
            throw new InvalidTicketException("Assign a technician and choose a priority before resolving this ticket.");
        }
    }

    public void resolve(String notes) throws InvalidTicketException {
        checkCanResolve();
        if (notes == null || notes.isBlank()) {
            throw new InvalidTicketException("Enter resolution notes describing how the issue was fixed.");
        }
        resolutionNotes = notes.strip();
        status = RESOLVED;
        assignedTechnician.setAvailable(true);
    }

    private void checkNotCancelled() throws InvalidTicketException {
        if (CANCELLED.equals(status)) {
            throw new InvalidTicketException("This ticket has already been cancelled.");
        }
    }

    public void checkCanCancel() throws InvalidTicketException {
        checkNotCancelled();
        if (!OPEN.equals(status) || assignedTechnician != null) {
            throw new InvalidTicketException("Only unassigned Open tickets can be cancelled.");
        }
    }

    public void cancel() throws InvalidTicketException {
        checkCanCancel();
        status = CANCELLED;
    }

    public String getReportDetail() {
        return RESOLVED.equals(status) ? resolutionNotes : issueDescription;
    }

    public String getTicketId() {
        return ticketId;
    }

    public String getRequesterName() {
        return requesterName;
    }

    public String getIssueDescription() {
        return issueDescription;
    }

    public String getCategory() {
        return category;
    }

    public String getPriority() {
        return priority;
    }

    public String getStatus() {
        return status;
    }

    public Technician getAssignedTechnician() {
        return assignedTechnician;
    }

    public String getTechnicianName() {
        return assignedTechnician == null ? "Unassigned" : assignedTechnician.getName();
    }

    public String getResolutionNotes() {
        return resolutionNotes;
    }

    public String getCreatedDate() {
        return createdDate;
    }

    @Override
    public String toString() {
        return ticketId + " | " + requesterName + " | " + category
                + " | " + priority + " | " + status + " | Tech: " + getTechnicianName();
    }
}
