package com.onlineexam.submission;

import com.onlineexam.examination.Exam;
import com.onlineexam.examination.ExamService;
import com.onlineexam.student.Student;
import com.onlineexam.student.StudentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Tests for valid, duplicate, late and unknown submissions. */
class SubmissionValidatorTest {

    private static final LocalDateTime DEADLINE = LocalDateTime.of(2026, 12, 21, 11, 30, 0);
    private SubmissionValidator validator;
    private List<String> answers;

    @BeforeEach
    void setUp() {
        StudentService studentService = new StudentService();
        studentService.registerStudent(new Student("S01", "Ali"));
        studentService.registerStudent(new Student("S02", "Sara"));

        answers = new ArrayList<>();
        answers.add("A");
        answers.add("B");

        ExamService examService = new ExamService();
        examService.createExam(new Exam("E1", "Final", answers, DEADLINE));

        validator = new SubmissionValidator(studentService, examService, new DuplicateSubmissionGuard());
    }

    // REQUIREMENT: valid submission -> ACCEPTED
    @Test
    void shouldAcceptValidSubmission() {
        Submission submission = new Submission("S01", "E1", answers, DEADLINE.minusMinutes(5));
        assertEquals(SubmissionStatus.ACCEPTED, validator.validate(submission));
    }

    // REQUIREMENT: duplicate submission -> second attempt REJECTED_DUPLICATE
    @Test
    void shouldRejectDuplicateSubmissionFromSameStudent() {
        Submission first = new Submission("S01", "E1", answers, DEADLINE.minusMinutes(5));
        Submission second = new Submission("S01", "E1", answers, DEADLINE.minusMinutes(2));
        assertEquals(SubmissionStatus.ACCEPTED, validator.validate(first));
        assertEquals(SubmissionStatus.REJECTED_DUPLICATE, validator.validate(second));
    }

    // different students are NOT duplicates of each other
    @Test
    void shouldAcceptDifferentStudentsForSameExam() {
        assertEquals(SubmissionStatus.ACCEPTED,
                validator.validate(new Submission("S01", "E1", answers, DEADLINE)));
        assertEquals(SubmissionStatus.ACCEPTED,
                validator.validate(new Submission("S02", "E1", answers, DEADLINE)));
    }

    // REQUIREMENT: deadline enforcement -> late submission REJECTED_LATE
    @Test
    void shouldRejectSubmissionAfterDeadline() {
        Submission late = new Submission("S01", "E1", answers, DEADLINE.plusSeconds(1));
        assertEquals(SubmissionStatus.REJECTED_LATE, validator.validate(late));
    }

    // BVA: exactly at the deadline is still on time
    @Test
    void shouldAcceptSubmissionExactlyAtDeadline() {
        Submission onBoundary = new Submission("S01", "E1", answers, DEADLINE);
        assertEquals(SubmissionStatus.ACCEPTED, validator.validate(onBoundary));
    }

    // a rejected late attempt must not count as the student's one submission
    @Test
    void lateAttemptShouldNotBlockLaterValidAttempt() {
        // A late attempt is rejected but must NOT be counted as the student's one submission.
        validator.validate(new Submission("S01", "E1", answers, DEADLINE.plusMinutes(1)));
        Submission valid = new Submission("S01", "E1", answers, DEADLINE.minusMinutes(1));
        assertEquals(SubmissionStatus.ACCEPTED, validator.validate(valid));
    }

    // unknown student -> REJECTED_UNKNOWN_STUDENT
    @Test
    void shouldRejectUnregisteredStudent() {
        Submission unknown = new Submission("S99", "E1", answers, DEADLINE);
        assertEquals(SubmissionStatus.REJECTED_UNKNOWN_STUDENT, validator.validate(unknown));
    }

    // unknown exam -> REJECTED_UNKNOWN_EXAM
    @Test
    void shouldRejectUnknownExam() {
        Submission wrongExam = new Submission("S01", "E404", answers, DEADLINE);
        assertEquals(SubmissionStatus.REJECTED_UNKNOWN_EXAM, validator.validate(wrongExam));
    }
}
