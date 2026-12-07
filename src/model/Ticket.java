package model;

import java.time.LocalDate;

public class Ticket {
    private String ticketId;
    private String requesterName;
    private String issueDescription;
    private String category;
    private String priority;
    private String status;
    private Technician assignedTechnician;
    private boolean isUrgent;
    private String resolutionNotes;
    private String createdDate;

    // Constructor for brand-new tickets (defaults status to "Open" and uses today's date)
    public Ticket(String ticketId, String requesterName, String issueDescription,
                  String category, String priority, boolean isUrgent) {
        this(ticketId, requesterName, issueDescription, category, priority,
             "Open", null, isUrgent, "", LocalDate.now().toString());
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
        this.status = (status == null || status.isBlank()) ? "Open" : status;
        this.assignedTechnician = assignedTechnician;
        this.isUrgent = isUrgent;
        this.resolutionNotes = (resolutionNotes == null) ? "" : resolutionNotes;
        this.createdDate = (createdDate == null || createdDate.isBlank())
                ? LocalDate.now().toString()
                : createdDate;
    }

    public String getTicketId() {
        return ticketId;
    }

    public void setTicketId(String ticketId) {
        this.ticketId = ticketId;
    }

    public String getRequesterName() {
        return requesterName;
    }

    public void setRequesterName(String requesterName) {
        this.requesterName = requesterName;
    }

    public String getIssueDescription() {
        return issueDescription;
    }

    public void setIssueDescription(String issueDescription) {
        this.issueDescription = issueDescription;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Technician getAssignedTechnician() {
        return assignedTechnician;
    }

    public void setAssignedTechnician(Technician assignedTechnician) {
        this.assignedTechnician = assignedTechnician;
    }

    public boolean isUrgent() {
        return isUrgent;
    }

    public void setUrgent(boolean isUrgent) {
        this.isUrgent = isUrgent;
    }

    public String getResolutionNotes() {
        return resolutionNotes;
    }

    public void setResolutionNotes(String resolutionNotes) {
        this.resolutionNotes = resolutionNotes;
    }

    public String getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(String createdDate) {
        this.createdDate = createdDate;
    }

    @Override
    public String toString() {
        String techName = (assignedTechnician != null) ? assignedTechnician.getName() : "Unassigned";
        return ticketId + " | " + requesterName + " | " + category
                + " | " + priority + " | " + status + " | Tech: " + techName;
    }
}