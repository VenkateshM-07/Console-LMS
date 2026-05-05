package lms.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import lms.model.*;

public class FacultyService {

    // ── Collections replacing fixed arrays ────────────────────────────────────
    private final List<Student>         students  = new ArrayList<>();
    private final List<Course>          courses   = new ArrayList<>();

    // Tracks which subject quizzes have been scheduled (DS, DBMS, ES)
    private final Map<String, Boolean>  scheduledSubjects = new HashMap<>();

    // ─── Student management ───────────────────────────────────────────────────

    public void addStudent(Student s) {
        students.add(s);
    }

    // ─── Course management ────────────────────────────────────────────────────

    public void addCourse(Course c) {
        courses.add(c);
        System.out.println("Course Added: " + c.getCourseName());
    }

    /** Returns courses as array for legacy LMSApp code. */
    public Course[] getCourses() {
        return courses.toArray(new Course[0]);
    }

    public int getCourseCount() {
        return courses.size();
    }

    // ─── Legacy quiz scheduling ───────────────────────────────────────────────

    public void scheduleQuiz(int courseId, Quiz quiz) {
        for (Course c : courses) {
            if (c.getCourseId() == courseId) {
                c.scheduleQuiz(quiz);
                System.out.println("Quiz Scheduled for course " + courseId);
            }
        }
    }

    // ─── Subject quiz scheduling (DS / DBMS / ES) ─────────────────────────────

    public void scheduleSubjectQuiz(int courseId, String subject) {
        subject = subject.toUpperCase();

        boolean found = courses.stream()
                .anyMatch(c -> c.getCourseId() == courseId);

        if (!found) {
            System.out.println("  Course ID " + courseId
                    + " not found. Please add the course first.");
            return;
        }

        if (!subject.equals("DS") && !subject.equals("DBMS") && !subject.equals("ES")) {
            System.out.println("  Invalid subject. Choose DS, DBMS, or ES.");
            return;
        }

        scheduledSubjects.put(subject, true);

        String fullName = subject.equals("DS")   ? "Data Structures"
                        : subject.equals("DBMS") ? "Database Management Systems"
                        :                          "Embedded Systems";

        System.out.println("  ✓ Subject Quiz scheduled: " + subject
                + " (" + fullName + ") for Course " + courseId);
    }

    public boolean isSubjectQuizScheduled(String subject) {
        return scheduledSubjects.getOrDefault(subject.toUpperCase(), false);
    }

    // ─── View all student progress ────────────────────────────────────────────

    public void viewStudentProgress() {
        if (students.isEmpty()) {
            System.out.println("  No students registered yet.");
            return;
        }
        for (Student s : students) {
            System.out.println("\n  Student ID: " + s.getUserId()
                    + "  Name: " + s.getUserName());
            s.getProgress().showProgress();
        }
    }
}
