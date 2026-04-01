package lms.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Course class — represents an academic course in the LMS.
 * Demonstrates ENCAPSULATION and use of COLLECTIONS.
 * SDG 4: Courses are the core unit of quality education delivery.
 */
public class Course {

    private String       courseId;
    private String       courseName;
    private String       description;
    private int          creditHours;
    private String       lecturerId;       // Assigned lecturer
    private List<String> enrolledStudentIds; // Collection of student IDs

    // Constructor
    public Course(String courseId, String courseName, String description,
                  int creditHours, String lecturerId) {
        this.courseId           = courseId;
        this.courseName         = courseName;
        this.description        = description;
        this.creditHours        = creditHours;
        this.lecturerId         = lecturerId;
        this.enrolledStudentIds = new ArrayList<>();
    }

    // --- Getters & Setters ---
    public String getCourseId()                  { return courseId; }
    public void   setCourseId(String courseId)   { this.courseId = courseId; }

    public String getCourseName()                    { return courseName; }
    public void   setCourseName(String courseName)   { this.courseName = courseName; }

    public String getDescription()                   { return description; }
    public void   setDescription(String description) { this.description = description; }

    public int  getCreditHours()               { return creditHours; }
    public void setCreditHours(int creditHours){ this.creditHours = creditHours; }

    public String getLecturerId()                  { return lecturerId; }
    public void   setLecturerId(String lecturerId) { this.lecturerId = lecturerId; }

    public List<String> getEnrolledStudentIds()               { return enrolledStudentIds; }
    public void         setEnrolledStudentIds(List<String> l) { this.enrolledStudentIds = l; }

    public void addStudent(String studentId) {
        if (!enrolledStudentIds.contains(studentId)) {
            enrolledStudentIds.add(studentId);
        }
    }

    public void removeStudent(String studentId) {
        enrolledStudentIds.remove(studentId);
    }

    public int getEnrollmentCount() {
        return enrolledStudentIds.size();
    }

    @Override
    public String toString() {
        String students = String.join(";", enrolledStudentIds);
        return courseId + "," + courseName + "," + description.replace(",", "|")
             + "," + creditHours + "," + lecturerId + "," + students;
    }
}
