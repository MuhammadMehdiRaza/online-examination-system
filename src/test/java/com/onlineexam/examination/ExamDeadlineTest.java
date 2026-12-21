package com.onlineexam.examination;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Boundary-value tests for the examination deadline. */
class ExamDeadlineTest {

    private static final LocalDateTime DEADLINE = LocalDateTime.of(2026, 12, 21, 11, 30, 0);
    private Exam exam;

    @BeforeEach
    void setUp() {
        List<String> key = new ArrayList<>();
        key.add("A");
        exam = new Exam("E1", "Final", key, DEADLINE);
    }

    // BVA: 1 second BEFORE deadline -> on time
    @Test
    void shouldAcceptSubmissionOneSecondBeforeDeadline() {
        assertTrue(exam.isOpenAt(DEADLINE.minusSeconds(1)));
    }

    // BVA: exactly AT deadline -> on time
    @Test
    void shouldAcceptSubmissionExactlyAtDeadline() {
        assertTrue(exam.isOpenAt(DEADLINE));
    }

    // BVA: 1 second AFTER deadline -> late
    @Test
    void shouldRejectSubmissionOneSecondAfterDeadline() {
        assertFalse(exam.isOpenAt(DEADLINE.plusSeconds(1)));
    }

    // defensive programming: an exam needs at least one question
    @Test
    void shouldNotAllowExamWithoutQuestions() {
        List<String> emptyKey = new ArrayList<>();
        assertThrows(IllegalArgumentException.class, () -> new Exam("E2", "Empty", emptyKey, DEADLINE));
    }
}
