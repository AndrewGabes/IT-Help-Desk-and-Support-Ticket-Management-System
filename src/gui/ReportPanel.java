package gui;

import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.Ticket;
import service.HelpDeskManager;

public class ReportPanel extends JPanel {
    private final HelpDeskManager manager;
    private final JLabel openCount = new JLabel("Open: 0", SwingConstants.CENTER);
    private final JLabel pendingCount = new JLabel("Pending: 0", SwingConstants.CENTER);
    private final JLabel closedCount = new JLabel("Closed: 0", SwingConstants.CENTER);
    private final JComboBox<String> statusBox = new JComboBox<>(
            new String[]{"Closed", "Open", "Pending"});
    private final JLabel emptyMessage = new JLabel();

    // Keep the report read-only.
    private final DefaultTableModel reportModel = new DefaultTableModel(
            new String[]{"Ticket ID", "Status", "Closing reason"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable reportTable = new JTable(reportModel);

    public ReportPanel(HelpDeskManager manager) {
        super(new BorderLayout(0, 10));
        this.manager = manager;

        // Show ticket totals side by side.
        JPanel totalsPanel = new JPanel(new GridLayout(1, 3));
        totalsPanel.setBorder(BorderFactory.createTitledBorder("Ticket totals"));
        totalsPanel.add(openCount);
        totalsPanel.add(pendingCount);
        totalsPanel.add(closedCount);

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filterPanel.add(new JLabel("Show:"));
        filterPanel.add(statusBox);
        filterPanel.add(emptyMessage);

        JPanel header = new JPanel(new BorderLayout(0, 5));
        header.add(totalsPanel, BorderLayout.NORTH);
        header.add(filterPanel, BorderLayout.SOUTH);
        add(header, BorderLayout.NORTH);

        // Keep columns in their original order.
        reportTable.getTableHeader().setReorderingAllowed(false);
        reportTable.setRowHeight(24);
        reportTable.getColumnModel().getColumn(2).setPreferredWidth(500);
        add(new JScrollPane(reportTable), BorderLayout.CENTER);

        // Update the report when the filter changes.
        statusBox.addActionListener(e -> refreshReport());
    }

    public void refreshReport() {
        String selectedStatus = (String) statusBox.getSelectedItem();
        boolean showReason = "Closed".equals(selectedStatus);
        reportModel.setRowCount(0);
        // Show closing reasons only for closed tickets.
        reportTable.getColumnModel().getColumn(2)
                .setHeaderValue(showReason ? "Closing reason" : "Issue");
        reportTable.getTableHeader().repaint();

        int open = 0;
        int pending = 0;
        int closed = 0;
        // Count all tickets, but show only matches.
        for (Ticket ticket : manager.getAllTickets()) {
            String status = ticket.getStatus();
            switch (status) {
                case "Open": open++; break;
                case "Pending": pending++; break;
                case "Closed": closed++; break;
            }

            if (status.equals(selectedStatus)) {
                String detail = showReason ? ticket.getResolutionNotes() : ticket.getIssueDescription();
                reportModel.addRow(new Object[]{ticket.getTicketId(), status, detail});
            }
        }

        openCount.setText("Open: " + open);
        pendingCount.setText("Pending: " + pending);
        closedCount.setText("Closed: " + closed);
        emptyMessage.setText(reportModel.getRowCount() == 0 ? "No tickets for this report." : "");
    }
}
