package smartstay.ui;

import smartstay.exception._2703095_InvalidInputException;
import smartstay.exception._2703095_RoomNotFoundException;
import smartstay.model._2703095_AvailabilityStatus;
import smartstay.model._2703095_BedType;
import smartstay.model._2703095_Room;
import smartstay.model._2703095_RoomType;
import smartstay.service._2703095_HotelSystem;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

// The administrator's window: view all rooms, add, change bed type, change status and remove.
public class _2703095_AdminWindow extends JFrame {

    private final _2703095_HotelSystem hotel;
    private final DefaultTableModel tableModel = _2703095_UiHelper.createReadOnlyModel("Room ID", "Room Type", "Bed Type", "Daily Rate", "Capacity", "Breakfast", "Tax", "Status");
    private final JTable table = new JTable(tableModel);
    private final JLabel countLabel = new JLabel();

    public _2703095_AdminWindow(_2703095_HotelSystem hotel, _2703095_LoginWindow loginWindow) {
        this.hotel = hotel;

        setTitle("SmartStay - Administrator");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(1100, 650);                          
        setMinimumSize(new Dimension(800, 500));
        setLocationRelativeTo(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH);     // opens at full screen
        setLayout(new BorderLayout());
        getContentPane().setBackground(_2703095_UiHelper.BACKGROUND);

        add(createHeader(), BorderLayout.NORTH);
        add(createTablePanel(), BorderLayout.CENTER);
        add(createButtonPanel(), BorderLayout.SOUTH);

        
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                loginWindow.setVisible(true);
            }
        });

        refreshTable(null);
    }

    // ---------- Building the screen ----------

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(_2703095_UiHelper.PRIMARY);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 3, 0, _2703095_UiHelper.ACCENT),   
                BorderFactory.createEmptyBorder(14, 24, 14, 24)));

        JLabel subtitle = new JLabel("Manage room records and availability");
        subtitle.setFont(_2703095_UiHelper.BODY_FONT);
        subtitle.setForeground(_2703095_UiHelper.TEXT_MUTED);

        JPanel titles = new JPanel(new BorderLayout());
        titles.setOpaque(false);
        titles.add(_2703095_UiHelper.createTitle("Administrator Dashboard"), BorderLayout.NORTH);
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

    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBackground(_2703095_UiHelper.BACKGROUND);
        panel.setBorder(BorderFactory.createEmptyBorder(16, 24, 8, 24));

        countLabel.setFont(_2703095_UiHelper.HEADING_FONT);
        countLabel.setForeground(_2703095_UiHelper.TEXT_DARK);

        _2703095_UiHelper.styleTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        panel.add(countLabel, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createButtonPanel() {
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        buttons.setBackground(_2703095_UiHelper.BACKGROUND);
        buttons.setBorder(BorderFactory.createEmptyBorder(0, 14, 10, 14));

        JButton addButton = _2703095_UiHelper.createButton("Add Room");
        addButton.addActionListener(e -> addRoom());

        JButton bedButton = _2703095_UiHelper.createButton("Change Bed Type");
        bedButton.addActionListener(e -> changeBedType());

        JButton statusButton = _2703095_UiHelper.createButton("Change Availability Status");
        statusButton.addActionListener(e -> changeStatus());

        JButton removeButton = _2703095_UiHelper.createDangerButton("Remove Room");
        removeButton.addActionListener(e -> removeRoom());

        buttons.add(addButton);
        buttons.add(bedButton);
        buttons.add(statusButton);
        buttons.add(removeButton);
        return buttons;
    }

    // ---------- Table ----------

    
    private void refreshTable(String roomIdToSelect) {
        tableModel.setRowCount(0);
        int rowToSelect = -1;

        for (_2703095_Room room : hotel.getAllRooms()) {
            tableModel.addRow(new Object[] {
                room.getRoomId(),
                room.getRoomType(),
                pretty(room.getBedType()),
                String.format("LKR %,.2f", room.getDailyRate()),
                room.getCapacity(),
                room.isBreakfastIncluded() ? "Yes" : "No",
                String.format("%.0f%%", room.getTaxRate() * 100),
                pretty(room.getStatus())
            });
            if (room.getRoomId().equals(roomIdToSelect)) {
                rowToSelect = tableModel.getRowCount() - 1;
            }
        }

        if (rowToSelect >= 0) {
            table.setRowSelectionInterval(rowToSelect, rowToSelect);
        }
        countLabel.setText("Total rooms: " + tableModel.getRowCount());
    }

    
    private String selectedRoomId() {
        int row = table.getSelectedRow();
        if (row < 0) {
            _2703095_UiHelper.showInfo(this, "Please select a room in the table first.");
            return null;
        }
        return (String) tableModel.getValueAt(row, 0);
    }

    // ---------- Button actions ----------

    private void addRoom() {
        JTextField idField = new JTextField(12);
        JComboBox<_2703095_RoomType> typeBox = enumCombo(_2703095_RoomType.values());
        JComboBox<_2703095_BedType> bedBox = enumCombo(_2703095_BedType.values());

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Room ID (e.g. R501):"));
        form.add(idField);
        form.add(new JLabel("Room type:"));
        form.add(typeBox);
        form.add(new JLabel("Bed type:"));
        form.add(bedBox);

        int answer = JOptionPane.showConfirmDialog(this, form, "Add a new room",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (answer != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            _2703095_Room room = hotel.addRoom(idField.getText(),
                    (_2703095_RoomType) typeBox.getSelectedItem(), (_2703095_BedType) bedBox.getSelectedItem());
            refreshTable(room.getRoomId());
            _2703095_UiHelper.showInfo(this, "Room " + room.getRoomId() + " added.");
        } catch (_2703095_InvalidInputException e) {
            _2703095_UiHelper.showError(this, e.getMessage());
        }
    }

    private void changeBedType() {
        String roomId = selectedRoomId();
        if (roomId == null) {
            return;
        }

        try {
            _2703095_Room room = hotel.findRoom(roomId);
            JComboBox<_2703095_BedType> bedBox = enumCombo(_2703095_BedType.values());
            bedBox.setSelectedItem(room.getBedType());   // start on the current bed type

            int answer = JOptionPane.showConfirmDialog(this, bedBox,
                    "New bed type for room " + roomId,
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE);
            if (answer != JOptionPane.OK_OPTION) {
                return;
            }

            hotel.updateBedType(roomId, (_2703095_BedType) bedBox.getSelectedItem());
            refreshTable(roomId);
        } catch (_2703095_RoomNotFoundException | _2703095_InvalidInputException e) {
            _2703095_UiHelper.showError(this, e.getMessage());
        }
    }

    private void changeStatus() {
        String roomId = selectedRoomId();
        if (roomId == null) {
            return;
        }

        try {
            _2703095_Room room = hotel.findRoom(roomId);
            JComboBox<_2703095_AvailabilityStatus> statusBox = enumCombo(_2703095_AvailabilityStatus.values());
            statusBox.setSelectedItem(room.getStatus());   // start on the current status

            int answer = JOptionPane.showConfirmDialog(this, statusBox,
                    "New availability status for room " + roomId,
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE);
            if (answer != JOptionPane.OK_OPTION) {
                return;
            }

            hotel.updateStatus(roomId, (_2703095_AvailabilityStatus) statusBox.getSelectedItem());
            refreshTable(roomId);
        } catch (_2703095_RoomNotFoundException | _2703095_InvalidInputException e) {
            _2703095_UiHelper.showError(this, e.getMessage());
        }
    }

    private void removeRoom() {
        String roomId = selectedRoomId();
        if (roomId == null) {
            return;
        }
        if (!_2703095_UiHelper.confirm(this, "Remove room " + roomId + "?\nThis cannot be undone.")) {
            return;
        }

        try {
            hotel.removeRoom(roomId);
            refreshTable(null);
            _2703095_UiHelper.showInfo(this, "Room " + roomId + " removed.");
        } catch (_2703095_RoomNotFoundException | _2703095_InvalidInputException e) {
            _2703095_UiHelper.showError(this, e.getMessage());
        }
    }

    // ---------- Small helpers ----------

    
    private <E extends Enum<E>> JComboBox<E> enumCombo(E[] values) {
        JComboBox<E> box = new JComboBox<>(values);
        box.setFont(_2703095_UiHelper.BODY_FONT);
        box.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Enum) {
                    setText(pretty((Enum<?>) value));
                }
                return this;
            }
        });
        return box;
    }

    
    private static String pretty(Enum<?> value) {
        StringBuilder text = new StringBuilder();
        for (String word : value.name().toLowerCase().split("_")) {
            if (text.length() > 0) {
                text.append(' ');
            }
            text.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1));
        }
        return text.toString();
    }
}
