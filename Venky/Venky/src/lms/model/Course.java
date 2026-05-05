package lms.model;

public class Course {

    private int courseId;
    private String courseName;
    private Quiz quiz;

    public Course(int courseId, String courseName) {
        this.courseId = courseId;
        this.courseName = courseName;
    }

    public int getCourseId() {
        return courseId;
    }

    public String getCourseName() {
        return courseName;
    }

    public void scheduleQuiz(Quiz quiz) {
        this.quiz = quiz;
    }

    public Quiz getQuiz() {
        return quiz;
    }

    public void showCourse() {
        System.out.println(courseId + " - " + courseName);
    }
}
