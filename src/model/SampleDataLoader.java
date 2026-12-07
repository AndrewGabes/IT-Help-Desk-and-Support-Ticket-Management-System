package model;

import java.util.ArrayList;

public class SampleDataLoader {

    // Preloads 5 technicians covering all 4 issue categories
    public static ArrayList<Technician> getSampleTechnicians() {
        ArrayList<Technician> technicians = new ArrayList<>();

        technicians.add(new Technician("TECH-001", "Lorenz Andrew Gabato", "Hardware", false));
        technicians.add(new Technician("TECH-002", "James Matt Cuesta", "Network", true));
        technicians.add(new Technician("TECH-003", "Jhunyz Dwyne Blancia", "Software", true));
        technicians.add(new Technician("TECH-004", "Charles Sven Obida", "Account Access", true));
        technicians.add(new Technician("TECH-005", "Eil Crisher Ngujo", "Hardware", true));

        return technicians;
    }

    // Preloads 8 sample tickets across Open, Assigned, In Progress, Pending, and Resolved states
    public static ArrayList<Ticket> getSampleTickets(ArrayList<Technician> technicians) {
        if (technicians == null || technicians.size() < 4) {
            technicians = getSampleTechnicians();
        }

        Technician lorenz = technicians.get(0);
        Technician james = technicians.get(1);
        Technician jhunyz = technicians.get(2);
        Technician charles = technicians.get(3);

        ArrayList<Ticket> tickets = new ArrayList<>();

        // Open tickets (unassigned — ready to demonstrate assignment in the live demo)
        tickets.add(new Ticket(
                "TKT-1001",
                "Elena Cruz",
                "Office workstation fails to power on after morning power outage.",
                "Hardware",
                "High",
                "Open",
                null,
                true,
                "",
                "2026-12-08"
        ));

        tickets.add(new Ticket(
                "TKT-1002",
                "Rafael Santos",
                "Locked out of employee portal after multiple password reset attempts.",
                "Account Access",
                "Medium",
                "Open",
                null,
                false,
                "",
                "2026-12-08"
        ));

        // Assigned ticket
        tickets.add(new Ticket(
                "TKT-1003",
                "Hannah Reyes",
                "Third-floor Wi-Fi access point drops connection every 10 minutes.",
                "Network",
                "High",
                "Assigned",
                james,
                true,
                "",
                "2026-12-07"
        ));

        // In Progress tickets
        tickets.add(new Ticket(
                "TKT-1004",
                "Miguel Tan",
                "Payroll spreadsheet application crashes when exporting monthly PDF reports.",
                "Software",
                "Medium",
                "In Progress",
                jhunyz,
                false,
                "",
                "2026-12-07"
        ));

        tickets.add(new Ticket(
                "TKT-1005",
                "Bianca Navarro",
                "Conference room projector shows flickering color distortion over HDMI.",
                "Hardware",
                "Low",
                "In Progress",
                lorenz,
                false,
                "",
                "2026-12-06"
        ));

        // Pending ticket
        tickets.add(new Ticket(
                "TKT-1006",
                "Carlo Aquino",
                "Laptop battery drains within 15 minutes; awaiting replacement unit delivery.",
                "Hardware",
                "Medium",
                "Pending",
                lorenz,
                false,
                "Replacement battery ordered from vendor; ETA 2 days.",
                "2026-12-05"
        ));

        // Resolved tickets (with resolution notes for report summaries)
        tickets.add(new Ticket(
                "TKT-1007",
                "Sofia Morales",
                "New hire email alias is not receiving messages from external senders.",
                "Account Access",
                "Low",
                "Resolved",
                charles,
                false,
                "Updated mail routing group permissions and verified external email delivery.",
                "2026-12-04"
        ));

        tickets.add(new Ticket(
                "TKT-1008",
                "Gabriel Torres",
                "Shared network printer is unreachable from HR department computers.",
                "Network",
                "High",
                "Resolved",
                james,
                true,
                "Configured static IP reservation on DHCP server and restarted print spooler.",
                "2026-12-04"
        ));

        return tickets;
    }
}