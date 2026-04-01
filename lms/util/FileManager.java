package lms.util;

import lms.model.*;

import java.io.*;
import java.util.*;

/**
 * FileManager — handles all File I/O operations for data persistence.
 * Demonstrates FILE HANDLING requirement.
 * SDG 4: Persistent data ensures continuity of education records.
 */
public class FileManager {

    // File paths for persistent storage
    private static final String DATA_DIR      = "data/";
    private static final String STUDENTS_FILE = DATA_DIR + "students.txt";
    private static final String LECTURERS_FILE= DATA_DIR + "lecturers.txt";
    private static final String ADMINS_FILE   = DATA_DIR + "admins.txt";
    private static final String COURSES_FILE  = DATA_DIR + "courses.txt";
    private static final String GRADES_FILE   = DATA_DIR + "grades.txt";

    // Ensure data directory exists
    static {
        new File(DATA_DIR).mkdirs();
    }

    // ==================== SAVE METHODS ====================

    /** Saves all students to file */
    public static void saveStudents(List<Student> students) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(STUDENTS_FILE))) {
            for (Student s : students) pw.println(s.toString());
        } catch (IOException e) {
            System.err.println("Error saving students: " + e.getMessage());
        }
    }

    /** Saves all lecturers to file */
    public static void saveLecturers(List<Lecturer> lecturers) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(LECTURERS_FILE))) {
            for (Lecturer l : lecturers) pw.println(l.toString());
        } catch (IOException e) {
            System.err.println("Error saving lecturers: " + e.getMessage());
        }
    }

    /** Saves all admins to file */
    public static void saveAdmins(List<Admin> admins) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(ADMINS_FILE))) {
            for (Admin a : admins) pw.println(a.toString());
        } catch (IOException e) {
            System.err.println("Error saving admins: " + e.getMessage());
        }
    }

    /** Saves all courses to file */
    public static void saveCourses(List<Course> courses) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(COURSES_FILE))) {
            for (Course c : courses) pw.println(c.toString());
        } catch (IOException e) {
            System.err.println("Error saving courses: " + e.getMessage());
        }
    }

    /** Saves all grades to file */
    public static void saveGrades(List<Grade> grades) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(GRADES_FILE))) {
            for (Grade g : grades) pw.println(g.toString());
        } catch (IOException e) {
            System.err.println("Error saving grades: " + e.getMessage());
        }
    }

    // ==================== LOAD METHODS ====================

    /** Loads students from file */
    public static List<Student> loadStudents() {
        List<Student> students = new ArrayList<>();
        File file = new File(STUDENTS_FILE);
        if (!file.exists()) return students;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                // Format: id,name,email,password,role,program,year,gpa,courses
                String[] parts = line.split(",", -1);
                if (parts.length >= 8) {
                    Student s = new Student(
                        parts[0], parts[1], parts[2], parts[3],
                        parts[5], Integer.parseInt(parts[6])
                    );
                    s.setGpa(Double.parseDouble(parts[7]));
                    if (parts.length > 8 && !parts[8].isEmpty()) {
                        for (String cId : parts[8].split(";")) {
                            s.getEnrolledCourseIds().add(cId);
                        }
                    }
                    students.add(s);
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.err.println("Error loading students: " + e.getMessage());
        }
        return students;
    }

    /** Loads lecturers from file */
    public static List<Lecturer> loadLecturers() {
        List<Lecturer> lecturers = new ArrayList<>();
        File file = new File(LECTURERS_FILE);
        if (!file.exists()) return lecturers;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                // Format: id,name,email,password,role,dept,spec,courses
                String[] parts = line.split(",", -1);
                if (parts.length >= 7) {
                    Lecturer l = new Lecturer(
                        parts[0], parts[1], parts[2], parts[3],
                        parts[5], parts[6]
                    );
                    if (parts.length > 7 && !parts[7].isEmpty()) {
                        for (String cId : parts[7].split(";")) {
                            l.getAssignedCourseIds().add(cId);
                        }
                    }
                    lecturers.add(l);
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading lecturers: " + e.getMessage());
        }
        return lecturers;
    }

    /** Loads admins from file */
    public static List<Admin> loadAdmins() {
        List<Admin> admins = new ArrayList<>();
        File file = new File(ADMINS_FILE);
        if (!file.exists()) return admins;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split(",", -1);
                if (parts.length >= 6) {
                    admins.add(new Admin(parts[0], parts[1], parts[2], parts[3], parts[5]));
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading admins: " + e.getMessage());
        }
        return admins;
    }

    /** Loads courses from file */
    public static List<Course> loadCourses() {
        List<Course> courses = new ArrayList<>();
        File file = new File(COURSES_FILE);
        if (!file.exists()) return courses;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                // Format: courseId,name,description,credits,lecturerId,students
                String[] parts = line.split(",", -1);
                if (parts.length >= 5) {
                    Course c = new Course(
                        parts[0], parts[1], parts[2].replace("|", ","),
                        Integer.parseInt(parts[3]), parts[4]
                    );
                    if (parts.length > 5 && !parts[5].isEmpty()) {
                        for (String sId : parts[5].split(";")) {
                            c.getEnrolledStudentIds().add(sId);
                        }
                    }
                    courses.add(c);
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.err.println("Error loading courses: " + e.getMessage());
        }
        return courses;
    }

    /** Loads grades from file */
    public static List<Grade> loadGrades() {
        List<Grade> grades = new ArrayList<>();
        File file = new File(GRADES_FILE);
        if (!file.exists()) return grades;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                // Format: gradeId,studentId,courseId,assign,midterm,final,letter
                String[] parts = line.split(",", -1);
                if (parts.length >= 6) {
                    grades.add(new Grade(
                        parts[0], parts[1], parts[2],
                        Double.parseDouble(parts[3]),
                        Double.parseDouble(parts[4]),
                        Double.parseDouble(parts[5])
                    ));
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.err.println("Error loading grades: " + e.getMessage());
        }
        return grades;
    }
}
