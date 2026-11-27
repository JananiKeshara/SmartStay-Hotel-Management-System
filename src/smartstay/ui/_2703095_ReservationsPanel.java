package smartstay.ui;

import smartstay.exception._2703095_InvalidInputException;
import smartstay.model._2703095_Guest;
import smartstay.model._2703095_Reservation;
import smartstay.service._2703095_HotelSystem;
import smartstay.util._2703095_SortUtil;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import smartstay.model._2703095_Invoice;
import javax.swing.SwingUtilities;


public class _2703095_ReservationsPanel extends JPanel {

    private static final String BY_ID = "Booking ID";
    private static final String BY_NAME = "Guest name";
    private static final String BY_DATE = "Check-in date";

    private final _2703095_HotelSystem hotel;
    private final _2703095_Guest guest;

    private final JComboBox<String> modeBox = new JComboBox<>(new String[] {BY_ID, BY_NAME, BY_DATE});
    private final JTextField queryField = new JTextField(18);
    private final JLabel hintLabel = new JLabel();
    private final DefaultTableModel tableModel = _2703095_UiHelper.createReadOnlyModel(
            "Booking ID", "Room", "Room Type", "Check-in", "Check-out", "Nights", "Guests", "Status");
    private final JTable table = new JTable(tableModel);
    private final JLabel resultLabel = new JLabel();

    private List<_2703095_Reservation> shown = new ArrayList<>();   // the reservations currently in the table

    public _2703095_ReservationsPanel(_2703095_HotelSystem hotel, _2703095_Guest guest) {
        this.hotel = hotel;
        this.guest = guest;

        setLayout(new BorderLayout(0, 10));
        setBackground(_2703095_UiHelper.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(16, 24, 12, 24));

        add(createSearchPanel(), BorderLayout.NORTH);
        add(createTablePanel(), BorderLayout.CENTER);
        add(createButtonPanel(), BorderLayout.SOUTH);

        updateHint();
        showAll();
    }

    // ---------- Building the screen ----------

