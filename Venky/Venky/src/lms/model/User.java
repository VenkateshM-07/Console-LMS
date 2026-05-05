package lms.model;

public class User extends Person {

    protected String role; // Student / Faculty

    public User(int userId, String name, String password, String role) {
        this.userId = userId;
        this.name = name;
        this.password = password;
        this.role = role;
    }

    public int getUserId() {
        return userId;
    }

    public String getUserName() {
        return name;
    }

    public String getPassword() {
        return password;
    }

    public String getRole() {
        return role;
    }

    @Override
    public void displayRole() {
        System.out.println("Role: " + role);
    }
}
