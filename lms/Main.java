package lms;

import lms.util.DataStore;
import lms.gui.LoginFrame;

import javax.swing.*;

/**
 * Main — entry point for EduTrack Learning Management System.
 *
 * SDG 4: QUALITY EDUCATION
 * This application supports equitable access to quality education by providing
 * a structured platform for managing students, lecturers, courses, and grades.
 *
 * OOP Concepts demonstrated:
 *  - Abstraction    : Person (abstract class), Gradable (interface)
 *  - Encapsulation  : All model classes use private fields + getters/setters
 *  - Inheritance    : Student, Lecturer, Admin extend Person
 *  - Polymorphism   : authenticate() returns Person reference; getRole() overridden
 *  - Collections    : ArrayList (DataStore), HashMap (lookup maps)
 *  - File I/O       : FileManager reads/writes .txt persistence files
 */
public class Main {

    public static void main(String[] args) {
        // Initialise data (load from files or seed defaults)
        DataStore.initialize();

        // Launch GUI on the Event Dispatch Thread (Swing best practice)
        SwingUtilities.invokeLater(() -> {
            try {
                // Use system look and feel for a native appearance
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}
            new LoginFrame();
        });
    }
}
