package lms.main;

import java.util.Scanner;

import lms.model.*;
import lms.service.*;

public class LMSApp {

    public static void main(String[] args) {

        // Load past quiz history from file on startup
        OldQuiz.load();

        Scanner sc = new Scanner(System.in);

        AuthService auth = new AuthService();
        FacultyService facultyService = new FacultyService();
        StudentService studentService = new StudentService();
        FeedbackService feedbackService = new FeedbackService();

        while (true) {

            System.out.println("\n1.Register\n2.Login\n3.Exit\nEnter Choice: ");
            int ch = sc.nextInt();

            // ================= REGISTER =================
            if (ch == 1) {

                System.out.print("Role(Student/Faculty): ");
                String role = sc.next();

                System.out.print("ID: ");
                int id = sc.nextInt();

                System.out.print("Name: ");
                String name = sc.next();

                System.out.print("Password: ");
                String pass = sc.next();

                if (role.equalsIgnoreCase("Student")) {
                    Student s = new Student(id, name, pass);
                    auth.register(s);
                    facultyService.addStudent(s);
                } else if (role.equalsIgnoreCase("Faculty")) {
                    Faculty f = new Faculty(id, name, pass);
                    auth.register(f);
                } else {
                    System.out.println("Invalid Role!");
                }
            }

            // ================= LOGIN =================
            else if (ch == 2) {

                System.out.print("ID: ");
                int id = sc.nextInt();

                System.out.print("Password: ");
                String pass = sc.next();

                User user = auth.login(id, pass);

                if (user == null) {
                    System.out.println("Invalid Login!");
                    continue;
                }

                // ================= FACULTY MENU =================
                if (user instanceof Faculty) {

                    int f;
                    do {
                        System.out.println(
                                "\n--- Faculty Menu ---" +
                                        "\n1. Add Course" +
                                        "\n2. Schedule Quiz" +
                                        "\n3. Schedule Subject Quiz (DS / DBMS / ES)" +
                                        "\n4. View Student Progress" +
                                        "\n5. View Feedback" +
                                        "\n6. Logout");
                        System.out.print("Enter Choice: ");

                        f = sc.nextInt();

                        if (f == 1) {
                            System.out.print("Course ID: ");
                            int cid = sc.nextInt();
                            System.out.print("Course Name: ");
                            String cname = sc.next();
                            facultyService.addCourse(new Course(cid, cname));
                        }

                        else if (f == 2) {
                            System.out.print("Course ID: ");
                            int cid = sc.nextInt();
                            facultyService.scheduleQuiz(cid, new Quiz(1, "MCQ"));
                        }

                        else if (f == 3) {
                            System.out.println(
                                    "\nAvailable Subjects:" +
                                            "\n  1. DS   (Data Structures)" +
                                            "\n  2. DBMS (Database Management Systems)" +
                                            "\n  3. ES   (Embedded Systems)");
                            System.out.print("Choose Subject (DS/DBMS/ES): ");
                            String subj = sc.next().toUpperCase();

                            if (subj.equals("DS") || subj.equals("DBMS") || subj.equals("ES")) {
                                System.out.print("Enter Course ID to attach quiz: ");
                                int cid = sc.nextInt();
                                facultyService.scheduleSubjectQuiz(cid, subj);
                            } else {
                                System.out.println("Invalid subject! Please choose DS, DBMS, or ES.");
                            }
                        }

                        else if (f == 4) {
                            facultyService.viewStudentProgress();
                        }

                        else if (f == 5) {
                            feedbackService.viewAllFeedback();
                        }

                    } while (f != 6);
                }

                // ================= STUDENT MENU =================
                else {

                    Student s = (Student) user;
                    int st;

                    do {
                        System.out.println(
                                "\n--- Student Menu ---" +
                                        "\n1. Join Course" +
                                        "\n2. View My Courses" +
                                        "\n3. Attend Subject Quiz (DS / DBMS / ES)" +
                                        "\n4. View My Progress" +
                                        "\n5. View Old Quiz History" +
                                        "\n6. Give Feedback" +
                                        "\n7. Logout" +
                                        "\nEnter Choice:");

                        st = sc.nextInt();

                        if (st == 1) {

                            Course[] courses = facultyService.getCourses();
                            System.out.println("Available Courses:");
                            for (int i = 0; i < facultyService.getCourseCount(); i++) {
                                courses[i].showCourse();
                            }
                            System.out.print("Enter Course ID: ");
                            int cid = sc.nextInt();

                            for (int i = 0; i < facultyService.getCourseCount(); i++) {
                                if (courses[i].getCourseId() == cid) {
                                    s.joinCourse(courses[i]);
                                }
                            }
                        }

                        else if (st == 2) {
                            studentService.viewCourses(s);
                        }

                        // ── Attend Subject Quiz (20 shuffled, re-attendable) ─────
                        else if (st == 3) {
                            System.out.println(
                                    "\nAvailable Subjects:" +
                                            "\n  DS   - Data Structures" +
                                            "\n  DBMS - Database Management Systems" +
                                            "\n  ES   - Embedded Systems");
                            System.out.print("Choose Subject (DS/DBMS/ES): ");
                            String subj = sc.next().toUpperCase();

                            if (subj.equals("DS") || subj.equals("DBMS") || subj.equals("ES")) {
                                if (facultyService.isSubjectQuizScheduled(subj)) {
                                    studentService.attendSubjectQuiz(s, subj, sc);
                                } else {
                                    System.out.println(
                                            "  No quiz scheduled for " + subj +
                                                    " yet. Please wait for your faculty to schedule it.");
                                }
                            } else {
                                System.out.println("Invalid subject! Please choose DS, DBMS, or ES.");
                            }
                        }

                        else if (st == 4) {
                            s.getProgress().showProgress();
                        }

                        // ── Old Quiz History ──────────────────────────────────────
                        else if (st == 5) {
                            studentService.viewOldQuizHistory(s);
                        }

                        else if (st == 6) {
                            System.out.print("Course ID: ");
                            int cid = sc.nextInt();
                            sc.nextLine(); // clear buffer

                            System.out.print("Enter Feedback: ");
                            String msg = sc.nextLine();

                            feedbackService.addFeedback(
                                    new Feedback(s.getUserId(), cid, msg));
                        }

                    } while (st != 7);
                }
            }

            else {
                System.out.println("Exiting LMS...");
                break;
            }
        }

        sc.close();
    }
}