package smartstay.ui;

import smartstay.exception._2703095_InvalidInputException;
import smartstay.model._2703095_Guest;
import smartstay.model._2703095_Reservation;
import smartstay.model._2703095_Room;
import smartstay.model._2703095_RoomType;
import smartstay.service._2703095_HotelSystem;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// The guest's window: search available rooms, make reservations 
public class _2703095_GuestWindow extends JFrame {

    private static final String ANY_TYPE = "Any type";

    private final _2703095_HotelSystem hotel;
    private final _2703095_Guest guest;

    private final JComboBox<String> typeBox = new JComboBox<>();
    private final JTextField checkInField = new JTextField(10);
    private final JTextField checkOutField = new JTextField(10);
    private final JTextField guestsField = new JTextField("2", 4);

    private final DefaultTableModel tableModel = _2703095_UiHelper.createReadOnlyModel(
            "Room ID", "Room Type", "Bed Type", "Daily Rate", "Capacity",
            "Extra Guest (per night)", "Breakfast", "Tax");
    private final JTable table = new JTable(tableModel);
    private final JLabel resultLabel = new JLabel("Choose your dates and click Search.");

    private List<_2703095_Room> results = new ArrayList<>();   // the rooms currently shown in the table

    public _2703095_GuestWindow(_2703095_HotelSystem hotel, _2703095_Guest guest, _2703095_LoginWindow loginWindow) {
        this.hotel = hotel;
        this.guest = guest;

        setTitle("SmartStay - Guest");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(1100, 650);                          
        setMinimumSize(new Dimension(850, 500));
        setLocationRelativeTo(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH);     
        setLayout(new BorderLayout());
        getContentPane().setBackground(_2703095_UiHelper.BACKGROUND);

        add(createHeader(), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(_2703095_UiHelper.HEADING_FONT);
        tabs.addTab("Find & Book a Room", createBookingPanel());
        _2703095_ReservationsPanel reservationsPanel = new _2703095_ReservationsPanel(hotel, guest);
        tabs.addTab("My Reservations", reservationsPanel);
        add(tabs, BorderLayout.CENTER);

        
        tabs.addChangeListener(e -> {
            if (tabs.getSelectedComponent() == reservationsPanel) {
                reservationsPanel.showAll();
            }
        });

        
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                loginWindow.setVisible(true);
            }
        });
    }

    // ---------- Building the screen ----------

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(_2703095_UiHelper.PRIMARY);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 3, 0, _2703095_UiHelper.ACCENT),   
                BorderFactory.createEmptyBorder(14, 24, 14, 24)));

        JLabel subtitle = new JLabel("NIC/Passport: " + guest.getIdNumber());
        subtitle.setFont(_2703095_UiHelper.BODY_FONT);
        subtitle.setForeground(_2703095_UiHelper.TEXT_MUTED);

        JPanel titles = new JPanel(new BorderLayout());
        titles.setOpaque(false);
        titles.add(_2703095_UiHelper.createTitle("Welcome, " + guest.getFullName()), BorderLayout.NORTH);
        titles.add(subtitle, BorderLayout.SOUTH);

        JButton logoutButton = _2703095_UiHelper.createButton("Logout");
        logoutButton.addActionListener(e -> dispose());

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 8));
        right.setOpaque(false);
        right.add(logoutButton);

        header.add(titles, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);
        return header;
    }

    private JPanel createBookingPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(_2703095_UiHelper.BACKGROUND);
        panel.setBorder(BorderFactory.createEmptyBorder(16, 24, 12, 24));

        // ----- Search bar -----
        typeBox.addItem(ANY_TYPE);
        for (_2703095_RoomType type : _2703095_RoomType.values()) {
            typeBox.addItem(type.getDisplayName());
        }
        typeBox.setFont(_2703095_UiHelper.BODY_FONT);

        // Useful starting dates: the earliest allowed check-in (2 days ahead) for one night
        checkInField.setText(LocalDate.now().plusDays(2).toString());
        checkOutField.setText(LocalDate.now().plusDays(3).toString());

        JButton searchButton = _2703095_UiHelper.createButton("Search Rooms");
        searchButton.addActionListener(e -> searchRooms());

        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        searchBar.setOpaque(false);
        searchBar.add(label("Room type:"));
        searchBar.add(typeBox);
        searchBar.add(label("Check-in (yyyy-MM-dd):"));
        searchBar.add(checkInField);
        searchBar.add(label("Check-out (yyyy-MM-dd):"));
        searchBar.add(checkOutField);
        searchBar.add(label("Guests:"));
        searchBar.add(guestsField);
        searchBar.add(searchButton);

        for (JTextField field : new JTextField[] {checkInField, checkOutField, guestsField}) {
            field.setFont(_2703095_UiHelper.BODY_FONT);
            field.addActionListener(e -> searchRooms());   // Enter also searches
        }

        JLabel rules = new JLabel("<html>Bookings must be made at least 2 days in advance. "
                + "A refundable booking advance of LKR "
                + String.format("%,.2f", _2703095_Reservation.BOOKING_ADVANCE) + " is charged at reservation. "
                + "Guests above a room's capacity pay an extra guest charge per night.</html>");
        rules.setFont(_2703095_UiHelper.BODY_FONT);
        rules.setForeground(_2703095_UiHelper.TEXT_MUTED);

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(searchBar, BorderLayout.NORTH);
        top.add(rules, BorderLayout.CENTER);

        // ----- Results table -----
        resultLabel.setFont(_2703095_UiHelper.HEADING_FONT);
        resultLabel.setForeground(_2703095_UiHelper.TEXT_DARK);

        _2703095_UiHelper.styleTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel middle = new JPanel(new BorderLayout(0, 8));
        middle.setOpaque(false);
        middle.add(resultLabel, BorderLayout.NORTH);
        middle.add(new JScrollPane(table), BorderLayout.CENTER);

        // ----- Book button -----
        JButton bookButton = _2703095_UiHelper.createButton("Book Selected Room");
        bookButton.addActionListener(e -> bookSelectedRoom());

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 4));
        bottom.setOpaque(false);
        bottom.add(bookButton);

        panel.add(top, BorderLayout.NORTH);
        panel.add(middle, BorderLayout.CENTER);
        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    private JLabel label(String text) {
        JLabel label = new JLabel(text);
        label.setFont(_2703095_UiHelper.BODY_FONT);
        return label;
    }

    // ---------- Actions ----------

    
    private _2703095_RoomType selectedType() {
        int index = typeBox.getSelectedIndex();
        return (index <= 0) ? null : _2703095_RoomType.values()[index - 1];
    }

    private void searchRooms() {
        try {
            _2703095_RoomType type = selectedType();
            LocalDate checkIn = _2703095_UiHelper.parseDate(checkInField.getText());
            LocalDate checkOut = _2703095_UiHelper.parseDate(checkOutField.getText());

            results = hotel.searchAvailableRooms(type, checkIn, checkOut);   // all rules are checked in the service layer
            showResults(checkIn, checkOut);
        } catch (_2703095_InvalidInputException e) {
            _2703095_UiHelper.showError(this, e.getMessage());
        }
    }

    private void showResults(LocalDate checkIn, LocalDate checkOut) {
        tableModel.setRowCount(0);
        for (_2703095_Room room : results) {
            tableModel.addRow(new Object[] {
                room.getRoomId(),
                room.getRoomType(),
                pretty(room.getBedType().name()),
                String.format("LKR %,.2f", room.getDailyRate()),
                room.getCapacity(),
                String.format("LKR %,.2f", room.getExtraGuestCharge()),
                room.isBreakfastIncluded() ? "Included" : "Not included",
                String.format("%.0f%%", room.getTaxRate() * 100)
            });
        }

        if (results.isEmpty()) {
            resultLabel.setText("No rooms are available for " + checkIn + " to " + checkOut + ".");
        } else {
            resultLabel.setText(results.size() + " room(s) available for " + checkIn + " to " + checkOut + ".");
        }
    }

    private void bookSelectedRoom() {
        int row = table.getSelectedRow();
        if (row < 0) {
            _2703095_UiHelper.showInfo(this, "Please search, then select a room in the table first.");
            return;
        }
        _2703095_Room room = results.get(row);

        try {
            LocalDate checkIn = _2703095_UiHelper.parseDate(checkInField.getText());
            LocalDate checkOut = _2703095_UiHelper.parseDate(checkOutField.getText());
            int numberOfGuests = _2703095_UiHelper.parsePositiveInt(guestsField.getText(), "Number of guests");

            boolean confirmed = _2703095_UiHelper.confirm(this, "Book room " + room.getRoomId()
                    + " (" + room.getRoomType() + ")?\n\nCheck-in:  " + checkIn
                    + "\nCheck-out: " + checkOut
                    + "\nGuests:    " + numberOfGuests
                    + "\n\nA refundable booking advance of LKR "
                    + String.format("%,.2f", _2703095_Reservation.BOOKING_ADVANCE) + " is charged now.");
            if (!confirmed) {
                return;
            }

            
            _2703095_Reservation reservation = hotel.makeReservation(guest, room, checkIn, checkOut, numberOfGuests);

            boolean viewInvoice = _2703095_UiHelper.confirm(this, "Booking confirmed!\n\nBooking ID: "
                    + reservation.getBookingId()
                    + "\nRoom: " + room.getRoomId() + " (" + room.getRoomType() + ")"
                    + "\nCheck-in: " + reservation.getCheckInDate()
                    + "\nCheck-out: " + reservation.getCheckOutDate()
                    + "\nNights: " + reservation.getNights()
                    + "\n\nWould you like to view your invoice now?");
            if (viewInvoice) {
                new _2703095_InvoiceDialog(this, hotel.generateInvoice(reservation)).setVisible(true);
            }

            searchRooms();   // refresh: the booked room disappears from the results
        } catch (_2703095_InvalidInputException e) {
            _2703095_UiHelper.showError(this, e.getMessage());
        }
    }

    
    private static String pretty(String constantName) {
        return Character.toUpperCase(constantName.charAt(0)) + constantName.substring(1).toLowerCase();
    }
}
