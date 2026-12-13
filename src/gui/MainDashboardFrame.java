package gui;

import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.InvalidTicketException;
import model.Technician;
import model.Ticket;
import service.HelpDeskManager;

public final class MainDashboardFrame extends JFrame {
    private static final long serialVersionUID = 1L;
    private final transient HelpDeskManager manager = new HelpDeskManager();
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cardPanel = new JPanel(cardLayout);
    private final ReportPanel reportPanel = new ReportPanel(manager);

    private final JTextField nameField = new JTextField(32);
    private final JComboBox<String> categoryBox = new JComboBox<>(Ticket.CATEGORIES.toArray(new String[0]));
    private final JTextArea descriptionField = new JTextArea(4, 20);

    private final JTextField searchField = new JTextField(16);
    private final JComboBox<String> statusBox = new JComboBox<>(Ticket.STATUSES.toArray(new String[0]));
    private final JLabel resultsMessage = new JLabel();
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"Ticket ID", "Name", "Category", "Description", "Priority", "Status", "Technician"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable ticketTable = new JTable(tableModel);

    public MainDashboardFrame() {
        super("IT Help Desk & Support Ticket Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel contentPanel = new JPanel(new BorderLayout(0, 10));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        setContentPane(contentPanel);

        JScrollPane createForm = buildCreateForm();
        // Size pack() to the form, since CardLayout also measures the hidden tables.
        cardPanel.setPreferredSize(createForm.getPreferredSize());
        cardPanel.add(createForm, "Create");
        cardPanel.add(buildTicketList(), "View");
        cardPanel.add(reportPanel, "Report");
        add(buildHeader(), BorderLayout.NORTH);
        add(cardPanel, BorderLayout.CENTER);
        showPage("Create");
    }

    private JPanel buildHeader() {
        JLabel heading = new JLabel("IT Help Desk", SwingConstants.CENTER);
        heading.setFont(new Font("Arial", Font.BOLD, 26));

        JToggleButton createButton = new JToggleButton("Create Ticket", true);
        JToggleButton viewButton = new JToggleButton("View All Tickets");
        JToggleButton reportButton = new JToggleButton("Summary Report");

        // Keep exactly one page selected, even when focus moves to the form or table.
        ButtonGroup pages = new ButtonGroup();
        pages.add(createButton);
        pages.add(viewButton);
        pages.add(reportButton);

        createButton.addActionListener(e -> showPage("Create"));
        viewButton.addActionListener(e -> showPage("View"));
        reportButton.addActionListener(e -> showPage("Report"));

        JPanel navigation = new JPanel();
        navigation.add(createButton);
        navigation.add(viewButton);
        navigation.add(reportButton);

        JPanel header = new JPanel(new BorderLayout());
        header.add(heading, BorderLayout.NORTH);
        header.add(navigation, BorderLayout.SOUTH);
        return header;
    }

    private void showPage(String page) {
        if ("View".equals(page)) {
            refreshTable();
        } else if ("Report".equals(page)) {
            reportPanel.refreshReport();
        }
        cardLayout.show(cardPanel, page);
        if ("Create".equals(page)) {
            pack();
            nameField.requestFocusInWindow();
        } else {
            setSize(950, 600);
        }
        setLocationRelativeTo(null);
    }

    private JScrollPane buildCreateForm() {
        categoryBox.insertItemAt("Select Category", 0);
        categoryBox.setSelectedIndex(0);
        descriptionField.setLineWrap(true);
        descriptionField.setWrapStyleWord(true);
        JButton submitButton = new JButton("Submit Ticket");
        submitButton.addActionListener(e -> submitTicket());

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.add(new JLabel("Name:"));
        form.add(nameField);
        form.add(Box.createVerticalStrut(10));
        form.add(new JLabel("Category:"));
        form.add(categoryBox);
        form.add(Box.createVerticalStrut(10));
        form.add(new JLabel("Description:"));
        form.add(new JScrollPane(descriptionField));
        form.add(Box.createVerticalStrut(10));
        form.add(submitButton);
        for (Component component : form.getComponents()) {
            ((JComponent) component).setAlignmentX(Component.LEFT_ALIGNMENT);
        }

        JPanel page = new JPanel(new GridBagLayout());
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.anchor = GridBagConstraints.NORTH;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.weightx = 1;
        constraints.weighty = 1;
        page.add(form, constraints);
        JScrollPane scroll = new JScrollPane(page);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        return scroll;
    }

    private void submitTicket() {
        if (categoryBox.getSelectedIndex() == 0) {
            showWarning("Create Ticket", "Please select a category.");
            categoryBox.requestFocusInWindow();
            return;
        }
        try {
            Ticket ticket = manager.createTicket(nameField.getText(),
                    (String) categoryBox.getSelectedItem(), descriptionField.getText());
            JOptionPane.showMessageDialog(this, "Ticket created successfully!\nTicket ID: " + ticket.getTicketId());
            nameField.setText("");
            descriptionField.setText("");
            categoryBox.setSelectedIndex(0);
            nameField.requestFocusInWindow();
        } catch (InvalidTicketException ex) {
            showWarning("Create Ticket", ex.getMessage());
        }
    }

    private JPanel buildFilters() {
        statusBox.insertItemAt("All", 0);
        statusBox.setSelectedIndex(0);
        JButton searchButton = new JButton("Search");
        JButton resetButton = new JButton("Reset");
        searchButton.addActionListener(e -> refreshTable());
        searchField.addActionListener(e -> refreshTable());
        statusBox.addActionListener(e -> refreshTable());
        resetButton.addActionListener(e -> {
            searchField.setText("");
            statusBox.setSelectedIndex(0);
        });

        JPanel controls = new JPanel();
        controls.add(new JLabel("Ticket number or ID:"));
        searchField.setToolTipText("Enter 1 or TICKET#1. Leave blank to search all tickets.");
        controls.add(searchField);
        controls.add(searchButton);
        controls.add(new JLabel("Status:"));
        controls.add(statusBox);
        controls.add(resetButton);

        JPanel filters = new JPanel(new BorderLayout());
        filters.add(controls, BorderLayout.NORTH);
        filters.add(resultsMessage, BorderLayout.SOUTH);
        return filters;
    }

    private JPanel buildTicketList() {
        ticketTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        ticketTable.getTableHeader().setReorderingAllowed(false);
        JButton detailsButton = new JButton("View Details");
        JButton assignButton = new JButton("Assign Ticket");
        JButton resolveButton = new JButton("Resolve Ticket");
        JButton cancelButton = new JButton("Cancel Ticket");
        detailsButton.addActionListener(e -> viewDetails());
        assignButton.addActionListener(e -> assignTicket());
        resolveButton.addActionListener(e -> resolveTicket());
        cancelButton.addActionListener(e -> cancelTicket());

        JPanel actions = new JPanel();
        actions.add(detailsButton);
        actions.add(assignButton);
        actions.add(resolveButton);
        actions.add(cancelButton);

        JPanel page = new JPanel(new BorderLayout(0, 6));
        page.add(buildFilters(), BorderLayout.NORTH);
        page.add(new JScrollPane(ticketTable), BorderLayout.CENTER);
        page.add(actions, BorderLayout.SOUTH);
        return page;
    }

    // Keep the visible filters when a ticket changes status.
    private void refreshTable() {
        String id = searchField.getText().strip();
        String status = statusBox.getSelectedIndex() == 0 ? "" : (String) statusBox.getSelectedItem();
        try {
            List<Ticket> tickets = manager.searchTickets(id, status);
            tableModel.setRowCount(0);
            for (Ticket ticket : tickets) {
                tableModel.addRow(new Object[]{
                    ticket.getTicketId(), ticket.getRequesterName(), ticket.getCategory(),
                    ticket.getIssueDescription(), ticket.getPriority(), ticket.getStatus(),
                    ticket.getTechnicianName()
                });
            }
            if (!tickets.isEmpty()) {
                resultsMessage.setText("Tickets shown: " + tickets.size());
            } else if (id.isEmpty() && status.isEmpty()) {
                resultsMessage.setText("No tickets yet. Click Create Ticket to add one.");
            } else {
                resultsMessage.setText("No tickets match these filters. Click Reset to see all tickets.");
            }
        } catch (InvalidTicketException ex) {
            showWarning("Search", ex.getMessage());
        }
    }

    private String selectedTicketId() throws InvalidTicketException {
        int row = ticketTable.getSelectedRow();
        if (row == -1) {
            throw new InvalidTicketException("Please select a ticket first!");
        }
        return ticketTable.getValueAt(row, 0).toString();
    }

    private void viewDetails() {
        try {
            Ticket ticket = manager.findTicketById(selectedTicketId());
            String text = "Ticket ID: " + ticket.getTicketId() +
                    "\nName: " + ticket.getRequesterName() +
                    "\nCategory: " + ticket.getCategory() +
                    "\nPriority: " + ticket.getPriority() +
                    "\nStatus: " + ticket.getStatus() +
                    "\nTechnician: " + ticket.getTechnicianName() +
                    "\n\nDescription:\n" + ticket.getIssueDescription();
            boolean resolved = Ticket.RESOLVED.equals(ticket.getStatus());
            if (resolved) {
                text += "\n\nResolution Notes:\n" + ticket.getResolutionNotes();
            }

            JTextArea details = new JTextArea(text, resolved ? 18 : 12, 42);
            details.setEditable(false);
            details.setLineWrap(true);
            details.setWrapStyleWord(true);
            details.setMargin(new Insets(8, 8, 8, 8));
            details.setCaretPosition(0);
            JOptionPane.showMessageDialog(this, new JScrollPane(details),
                    "Ticket Details", JOptionPane.PLAIN_MESSAGE);
        } catch (InvalidTicketException ex) {
            showWarning("View Details", ex.getMessage());
        }
    }

    private void assignTicket() {
        try {
            String id = selectedTicketId();
            Technician[] technicians = manager.getAssignmentOptions(id);
            Technician selected = (Technician) JOptionPane.showInputDialog(this,
                    "Select an available technician:", "Assign Ticket", JOptionPane.PLAIN_MESSAGE,
                    null, technicians, technicians[0]);
            if (selected == null) {
                return;
            }
            String[] priorities = Ticket.PRIORITIES.toArray(new String[0]);
            String priority = (String) JOptionPane.showInputDialog(this,
                    "Select priority:", "Assign Ticket", JOptionPane.PLAIN_MESSAGE,
                    null, priorities, priorities[0]);
            if (priority == null) {
                return;
            }
            Ticket assigned = manager.assignTicket(id, selected.getTechId(), priority);
            refreshTable();
            JOptionPane.showMessageDialog(this, id + " assigned to " + assigned.getTechnicianName()
                    + ". Status: " + assigned.getStatus() + ".");
        } catch (InvalidTicketException ex) {
            showWarning("Assign Ticket", ex.getMessage());
        }
    }

    private void resolveTicket() {
        try {
            String id = selectedTicketId();
            manager.findTicketById(id).checkCanResolve();
            String notes = JOptionPane.showInputDialog(this,
                    "Resolution notes (how was the issue fixed?):", "Resolve Ticket", JOptionPane.PLAIN_MESSAGE);
            if (notes == null) {
                return;
            }
            manager.resolveTicket(id, notes);
            refreshTable();
            JOptionPane.showMessageDialog(this, "Ticket resolved successfully!");
        } catch (InvalidTicketException ex) {
            showWarning("Resolve Ticket", ex.getMessage());
        }
    }

    private void cancelTicket() {
        try {
            String id = selectedTicketId();
            manager.findTicketById(id).checkCanCancel();
            int answer = JOptionPane.showConfirmDialog(this,
                    "Cancel " + id + "? This cannot be undone.", "Cancel Ticket",
                    JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (answer != JOptionPane.YES_OPTION) {
                return;
            }
            manager.cancelTicket(id);
            refreshTable();
            JOptionPane.showMessageDialog(this, id + " has been cancelled.");
        } catch (InvalidTicketException ex) {
            showWarning("Cancel Ticket", ex.getMessage());
        }
    }

    private void showWarning(String title, String message) {
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.WARNING_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainDashboardFrame().setVisible(true));
    }
}
