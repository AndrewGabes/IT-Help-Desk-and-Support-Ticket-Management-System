package gui;

import javax.swing.*;
import java.awt.*;
import javax.swing.table.DefaultTableModel;
import service.HelpDeskManager;
import model.Ticket;
import model.Technician;
import model.InvalidTicketException;
import java.util.ArrayList;

public class MainDashboardFrame extends JFrame {

    // Connects the GUI to the business logic
    private final HelpDeskManager manager = new HelpDeskManager();

    // Show one page at a time.
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cardPanel = new JPanel(cardLayout);
    private DefaultTableModel tableModel;

    public MainDashboardFrame() {

        // Main window settings
        setTitle("IT Help Desk & Support Ticket Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Main container
        JPanel contentPanel = new JPanel(new BorderLayout(0, 10));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        setContentPane(contentPanel);

        // Search and filter panel
        JPanel topPanel = new JPanel();

        JLabel searchLabel = new JLabel("Ticket ID:");
        JTextField searchField = new JTextField(20);
        JButton searchButton = new JButton("Search");

        topPanel.add(searchLabel);
        topPanel.add(searchField);
        topPanel.add(searchButton);

        JLabel statusLabel = new JLabel("Status:");

        // Dropdown for selecting ticket status
        String[] statuses = {"All", Ticket.OPEN, Ticket.PENDING, Ticket.RESOLVED};
        JComboBox<String> statusBox = new JComboBox<>(statuses);

        topPanel.add(statusLabel);
        topPanel.add(statusBox);

        JButton resetButton = new JButton("Reset");
        topPanel.add(resetButton);

        // Center the navigation buttons.
        JPanel navPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));

        JButton createButton = new JButton("Create Ticket");
        JButton viewButton = new JButton("View All Tickets");
        JButton reportButton = new JButton("Summary Report");

        navPanel.add(createButton);
        navPanel.add(viewButton);
        navPanel.add(reportButton);

        // Header containing the title and navigation buttons
        JPanel headerPanel = new JPanel(new BorderLayout());

        JLabel heading = new JLabel("IT Help Desk", SwingConstants.CENTER);
        heading.setFont(new Font("Arial", Font.BOLD, 26));

        headerPanel.add(heading, BorderLayout.NORTH);
        headerPanel.add(navPanel, BorderLayout.SOUTH);

        add(headerPanel, BorderLayout.NORTH);

        // Column names for the ticket table
        String[] columns = {"Ticket ID", "Name", "Category", "Description", "Priority", "Status", "Technician"};

        // Creates an empty table model and prevents direct editing
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable ticketTable = new JTable(tableModel);
        // Keep columns in their original order.
        ticketTable.getTableHeader().setReorderingAllowed(false);

        // Allows the user to scroll through ticket records
        JScrollPane scrollPane = new JScrollPane(ticketTable);

        // Panel for viewing and searching tickets
        JPanel viewPanel = new JPanel(new BorderLayout());
        viewPanel.add(topPanel, BorderLayout.NORTH);
        viewPanel.add(scrollPane, BorderLayout.CENTER);

        // Buttons for managing selected tickets
        JPanel actionPanel = new JPanel();

        JButton detailsButton = new JButton("View Details");
        JButton assignButton = new JButton("Assign Ticket");
        JButton resolveButton = new JButton("Resolve Ticket");

        actionPanel.add(detailsButton);
        actionPanel.add(assignButton);
        actionPanel.add(resolveButton);

        viewPanel.add(actionPanel, BorderLayout.SOUTH);

        // Form for creating a new ticket
        JPanel createPanel = new JPanel(new GridBagLayout());

        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        GridBagConstraints formConstraints = new GridBagConstraints();
        formConstraints.anchor = GridBagConstraints.NORTH;
        formConstraints.weighty = 1;
        createPanel.add(formPanel, formConstraints);
        JScrollPane createScrollPane = new JScrollPane(createPanel);
        createScrollPane.setBorder(null);
        createScrollPane.getVerticalScrollBar().setUnitIncrement(16);

