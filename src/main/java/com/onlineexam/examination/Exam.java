package com.onlineexam.examination;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * An examination with its correct answers (answer key) and a deadline.
 * Immutable: the answer key is copied in and copied out (defensive copy).
 */
public final class Exam {

    private final String examId;
    private final String title;
    private final List<String> answerKey;
    private final LocalDateTime deadline;

    public Exam(String examId, String title, List<String> answerKey, LocalDateTime deadline) {
        if (examId == null || examId.trim().isEmpty()) {
            throw new IllegalArgumentException("Exam ID is required.");
        }
        if (answerKey == null || answerKey.isEmpty()) {
            throw new IllegalArgumentException("Exam must have at least one question.");
        }
        if (deadline == null) {
            throw new IllegalArgumentException("Exam deadline is required.");
        }
        this.examId = examId;
        this.title = title;
        this.answerKey = new ArrayList<>(answerKey);   // defensive copy: outside code cannot change our answer key
        this.deadline = deadline;
    }

    /**
     * A submission is on time if it arrives ON or BEFORE the deadline.
     */
    // DEADLINE RULE: on time if submittedAt is NOT after the deadline (exactly at deadline = accepted)
    public boolean isOpenAt(LocalDateTime submittedAt) {
        return !submittedAt.isAfter(deadline);
    }

    public String getExamId() {
        return examId;
    }

    public String getTitle() {
        return title;
    }

    public List<String> getAnswerKey() {
        return new ArrayList<>(answerKey);   // returns a copy (encapsulation)
    }

    public int getTotalQuestions() {
        return answerKey.size();
    }

    public LocalDateTime getDeadline() {
        return deadline;
    }
}
