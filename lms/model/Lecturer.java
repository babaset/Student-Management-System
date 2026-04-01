package lms.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Lecturer class — extends Person.
 * Demonstrates INHERITANCE and POLYMORPHISM.
 * SDG 4: Represents educators delivering quality education.
 */
public class Lecturer extends Person {

    private String department;
    private String specialization;
    private List<String> assignedCourseIds; // Courses this lecturer teaches

    // Constructor
    public Lecturer(String id, String fullName, String email, String password,
                    String department, String specialization) {
        super(id, fullName, email, password);
        this.department      = department;
        this.specialization  = specialization;
        this.assignedCourseIds = new ArrayList<>();
    }

    // --- Getters & Setters ---
    public String getDepartment()                  { return department; }
    public void   setDepartment(String department) { this.department = department; }

    public String getSpecialization()                      { return specialization; }
    public void   setSpecialization(String specialization) { this.specialization = specialization; }

    public List<String> getAssignedCourseIds()               { return assignedCourseIds; }
    public void         setAssignedCourseIds(List<String> l) { this.assignedCourseIds = l; }

    public void assignCourse(String courseId) {
        if (!assignedCourseIds.contains(courseId)) {
            assignedCourseIds.add(courseId);
        }
    }

    public void removeCourse(String courseId) {
        assignedCourseIds.remove(courseId);
    }

    // --- Polymorphism: Override abstract methods from Person ---
    @Override
    public String getRole() { return "Lecturer"; }

    @Override
    public String getDisplayInfo() {
        return super.getDisplayInfo() + " | Dept: " + department + " | " + specialization;
    }

    @Override
    public String toString() {
        String courses = String.join(";", assignedCourseIds);
        return super.toString() + "," + department + "," + specialization + "," + courses;
    }
}