    private JPanel createSearchPanel() {
        modeBox.setFont(_2703095_UiHelper.BODY_FONT);
        modeBox.addActionListener(e -> updateHint());

        queryField.setFont(_2703095_UiHelper.BODY_FONT);
        queryField.addActionListener(e -> search());   // Enter also searches

        JButton searchButton = _2703095_UiHelper.createButton("Search");
        searchButton.addActionListener(e -> search());

        JButton showAllButton = _2703095_UiHelper.createButton("Show All My Reservations");
        showAllButton.addActionListener(e -> {
            queryField.setText("");
            showAll();
        });

        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        bar.setOpaque(false);
        bar.add(label("Search by:"));
        bar.add(modeBox);
        bar.add(queryField);
        bar.add(searchButton);
        bar.add(showAllButton);

        hintLabel.setFont(_2703095_UiHelper.BODY_FONT);
        hintLabel.setForeground(_2703095_UiHelper.TEXT_MUTED);
        hintLabel.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 0));

        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.add(bar, BorderLayout.NORTH);
        panel.add(hintLabel, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createTablePanel() {
        resultLabel.setFont(_2703095_UiHelper.HEADING_FONT);
        resultLabel.setForeground(_2703095_UiHelper.TEXT_DARK);

        _2703095_UiHelper.styleTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setOpaque(false);
        panel.add(resultLabel, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createButtonPanel() {
        JButton invoiceButton = _2703095_UiHelper.createButton("View Invoice");
        invoiceButton.addActionListener(e -> viewInvoice());

        JButton cancelButton = _2703095_UiHelper.createDangerButton("Cancel Selected Reservation");
        cancelButton.addActionListener(e -> cancelSelected());

        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        panel.setOpaque(false);
        panel.add(invoiceButton);
        panel.add(cancelButton);
        return panel;
    }

    private JLabel label(String text) {
        JLabel label = new JLabel(text);
        label.setFont(_2703095_UiHelper.BODY_FONT);
        return label;
    }

    
    private void updateHint() {
        String mode = (String) modeBox.getSelectedItem();
        if (BY_ID.equals(mode)) {
            hintLabel.setText("Enter a booking ID, for example BK0001.");
        } else if (BY_NAME.equals(mode)) {
            hintLabel.setText("Enter all or part of the guest's name. Capital letters do not matter.");
        } else {
            hintLabel.setText("Enter a check-in date as yyyy-MM-dd, for example 2026-12-01.");
        }
    }

    // ---------- Showing and searching ----------

    
    public void showAll() {
        List<_2703095_Reservation> own = _2703095_SortUtil.sortByCheckIn(hotel.getReservationsForGuest(guest));
        display(own, own.isEmpty()
                ? "You have no reservations yet."
                : "Showing all " + own.size() + " of your reservation(s), earliest check-in first.");
    }

    private void search() {
        String text = queryField.getText().trim();
        if (text.isEmpty()) {
            _2703095_UiHelper.showInfo(this, "Please type something to search for, or click Show All.");
            return;
        }

        String mode = (String) modeBox.getSelectedItem();
        try {
            List<_2703095_Reservation> found;
            if (BY_ID.equals(mode)) {
                found = new ArrayList<>();
                _2703095_Reservation reservation = hotel.findReservationById(text);   // binary search
                if (reservation != null && ownedByGuest(reservation)) {
                    found.add(reservation);
                }
            } else if (BY_NAME.equals(mode)) {
                found = onlyMine(hotel.searchReservationsByName(text));
            } else {
                LocalDate date = _2703095_UiHelper.parseDate(text);
                found = onlyMine(hotel.getReservationsByCheckIn(date));
            }

            found = _2703095_SortUtil.sortByCheckIn(found);
            display(found, found.isEmpty()
                    ? "No reservations found."
                    : found.size() + " reservation(s) found.");
        } catch (_2703095_InvalidInputException e) {
            _2703095_UiHelper.showError(this, e.getMessage());
        }
    }

    private void display(List<_2703095_Reservation> list, String message) {
        shown = list;
        tableModel.setRowCount(0);
        for (_2703095_Reservation r : list) {
            tableModel.addRow(new Object[] {
                r.getBookingId(),
                r.getRoom().getRoomId(),
                r.getRoom().getRoomType(),
                r.getCheckInDate(),
                r.getCheckOutDate(),
                r.getNights(),
                r.getNumberOfGuests(),
                r.isCancelled() ? "Cancelled" : "Confirmed"
            });
        }
        resultLabel.setText(message);
    }

        // ---------- Invoice ----------

    private void viewInvoice() {
        int row = table.getSelectedRow();
        if (row < 0) {
            _2703095_UiHelper.showInfo(this, "Please select a reservation in the table first.");
            return;
        }

        try {
            // (BillCalculator)
            _2703095_Invoice invoice = hotel.generateInvoice(shown.get(row));
            new _2703095_InvoiceDialog(SwingUtilities.getWindowAncestor(this), invoice).setVisible(true);
        } catch (_2703095_InvalidInputException e) {
            _2703095_UiHelper.showError(this, e.getMessage());   // for example: a cancelled reservation cannot be invoiced
        }
    }

    // ---------- Cancelling ----------

    private void cancelSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            _2703095_UiHelper.showInfo(this, "Please select a reservation in the table first.");
            return;
        }

        _2703095_Reservation reservation = shown.get(row);
        if (reservation.isCancelled()) {
            _2703095_UiHelper.showInfo(this, "Reservation " + reservation.getBookingId() + " is already cancelled.");
            return;
        }

        boolean confirmed = _2703095_UiHelper.confirm(this, "Cancel booking " + reservation.getBookingId()
                + " for room " + reservation.getRoom().getRoomId() + "?\n\n"
                + "Check-in: " + reservation.getCheckInDate() + "\n"
                + "Your booking advance of LKR " + String.format("%,.2f", _2703095_Reservation.BOOKING_ADVANCE)
                + " will be refunded.\n\n"
                + "Reservations cannot be cancelled within 24 hours of check-in.");
        if (!confirmed) {
            return;
        }

        try {
            // The 24-hour rule is checked in the service layer
            double refund = hotel.cancelReservation(reservation);
            display(shown, "Reservation " + reservation.getBookingId() + " was cancelled.");
            _2703095_UiHelper.showInfo(this, "Reservation " + reservation.getBookingId() + " has been cancelled.\n"
                    + "Booking advance refunded: LKR " + String.format("%,.2f", refund));
        } catch (_2703095_InvalidInputException e) {
            _2703095_UiHelper.showError(this, e.getMessage());
        }
    }

    // ---------- Privacy helpers: a guest only sees their own reservations ----------

    private boolean ownedByGuest(_2703095_Reservation reservation) {
        return reservation.getGuest().getIdNumber().equals(guest.getIdNumber());
    }

    private List<_2703095_Reservation> onlyMine(List<_2703095_Reservation> reservations) {
        List<_2703095_Reservation> own = new ArrayList<>();
        for (_2703095_Reservation r : reservations) {
            if (ownedByGuest(r)) {
                own.add(r);
            }
        }
        return own;
    }
}
