package model;

public class Technician {
    private String techId;
    private String name;
    private boolean available;

    public Technician(String techId, String name, boolean available) {
        this.techId = techId;
        this.name = name;
        this.available = available;
    }

    public String getTechId() {
        return techId;
    }

    public void setTechId(String techId) {
        this.techId = techId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    // Swing uses this label for each technician in the assignment dropdown.
    @Override
    public String toString() {
        return name;
    }
}
