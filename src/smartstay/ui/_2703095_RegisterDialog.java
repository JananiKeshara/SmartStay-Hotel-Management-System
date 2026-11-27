package smartstay.ui;

import smartstay.exception._2703095_InvalidInputException;
import smartstay.model._2703095_Guest;
import smartstay.service._2703095_HotelSystem;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;

// A pop-up form where a new guest enters their details and registers.
public class _2703095_RegisterDialog extends JDialog {

    private final _2703095_HotelSystem hotel;
    private final JTextField idField = new JTextField();
    private final JTextField nameField = new JTextField();
    private final JTextField contactField = new JTextField();
    private final JTextField emailField = new JTextField();
    private String registeredId = null;   // stays null if the guest closes the dialog without registering

    public _2703095_RegisterDialog(Frame owner, _2703095_HotelSystem hotel) {
        super(owner, "Register as a new guest", true);   // true = blocks the login window until closed
        this.hotel = hotel;

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setResizable(false);
        setLayout(new BorderLayout());

        add(createHeader(), BorderLayout.NORTH);
        add(createFormPanel(), BorderLayout.CENTER);
        add(createButtonPanel(), BorderLayout.SOUTH);

        pack();                           // size the dialog to fit its contents
        setLocationRelativeTo(owner);     // centre it over the login window
    }

    // The NIC/passport of the guest who registered, or null if nobody registered.
    public String getRegisteredId() {
        return registeredId;
    }

    // ---------- Building the screen ----------

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(_2703095_UiHelper.PRIMARY);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 3, 0, _2703095_UiHelper.ACCENT),   
                BorderFactory.createEmptyBorder(14, 24, 14, 24)));

        JLabel title = new JLabel("Guest Registration");
        title.setFont(_2703095_UiHelper.TITLE_FONT);
        title.setForeground(_2703095_UiHelper.TEXT_DARK);

        JLabel subtitle = new JLabel("Please fill in all four fields");
        subtitle.setFont(_2703095_UiHelper.BODY_FONT);
        subtitle.setForeground(_2703095_UiHelper.TEXT_MUTED);

        header.add(title, BorderLayout.NORTH);
        header.add(subtitle, BorderLayout.SOUTH);
        return header;
    }

    private JPanel createFormPanel() {
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(_2703095_UiHelper.BACKGROUND);
        form.setBorder(BorderFactory.createEmptyBorder(20, 30, 10, 30));

        form.add(labelled("NIC / Passport number", idField));
        form.add(Box.createVerticalStrut(10));
        form.add(labelled("Full name", nameField));
        form.add(Box.createVerticalStrut(10));
        form.add(labelled("Contact number", contactField));
        form.add(Box.createVerticalStrut(10));
        form.add(labelled("Email address", emailField));
        form.add(Box.createVerticalStrut(12));

        JLabel hint = new JLabel("<html>NIC: 9 digits + V/X, or 12 digits.<br>"
                + "Passport: a letter followed by 5-8 letters or digits.</html>");
        hint.setFont(_2703095_UiHelper.BODY_FONT);
        hint.setForeground(_2703095_UiHelper.TEXT_MUTED);
        form.add(left(hint));

        emailField.addActionListener(e -> register());   // Enter in the last field also registers
        return form;
    }

    private JPanel createButtonPanel() {
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        buttons.setBackground(_2703095_UiHelper.BACKGROUND);
        buttons.setBorder(BorderFactory.createEmptyBorder(0, 20, 8, 20));

        JButton cancelButton = _2703095_UiHelper.createButton("Cancel");
        cancelButton.addActionListener(e -> dispose());

        JButton registerButton = _2703095_UiHelper.createButton("Register");
        registerButton.addActionListener(e -> register());

        buttons.add(cancelButton);
        buttons.add(registerButton);
        return buttons;
    }

    
    private JPanel labelled(String labelText, JComponent field) {
        JLabel label = new JLabel(labelText);
        label.setFont(_2703095_UiHelper.BODY_FONT);

        field.setFont(_2703095_UiHelper.BODY_FONT);
        field.setPreferredSize(new Dimension(340, 32));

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

    // ---------- Register action ----------

    private void register() {
        try {
            
            _2703095_Guest guest = hotel.registerGuest(idField.getText(), nameField.getText(),
                    contactField.getText(), emailField.getText());
            registeredId = guest.getIdNumber();
            _2703095_UiHelper.showInfo(this, "Registration successful!\n"
                    + "You can now log in with your NIC/Passport: " + registeredId);
            dispose();
        } catch (_2703095_InvalidInputException e) {
            _2703095_UiHelper.showError(this, e.getMessage());   
        }
    }
}
