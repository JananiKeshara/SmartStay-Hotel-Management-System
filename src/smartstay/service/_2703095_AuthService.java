package smartstay.service;

import smartstay.model._2703095_Admin;
import smartstay.model._2703095_Guest;

// admin and guest login. 

public class _2703095_AuthService {

    // ASSUMPTION: a single built-in admin account

    private final _2703095_Admin admin = new _2703095_Admin("System Admin", "admin", "admin123");
    private final _2703095_GuestManager guestManager;

    public _2703095_AuthService(_2703095_GuestManager guestManager) {
        this.guestManager = guestManager;
    }


    public boolean loginAdmin(String username, String password) {
        return admin.authenticate(username, password);
    }

    
    public _2703095_Guest loginGuest(String idNumber) {
        return guestManager.findById(idNumber);
    }
}
