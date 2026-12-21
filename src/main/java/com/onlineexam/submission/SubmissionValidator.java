package com.onlineexam.submission;

import com.onlineexam.examination.Exam;
import com.onlineexam.examination.ExamService;
import com.onlineexam.student.StudentService;

/**
 * Checks one submission before it is evaluated.
 * Uses guard clauses (fail fast): it stops at the first problem it finds.
 */
public class SubmissionValidator {

    private final StudentService studentService;
    private final ExamService examService;
    private final DuplicateSubmissionGuard duplicateGuard;

    public SubmissionValidator(StudentService studentService,
                               ExamService examService,
                               DuplicateSubmissionGuard duplicateGuard) {
        this.studentService = studentService;
        this.examService = examService;
        this.duplicateGuard = duplicateGuard;
    }

    public SubmissionStatus validate(Submission submission) {
        if (!studentService.isRegistered(submission.getStudentId())) {
            return SubmissionStatus.REJECTED_UNKNOWN_STUDENT;
        }
        Exam exam = examService.findExam(submission.getExamId());
        if (exam == null) {
            return SubmissionStatus.REJECTED_UNKNOWN_EXAM;
        }
        if (!exam.isOpenAt(submission.getSubmittedAt())) {
            return SubmissionStatus.REJECTED_LATE;
        }
        // Duplicate check is LAST so a late or invalid attempt does not use up the student's one chance.
        if (!duplicateGuard.markAsSubmitted(submission.getStudentId(), submission.getExamId())) {
            return SubmissionStatus.REJECTED_DUPLICATE;
        }
        return SubmissionStatus.ACCEPTED;
    }
}
