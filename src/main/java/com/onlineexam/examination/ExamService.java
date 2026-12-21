package com.onlineexam.examination;

import java.util.ArrayList;
import java.util.List;

/**
 * EXAMINATION MANAGEMENT MODULE.
 * Only job: create examination sessions and find them by ID.
 */
// CONCEPT: High cohesion -> this module only manages exams
public class ExamService {

    private final List<Exam> exams = new ArrayList<>();

    public synchronized void createExam(Exam exam) {
        if (exam == null) {
            throw new IllegalArgumentException("Exam cannot be null.");
        }
        if (findExam(exam.getExamId()) != null) {
            throw new IllegalStateException("Exam already exists: " + exam.getExamId());
        }
        exams.add(exam);
    }

    /** Returns the exam, or null when no exam has this ID. */
    public synchronized Exam findExam(String examId) {
        for (Exam exam : exams) {
            if (exam.getExamId().equals(examId)) {
                return exam;
            }
        }
        return null;
    }
}
