package smartstay.model;

import smartstay.exception._2703095_InvalidInputException;
import smartstay.util._2703095_Validator;

// A registered customer. 

public class _2703095_Guest extends _2703095_Person {

    private final String idNumber;      // NIC or passport (unique key)
    private String contactNumber;
    private String email;

    public _2703095_Guest(String idNumber, String fullName, String contactNumber, String email)
        throws _2703095_InvalidInputException {
        super(_2703095_Validator.requireName(fullName));
        this.idNumber = _2703095_Validator.requireIdNumber(idNumber);
        this.contactNumber = _2703095_Validator.requirePhone(contactNumber);
        this.email = _2703095_Validator.requireEmail(email);
    }

    public String getIdNumber() {
        return idNumber;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public String getEmail() {
        return email;
    }

    public void setContactNumber(String contactNumber) throws _2703095_InvalidInputException {
        this.contactNumber = _2703095_Validator.requirePhone(contactNumber);
    }

    public void setEmail(String email) throws _2703095_InvalidInputException {
        this.email = _2703095_Validator.requireEmail(email);
    }

    @Override
    public String toString() {
        return String.format("%s | %s | %s | %s", idNumber, getFullName(), contactNumber, email);
    }
}