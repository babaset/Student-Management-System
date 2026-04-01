package lms.model;

/**
 * Abstract base class representing a Person in the Learning Management System.
 * Demonstrates ABSTRACTION and ENCAPSULATION.
 * SDG 4: Quality Education — every person has a role in the education ecosystem.
 */
public abstract class Person {

    // Encapsulated fields with private access
    private String id;
    private String fullName;
    private String email;
    private String password;

    // Constructor
    public Person(String id, String fullName, String email, String password) {
        this.id = id;
        this.fullName = fullName;
        this.email = email;
        this.password = password;
    }

    // Getters and Setters (Encapsulation)
    public String getId()                  { return id; }
    public void   setId(String id)         { this.id = id; }

    public String getFullName()                    { return fullName; }
    public void   setFullName(String fullName)     { this.fullName = fullName; }

    public String getEmail()               { return email; }
    public void   setEmail(String email)   { this.email = email; }

    public String getPassword()                { return password; }
    public void   setPassword(String password) { this.password = password; }

    /**
     * Abstract method — each subclass must define its own role description.
     * Demonstrates ABSTRACTION and POLYMORPHISM.
     */
    public abstract String getRole();

    /**
     * Polymorphic display method — overridden by subclasses.
     */
    public String getDisplayInfo() {
        return "[" + getRole() + "] " + fullName + " | " + email;
    }

    @Override
    public String toString() {
        return id + "," + fullName + "," + email + "," + password + "," + getRole();
    }
}
