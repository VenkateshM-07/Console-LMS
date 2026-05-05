package lms.service;

import lms.model.Feedback;

public class FeedbackService {

    private Feedback[] feedbacks = new Feedback[100];
    private int count = 0;

    public void addFeedback(Feedback f) {
        feedbacks[count++] = f;
        System.out.println("Feedback Submitted Successfully!");
    }

    public void viewAllFeedback() {
        if (count == 0) {
            System.out.println("No Feedback Available.");
            return;
        }

        for (int i = 0; i < count; i++) {
            feedbacks[i].showFeedback();
        }
    }

    public void viewFeedbackByCourse(int courseId) {
        boolean found = false;
        for (int i = 0; i < count; i++) {
            if (feedbacks[i].getCourseId() == courseId) {
                feedbacks[i].showFeedback();
                found = true;
            }
        }

        if (!found)
            System.out.println("No Feedback for this Course.");
    }
}