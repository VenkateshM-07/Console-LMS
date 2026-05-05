package lms.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/*
 * Progress.java
 * Tracks a student's quiz history across subjects using Collections.
 * Level progression per subject:
 *   Beginner  → (earn Full Marks once)  → Intermediate
 *   Intermediate → (earn Full Marks again) → Advanced
 */
public class Progress {

    private int userId;

    // ── Quiz attempt history (Collections) ────────────────────────────────────
    private final List<String> subjects = new ArrayList<>();
    private final List<Integer> scores = new ArrayList<>();
    private final List<String> levels = new ArrayList<>();

    // ── Per-subject full-marks counter & current level ─────────────────────────
    private final Map<String, Integer> fullMarkCount = new HashMap<>();
    private final Map<String, String> subjectLevel = new HashMap<>();

    public Progress(int userId) {
        this.userId = userId;
    }

    // ─── Record a quiz result ─────────────────────────────────────────────────

    public void recordQuizResult(String subject, int score, String level) {
        subjects.add(subject);
        scores.add(score);
        levels.add(level);
    }

    // ─── Advance level if full marks earned ──────────────────────────────────

    /**
     * Call this after recordQuizResult() for each attempt.
     * Returns true if the student's level just advanced (so a message can be
     * shown).
     */
    public boolean advanceLevelIfEarned(String subject) {
        String current = subjectLevel.getOrDefault(subject, "Beginner");

        // Already at highest level
        if (current.equals("Advanced"))
            return false;

        // Check if this attempt was full marks (20/20)
        if (!levels.isEmpty()) {
            String lastLevel = levels.get(levels.size() - 1);
            if (!lastLevel.equals("Full Marks"))
                return false;
        } else {
            return false;
        }

        int count = fullMarkCount.getOrDefault(subject, 0) + 1;
        fullMarkCount.put(subject, count);

        if (current.equals("Beginner") && count >= 1) {
            subjectLevel.put(subject, "Intermediate");
            return true;
        }
        if (current.equals("Intermediate") && count >= 2) {
            subjectLevel.put(subject, "Advanced");
            return true;
        }
        return false;
    }

    // ─── Get current level for a subject ─────────────────────────────────────

    public String getSubjectLevel(String subject) {
        return subjectLevel.getOrDefault(subject, "Beginner");
    }

    // ─── Display progress ─────────────────────────────────────────────────────

    public void showProgress() {
        if (subjects.isEmpty()) {
            System.out.println("  No quiz attempts yet.");
            return;
        }

        System.out.println("\n  ┌─────┬────────┬────────────┬───────────────┬────────────────┐");
        System.out.println("  │  #  │Subject │  Score     │  Result       │ Current Level  │");
        System.out.println("  ├─────┼────────┼────────────┼───────────────┼────────────────┤");

        for (int i = 0; i < subjects.size(); i++) {
            String subj = subjects.get(i);
            System.out.printf("  │ %-3d │ %-6s │ %2d / 20   │ %-13s │ %-14s │%n",
                    (i + 1), subj, scores.get(i), levels.get(i),
                    subjectLevel.getOrDefault(subj, "Beginner"));
        }
        System.out.println("  └─────┴────────┴────────────┴───────────────┴────────────────┘");

        // Summary: current level per subject
        if (!subjectLevel.isEmpty()) {
            System.out.println("\n  === Current Level Summary ===");
            for (Map.Entry<String, String> e : subjectLevel.entrySet()) {
                System.out.printf("  %-6s : %s%n", e.getKey(), e.getValue());
            }
        }
    }

    // ─── Legacy ───────────────────────────────────────────────────────────────

    @Deprecated
    public void updateProgress(int score) {
        recordQuizResult("General", score, Question.getPerformanceLevel(score / 10));
    }

    public int getAttemptCount() {
        return subjects.size();
    }

    public String getLastLevel() {
        return levels.isEmpty() ? "N/A" : levels.get(levels.size() - 1);
    }
}
