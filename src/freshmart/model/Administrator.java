package freshmart.model;

public class Administrator extends User {
    private final String username;
    private final String password;

    public Administrator(String username, String password, String name, String email, String contact) {
        super(name, email, contact);
        this.username = username;
        this.password = password;
    }

    public boolean checkLogin(String username, String password) {
        return this.username.equals(username) && this.password.equals(password);
    }
}
