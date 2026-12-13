package gui;

import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.Ticket;
import service.HelpDeskManager;

public final class ReportPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private final transient HelpDeskManager manager;
    private final JLabel openCount = new JLabel("Open: 0", SwingConstants.CENTER);
    private final JLabel pendingCount = new JLabel("Pending: 0", SwingConstants.CENTER);
    private final JLabel resolvedCount = new JLabel("Resolved: 0", SwingConstants.CENTER);
    private final JLabel cancelledCount = new JLabel("Cancelled: 0", SwingConstants.CENTER);
    private final JComboBox<String> statusBox = new JComboBox<>(Ticket.STATUSES.toArray(new String[0]));
    private final JLabel emptyMessage = new JLabel();

    // Keep the report read-only.
    private final DefaultTableModel reportModel = new DefaultTableModel(
            new String[]{"Ticket ID", "Status", "Issue"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable reportTable = new JTable(reportModel);
    private final JTextArea detailText = new JTextArea(4, 40);
    private final JScrollPane detailScroll = new JScrollPane(detailText);

    public ReportPanel(HelpDeskManager manager) {
        super(new BorderLayout(0, 10));
        this.manager = manager;

        // Show ticket totals side by side.
        JPanel totalsPanel = new JPanel(new GridLayout(1, 4));
        totalsPanel.setBorder(BorderFactory.createTitledBorder("Ticket totals"));
        totalsPanel.add(openCount);
        totalsPanel.add(pendingCount);
        totalsPanel.add(resolvedCount);
        totalsPanel.add(cancelledCount);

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
        reportTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        reportTable.setRowHeight(24);
        reportTable.getColumnModel().getColumn(2).setPreferredWidth(500);
        add(new JScrollPane(reportTable), BorderLayout.CENTER);

        // Keep rows compact and show the full text of the selected ticket below.
        detailText.setEditable(false);
        detailText.setLineWrap(true);
        detailText.setWrapStyleWord(true);
        detailText.setMargin(new Insets(5, 5, 5, 5));
        detailScroll.setVisible(false);
        add(detailScroll, BorderLayout.SOUTH);
        reportTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showSelectedDetail();
            }
        });

        // Update the report when the filter changes.
        statusBox.addActionListener(e -> refreshReport());
    }

    private void showSelectedDetail() {
        int row = reportTable.getSelectedRow();
        detailScroll.setVisible(row >= 0);
        if (row < 0) {
            detailText.setText("");
            return;
        }
        String title = reportTable.getColumnModel().getColumn(2).getHeaderValue()
                + " for " + reportTable.getValueAt(row, 0);
        detailScroll.setBorder(BorderFactory.createTitledBorder(title));
        detailText.setText((String) reportTable.getValueAt(row, 2));
        detailText.setCaretPosition(0);
    }

    public void refreshReport() {
        String selectedStatus = (String) statusBox.getSelectedItem();
        boolean showNotes = Ticket.RESOLVED.equals(selectedStatus);
        reportModel.setRowCount(0);
        reportTable.getColumnModel().getColumn(2)
                .setHeaderValue(showNotes ? "Resolution notes" : "Issue");
        reportTable.getTableHeader().repaint();

        int open = 0;
        int pending = 0;
        int resolved = 0;
        int cancelled = 0;
        // Count all tickets, but show only matches.
        for (Ticket ticket : manager.getAllTickets()) {
            String status = ticket.getStatus();
            switch (status) {
                case Ticket.OPEN: open++; break;
                case Ticket.PENDING: pending++; break;
                case Ticket.RESOLVED: resolved++; break;
                case Ticket.CANCELLED: cancelled++; break;
            }

            if (status.equals(selectedStatus)) {
                reportModel.addRow(new Object[]{ticket.getTicketId(), status, ticket.getReportDetail()});
            }
        }

        openCount.setText("Open: " + open);
        pendingCount.setText("Pending: " + pending);
        resolvedCount.setText("Resolved: " + resolved);
        cancelledCount.setText("Cancelled: " + cancelled);
        emptyMessage.setText(reportModel.getRowCount() == 0 ? "No tickets for this report." : "");
        if (reportModel.getRowCount() > 0) {
            reportTable.setRowSelectionInterval(0, 0);
        }
    }
}
