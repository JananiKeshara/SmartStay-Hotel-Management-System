package smartstay.ui;

import smartstay.model._2703095_Invoice;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FlowLayout;
import java.awt.Window;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

// A pop-up window that shows one invoice and lets the guest save it as a text file.
public class _2703095_InvoiceDialog extends JDialog {

    private final _2703095_Invoice invoice;

    public _2703095_InvoiceDialog(Window owner, _2703095_Invoice invoice) {
        super(owner, "Invoice - " + invoice.getReservation().getBookingId(),
                ModalityType.APPLICATION_MODAL);
        this.invoice = invoice;

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        add(createHeader(), BorderLayout.NORTH);
        add(createInvoicePanel(), BorderLayout.CENTER);
        add(createButtonPanel(), BorderLayout.SOUTH);

        setSize(700, 760);
        setMinimumSize(new Dimension(640, 500));
        setLocationRelativeTo(owner);
    }

    // ---------- Building the screen ----------

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(_2703095_UiHelper.PRIMARY);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 3, 0, _2703095_UiHelper.ACCENT),   
                BorderFactory.createEmptyBorder(12, 24, 12, 24)));

        JLabel title = new JLabel("Your Invoice");
        title.setFont(_2703095_UiHelper.TITLE_FONT);
        title.setForeground(_2703095_UiHelper.TEXT_DARK);

        JLabel subtitle = new JLabel("Booking " + invoice.getReservation().getBookingId());
        subtitle.setFont(_2703095_UiHelper.BODY_FONT);
        subtitle.setForeground(_2703095_UiHelper.TEXT_MUTED);

        header.add(title, BorderLayout.NORTH);
        header.add(subtitle, BorderLayout.SOUTH);
        return header;
    }

    private JScrollPane createInvoicePanel() {
       
        JTextArea text = new JTextArea(invoice.toString());
        text.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
        text.setEditable(false);
        text.setBackground(Color.WHITE);
        text.setForeground(_2703095_UiHelper.TEXT_DARK);
        text.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        text.setCaretPosition(0);   // start at the top of the invoice

        JScrollPane scroll = new JScrollPane(text);
        scroll.setBorder(BorderFactory.createEmptyBorder(14, 20, 6, 20));
        scroll.getViewport().setBackground(_2703095_UiHelper.BACKGROUND);
        return scroll;
    }

    private JPanel createButtonPanel() {
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        buttons.setBackground(_2703095_UiHelper.BACKGROUND);
        buttons.setBorder(BorderFactory.createEmptyBorder(0, 14, 6, 14));

        JButton saveButton = _2703095_UiHelper.createButton("Save as Text File");
        saveButton.addActionListener(e -> saveToFile());

        JButton closeButton = _2703095_UiHelper.createButton("Close");
        closeButton.addActionListener(e -> dispose());

        buttons.add(saveButton);
        buttons.add(closeButton);
        return buttons;
    }

    // ---------- Save action ----------

    private void saveToFile() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Save invoice");
        chooser.setSelectedFile(new File("invoice-"
                + invoice.getReservation().getBookingId() + ".txt"));

        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;   // the guest cancelled the chooser
        }

        try {
            Files.writeString(chooser.getSelectedFile().toPath(), invoice.toString());
            _2703095_UiHelper.showInfo(this, "Invoice saved to:\n" + chooser.getSelectedFile().getAbsolutePath());
        } catch (IOException e) {
            _2703095_UiHelper.showError(this, "Could not save the invoice: " + e.getMessage());
        }
    }
}