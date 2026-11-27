package smartstay.ui;

import smartstay.model._2703095_Guest;
import smartstay.service._2703095_HotelSystem;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.Insets;

// The first window: guests log in with their NIC/passport, admins with a username and password.
public class _2703095_LoginWindow extends JFrame {

    private static final int MAX_ADMIN_ATTEMPTS = 3;

    private final _2703095_HotelSystem hotel;
    private final JTabbedPane tabs = new JTabbedPane();
    private final JTextField guestIdField = new JTextField();
    private final JTextField usernameField = new JTextField();
    private final JPasswordField passwordField = new JPasswordField();
    private int failedAdminAttempts = 0;

    public _2703095_LoginWindow(_2703095_HotelSystem hotel) {
    this.hotel = hotel;

        setTitle("SmartStay - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 650);                          
        setMinimumSize(new Dimension(520, 520));     
        setLocationRelativeTo(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH);     // opens at full screen

        tabs.setFont(_2703095_UiHelper.HEADING_FONT);
        tabs.addTab("Guest", createGuestPanel());
        tabs.addTab("Administrator", createAdminPanel());

        
        JPanel card = new JPanel(new BorderLayout());
        card.setPreferredSize(new Dimension(700, 430));
        card.setBorder(BorderFactory.createLineBorder(_2703095_UiHelper.ACCENT, 2));
        card.add(createHeader(), BorderLayout.NORTH);
        card.add(tabs, BorderLayout.CENTER);

       
        _2703095_BackgroundPanel sidePicture = new _2703095_BackgroundPanel("images/login-side.jpg");
        sidePicture.setPreferredSize(new Dimension(260, 0));   
        card.add(sidePicture, BorderLayout.EAST);

        
        _2703095_BackgroundPanel background = new _2703095_BackgroundPanel("images/login-background.jpg");
        
         
        GridBagConstraints position = new GridBagConstraints();
        position.weightx = 1.0;                          
        position.weighty = 1.0;                          
        position.anchor = GridBagConstraints.WEST;       // stick to the left edge
        position.insets = new Insets(0, 70, 90, 0);      
        background.add(card, position);
        setContentPane(background);
    }

    // ---------- Building the screen ----------

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(_2703095_UiHelper.PRIMARY);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 3, 0, _2703095_UiHelper.ACCENT),   
                BorderFactory.createEmptyBorder(18, 24, 18, 24)));

        JLabel title = new JLabel("SmartStay Hotels");
        title.setFont(_2703095_UiHelper.TITLE_FONT);
        title.setForeground(_2703095_UiHelper.TEXT_DARK);

        JLabel subtitle = new JLabel("Hotel Booking System");
        subtitle.setFont(_2703095_UiHelper.BODY_FONT);
        subtitle.setForeground(_2703095_UiHelper.TEXT_MUTED);

        header.add(title, BorderLayout.NORTH);
        header.add(subtitle, BorderLayout.SOUTH);
        return header;
    }

    private JPanel createGuestPanel() {
        JPanel panel = createFormPanel();

        JButton loginButton = _2703095_UiHelper.createButton("Login");
        loginButton.addActionListener(e -> guestLogin());
        guestIdField.addActionListener(e -> guestLogin());   // Enter key also logs in

        JButton registerButton = _2703095_UiHelper.createButton("Register as a new guest");
        registerButton.addActionListener(e -> openRegisterDialog());

        panel.add(labelled("NIC / Passport number", guestIdField));
        panel.add(Box.createVerticalStrut(16));
        panel.add(left(loginButton));
        panel.add(Box.createVerticalStrut(28));
        panel.add(left(new JLabel("New to SmartStay?")));
        panel.add(Box.createVerticalStrut(8));
        panel.add(left(registerButton));
        return panel;
    }

    private JPanel createAdminPanel() {
        JPanel panel = createFormPanel();

        JButton loginButton = _2703095_UiHelper.createButton("Login as administrator");
        loginButton.addActionListener(e -> adminLogin());
        passwordField.addActionListener(e -> adminLogin());   // Enter key also logs in

        panel.add(labelled("Username", usernameField));
        panel.add(Box.createVerticalStrut(10));
        panel.add(labelled("Password", passwordField));
        panel.add(Box.createVerticalStrut(16));
        panel.add(left(loginButton));
        return panel;
    }

    
    private JPanel createFormPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(_2703095_UiHelper.BACKGROUND);
        panel.setBorder(BorderFactory.createEmptyBorder(24, 30, 20, 30));
        return panel;
    }

    
    private JPanel labelled(String labelText, JComponent field) {
        JLabel label = new JLabel(labelText);
        label.setFont(_2703095_UiHelper.BODY_FONT);

        field.setFont(_2703095_UiHelper.BODY_FONT);
        field.setPreferredSize(new Dimension(300, 32));

        JPanel row = new JPanel(new BorderLayout(0, 4));
        row.setOpaque(false);
        row.add(label, BorderLayout.NORTH);
        row.add(field, BorderLayout.CENTER);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 62));
        return left(row);
    }

    
    private <T extends JComponent> T left(T component) {
        component.setAlignmentX(LEFT_ALIGNMENT);
        return component;
    }

    // ---------- Login actions ----------

    private void guestLogin() {
        _2703095_Guest guest = hotel.loginGuest(guestIdField.getText());
        if (guest == null) {
            _2703095_UiHelper.showError(this, "No guest found with that NIC/Passport.\nPlease register first.");
            return;
        }
        guestIdField.setText("");
        openGuestWindow(guest);
    }

    private void adminLogin() {
        String password = new String(passwordField.getPassword());

        if (hotel.loginAdmin(usernameField.getText().trim(), password)) {
            failedAdminAttempts = 0;
            usernameField.setText("");
            passwordField.setText("");
            openAdminWindow();
            return;
        }

        failedAdminAttempts++;
        passwordField.setText("");
        if (failedAdminAttempts >= MAX_ADMIN_ATTEMPTS) {
            failedAdminAttempts = 0;
            usernameField.setText("");
            tabs.setSelectedIndex(0);   // back to the guest tab
            _2703095_UiHelper.showError(this, "Too many failed attempts. Returning to the guest login.");
        } else {
            _2703095_UiHelper.showError(this, "Invalid username or password. Attempts left: "
                    + (MAX_ADMIN_ATTEMPTS - failedAdminAttempts));
        }
    }

    

    private void openRegisterDialog() {
        _2703095_RegisterDialog dialog = new _2703095_RegisterDialog(this, hotel);
        dialog.setVisible(true);   // waits here until the dialog is closed

        
        if (dialog.getRegisteredId() != null) {
            guestIdField.setText(dialog.getRegisteredId());
            guestIdField.requestFocusInWindow();
        }
    }

    private void openGuestWindow(_2703095_Guest guest) {
        setVisible(false);  // hide the login window while the guest works
        new _2703095_GuestWindow(hotel, guest, this).setVisible(true);
    }

    private void openAdminWindow() {
        setVisible(false);  // hide the login window while the admin works
        new _2703095_AdminWindow(hotel, this).setVisible(true);
    }
}
