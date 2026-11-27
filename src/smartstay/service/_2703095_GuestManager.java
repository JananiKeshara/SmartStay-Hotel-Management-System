package smartstay.service;

import smartstay.exception._2703095_InvalidInputException;
import smartstay.model._2703095_Guest;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

// HashMap key = NIC/passport, so lookup is O(1). 

public class _2703095_GuestManager {

    private final Map<String, _2703095_Guest> guests = new HashMap<>();

    
    public _2703095_Guest register(String idNumber, String name, String contact, String email)
        throws _2703095_InvalidInputException {
        _2703095_Guest guest = new _2703095_Guest(idNumber, name, contact, email);   // validation happens here
        if (guests.containsKey(guest.getIdNumber())) {
            throw new _2703095_InvalidInputException("A guest with this NIC/Passport is already registered.");
        }
        guests.put(guest.getIdNumber(), guest);
        return guest;
    }

    
    public _2703095_Guest findById(String idNumber) {
        if (idNumber == null) {
            return null;
        }
        return guests.get(idNumber.trim().toUpperCase());
    }

  
    public Collection<_2703095_Guest> getAll() {
        return guests.values();
    }
}