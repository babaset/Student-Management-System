package lms.util;

import lms.model.*;

import java.util.*;
import java.util.stream.Collectors;

/**
 * DataStore — central in-memory storage using Collections (ArrayList, HashMap).
 * Demonstrates COLLECTIONS requirement.
 * SDG 4: Centralised data management supports efficient education delivery.
 */
public class DataStore {

    // Collections — primary data structures
    private static List<Student>  students  = new ArrayList<>();
    private static List<Lecturer> lecturers = new ArrayList<>();
    private static List<Admin>    admins    = new ArrayList<>();
    private static List<Course>   courses   = new ArrayList<>();
    private static List<Grade>    grades    = new ArrayList<>();

    // HashMap for quick lookup by ID
    private static Map<String, Student>  studentMap  = new HashMap<>();
    private static Map<String, Lecturer> lecturerMap = new HashMap<>();
    private static Map<String, Course>   courseMap   = new HashMap<>();

    // ==================== INITIALIZATION ====================

    /** Loads all data from files and seeds defaults if empty */
    public static void initialize() {
        students  = FileManager.loadStudents();
        lecturers = FileManager.loadLecturers();
        admins    = FileManager.loadAdmins();
        courses   = FileManager.loadCourses();
        grades    = FileManager.loadGrades();

        // If no admin exists, create default
        if (admins.isEmpty()) {
            admins.add(new Admin("A001", "System Admin", "admin@lms.edu", "admin123", "Super Admin"));
            FileManager.saveAdmins(admins);
        }

        // Seed sample data if empty
        if (students.isEmpty())  seedSampleData();

        rebuildMaps();
    }

    /** Rebuilds HashMaps from lists for O(1) lookup */
    public static void rebuildMaps() {
        studentMap.clear();
        lecturerMap.clear();
        courseMap.clear();
        for (Student  s : students)  studentMap.put(s.getId(), s);
        for (Lecturer l : lecturers) lecturerMap.put(l.getId(), l);
        for (Course   c : courses)   courseMap.put(c.getCourseId(), c);
    }

    // ==================== STUDENT OPERATIONS ====================

    public static List<Student> getStudents()            { return students; }
    public static Student getStudentById(String id)      { return studentMap.get(id); }
    public static Student getStudentByEmail(String email) {
        return students.stream().filter(s -> s.getEmail().equals(email)).findFirst().orElse(null);
    }

    public static void addStudent(Student s) {
        students.add(s);
        studentMap.put(s.getId(), s);
        FileManager.saveStudents(students);
    }

    public static void updateStudent(Student s) {
        for (int i = 0; i < students.size(); i++) {
            if (students.get(i).getId().equals(s.getId())) {
                students.set(i, s);
                break;
            }
        }
        studentMap.put(s.getId(), s);
        FileManager.saveStudents(students);
    }

    public static void removeStudent(String id) {
        students.removeIf(s -> s.getId().equals(id));
        studentMap.remove(id);
        FileManager.saveStudents(students);
    }

    public static String generateStudentId() {
        int max = students.stream()
            .mapToInt(s -> { try { return Integer.parseInt(s.getId().replace("S", "")); } catch(Exception e){ return 0; } })
            .max().orElse(0);
        return String.format("S%03d", max + 1);
    }

    // ==================== LECTURER OPERATIONS ====================

    public static List<Lecturer> getLecturers()           { return lecturers; }
    public static Lecturer getLecturerById(String id)     { return lecturerMap.get(id); }
    public static Lecturer getLecturerByEmail(String email) {
        return lecturers.stream().filter(l -> l.getEmail().equals(email)).findFirst().orElse(null);
    }

    public static void addLecturer(Lecturer l) {
        lecturers.add(l);
        lecturerMap.put(l.getId(), l);
        FileManager.saveLecturers(lecturers);
    }

    public static void updateLecturer(Lecturer l) {
        for (int i = 0; i < lecturers.size(); i++) {
            if (lecturers.get(i).getId().equals(l.getId())) {
                lecturers.set(i, l);
                break;
            }
        }
        lecturerMap.put(l.getId(), l);
        FileManager.saveLecturers(lecturers);
    }

    public static void removeLecturer(String id) {
        lecturers.removeIf(l -> l.getId().equals(id));
        lecturerMap.remove(id);
        FileManager.saveLecturers(lecturers);
    }

    public static String generateLecturerId() {
        int max = lecturers.stream()
            .mapToInt(l -> { try { return Integer.parseInt(l.getId().replace("L", "")); } catch(Exception e){ return 0; } })
            .max().orElse(0);
        return String.format("L%03d", max + 1);
    }

    // ==================== ADMIN OPERATIONS ====================

    public static List<Admin>  getAdmins()               { return admins; }
    public static Admin getAdminByEmail(String email) {
        return admins.stream().filter(a -> a.getEmail().equals(email)).findFirst().orElse(null);
    }

    // ==================== COURSE OPERATIONS ====================

    public static List<Course> getCourses()              { return courses; }
    public static Course getCourseById(String id)        { return courseMap.get(id); }

    public static void addCourse(Course c) {
        courses.add(c);
        courseMap.put(c.getCourseId(), c);
        FileManager.saveCourses(courses);
    }

    public static void updateCourse(Course c) {
        for (int i = 0; i < courses.size(); i++) {
            if (courses.get(i).getCourseId().equals(c.getCourseId())) {
                courses.set(i, c);
                break;
            }
        }
        courseMap.put(c.getCourseId(), c);
        FileManager.saveCourses(courses);
    }

