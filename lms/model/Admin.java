package lms.model;

/**
 * Admin class — extends Person.
 * Demonstrates INHERITANCE.
 * SDG 4: Admins manage the system enabling quality education delivery.
 */
public class Admin extends Person {

    private String adminLevel; // e.g., "Super Admin", "Staff"

    public Admin(String id, String fullName, String email,
                 String password, String adminLevel) {
        super(id, fullName, email, password);
        this.adminLevel = adminLevel;
    }

    public String getAdminLevel()                  { return adminLevel; }
    public void   setAdminLevel(String adminLevel) { this.adminLevel = adminLevel; }

    // --- Polymorphism ---
    @Override
    public String getRole() { return "Admin"; }

    @Override
    public String getDisplayInfo() {
        return super.getDisplayInfo() + " | Level: " + adminLevel;
    }

    @Override
    public String toString() {
        return super.toString() + "," + adminLevel;
    }
}
