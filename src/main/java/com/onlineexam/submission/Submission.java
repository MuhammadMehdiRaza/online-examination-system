package com.onlineexam.submission;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * One student's answers for one exam.
 * Immutable, so it can be passed safely from a producer thread to a consumer thread.
 */
// Immutable -> safe to pass from a producer thread to a consumer thread
public final class Submission {

    /** Special "stop" message (poison pill) that tells a consumer thread to finish. */
    // PRODUCER-CONSUMER: the poison pill is a special object that means "stop working"
    public static final Submission POISON_PILL =
            new Submission("STOP", "STOP", new ArrayList<>(), LocalDateTime.MIN);

    private final String studentId;
    private final String examId;
    private final List<String> answers;
    private final LocalDateTime submittedAt;

    public Submission(String studentId, String examId, List<String> answers, LocalDateTime submittedAt) {
        if (studentId == null || studentId.trim().isEmpty()) {
            throw new IllegalArgumentException("Student ID is required.");
        }
        if (examId == null || examId.trim().isEmpty()) {
            throw new IllegalArgumentException("Exam ID is required.");
        }
        if (answers == null) {
            throw new IllegalArgumentException("Answers list cannot be null.");
        }
        if (submittedAt == null) {
            throw new IllegalArgumentException("Submission time is required.");
        }
        this.studentId = studentId;
        this.examId = examId;
        this.answers = new ArrayList<>(answers);
        this.submittedAt = submittedAt;
    }

    public boolean isPoisonPill() {
        return this == POISON_PILL;
    }

    public String getStudentId() {
        return studentId;
    }

    public String getExamId() {
        return examId;
    }

    public List<String> getAnswers() {
        return new ArrayList<>(answers);
    }

    public LocalDateTime getSubmittedAt() {
        return submittedAt;
    }
}