        JTextField nameField = new JTextField(32);
        String[] categories = {"Hardware", "Software", "Network", "Account Access"};
        JComboBox<String> categoryBox = new JComboBox<>(categories);
        categoryBox.insertItemAt("Select Category", 0);
        categoryBox.setSelectedIndex(0);
        JTextArea descriptionField = new JTextArea(4, 20);
        descriptionField.setLineWrap(true);
        descriptionField.setWrapStyleWord(true);
        JButton submitButton = new JButton("Submit Ticket");

        formPanel.add(new JLabel("Name:"));
        formPanel.add(nameField);
        formPanel.add(Box.createVerticalStrut(10));
        
        formPanel.add(new JLabel("Category:"));
        formPanel.add(categoryBox);
        formPanel.add(Box.createVerticalStrut(10));
        
        formPanel.add(new JLabel("Description:"));
        formPanel.add(new JScrollPane(descriptionField));
        formPanel.add(Box.createVerticalStrut(10));
         
        formPanel.add(submitButton);
         
        // Aligns all form components to the left
        for (Component component : formPanel.getComponents()) {
            ((JComponent) component).setAlignmentX(Component.LEFT_ALIGNMENT);
        }

        ReportPanel reportPanel = new ReportPanel(manager);

        // Registers each panel with a unique name
        cardPanel.add(createScrollPane, "Create");
        cardPanel.add(viewPanel, "View");
        cardPanel.add(reportPanel, "Report");

        add(cardPanel, BorderLayout.CENTER);
        showPage("Create");

        // Action listeners switch panels when buttons are clicked
        createButton.addActionListener(e -> {
            showPage("Create");
            nameField.requestFocusInWindow();
        });
   
        viewButton.addActionListener(e -> {
            refreshTable(manager.getAllTickets());
            showPage("View");
        });
   
        reportButton.addActionListener(e -> {
            reportPanel.refreshReport();
            showPage("Report");
        });
        
        // Searches tickets using the entered ID and selected status
        searchButton.addActionListener(e -> {
           String id = searchField.getText().trim();
           String status = (String) statusBox.getSelectedItem();

           if (status.equals("All")) {
              status = "";
           }

           try {
              refreshTable(manager.searchTickets(id, status));
           } catch (InvalidTicketException ex) {
              JOptionPane.showMessageDialog(this, ex.getMessage());
           }
        });
        
        // Clears the search filters and displays all tickets
        resetButton.addActionListener(e -> {
           searchField.setText("");
           statusBox.setSelectedItem("All");
           refreshTable(manager.getAllTickets());
        });
        
        // Creates a ticket using the entered information
        submitButton.addActionListener(e -> {
            if (categoryBox.getSelectedIndex() == 0) {
                JOptionPane.showMessageDialog(this, "Please select a category.", "Create Ticket", JOptionPane.WARNING_MESSAGE);
                categoryBox.requestFocusInWindow();
                return;
            }

            String name = nameField.getText();
            String category = (String) categoryBox.getSelectedItem();
            String description = descriptionField.getText();

            try {
                Ticket ticket = manager.createTicket(name, category, description);
                refreshTable(manager.getAllTickets());
                JOptionPane.showMessageDialog(this, "Ticket created successfully!\nTicket ID: " + ticket.getTicketId());
                nameField.setText("");
                descriptionField.setText("");
                categoryBox.setSelectedIndex(0);
                nameField.requestFocusInWindow();
            } catch (InvalidTicketException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Create Ticket", JOptionPane.WARNING_MESSAGE);
            }
        });
         
         // Displays the complete information of the selected ticket
         detailsButton.addActionListener(e -> {
              int row = ticketTable.getSelectedRow();

              if (row == -1) {
                 JOptionPane.showMessageDialog(this, "Please select a ticket first!");
                 return;
              }

              String id = tableModel.getValueAt(row, 0).toString();

                 try {
                    Ticket ticket = manager.findTicketById(id);

                    JOptionPane.showMessageDialog(this,
                        "Ticket ID: " + ticket.getTicketId() +
                        "\nName: " + ticket.getRequesterName() +
                        "\nCategory: " + ticket.getCategory() +
                        "\nDescription: " + ticket.getIssueDescription() +
                        "\nPriority: " + ticket.getPriority() +
                        "\nStatus: " + ticket.getStatus() +
                        "\nResolution Notes: " + ticket.getResolutionNotes()
                    );

                 } catch (InvalidTicketException ex) {
                       JOptionPane.showMessageDialog(this, ex.getMessage());
                 }
         });
         
