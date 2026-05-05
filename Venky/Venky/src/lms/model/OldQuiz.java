package lms.model;

import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/*
 * OldQuiz.java
 * Stores every past quiz attempt a student has taken.
 * Uses a static ArrayList for in-memory history and
 * oldquiz.txt for persistent file storage.
 */
public class OldQuiz {

    private int    studentId;
    private String subject;
    private int    score;
    private int    total;
    private String level;
    private String dateTime;

    public OldQuiz(int studentId, String subject,
                   int score, int total, String level, String dateTime) {
        this.studentId = studentId;
        this.subject   = subject;
        this.score     = score;
        this.total     = total;
        this.level     = level;
        this.dateTime  = dateTime;
    }

    // ─── In-memory store ─────────────────────────────────────────────────────

    private static final List<OldQuiz> history = new ArrayList<>();

    private static final String FILE_PATH = "oldquiz.txt";
    private static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    // ─── Save a new attempt ───────────────────────────────────────────────────

    public static void save(int studentId, String subject,
                            int score, int total, String level) {

        String dt = LocalDateTime.now().format(FMT);
        OldQuiz oq = new OldQuiz(studentId, subject, score, total, level, dt);
        history.add(oq);

        // Append to file
        try (BufferedWriter bw = new BufferedWriter(
                new FileWriter(FILE_PATH, true))) {
            bw.write(studentId + "," + subject + "," + score + ","
                    + total + "," + level + "," + dt);
            bw.newLine();
        } catch (IOException e) {
            System.out.println("  [Warning] Could not save quiz history to file.");
        }
    }

    // ─── Load from file on startup ────────────────────────────────────────────

    public static void load() {
        history.clear();
        File f = new File(FILE_PATH);
        if (!f.exists()) return;

        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] p = line.split(",", 6);
                if (p.length < 6) continue;
                history.add(new OldQuiz(
                        Integer.parseInt(p[0].trim()),
                        p[1].trim(),
                        Integer.parseInt(p[2].trim()),
                        Integer.parseInt(p[3].trim()),
                        p[4].trim(),
                        p[5].trim()));
            }
        } catch (IOException e) {
            System.out.println("  [Warning] Could not load quiz history from file.");
        }
    }

    // ─── Display history for one student ─────────────────────────────────────

    public static void showHistory(int studentId) {
        List<OldQuiz> mine = new ArrayList<>();
        for (OldQuiz oq : history) {
            if (oq.studentId == studentId) mine.add(oq);
        }

        if (mine.isEmpty()) {
            System.out.println("  No past quiz attempts found.");
            return;
        }

        System.out.println("\n  ┌────┬────────┬────────────┬─────────────────┬──────────────────┐");
        System.out.println("  │ #  │Subject │  Score     │  Level          │  Date & Time     │");
        System.out.println("  ├────┼────────┼────────────┼─────────────────┼──────────────────┤");

        int idx = 1;
        for (OldQuiz oq : mine) {
            System.out.printf("  │ %-2d │ %-6s │ %2d / %-5d│ %-15s │ %-16s │%n",
                    idx++, oq.subject, oq.score, oq.total, oq.level, oq.dateTime);
        }
        System.out.println("  └────┴────────┴────────────┴─────────────────┴──────────────────┘");
    }
}
