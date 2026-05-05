package lms.service;

import java.util.List;
import java.util.Scanner;

import lms.model.*;

public class StudentService {

    // ─── View enrolled courses ────────────────────────────────────────────────

    public void viewCourses(Student s) {
        if (s.getCourseCount() == 0) {
            System.out.println("  You have not joined any courses yet.");
            return;
        }
        for (Course c : s.getCourses()) {
            c.showCourse();
        }
    }

    // ─── Attend subject quiz (20 shuffled questions, re-attendable) ───────────

    /**
     * Runs a 20-question MCQ quiz for the given subject.
     * Questions are shuffled on every attempt.
     * The subject name is shown ONLY at the quiz header – NOT on each question.
     *
     * Grading (out of 20):
     *   20      → Full Marks  (counts toward level advancement: 2× → next level)
     *   15-19   → Excellent
     *   10-14   → Moderate
     *   0-9     → Very Poor
     *
     * Past attempts are saved to OldQuiz (memory + file).
     */
    public void attendSubjectQuiz(Student student, String subject, Scanner sc) {

        // Shuffle 20 questions for this attempt
        List<Question> bank = Question.getShuffledBank(subject);

        if (bank.isEmpty()) {
            System.out.println("  No questions available for subject: " + subject);
            return;
        }

        System.out.println("\n========================================");
        System.out.println("  QUIZ : " + subject +
                "  [ " + bank.size() + " Questions | " + bank.size() + " Marks ]");
        System.out.println("  Questions are shuffled for this attempt.");
        System.out.println("========================================");

        int score = 0;

        // Track wrong answers for review
        List<Question> wrongQuestions = new java.util.ArrayList<>();
        List<Character> wrongGiven    = new java.util.ArrayList<>();

        int displayNum = 1;
        for (Question q : bank) {
            q.showQuestion(displayNum++);          // subject tag NOT shown inside question
            char answer = sc.next().toUpperCase().charAt(0);
            int  mark   = q.evaluate(answer);
            score += mark;
            if (mark == 0) {
                wrongQuestions.add(q);
                wrongGiven.add(answer);
            }
        }

        // ── Determine level ──────────────────────────────────────────────────
        String level = Question.getPerformanceLevel(score);

        System.out.println("\n========================================");
        System.out.printf("  Score  : %d / %d%n", score, bank.size());
        System.out.printf("  Result : %s%n", level);
        System.out.println("========================================");

        // ── Record in Progress ───────────────────────────────────────────────
        student.getProgress().recordQuizResult(subject, score, level);

        // ── Check level advancement ──────────────────────────────────────────
        boolean advanced = student.getProgress().advanceLevelIfEarned(subject);
        if (advanced) {
            System.out.println("\n  ★ Congratulations! Your level for " + subject
                    + " has advanced to: "
                    + student.getProgress().getSubjectLevel(subject) + "!");
        } else if (level.equals("Full Marks")) {
            System.out.println("\n  ★ Full Marks! Keep it up — "
                    + "score full marks one more time to reach the next level.");
        }

        // ── Save to OldQuiz (history + file) ─────────────────────────────────
        OldQuiz.save(student.getUserId(), subject, score, bank.size(), level);

        // ── Feedback messages ─────────────────────────────────────────────────
        if (level.equals("Full Marks") || level.equals("Excellent")) {
            System.out.println("  ★ Outstanding performance on " + subject + "!");

        } else if (level.equals("Moderate")) {
            System.out.println("  ✓ Good effort! Keep practicing " + subject + ".");

        } else {
            // Very Poor – show mistakes
            System.out.println("\n  ✗ Review your mistakes below:");
            for (int i = 0; i < wrongQuestions.size(); i++) {
                Question q = wrongQuestions.get(i);
                System.out.println("\n  Q. " + q.getQuestionText());
                System.out.println("     Your Answer   : " + wrongGiven.get(i));
                System.out.println("     Correct Answer: " + q.getCorrectOption());
            }
            System.out.println("\n  You can attend this quiz again from the menu anytime.");
        }
    }

    // ─── View old quiz history ────────────────────────────────────────────────

    public void viewOldQuizHistory(Student s) {
        System.out.println("\n  === Past Quiz Attempts for " + s.getUserName() + " ===");
        OldQuiz.showHistory(s.getUserId());
    }

    // ─── Legacy quiz (backward compatibility) ─────────────────────────────────

    @Deprecated
    public void attendQuiz(Student s, Course c) {
        Quiz q = c.getQuiz();
        if (q == null) {
            System.out.println("No Quiz Scheduled for this course.");
            return;
        }
        System.out.println("Please use 'Attend Subject Quiz' option for interactive quizzes.");
    }
}