    public static void removeCourse(String id) {
        courses.removeIf(c -> c.getCourseId().equals(id));
        courseMap.remove(id);
        FileManager.saveCourses(courses);
    }

    public static String generateCourseId() {
        int max = courses.stream()
            .mapToInt(c -> { try { return Integer.parseInt(c.getCourseId().replace("CRS", "")); } catch(Exception e){ return 0; } })
            .max().orElse(0);
        return String.format("CRS%03d", max + 1);
    }

    // ==================== GRADE OPERATIONS ====================

    public static List<Grade> getGrades()                { return grades; }

    public static List<Grade> getGradesByStudent(String studentId) {
        return grades.stream().filter(g -> g.getStudentId().equals(studentId)).collect(Collectors.toList());
    }

    public static List<Grade> getGradesByCourse(String courseId) {
        return grades.stream().filter(g -> g.getCourseId().equals(courseId)).collect(Collectors.toList());
    }

    public static Grade getGrade(String studentId, String courseId) {
        return grades.stream()
            .filter(g -> g.getStudentId().equals(studentId) && g.getCourseId().equals(courseId))
            .findFirst().orElse(null);
    }

    public static void addGrade(Grade g) {
        grades.add(g);
        FileManager.saveGrades(grades);
    }

    public static void updateGrade(Grade updated) {
        for (int i = 0; i < grades.size(); i++) {
            if (grades.get(i).getGradeId().equals(updated.getGradeId())) {
                grades.set(i, updated);
                break;
            }
        }
        FileManager.saveGrades(grades);
    }

    public static String generateGradeId() {
        return "G" + System.currentTimeMillis();
    }

    /** Recalculates and updates a student's cumulative GPA */
    public static void recalculateGpa(String studentId) {
        List<Grade> sg = getGradesByStudent(studentId);
        if (sg.isEmpty()) return;
        double totalPoints = sg.stream().mapToDouble(Grade::getGradePoints).sum();
        double gpa = totalPoints / sg.size();
        Student s = getStudentById(studentId);
        if (s != null) {
            s.setGpa(Math.round(gpa * 100.0) / 100.0);
            updateStudent(s);
        }
    }

    // ==================== AUTHENTICATION ====================

    /**
     * Authenticates a user by email and password.
     * Uses POLYMORPHISM — returns Person superclass reference.
     */
    public static Person authenticate(String email, String password) {
        // Check admins
        Admin a = getAdminByEmail(email);
        if (a != null && a.getPassword().equals(password)) return a;

        // Check lecturers
        Lecturer l = getLecturerByEmail(email);
        if (l != null && l.getPassword().equals(password)) return l;

        // Check students
        Student s = getStudentByEmail(email);
        if (s != null && s.getPassword().equals(password)) return s;

        return null; // Authentication failed
    }

    // ==================== SEED DATA ====================

    private static void seedSampleData() {
        // Lecturers
        Lecturer l1 = new Lecturer("L001", "Dr. Ahmad Faris", "ahmad@lms.edu", "lect123", "Computer Science", "Software Engineering");
        Lecturer l2 = new Lecturer("L002", "Dr. Nurul Ain", "nurul@lms.edu", "lect123", "Information Technology", "Database Systems");
        lecturers.add(l1); lecturers.add(l2);

        // Students
        Student s1 = new Student("S001", "Muhammad Aiman", "aiman@student.edu", "pass123", "Bachelor of IT", 2023);
        Student s2 = new Student("S002", "Siti Hajar", "hajar@student.edu", "pass123", "Bachelor of CS", 2023);
        Student s3 = new Student("S003", "Raj Kumar", "raj@student.edu", "pass123", "Bachelor of IT", 2022);
        students.add(s1); students.add(s2); students.add(s3);

        // Courses
        Course c1 = new Course("CRS001", "Object Oriented Programming", "Learn Java OOP principles", 3, "L001");
        Course c2 = new Course("CRS002", "Database Management", "SQL and database design", 3, "L002");
        Course c3 = new Course("CRS003", "Data Structures", "Arrays, lists, trees", 3, "L001");
        courses.add(c1); courses.add(c2); courses.add(c3);

        // Enroll students
        s1.enrollInCourse("CRS001"); s1.enrollInCourse("CRS002"); c1.addStudent("S001"); c2.addStudent("S001");
        s2.enrollInCourse("CRS001"); s2.enrollInCourse("CRS003"); c1.addStudent("S002"); c3.addStudent("S002");
        s3.enrollInCourse("CRS002"); s3.enrollInCourse("CRS003"); c2.addStudent("S003"); c3.addStudent("S003");

        l1.assignCourse("CRS001"); l1.assignCourse("CRS003");
        l2.assignCourse("CRS002");

        // Grades
        grades.add(new Grade("G001", "S001", "CRS001", 25, 27, 35));
        grades.add(new Grade("G002", "S001", "CRS002", 22, 24, 30));
        grades.add(new Grade("G003", "S002", "CRS001", 28, 26, 38));
        grades.add(new Grade("G004", "S003", "CRS002", 18, 20, 25));

        // Save all
        FileManager.saveLecturers(lecturers);
        FileManager.saveStudents(students);
        FileManager.saveCourses(courses);
        FileManager.saveGrades(grades);

        // Recalculate GPAs
        rebuildMaps();
        recalculateGpa("S001");
        recalculateGpa("S002");
        recalculateGpa("S003");
    }
}
