package model;

import java.time.LocalDate;

public class Ticket {
    public static final String OPEN = "Open";
    public static final String PENDING = "Pending";
    public static final String RESOLVED = "Resolved";

    private final String ticketId;
    private String requesterName;
    private String issueDescription;
    private String category;
    private String priority;
    private String status;
    private Technician assignedTechnician;
    private final boolean isUrgent;
    private String resolutionNotes;
    private final String createdDate;

    // Constructor for brand-new tickets (defaults status to "Open" and uses today's date)
    public Ticket(String ticketId, String requesterName, String issueDescription,
                  String category, String priority, boolean isUrgent) {
        this(ticketId, requesterName, issueDescription, category, priority,
             OPEN, null, isUrgent, "", LocalDate.now().toString());
    }

    // Full constructor (useful for SampleDataLoader with preset statuses and dates)
    public Ticket(String ticketId, String requesterName, String issueDescription,
                  String category, String priority, String status,
                  Technician assignedTechnician, boolean isUrgent,
                  String resolutionNotes, String createdDate) {
        this.ticketId = ticketId;
        this.requesterName = requesterName;
        this.issueDescription = issueDescription;
        this.category = category;
        this.priority = priority;
        this.status = (status == null || status.isBlank()) ? OPEN : status;
        if (!OPEN.equals(this.status) && !PENDING.equals(this.status) && !RESOLVED.equals(this.status)) {
            throw new IllegalArgumentException("Ticket status must be Open, Pending, or Resolved.");
        }
        if (!OPEN.equals(this.status) && (assignedTechnician == null || !isValidPriority(priority))) {
            throw new IllegalArgumentException("Pending and resolved tickets need a technician and a valid priority.");
        }
        if (RESOLVED.equals(this.status) && (resolutionNotes == null || resolutionNotes.isBlank())) {
            throw new IllegalArgumentException("Resolved tickets need resolution notes.");
        }
        this.assignedTechnician = assignedTechnician;
        this.isUrgent = isUrgent;
        this.resolutionNotes = RESOLVED.equals(this.status) ? resolutionNotes.strip() : "";
        this.createdDate = (createdDate == null || createdDate.isBlank())
                ? LocalDate.now().toString()
                : createdDate;
    }

    public void editDetails(String requesterName, String category, String issueDescription)
            throws InvalidTicketException {
        if (RESOLVED.equals(status)) {
            throw new InvalidTicketException("Resolved tickets cannot be edited.");
        }
        this.requesterName = requesterName;
        this.category = category;
        this.issueDescription = issueDescription;
    }

    public void checkCanAssign() throws InvalidTicketException {
        if (RESOLVED.equals(status)) {
            throw new InvalidTicketException("Resolved tickets cannot be reassigned.");
        }
        if (!OPEN.equals(status)) {
            throw new InvalidTicketException("This ticket already has a technician.");
        }
    }

    private static boolean isValidPriority(String priority) {
        return "Low".equals(priority) || "Medium".equals(priority) || "High".equals(priority);
    }

    public void assign(Technician technician, String priority) throws InvalidTicketException {
        checkCanAssign();
        if (technician == null) {
            throw new InvalidTicketException("Choose a technician.");
        }
        if (!isValidPriority(priority)) {
            throw new InvalidTicketException("Choose Low, Medium, or High priority.");
        }
        assignedTechnician = technician;
        this.priority = priority;
        status = PENDING;
    }

    public void checkCanResolve() throws InvalidTicketException {
        if (RESOLVED.equals(status)) {
            throw new InvalidTicketException("This ticket has already been resolved.");
        }
        if (!PENDING.equals(status) || assignedTechnician == null || !isValidPriority(priority)) {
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

    public boolean isUrgent() {
        return isUrgent;
    }

    public String getResolutionNotes() {
        return resolutionNotes;
    }

    public String getCreatedDate() {
        return createdDate;
    }

    @Override
    public String toString() {
        String techName = (assignedTechnician != null) ? assignedTechnician.getName() : "Unassigned";
        return ticketId + " | " + requesterName + " | " + category
                + " | " + priority + " | " + status + " | Tech: " + techName;
    }
}
