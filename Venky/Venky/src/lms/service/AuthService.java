package lms.service;

import lms.model.*;

public class AuthService {

    private User[] users = new User[20];
    private int count = 0;

    public void register(User user) {
        users[count++] = user;
        System.out.println("Registered Successfully!");
    }

    public User login(int id, String password) {
        for (int i = 0; i < count; i++) {
            if (users[i].getUserId() == id &&
                users[i].getPassword().equals(password)) {
                return users[i];
            }
        }
        return null;
    }
}
