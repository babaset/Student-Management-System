package lms.model;

/**
 * Grade class — represents a student's grade for a specific course.
 * Demonstrates ENCAPSULATION and processing logic.
 * SDG 4: Tracking academic performance supports quality learning outcomes.
 */
public class Grade {

    private String gradeId;
    private String studentId;
    private String courseId;
    private double assignment;   // out of 30
    private double midterm;      // out of 30
    private double finalExam;    // out of 40
    private String letterGrade;  // Computed

    // Constructor
    public Grade(String gradeId, String studentId, String courseId,
                 double assignment, double midterm, double finalExam) {
        this.gradeId    = gradeId;
        this.studentId  = studentId;
        this.courseId   = courseId;
        this.assignment = assignment;
        this.midterm    = midterm;
        this.finalExam  = finalExam;
        this.letterGrade = computeLetterGrade();
    }

    // --- Getters & Setters ---
    public String getGradeId()               { return gradeId; }
    public String getStudentId()             { return studentId; }
    public String getCourseId()              { return courseId; }

    public double getAssignment()                { return assignment; }
    public void   setAssignment(double a)        { this.assignment = a; this.letterGrade = computeLetterGrade(); }

    public double getMidterm()               { return midterm; }
    public void   setMidterm(double m)       { this.midterm = m; this.letterGrade = computeLetterGrade(); }

    public double getFinalExam()             { return finalExam; }
    public void   setFinalExam(double f)     { this.finalExam = f; this.letterGrade = computeLetterGrade(); }

    public String getLetterGrade()           { return letterGrade; }

    /** Calculates total score out of 100 */
    public double getTotalScore() {
        return assignment + midterm + finalExam;
    }

    /** Converts total score to GPA points (4.0 scale) */
    public double getGradePoints() {
        double total = getTotalScore();
        if (total >= 90) return 4.0;
        if (total >= 80) return 3.7;
        if (total >= 75) return 3.3;
        if (total >= 70) return 3.0;
        if (total >= 65) return 2.7;
        if (total >= 60) return 2.3;
        if (total >= 55) return 2.0;
        if (total >= 50) return 1.7;
        if (total >= 45) return 1.3;
        if (total >= 40) return 1.0;
        return 0.0;
    }

    /** Converts total to letter grade */
    private String computeLetterGrade() {
        double total = getTotalScore();
        if (total >= 90) return "A+";
        if (total >= 80) return "A";
        if (total >= 75) return "A-";
        if (total >= 70) return "B+";
        if (total >= 65) return "B";
        if (total >= 60) return "B-";
        if (total >= 55) return "C+";
        if (total >= 50) return "C";
        if (total >= 45) return "C-";
        if (total >= 40) return "D";
        return "F";
    }

    @Override
    public String toString() {
        return gradeId + "," + studentId + "," + courseId + ","
             + assignment + "," + midterm + "," + finalExam + "," + letterGrade;
    }


    public String getGradeSummary(String gradeSummary) {
        return gradeSummary;
    }
}
