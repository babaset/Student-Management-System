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
 * AdminDashboard — full management interface for the Admin role.
 * SDG 4: Admins manage the platform to ensure quality education delivery.
 */
public class AdminDashboard extends JFrame {

    private final Person currentUser;
    private JTabbedPane tabbedPane;

    // Student tab
    private DefaultTableModel studentTableModel;
    private JTable studentTable;

    // Lecturer tab
    private DefaultTableModel lecturerTableModel;
    private JTable lecturerTable;

    // Course tab
    private DefaultTableModel courseTableModel;
    private JTable courseTable;

    // Grade tab
    private DefaultTableModel gradeTableModel;
    private JTable gradeTable;

    public AdminDashboard(Person user) {
        this.currentUser = user;
        setTitle("EduTrack LMS — Admin Dashboard");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1100, 700);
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

        JLabel title = new JLabel("EduTrack LMS  |  Admin Portal");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(Color.WHITE);
        bar.add(title, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        right.setOpaque(false);

        JLabel userLbl = new JLabel("👤  " + currentUser.getFullName());
        userLbl.setFont(UITheme.FONT_BODY);
        userLbl.setForeground(new Color(0xBDD5EE));
        right.add(userLbl);

        JButton logoutBtn = UITheme.dangerButton("Logout");
        logoutBtn.setPreferredSize(new Dimension(90, 30));
        logoutBtn.addActionListener(e -> { dispose(); new LoginFrame(); });
        right.add(logoutBtn);

        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    private JPanel buildContent() {
        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(UITheme.BG_MAIN);
        content.setBorder(new EmptyBorder(16, 16, 16, 16));

        // Dashboard stats at top
        content.add(buildStatsPanel(), BorderLayout.NORTH);

        // Tabbed pane
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(UITheme.FONT_SUBTITLE);
        tabbedPane.setBackground(UITheme.BG_MAIN);
        tabbedPane.addTab("👨‍🎓  Students",  buildStudentTab());
        tabbedPane.addTab("👩‍🏫  Lecturers", buildLecturerTab());
        tabbedPane.addTab("📚  Courses",   buildCourseTab());
        tabbedPane.addTab("📊  Grades",    buildGradeTab());

        content.add(tabbedPane, BorderLayout.CENTER);
        return content;
    }

    private JPanel buildStatsPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 4, 12, 0));
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(0, 0, 14, 0));

        panel.add(UITheme.statTile("Total Students",  String.valueOf(DataStore.getStudents().size()),  UITheme.ACCENT));
        panel.add(UITheme.statTile("Total Lecturers", String.valueOf(DataStore.getLecturers().size()), UITheme.PRIMARY_LIGHT));
        panel.add(UITheme.statTile("Total Courses",   String.valueOf(DataStore.getCourses().size()),   UITheme.WARNING));
        panel.add(UITheme.statTile("Total Grades",    String.valueOf(DataStore.getGrades().size()),    UITheme.DANGER));
        return panel;
    }

    // ==================== STUDENT TAB ====================

    private JPanel buildStudentTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(UITheme.BG_MAIN);
        panel.setBorder(new EmptyBorder(12, 0, 0, 0));

        String[] cols = {"ID", "Full Name", "Email", "Program", "Year", "GPA", "Standing", "Courses"};
        studentTableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        studentTable = new JTable(studentTableModel);
        UITheme.styleTable(studentTable);
        refreshStudentTable();

        JScrollPane scroll = new JScrollPane(studentTable);
        scroll.setBorder(UITheme.cardBorder());
        panel.add(scroll, BorderLayout.CENTER);
        panel.add(buildStudentButtons(), BorderLayout.SOUTH);
        return panel;
    }

    private void refreshStudentTable() {
        studentTableModel.setRowCount(0);
        for (Student s : DataStore.getStudents()) {
            studentTableModel.addRow(new Object[]{
                s.getId(), s.getFullName(), s.getEmail(), s.getProgram(),
                s.getEnrollmentYear(), String.format("%.2f", s.getGpa()),
                s.getStanding(), s.getEnrolledCourseIds().size() + " courses"
            });
        }
    }

    private JPanel buildStudentButtons() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        p.setOpaque(false);

        JButton addBtn    = UITheme.primaryButton("➕ Add Student");
        JButton editBtn   = UITheme.secondaryButton("✏️ Edit");
        JButton deleteBtn = UITheme.dangerButton("🗑️ Delete");
        JButton enrollBtn = UITheme.secondaryButton("📋 Enroll Course");

        addBtn.addActionListener(e -> showAddStudentDialog());
        editBtn.addActionListener(e -> showEditStudentDialog());
        deleteBtn.addActionListener(e -> deleteSelectedStudent());
        enrollBtn.addActionListener(e -> showEnrollDialog());

        p.add(addBtn); p.add(editBtn); p.add(deleteBtn); p.add(enrollBtn);
        return p;
    }

    private void showAddStudentDialog() {
        JDialog dialog = new JDialog(this, "Add New Student", true);
        dialog.setSize(420, 400);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new GridBagLayout());
        dialog.getContentPane().setBackground(UITheme.BG_MAIN);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 10, 6, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        JTextField nameField  = UITheme.styledField(20);
        JTextField emailField = UITheme.styledField(20);
        JPasswordField passField = UITheme.styledPasswordField(20);
        JTextField progField  = UITheme.styledField(20);
        JTextField yearField  = UITheme.styledField(20);
        yearField.setText(String.valueOf(java.time.Year.now().getValue()));

        String[][] fields = {{"Full Name", null}, {"Email", null}, {"Password", null},
                             {"Program", null}, {"Enrollment Year", null}};
        JTextField[] inputs = {nameField, emailField, null, progField, yearField};

        for (int i = 0; i < inputs.length; i++) {
            gbc.gridy = i * 2;
            gbc.gridx = 0;
            dialog.add(UITheme.label(fields[i][0] + ":"), gbc);
            gbc.gridy++;
            if (i == 2) dialog.add(passField, gbc);
            else        dialog.add(inputs[i], gbc);
        }

        JButton saveBtn = UITheme.primaryButton("Save Student");
        gbc.gridy = 12; gbc.gridx = 0;
        dialog.add(saveBtn, gbc);

        saveBtn.addActionListener(e -> {
            try {
                String id   = DataStore.generateStudentId();
                String name = nameField.getText().trim();
                String mail = emailField.getText().trim();
                String pass = new String(passField.getPassword()).trim();
                String prog = progField.getText().trim();
                int    year = Integer.parseInt(yearField.getText().trim());

                if (name.isEmpty() || mail.isEmpty() || pass.isEmpty() || prog.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "Please fill all fields.", "Warning", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                DataStore.addStudent(new Student(id, name, mail, pass, prog, year));
                refreshStudentTable();
                refreshStats();
                dialog.dispose();
                JOptionPane.showMessageDialog(this, "Student added successfully! ID: " + id);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Invalid year format.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        dialog.setVisible(true);
    }

    private void showEditStudentDialog() {
        int row = studentTable.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Please select a student to edit."); return; }
        String id = (String) studentTableModel.getValueAt(row, 0);
        Student s = DataStore.getStudentById(id);
        if (s == null) return;

        JDialog dialog = new JDialog(this, "Edit Student", true);
        dialog.setSize(420, 360);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new GridBagLayout());
        dialog.getContentPane().setBackground(UITheme.BG_MAIN);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 10, 6, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        JTextField nameField  = UITheme.styledField(20); nameField.setText(s.getFullName());
        JTextField emailField = UITheme.styledField(20); emailField.setText(s.getEmail());
        JTextField progField  = UITheme.styledField(20); progField.setText(s.getProgram());

        String[][] rows = {{"Full Name", null}, {"Email", null}, {"Program", null}};
        JTextField[] inputs = {nameField, emailField, progField};

        for (int i = 0; i < inputs.length; i++) {
            gbc.gridy = i * 2; gbc.gridx = 0;
            dialog.add(UITheme.label(rows[i][0] + ":"), gbc);
            gbc.gridy++;
            dialog.add(inputs[i], gbc);
        }

        JButton saveBtn = UITheme.primaryButton("Update");
        gbc.gridy = 8;
        dialog.add(saveBtn, gbc);

        saveBtn.addActionListener(e -> {
            s.setFullName(nameField.getText().trim());
            s.setEmail(emailField.getText().trim());
            s.setProgram(progField.getText().trim());
            DataStore.updateStudent(s);
            refreshStudentTable();
            dialog.dispose();
        });

        dialog.setVisible(true);
    }

    private void deleteSelectedStudent() {
        int row = studentTable.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Please select a student."); return; }
        String id   = (String) studentTableModel.getValueAt(row, 0);
        String name = (String) studentTableModel.getValueAt(row, 1);
        int confirm = JOptionPane.showConfirmDialog(this,
            "Delete student: " + name + " (" + id + ")?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            DataStore.removeStudent(id);
            refreshStudentTable();
            refreshStats();
        }
    }

    private void showEnrollDialog() {
        int row = studentTable.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a student first."); return; }
        String studentId = (String) studentTableModel.getValueAt(row, 0);
        Student s = DataStore.getStudentById(studentId);

        List<Course> all = DataStore.getCourses();
        if (all.isEmpty()) { JOptionPane.showMessageDialog(this, "No courses available."); return; }

        String[] options = all.stream().map(c -> c.getCourseId() + " - " + c.getCourseName()).toArray(String[]::new);
        String chosen = (String) JOptionPane.showInputDialog(this, "Select course to enroll " + s.getFullName() + ":",
            "Enroll Student", JOptionPane.PLAIN_MESSAGE, null, options, options[0]);

        if (chosen != null) {
            String cId = chosen.split(" - ")[0];
            if (s.isEnrolledIn(cId)) { JOptionPane.showMessageDialog(this, "Already enrolled."); return; }
            s.enrollInCourse(cId);
            DataStore.getCourseById(cId).addStudent(studentId);
            DataStore.updateStudent(s);
            DataStore.updateCourse(DataStore.getCourseById(cId));
            refreshStudentTable();
            JOptionPane.showMessageDialog(this, "Enrolled successfully!");
        }
    }

    // ==================== LECTURER TAB ====================

    private JPanel buildLecturerTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(UITheme.BG_MAIN);
        panel.setBorder(new EmptyBorder(12, 0, 0, 0));

        String[] cols = {"ID", "Full Name", "Email", "Department", "Specialization", "Courses"};
        lecturerTableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        lecturerTable = new JTable(lecturerTableModel);
        UITheme.styleTable(lecturerTable);
        refreshLecturerTable();

        JScrollPane scroll = new JScrollPane(lecturerTable);
        scroll.setBorder(UITheme.cardBorder());
        panel.add(scroll, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        btnPanel.setOpaque(false);
        JButton addBtn    = UITheme.primaryButton("➕ Add Lecturer");
        JButton deleteBtn = UITheme.dangerButton("🗑️ Delete");
        addBtn.addActionListener(e -> showAddLecturerDialog());
        deleteBtn.addActionListener(e -> deleteSelectedLecturer());
        btnPanel.add(addBtn); btnPanel.add(deleteBtn);
        panel.add(btnPanel, BorderLayout.SOUTH);
        return panel;
    }

    private void refreshLecturerTable() {
        lecturerTableModel.setRowCount(0);
        for (Lecturer l : DataStore.getLecturers()) {
            lecturerTableModel.addRow(new Object[]{
                l.getId(), l.getFullName(), l.getEmail(),
                l.getDepartment(), l.getSpecialization(),
                l.getAssignedCourseIds().size() + " courses"
            });
        }
    }

    private void showAddLecturerDialog() {
        JDialog dialog = new JDialog(this, "Add Lecturer", true);
        dialog.setSize(420, 360);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new GridBagLayout());
        dialog.getContentPane().setBackground(UITheme.BG_MAIN);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 10, 6, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        JTextField nameField  = UITheme.styledField(20);
        JTextField emailField = UITheme.styledField(20);
        JPasswordField passField = UITheme.styledPasswordField(20);
        JTextField deptField  = UITheme.styledField(20);
        JTextField specField  = UITheme.styledField(20);

        String[] labels  = {"Full Name", "Email", "Password", "Department", "Specialization"};
        Component[] comps = {nameField, emailField, passField, deptField, specField};

        for (int i = 0; i < labels.length; i++) {
            gbc.gridy = i * 2; gbc.gridx = 0;
            dialog.add(UITheme.label(labels[i] + ":"), gbc);
            gbc.gridy++;
            dialog.add(comps[i], gbc);
        }

        JButton saveBtn = UITheme.primaryButton("Save");
        gbc.gridy = 12;
        dialog.add(saveBtn, gbc);

        saveBtn.addActionListener(e -> {
            String id   = DataStore.generateLecturerId();
            String name = nameField.getText().trim();
            String mail = emailField.getText().trim();
            String pass = new String(passField.getPassword()).trim();
            String dept = deptField.getText().trim();
            String spec = specField.getText().trim();

            if (name.isEmpty() || mail.isEmpty() || pass.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Fill all fields.", "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }

            DataStore.addLecturer(new Lecturer(id, name, mail, pass, dept, spec));
            refreshLecturerTable();
            refreshStats();
            dialog.dispose();
        });

        dialog.setVisible(true);
    }

    private void deleteSelectedLecturer() {
        int row = lecturerTable.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a lecturer."); return; }
        String id = (String) lecturerTableModel.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "Delete this lecturer?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            DataStore.removeLecturer(id);
            refreshLecturerTable();
            refreshStats();
        }
    }

    // ==================== COURSE TAB ====================

    private JPanel buildCourseTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(UITheme.BG_MAIN);
        panel.setBorder(new EmptyBorder(12, 0, 0, 0));

        String[] cols = {"Course ID", "Course Name", "Description", "Credits", "Lecturer ID", "Enrolled"};
        courseTableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        courseTable = new JTable(courseTableModel);
        UITheme.styleTable(courseTable);
        refreshCourseTable();

        JScrollPane scroll = new JScrollPane(courseTable);
        scroll.setBorder(UITheme.cardBorder());
        panel.add(scroll, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        btnPanel.setOpaque(false);
        JButton addBtn    = UITheme.primaryButton("➕ Add Course");
        JButton deleteBtn = UITheme.dangerButton("🗑️ Delete");
        addBtn.addActionListener(e -> showAddCourseDialog());
        deleteBtn.addActionListener(e -> deleteSelectedCourse());
        btnPanel.add(addBtn); btnPanel.add(deleteBtn);
        panel.add(btnPanel, BorderLayout.SOUTH);
        return panel;
    }

    private void refreshCourseTable() {
        courseTableModel.setRowCount(0);
        for (Course c : DataStore.getCourses()) {
            courseTableModel.addRow(new Object[]{
                c.getCourseId(), c.getCourseName(), c.getDescription(),
                c.getCreditHours(), c.getLecturerId(), c.getEnrollmentCount()
            });
        }
    }

    private void showAddCourseDialog() {
        JDialog dialog = new JDialog(this, "Add Course", true);
        dialog.setSize(420, 380);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new GridBagLayout());
        dialog.getContentPane().setBackground(UITheme.BG_MAIN);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 10, 6, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        JTextField nameField  = UITheme.styledField(20);
        JTextField descField  = UITheme.styledField(20);
        JTextField credField  = UITheme.styledField(5); credField.setText("3");

        List<Lecturer> lects = DataStore.getLecturers();
        String[] lectOptions = lects.stream().map(l -> l.getId() + " - " + l.getFullName()).toArray(String[]::new);
        JComboBox<String> lectBox = new JComboBox<>(lectOptions.length > 0 ? lectOptions : new String[]{"No lecturers"});

        String[] labels = {"Course Name", "Description", "Credit Hours", "Assign Lecturer"};
        Component[] comps = {nameField, descField, credField, lectBox};

        for (int i = 0; i < labels.length; i++) {
            gbc.gridy = i * 2; gbc.gridx = 0;
            dialog.add(UITheme.label(labels[i] + ":"), gbc);
            gbc.gridy++;
            dialog.add(comps[i], gbc);
        }

        JButton saveBtn = UITheme.primaryButton("Save");
        gbc.gridy = 10;
        dialog.add(saveBtn, gbc);

        saveBtn.addActionListener(e -> {
            String cId  = DataStore.generateCourseId();
            String name = nameField.getText().trim();
            String desc = descField.getText().trim();
            int    cred;
            try { cred = Integer.parseInt(credField.getText().trim()); }
            catch (NumberFormatException ex) { JOptionPane.showMessageDialog(dialog, "Invalid credits."); return; }

            String lectId = lectOptions.length > 0
                ? ((String) lectBox.getSelectedItem()).split(" - ")[0] : "";

            if (name.isEmpty()) { JOptionPane.showMessageDialog(dialog, "Course name required."); return; }

            Course c = new Course(cId, name, desc, cred, lectId);
            DataStore.addCourse(c);
            if (!lectId.isEmpty()) {
                Lecturer l = DataStore.getLecturerById(lectId);
                if (l != null) { l.assignCourse(cId); DataStore.updateLecturer(l); }
            }
            refreshCourseTable();
            refreshStats();
            dialog.dispose();
        });

        dialog.setVisible(true);
    }

    private void deleteSelectedCourse() {
        int row = courseTable.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a course."); return; }
        String id = (String) courseTableModel.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "Delete this course?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            DataStore.removeCourse(id);
            refreshCourseTable();
            refreshStats();
        }
    }

    // ==================== GRADE TAB ====================

    private JPanel buildGradeTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(UITheme.BG_MAIN);
        panel.setBorder(new EmptyBorder(12, 0, 0, 0));

        String[] cols = {"Grade ID", "Student ID", "Student Name", "Course ID", "Course Name",
                         "Assignment", "Midterm", "Final", "Total", "Grade"};
        gradeTableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        gradeTable = new JTable(gradeTableModel);
        UITheme.styleTable(gradeTable);
        refreshGradeTable();

        JScrollPane scroll = new JScrollPane(gradeTable);
        scroll.setBorder(UITheme.cardBorder());
        panel.add(scroll, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        btnPanel.setOpaque(false);
        JButton addBtn  = UITheme.primaryButton("➕ Add Grade");
        JButton editBtn = UITheme.secondaryButton("✏️ Edit Grade");
        addBtn.addActionListener(e  -> showAddGradeDialog());
        editBtn.addActionListener(e -> showEditGradeDialog());
        btnPanel.add(addBtn); btnPanel.add(editBtn);
        panel.add(btnPanel, BorderLayout.SOUTH);
        return panel;
    }

    private void refreshGradeTable() {
        gradeTableModel.setRowCount(0);
        for (Grade g : DataStore.getGrades()) {
            Student s  = DataStore.getStudentById(g.getStudentId());
            Course  c  = DataStore.getCourseById(g.getCourseId());
            gradeTableModel.addRow(new Object[]{
                g.getGradeId(), g.getStudentId(),
                s != null ? s.getFullName() : "Unknown",
                g.getCourseId(),
                c != null ? c.getCourseName() : "Unknown",
                g.getAssignment(), g.getMidterm(), g.getFinalExam(),
                String.format("%.1f", g.getTotalScore()), g.getLetterGrade()
            });
        }
    }

    private void showAddGradeDialog() {
        List<Student> studs = DataStore.getStudents();
        List<Course>  cours = DataStore.getCourses();
        if (studs.isEmpty() || cours.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Need students and courses first.");
            return;
        }

        JDialog dialog = new JDialog(this, "Add Grade", true);
        dialog.setSize(420, 420);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new GridBagLayout());
        dialog.getContentPane().setBackground(UITheme.BG_MAIN);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 10, 6, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        String[] sOpts = studs.stream().map(s -> s.getId() + " - " + s.getFullName()).toArray(String[]::new);
        String[] cOpts = cours.stream().map(c -> c.getCourseId() + " - " + c.getCourseName()).toArray(String[]::new);

        JComboBox<String> studBox = new JComboBox<>(sOpts);
        JComboBox<String> courBox = new JComboBox<>(cOpts);
        JTextField assignField = UITheme.styledField(8); assignField.setToolTipText("Out of 30");
        JTextField midField    = UITheme.styledField(8); midField.setToolTipText("Out of 30");
        JTextField finalField  = UITheme.styledField(8); finalField.setToolTipText("Out of 40");

        String[] labels = {"Student", "Course", "Assignment (max 30)", "Midterm (max 30)", "Final Exam (max 40)"};
        Component[] comps = {studBox, courBox, assignField, midField, finalField};

        for (int i = 0; i < labels.length; i++) {
            gbc.gridy = i * 2; dialog.add(UITheme.label(labels[i] + ":"), gbc);
            gbc.gridy++; dialog.add(comps[i], gbc);
        }

        JButton saveBtn = UITheme.primaryButton("Save Grade");
        gbc.gridy = 12;
        dialog.add(saveBtn, gbc);

        saveBtn.addActionListener(e -> {
            try {
                String sId = ((String) studBox.getSelectedItem()).split(" - ")[0];
                String cId = ((String) courBox.getSelectedItem()).split(" - ")[0];
                double a   = Double.parseDouble(assignField.getText().trim());
                double m   = Double.parseDouble(midField.getText().trim());
                double f   = Double.parseDouble(finalField.getText().trim());

                if (a > 30 || m > 30 || f > 40) {
                    JOptionPane.showMessageDialog(dialog, "Scores exceed maximum allowed values."); return;
                }

                Grade g = new Grade(DataStore.generateGradeId(), sId, cId, a, m, f);
                DataStore.addGrade(g);
                DataStore.recalculateGpa(sId);
                refreshGradeTable();
                refreshStudentTable();
                refreshStats();
                dialog.dispose();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Invalid score values.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        dialog.setVisible(true);
    }

    private void showEditGradeDialog() {
        int row = gradeTable.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a grade to edit."); return; }
        String gradeId = (String) gradeTableModel.getValueAt(row, 0);
        Grade g = DataStore.getGrades().stream().filter(x -> x.getGradeId().equals(gradeId)).findFirst().orElse(null);
        if (g == null) return;

        JDialog dialog = new JDialog(this, "Edit Grade", true);
        dialog.setSize(360, 300);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new GridBagLayout());
        dialog.getContentPane().setBackground(UITheme.BG_MAIN);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 10, 6, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        JTextField aField = UITheme.styledField(8); aField.setText(String.valueOf(g.getAssignment()));
        JTextField mField = UITheme.styledField(8); mField.setText(String.valueOf(g.getMidterm()));
        JTextField fField = UITheme.styledField(8); fField.setText(String.valueOf(g.getFinalExam()));

        String[] labels = {"Assignment (max 30)", "Midterm (max 30)", "Final Exam (max 40)"};
        JTextField[] fields = {aField, mField, fField};
        for (int i = 0; i < labels.length; i++) {
            gbc.gridy = i * 2; dialog.add(UITheme.label(labels[i] + ":"), gbc);
            gbc.gridy++; dialog.add(fields[i], gbc);
        }

        JButton saveBtn = UITheme.primaryButton("Update");
        gbc.gridy = 8;
        dialog.add(saveBtn, gbc);

        saveBtn.addActionListener(e -> {
            try {
                double a = Double.parseDouble(aField.getText().trim());
                double m = Double.parseDouble(mField.getText().trim());
                double f = Double.parseDouble(fField.getText().trim());
                g.setAssignment(a); g.setMidterm(m); g.setFinalExam(f);
                DataStore.updateGrade(g);
                DataStore.recalculateGpa(g.getStudentId());
                refreshGradeTable();
                refreshStudentTable();
                dialog.dispose();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Invalid scores.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        dialog.setVisible(true);
    }

    // ==================== HELPERS ====================

    private void refreshStats() {
        // Rebuild the stats panel
        Container c = getContentPane();
        if (c instanceof JPanel) {
            Component[] comps = ((JPanel) c).getComponents();
            for (Component comp : comps) {
                if (comp instanceof JPanel) {
                    ((JPanel) comp).revalidate();
                    ((JPanel) comp).repaint();
                }
            }
        }
        repaint();
    }
}
