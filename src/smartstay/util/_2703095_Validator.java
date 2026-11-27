package smartstay.util;

import smartstay.exception._2703095_InvalidInputException;
import java.util.regex.Pattern;

// Central place for all input-format checks (regex based). 

public final class _2703095_Validator {

    // Sri Lankan NIC: old format 9 digits + V/X, new format 12 digits
    private static final Pattern NIC = Pattern.compile("^(\\d{9}[VvXx]|\\d{12})$");

    // ASSUMPTION: passport = starts with a letter, 6-9 letters/digits in total
    private static final Pattern PASSPORT = Pattern.compile("^[A-Za-z][A-Za-z0-9]{5,8}$");

    // Name: letters, spaces, dots, apostrophes, hyphens (no commas, which keeps CSV files safe)
    private static final Pattern NAME = Pattern.compile("^[A-Za-z][A-Za-z .'-]{1,59}$");

    // Phone: optional +, then 9-15 digits
    private static final Pattern PHONE = Pattern.compile("^\\+?\\d{9,15}$");
    private static final Pattern EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");

    private _2703095_Validator() { }   // utility class

    public static String requireIdNumber(String id) throws _2703095_InvalidInputException {
        String v = clean(id).toUpperCase();
        if (!NIC.matcher(v).matches() && !PASSPORT.matcher(v).matches()) {
            throw new _2703095_InvalidInputException(
                "Invalid NIC/Passport. NIC: 9 digits + V/X or 12 digits. Passport: letter + 5-8 letters/digits.");
        }
        return v;
    }

    public static String requireName(String name) throws _2703095_InvalidInputException {
        String v = clean(name);
        if (!NAME.matcher(v).matches()) {
            throw new _2703095_InvalidInputException("Invalid name. Use letters, spaces, . ' - only (2-60 characters).");
        }
        return v;
    }

    public static String requirePhone(String phone) throws _2703095_InvalidInputException {
        String v = clean(phone).replace(" ", "").replace("-", "");
        if (!PHONE.matcher(v).matches()) {
            throw new _2703095_InvalidInputException("Invalid contact number. Use 9-15 digits, optional leading +.");
        }
        return v;
    }

    public static String requireEmail(String email) throws _2703095_InvalidInputException {
        String v = clean(email);
        if (!EMAIL.matcher(v).matches()) {
            throw new _2703095_InvalidInputException("Invalid email address.");
        }
        return v;
    }

    
    
    private static String clean(String s) {
        return s == null ? "" : s.trim();
    }
}
