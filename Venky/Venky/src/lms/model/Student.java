package lms.model;

import java.util.ArrayList;
import java.util.List;

public class Student extends User {

    private final Progress       progress;
    private final List<Course>   courses = new ArrayList<>();

    public Student(int id, String name, String password) {
        super(id, name, password, "Student");
        progress = new Progress(id);
    }

    public void joinCourse(Course course) {
        courses.add(course);
        System.out.println("Joined Course: " + course.getCourseName());
    }

    /** Returns the ArrayList as an array for legacy code that iterates with an index. */
    public Course[] getCourses() {
        return courses.toArray(new Course[0]);
    }

    public int getCourseCount() {
        return courses.size();
    }

    public Progress getProgress() {
        return progress;
    }
}
