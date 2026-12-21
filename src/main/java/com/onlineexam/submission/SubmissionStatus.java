package com.onlineexam.submission;

/** Possible outcomes after a submission is checked. */
public enum SubmissionStatus {
    ACCEPTED,
    REJECTED_DUPLICATE,
    REJECTED_LATE,
    REJECTED_UNKNOWN_STUDENT,
    REJECTED_UNKNOWN_EXAM
}
