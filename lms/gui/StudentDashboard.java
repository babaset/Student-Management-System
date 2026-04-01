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
 * StudentDashboard — student's personal view of their courses and grades.
 * SDG 4: Empowers learners to monitor their own academic progress.
 */
public class StudentDashboard extends JFrame {

    private final Student student;
    private DefaultTableModel courseTableModel;
    private DefaultTableModel gradeTableModel;

    public StudentDashboard(Person user) {
        this.student = (Student) user;
        setTitle("EduTrack LMS — Student Portal: " + student.getFullName());
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(960, 650);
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

        JLabel title = new JLabel("EduTrack LMS  |  Student Portal");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(Color.WHITE);
        bar.add(title, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        right.setOpaque(false);
        JLabel info = new JLabel("👨‍🎓  " + student.getFullName() + " | " + student.getProgram());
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

        // Stats row
        JPanel stats = new JPanel(new GridLayout(1, 4, 12, 0));
        stats.setOpaque(false);
        stats.setBorder(new EmptyBorder(0, 0, 14, 0));

        List<Grade> myGrades = DataStore.getGradesByStudent(student.getId());
        double avgScore = myGrades.stream().mapToDouble(Grade::getTotalScore).average().orElse(0.0);

        stats.add(UITheme.statTile("Enrolled Courses",  String.valueOf(student.getEnrolledCourseIds().size()), UITheme.ACCENT));
        stats.add(UITheme.statTile("Grades Recorded",   String.valueOf(myGrades.size()),                        UITheme.PRIMARY_LIGHT));
        stats.add(UITheme.statTile("Cumulative GPA",    String.format("%.2f", student.getGpa()),                UITheme.WARNING));
        stats.add(UITheme.statTile("Standing",          student.getStanding(),                                  UITheme.DANGER));
        content.add(stats, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(UITheme.FONT_SUBTITLE);
        tabs.addTab("📚  My Courses", buildCoursesTab());
        tabs.addTab("📊  My Grades",  buildGradesTab());
        tabs.addTab("📝  My Profile", buildProfileTab());
        content.add(tabs, BorderLayout.CENTER);
        return content;
    }

    // ── Courses tab ───────────────────────────────────────────────────────────

    private JPanel buildCoursesTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(UITheme.BG_MAIN);
        panel.setBorder(new EmptyBorder(12, 0, 0, 0));

        String[] cols = {"Course ID", "Course Name", "Description", "Credit Hours", "Lecturer"};
        courseTableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
            
        };
        JTable courseTable = new JTable(courseTableModel);
        UITheme.styleTable(courseTable);
        refreshCourseTable();

        JScrollPane scroll = new JScrollPane(courseTable);
        scroll.setBorder(UITheme.cardBorder());
        panel.add(scroll, BorderLayout.CENTER);

        JLabel hint = new JLabel("  Contact your admin or lecturer to enroll in additional courses.");
        hint.setFont(UITheme.FONT_SMALL);
        hint.setForeground(UITheme.TEXT_SECONDARY);
        panel.add(hint, BorderLayout.SOUTH);
        return panel;
        
    }

    private void refreshCourseTable() {
        courseTableModel.setRowCount(0);
        for (String cId : student.getEnrolledCourseIds()) {
            Course c = DataStore.getCourseById(cId);
            if (c != null) {
                Lecturer l = DataStore.getLecturerById(c.getLecturerId());
                courseTableModel.addRow(new Object[]{
                    c.getCourseId(), c.getCourseName(), c.getDescription(),
                    c.getCreditHours(),
                    l != null ? l.getFullName() : "TBA"
                });
            }
        }
    }

    // ── Grades tab ────────────────────────────────────────────────────────────

    private JPanel buildGradesTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(UITheme.BG_MAIN);
        panel.setBorder(new EmptyBorder(12, 0, 0, 0));

        String[] cols = {"Course ID", "Course Name", "Assignment /30", "Midterm /30", "Final /40", "Total /100", "Grade", "GPA Points"};
        gradeTableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable gradeTable = new JTable(gradeTableModel);
        UITheme.styleTable(gradeTable);
        refreshGradeTable();

