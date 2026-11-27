package smartstay.ui;

import smartstay.service._2703095_HotelSystem;
import javax.swing.SwingUtilities;

public class _2703095_Main {
    public static void main(String[] args) {
        
        SwingUtilities.invokeLater(() -> new _2703095_LoginWindow(new _2703095_HotelSystem()).setVisible(true));
    }
}