         // Assigns a technician and priority to the selected ticket
         assignButton.addActionListener(e -> {
             int row = ticketTable.getSelectedRow();
         
             if (row == -1) {
                 JOptionPane.showMessageDialog(this, "Please select a ticket first!");
                 return;
             }
         
             String id = tableModel.getValueAt(row, 0).toString();
         
             try {
                 manager.findTicketById(id).checkCanAssign();
             } catch (InvalidTicketException ex) {
                 JOptionPane.showMessageDialog(this, ex.getMessage(), "Assign Ticket", JOptionPane.WARNING_MESSAGE);
                 return;
             }

             Technician[] technicians = manager.getTechnicians();
         
             String[] technicianIds = new String[technicians.length];
         
             for (int i = 0; i < technicians.length; i++) {
                 technicianIds[i] = technicians[i].getTechId();
             }
         
             String technicianId = (String) JOptionPane.showInputDialog(this, "Select technician:", "Assign Ticket", JOptionPane.PLAIN_MESSAGE, null, technicianIds, technicianIds[0]);
         
             if (technicianId == null) {
                 return;
             }
         
             String[] priorities = {"Low", "Medium", "High"};
         
             String priority = (String) JOptionPane.showInputDialog(this, "Select priority:", "Assign Ticket", JOptionPane.PLAIN_MESSAGE, null, priorities, priorities[0]);
         
             if (priority == null) {
                 return;
             }
         
             try {
                 manager.assignTicket(id, technicianId, priority);
                 refreshTable(manager.getAllTickets());
         
                 JOptionPane.showMessageDialog(this, "Ticket assigned successfully!");
         
             } catch (InvalidTicketException ex) {
                 JOptionPane.showMessageDialog(this, ex.getMessage());
             }
         });
         
         // Check the ticket before asking the user to describe the fix.
         resolveButton.addActionListener(e -> {
             int row = ticketTable.getSelectedRow();
         
             if (row == -1) {
                 JOptionPane.showMessageDialog(this, "Please select a ticket first!");
                 return;
             }
         
             String id = tableModel.getValueAt(row, 0).toString();
         
             try {
                 manager.findTicketById(id).checkCanResolve();
                 String notes = JOptionPane.showInputDialog(this,
                         "Resolution notes (how was the issue fixed?):", "Resolve Ticket", JOptionPane.PLAIN_MESSAGE);
                 if (notes == null) {
                     return;
                 }

                 manager.resolveTicket(id, notes);
                 refreshTable(manager.getAllTickets());
                 JOptionPane.showMessageDialog(this, "Ticket resolved successfully!");
             } catch (InvalidTicketException ex) {
                 JOptionPane.showMessageDialog(this, ex.getMessage(), "Resolve Ticket", JOptionPane.WARNING_MESSAGE);
             }
         });

    }
    
    // Fit the window to the selected page.
    private void showPage(String page) {
        cardLayout.show(cardPanel, page);
        if ("Create".equals(page)) {
            setSize(650, 450);
        } else {
            setSize(950, 600);
        }
        setLocationRelativeTo(null);
    }

    // Updates the table with the given list of tickets
    private void refreshTable(ArrayList<Ticket> tickets) {
        tableModel.setRowCount(0);

        for (Ticket ticket : tickets) {
           String technician = "Unassigned";

           if (ticket.getAssignedTechnician() != null) {
                 technician = ticket.getAssignedTechnician().getName();
           }

           tableModel.addRow(new Object[] {
                 ticket.getTicketId(),
                 ticket.getRequesterName(),
                 ticket.getCategory(),
                 ticket.getIssueDescription(),
                 ticket.getPriority(),
                 ticket.getStatus(),
                 technician
           });
        }
     }

    //Main
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new MainDashboardFrame().setVisible(true);
        });
    }
}
