package lms.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Student class — extends Person.
 * Demonstrates INHERITANCE and ENCAPSULATION.
 * SDG 4: Represents learners who benefit from quality education access.
 */
public class Student extends Person {

    private String program;        // e.g., "Bachelor of IT"
    private int    enrollmentYear;
    private double gpa;
    private List<String> enrolledCourseIds; // Collection of course IDs

    // Constructor
    public Student(String id, String fullName, String email, String password,
                   String program, int enrollmentYear) {
        super(id, fullName, email, password); // Call parent constructor
        this.program         = program;
        this.enrollmentYear  = enrollmentYear;
        this.gpa             = 0.0;
        this.enrolledCourseIds = new ArrayList<>();
    }

    // --- Getters & Setters ---
    public String getProgram()               { return program; }
    public void   setProgram(String program) { this.program = program; }

    public int  getEnrollmentYear()                    { return enrollmentYear; }
    public void setEnrollmentYear(int enrollmentYear)  { this.enrollmentYear = enrollmentYear; }

    public double getGpa()             { return gpa; }
    public void   setGpa(double gpa)   { this.gpa = gpa; }

    public List<String> getEnrolledCourseIds()               { return enrolledCourseIds; }
    public void         setEnrolledCourseIds(List<String> l) { this.enrolledCourseIds = l; }

    public void enrollInCourse(String courseId) {
        if (!enrolledCourseIds.contains(courseId)) {
            enrolledCourseIds.add(courseId);
        }
    }

    public void dropCourse(String courseId) {
        enrolledCourseIds.remove(courseId);
    }

    public boolean isEnrolledIn(String courseId) {
        return enrolledCourseIds.contains(courseId);
    }

    /** Returns GPA standing label */
    public String getStanding() {
        if (gpa >= 3.5) return "Dean's List";
        if (gpa >= 3.0) return "Good Standing";
        if (gpa >= 2.0) return "Satisfactory";
        return "At Risk";
    }

    // --- Polymorphism: Override abstract methods from Person ---
    @Override
    public String getRole() { return "Student"; }

    @Override
    public String getDisplayInfo() {
        return super.getDisplayInfo() + " | " + program + " | GPA: " + String.format("%.2f", gpa);
    }

    @Override
    public String toString() {
        String courses = String.join(";", enrolledCourseIds);
        return super.toString() + "," + program + "," + enrollmentYear + "," + gpa + "," + courses;
    }
}
