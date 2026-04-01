package lms.model;

/**
 * Gradable interface — defines a contract for any entity that can be graded.
 * Demonstrates ABSTRACTION via interfaces.
 * SDG 4: Standardizes assessment practices for fair quality education.
 */
public interface Gradable {

    /**
     * Returns the total score for this gradable entity.
     */
    double getTotalScore();

    /**
     * Returns the letter grade (A, B, C, etc.)
     */
    String getLetterGrade();

    /**
     * Returns grade points on a 4.0 scale.
     */
    double getGradePoints();

    /**
     * Returns a summary string for display.
     */
    default String getGradeSummary() {
        return "Score: " + String.format("%.1f", getTotalScore())
             + " | Grade: " + getLetterGrade()
             + " | GPA Points: " + String.format("%.1f", getGradePoints());
    }
}
