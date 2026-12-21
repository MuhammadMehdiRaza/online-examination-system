package com.onlineexam.student;

/**
 * A student who can attempt an examination.
 * The class is immutable (final class + final fields + no setters),
 * so many threads can share the same Student object safely.
 */
// CONCEPT: Immutability -> final class, final fields, no setters = safe to share between threads
public final class Student {

    private final String studentId;
    private final String name;

    public Student(String studentId, String name) {
        // Defensive programming: reject bad data at creation time (fail fast)
        if (studentId == null || studentId.trim().isEmpty()) {
            throw new IllegalArgumentException("Student ID is required.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Student name is required.");
        }
        this.studentId = studentId;
        this.name = name;
    }

    public String getStudentId() {
        return studentId;
    }

    public String getName() {
        return name;
    }
}
