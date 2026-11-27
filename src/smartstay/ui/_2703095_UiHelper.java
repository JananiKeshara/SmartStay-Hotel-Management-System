package smartstay.ui;

import smartstay.exception._2703095_InvalidInputException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Font;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

// Shared look and feel, pop-up messages and input helpers for every window. 
public final class _2703095_UiHelper {

    // ---- Colours and fonts used by every screen ----
    public static final Color PRIMARY = new Color(0xE3E3E3);      // dark white (soft off-white)
    public static final Color ACCENT = new Color(0xC9A24D);       // gold
    public static final Color BACKGROUND = new Color(0xF4F6F9);   // light grey
    public static final Color DANGER = new Color(0xB3261E);       // red
    public static final Color TEXT_DARK = new Color(0x2B2B2B);    // text on light colours
    public static final Color TEXT_MUTED = new Color(0x5A5A5A);   // softer text for subtitles

    public static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font HEADING_FONT = new Font("Segoe UI", Font.BOLD, 15);
    public static final Font BODY_FONT = new Font("Segoe UI", Font.PLAIN, 14);

    private _2703095_UiHelper() { }   // utility class

    // A standard button: off-white with a gold border. 
    public static JButton createButton(String text) {
        return buildButton(text, PRIMARY, ACCENT);
    }

    // A Red button for risky actions such as remove or cancel. 
    public static JButton createDangerButton(String text) {
        JButton button = buildButton(text, DANGER, DANGER.darker());
        button.setForeground(Color.WHITE);   // dark text would be hard to read on red
        return button;
    }

    private static JButton buildButton(String text, Color background, Color borderColour) {
        JButton button = new JButton(text);
        button.setFont(HEADING_FONT);
        button.setBackground(background);
        button.setForeground(TEXT_DARK);
        button.setOpaque(true);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderColour, 1),
                BorderFactory.createEmptyBorder(8, 18, 8, 18)));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    
    public static JLabel createTitle(String text) {
        JLabel label = new JLabel(text);
        label.setFont(TITLE_FONT);
        label.setForeground(TEXT_DARK);
        return label;
    }

    
    public static DefaultTableModel createReadOnlyModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    
    public static void styleTable(JTable table) {
        table.setFont(BODY_FONT);
        table.setRowHeight(26);
        table.setSelectionBackground(ACCENT);
        table.setSelectionForeground(Color.BLACK);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setFont(HEADING_FONT);
        table.getTableHeader().setBackground(PRIMARY);
        table.getTableHeader().setForeground(TEXT_DARK);
        table.getTableHeader().setReorderingAllowed(false);
    }

    // ---- Pop-up messages ----

    public static void showError(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void showInfo(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "SmartStay", JOptionPane.INFORMATION_MESSAGE);
    }

    // Asks a yes/no question. Returns true if the user clicks Yes. 
    public static boolean confirm(Component parent, String message) {
        int answer = JOptionPane.showConfirmDialog(parent, message, "Please confirm",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        return answer == JOptionPane.YES_OPTION;
    }

    // ---- Input helpers ----

    // Reads a date typed as yyyy-MM-dd. Shows an error with a clear message if the format is wrong. 
    public static LocalDate parseDate(String text) throws _2703095_InvalidInputException {
        try {
            return LocalDate.parse(text == null ? "" : text.trim());
        } catch (DateTimeParseException e) {
            throw new _2703095_InvalidInputException("Enter the date as yyyy-MM-dd, for example 2026-12-01.");
        }
    }

    // Reads a whole number. Shows an error with a clear message if it is not one. 
    public static int parsePositiveInt(String text, String fieldName) throws _2703095_InvalidInputException {
        try {
            int value = Integer.parseInt(text == null ? "" : text.trim());
            if (value < 1) {
                throw new _2703095_InvalidInputException(fieldName + " must be 1 or more.");
            }
            return value;
        } catch (NumberFormatException e) {
            throw new _2703095_InvalidInputException(fieldName + " must be a whole number.");
        }
    }
}