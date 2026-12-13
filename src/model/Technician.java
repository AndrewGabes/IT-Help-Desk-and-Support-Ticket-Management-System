package model;

public class Technician {
    private String techId;
    private String name;
    private String specialty;
    private boolean available;

    public Technician(String techId, String name, String specialty, boolean available) {
        this.techId = techId;
        this.name = name;
        this.specialty = specialty;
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

    public String getSpecialty() {
        return specialty;
    }

    public void setSpecialty(String specialty) {
        this.specialty = specialty;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    // Shared label for the assignment dropdown and console.
    @Override
    public String toString() {
        return techId + " - " + name + " (" + specialty + ")";
    }
}
