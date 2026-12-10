package model;

public abstract class User {

    // Encapsulation: private data members
    private String userId;
    private String username;
    private String password;
    private String fullName;

    // Constructor
    public User(String userId, String username,
                String password, String fullName) {

        this.userId = userId;
        this.username = username;
        this.password = password;
        this.fullName = fullName;
    }

    // Getters
    public String getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public String getFullName() {
        return fullName;
    }

    // Setter used when a user changes his password
    public void setPassword(String password) {
        this.password = password;
    }

    // Abstract methods
    public abstract String getRole();

    public abstract void showDashboard();
}
