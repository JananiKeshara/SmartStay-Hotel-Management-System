package smartstay.model;

// System administrator -- logs in with a username and password.

public class _2703095_Admin extends _2703095_Person {

    private final String username;
    private final String password;

    public _2703095_Admin(String fullName, String username, String password) {
        super(fullName);
        this.username = username;
        this.password = password;
    }

    // Returns true if the given credentials match this admin. 

    public boolean authenticate(String user, String pass) {
        return username.equals(user) && password.equals(pass);
    }
}