        JScrollPane scroll = new JScrollPane(gradeTable);
        scroll.setBorder(UITheme.cardBorder());
        panel.add(scroll, BorderLayout.CENTER);

        // GPA summary panel
        JPanel summary = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 8));
        summary.setOpaque(false);
        summary.setBorder(UITheme.cardBorder());

        List<Grade> grades = DataStore.getGradesByStudent(student.getId());
        double cgpa = student.getGpa();

        JLabel gpaLbl = new JLabel("Cumulative GPA: " + String.format("%.2f", cgpa)
            + " / 4.00    |    Standing: " + student.getStanding()
            + "    |    Courses Graded: " + grades.size());
        gpaLbl.setFont(UITheme.FONT_SUBTITLE);
        gpaLbl.setForeground(UITheme.PRIMARY);
        summary.add(gpaLbl);
        panel.add(summary, BorderLayout.SOUTH);
        return panel;
    }

    private void refreshGradeTable() {
        gradeTableModel.setRowCount(0);
        for (Grade g : DataStore.getGradesByStudent(student.getId())) {
            Course c = DataStore.getCourseById(g.getCourseId());
            gradeTableModel.addRow(new Object[]{
                g.getCourseId(),
                c != null ? c.getCourseName() : "Unknown",
                g.getAssignment(),
                g.getMidterm(),
                g.getFinalExam(),
                String.format("%.1f", g.getTotalScore()),
                g.getLetterGrade(),
                String.format("%.1f", g.getGradePoints())
            });
        }
    }

    // ── Profile tab ───────────────────────────────────────────────────────────

    private JPanel buildProfileTab() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(UITheme.BG_MAIN);
        panel.setBorder(new EmptyBorder(20, 40, 20, 40));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        JLabel avatar = new JLabel("👨‍🎓");
        avatar.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 56));
        avatar.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridy = 0; gbc.gridwidth = 2;
        panel.add(avatar, gbc);

        String[][] info = {
            {"Student ID",       student.getId()},
            {"Full Name",        student.getFullName()},
            {"Email",            student.getEmail()},
            {"Program",          student.getProgram()},
            {"Enrollment Year",  String.valueOf(student.getEnrollmentYear())},
            {"Cumulative GPA",   String.format("%.2f", student.getGpa())},
            {"Academic Standing",student.getStanding()}
        };

        gbc.gridwidth = 1;
        for (int i = 0; i < info.length; i++) {
            gbc.gridy = i + 1;
            gbc.gridx = 0;
            JLabel lbl = UITheme.label(info[i][0] + ":");
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
            panel.add(lbl, gbc);

            gbc.gridx = 1;
            JLabel val = UITheme.label(info[i][1]);
            val.setForeground(UITheme.PRIMARY);
            panel.add(val, gbc);
        }

        // Change password
        gbc.gridy = info.length + 2; gbc.gridx = 0; gbc.gridwidth = 2;
        JButton chgPwdBtn = UITheme.secondaryButton("Change Password");
        chgPwdBtn.setPreferredSize(new Dimension(200, 36));
        panel.add(chgPwdBtn, gbc);

        chgPwdBtn.addActionListener(e -> {
            JPasswordField newPass = UITheme.styledPasswordField(20);
            JPasswordField confirm = UITheme.styledPasswordField(20);
            JPanel form = new JPanel(new GridLayout(2, 2, 8, 8));
            form.add(UITheme.label("New Password:"));  form.add(newPass);
            form.add(UITheme.label("Confirm:"));       form.add(confirm);
            int res = JOptionPane.showConfirmDialog(this, form, "Change Password", JOptionPane.OK_CANCEL_OPTION);
            if (res == JOptionPane.OK_OPTION) {
                String p1 = new String(newPass.getPassword());
                String p2 = new String(confirm.getPassword());
                if (p1.isEmpty() || !p1.equals(p2)) {
                    JOptionPane.showMessageDialog(this, "Passwords don't match or are empty."); return;
                }
                student.setPassword(p1);
                DataStore.updateStudent(student);
                JOptionPane.showMessageDialog(this, "Password updated successfully!");
            }
        });

        return panel;
    }
}
