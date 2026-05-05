 package lms.model;

public class Feedback {

    private int studentId;
    private int courseId;
    private String message;

    public Feedback(int studentId, int courseId, String message) {
        this.studentId = studentId;
        this.courseId = courseId;
        this.message = message;
    }

    public int getStudentId() {
        return studentId;
    }

    public int getCourseId() {
        return courseId;
    }

    public String getMessage() {
        return message;
    }

    public void showFeedback() {
        System.out.println("Student ID: " + studentId +
                " | Course ID: " + courseId +
                " | Feedback: " + message);
    }
}
