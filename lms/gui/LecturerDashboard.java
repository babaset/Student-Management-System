package lms.gui;

import lms.model.*;
import lms.util.DataStore;
import lms.util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * LecturerDashboard — interface for lecturers to view courses and manage grades.
 * SDG 4: Empowers educators to track and improve student learning outcomes.
 */
public class LecturerDashboard extends JFrame {

    private final Lecturer lecturer;
    private DefaultTableModel courseTableModel;
    private DefaultTableModel studentTableModel;
    private JTable courseTable;
    private JTable studentTable;
    private String gradeSummary;

    public LecturerDashboard(Person user) {
        this.lecturer = (Lecturer) user;
        setTitle("EduTrack LMS — Lecturer Portal: " + lecturer.getFullName());
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1000, 660);
        setLocationRelativeTo(null);
        buildUI();
        setVisible(true);
    }

    private void buildUI() {
        setLayout(new BorderLayout());
        getContentPane().setBackground(UITheme.BG_MAIN);
        add(buildTopBar(), BorderLayout.NORTH);
        add(buildContent(), BorderLayout.CENTER);
    }

    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(UITheme.PRIMARY);
        bar.setBorder(new EmptyBorder(12, 20, 12, 20));
        bar.setPreferredSize(new Dimension(getWidth(), 60));

        JLabel title = new JLabel("EduTrack LMS  |  Lecturer Portal");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(Color.WHITE);
        bar.add(title, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        right.setOpaque(false);
        JLabel info = new JLabel("👩‍🏫  " + lecturer.getFullName() + " | " + lecturer.getDepartment());
        info.setFont(UITheme.FONT_BODY);
        info.setForeground(new Color(0xBDD5EE));
        right.add(info);

        JButton logoutBtn = UITheme.dangerButton("Logout");
        logoutBtn.setPreferredSize(new Dimension(90, 30));
        logoutBtn.addActionListener(e -> { dispose(); new LoginFrame(); });
        right.add(logoutBtn);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    private JPanel buildContent() {
        JPanel content = new JPanel(new BorderLayout(10, 10));
        content.setBackground(UITheme.BG_MAIN);
        content.setBorder(new EmptyBorder(16, 16, 16, 16));

        // Stats
        JPanel stats = new JPanel(new GridLayout(1, 3, 12, 0));
        stats.setOpaque(false);
        stats.setBorder(new EmptyBorder(0, 0, 14, 0));
        stats.add(UITheme.statTile("My Courses", String.valueOf(lecturer.getAssignedCourseIds().size()), UITheme.ACCENT));
        int totalStudents = lecturer.getAssignedCourseIds().stream()
            .mapToInt(cId -> { Course c = DataStore.getCourseById(cId); return c != null ? c.getEnrollmentCount() : 0; })
            .sum();
        stats.add(UITheme.statTile("Total Students", String.valueOf(totalStudents), UITheme.PRIMARY_LIGHT));
        long graded = DataStore.getGrades().stream()
            .filter(g -> lecturer.getAssignedCourseIds().contains(g.getCourseId())).count();
        stats.add(UITheme.statTile("Grades Recorded", String.valueOf(graded), UITheme.WARNING));
        content.add(stats, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(UITheme.FONT_SUBTITLE);
        tabs.addTab("📚  My Courses",    buildMyCoursesTab());
        tabs.addTab("👨‍🎓  My Students",  buildMyStudentsTab());
        tabs.addTab("📊  Grade Students", buildGradeTab());
        content.add(tabs, BorderLayout.CENTER);
        return content;
    }

    // ── My Courses tab ────────────────────────────────────────────────────────

    private JPanel buildMyCoursesTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(UITheme.BG_MAIN);
        panel.setBorder(new EmptyBorder(12, 0, 0, 0));

        String[] cols = {"Course ID", "Course Name", "Description", "Credits", "Enrolled Students"};
        courseTableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        courseTable = new JTable(courseTableModel);
        UITheme.styleTable(courseTable);
        refreshCourseTable();

        JScrollPane scroll = new JScrollPane(courseTable);
        scroll.setBorder(UITheme.cardBorder());
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private void refreshCourseTable() {
        courseTableModel.setRowCount(0);
        for (String cId : lecturer.getAssignedCourseIds()) {
            Course c = DataStore.getCourseById(cId);
            if (c != null) {
                courseTableModel.addRow(new Object[]{
                    c.getCourseId(), c.getCourseName(), c.getDescription(),
                    c.getCreditHours(), c.getEnrollmentCount()
                });
            }
        }
    }

    // ── My Students tab ───────────────────────────────────────────────────────

    private JPanel buildMyStudentsTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(UITheme.BG_MAIN);
        panel.setBorder(new EmptyBorder(12, 0, 0, 0));

        String[] cols = {"Student ID", "Name", "Program", "Course", "GPA", "Standing"};
        studentTableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        studentTable = new JTable(studentTableModel);
        UITheme.styleTable(studentTable);
        refreshStudentTable();

        JScrollPane scroll = new JScrollPane(studentTable);
        scroll.setBorder(UITheme.cardBorder());
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private void refreshStudentTable() {
        studentTableModel.setRowCount(0);
        for (String cId : lecturer.getAssignedCourseIds()) {
            Course c = DataStore.getCourseById(cId);
            if (c == null) continue;
            for (String sId : c.getEnrolledStudentIds()) {
                Student s = DataStore.getStudentById(sId);
                if (s != null) {
                    studentTableModel.addRow(new Object[]{
                        s.getId(), s.getFullName(), s.getProgram(),
                        c.getCourseName(), String.format("%.2f", s.getGpa()), s.getStanding()
                    });
                }
            }
        }
    }

    // ── Grade Students tab ────────────────────────────────────────────────────

    private JPanel buildGradeTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(UITheme.BG_MAIN);
        panel.setBorder(new EmptyBorder(12, 0, 0, 0));

        // Filters
        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        filterBar.setOpaque(false);

        List<Course> myCourses = lecturer.getAssignedCourseIds().stream()
            .map(DataStore::getCourseById).filter(c -> c != null).collect(java.util.stream.Collectors.toList());
        String[] cOpts = myCourses.stream().map(c -> c.getCourseId() + " - " + c.getCourseName()).toArray(String[]::new);

        JComboBox<String> courseBox = new JComboBox<>(cOpts.length > 0 ? cOpts : new String[]{"No courses"});
        courseBox.setFont(UITheme.FONT_BODY);

        JButton loadBtn = UITheme.secondaryButton("Load Students");
        filterBar.add(UITheme.label("Course:"));
        filterBar.add(courseBox);
        filterBar.add(loadBtn);
        panel.add(filterBar, BorderLayout.NORTH);

        // Grade table
        String[] cols = {"Student ID", "Student Name", "Assignment /30", "Midterm /30", "Final /40", "Total", "Grade"};
        DefaultTableModel gradeModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable gradeTable = new JTable(gradeModel);
        UITheme.styleTable(gradeTable);
        JScrollPane scroll = new JScrollPane(gradeTable);
        scroll.setBorder(UITheme.cardBorder());
        panel.add(scroll, BorderLayout.CENTER);

        // Buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        btnPanel.setOpaque(false);
        JButton addGrade  = UITheme.primaryButton("➕ Add Grade");
        JButton editGrade = UITheme.secondaryButton("✏️ Edit Grade");
        btnPanel.add(addGrade); btnPanel.add(editGrade);
        panel.add(btnPanel, BorderLayout.SOUTH);

        // Load students into grade table
        loadBtn.addActionListener(e -> {
            if (cOpts.length == 0) return;
            String cId = ((String) courseBox.getSelectedItem()).split(" - ")[0];
            Course c = DataStore.getCourseById(cId);
            if (c == null) return;
            gradeModel.setRowCount(0);
            for (String sId : c.getEnrolledStudentIds()) {
                Student s = DataStore.getStudentById(sId);
                Grade   g = DataStore.getGrade(sId, cId);
                if (s != null) {
                    gradeModel.addRow(new Object[]{
                        sId, s.getFullName(),
                        g != null ? g.getAssignment() : "-",
                        g != null ? g.getMidterm()    : "-",
                        g != null ? g.getFinalExam()  : "-",
                        g != null ? String.format("%.1f", g.getTotalScore()) : "-",
                        g != null ? g.getLetterGrade() : "N/A"
                    });
                }
            }
        });

        // Add grade
        addGrade.addActionListener(e -> {
            if (cOpts.length == 0) return;
            String cId = ((String) courseBox.getSelectedItem()).split(" - ")[0];
            int row = gradeTable.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(panel, "Select a student row first."); return; }
            String sId = (String) gradeModel.getValueAt(row, 0);

            if (DataStore.getGrade(sId, cId) != null) {
                JOptionPane.showMessageDialog(panel, "Grade already exists. Use Edit instead."); return;
            }

            JTextField aField = UITheme.styledField(6); aField.setToolTipText("Max 30");
            JTextField mField = UITheme.styledField(6); mField.setToolTipText("Max 30");
            JTextField fField = UITheme.styledField(6); fField.setToolTipText("Max 40");

            JPanel form = new JPanel(new GridLayout(3, 2, 8, 8));
            form.add(UITheme.label("Assignment (max 30):")); form.add(aField);
            form.add(UITheme.label("Midterm (max 30):"));    form.add(mField);
            form.add(UITheme.label("Final Exam (max 40):")); form.add(fField);

            int res = JOptionPane.showConfirmDialog(this, form, "Add Grade for " + sId, JOptionPane.OK_CANCEL_OPTION);
            if (res == JOptionPane.OK_OPTION) {
                try {
                    double a = Double.parseDouble(aField.getText());
                    double m = Double.parseDouble(mField.getText());
                    double f = Double.parseDouble(fField.getText());
                    Grade g = new Grade(DataStore.generateGradeId(), sId, cId, a, m, f);
                    DataStore.addGrade(g);
                    DataStore.recalculateGpa(sId);
                    loadBtn.doClick(); // Refresh table
                    JOptionPane.showMessageDialog(this, "Grade saved! " + g.getGradeSummary(gradeSummary));
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "Invalid scores.");
                }
            }
        });

        // Edit grade
        editGrade.addActionListener(e -> {
            if (cOpts.length == 0) return;
            String cId = ((String) courseBox.getSelectedItem()).split(" - ")[0];
            int row = gradeTable.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(panel, "Select a student row."); return; }
            String sId = (String) gradeModel.getValueAt(row, 0);
            Grade g = DataStore.getGrade(sId, cId);
            if (g == null) { JOptionPane.showMessageDialog(panel, "No grade to edit. Add it first."); return; }

            JTextField aField = UITheme.styledField(6); aField.setText(String.valueOf(g.getAssignment()));
            JTextField mField = UITheme.styledField(6); mField.setText(String.valueOf(g.getMidterm()));
            JTextField fField = UITheme.styledField(6); fField.setText(String.valueOf(g.getFinalExam()));

            JPanel form = new JPanel(new GridLayout(3, 2, 8, 8));
            form.add(UITheme.label("Assignment (max 30):")); form.add(aField);
            form.add(UITheme.label("Midterm (max 30):"));    form.add(mField);
            form.add(UITheme.label("Final Exam (max 40):")); form.add(fField);

            int res = JOptionPane.showConfirmDialog(this, form, "Edit Grade for " + sId, JOptionPane.OK_CANCEL_OPTION);
            if (res == JOptionPane.OK_OPTION) {
                try {
                    g.setAssignment(Double.parseDouble(aField.getText()));
                    g.setMidterm(Double.parseDouble(mField.getText()));
                    g.setFinalExam(Double.parseDouble(fField.getText()));
                    DataStore.updateGrade(g);
                    DataStore.recalculateGpa(sId);
                    loadBtn.doClick();
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "Invalid scores.");
                }
            }
        });

        return panel;
    }
}
