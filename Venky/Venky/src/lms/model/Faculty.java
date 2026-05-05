package lms.model;

public class Faculty extends User {

    public Faculty(int id, String name, String password) {
        super(id, name, password, "Faculty");
    }
}
