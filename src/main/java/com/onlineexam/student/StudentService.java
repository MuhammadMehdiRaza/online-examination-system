package com.onlineexam.student;

import java.util.ArrayList;
import java.util.List;

/**
 * STUDENT MANAGEMENT MODULE.
 * Only job: register students and answer "is this student registered?".
 * Methods are synchronized because many threads may call them at the same time.
 */
public class StudentService {

    private final List<Student> students = new ArrayList<>();

    public synchronized void registerStudent(Student student) {
        if (student == null) {
            throw new IllegalArgumentException("Student cannot be null.");
        }
        if (findStudent(student.getStudentId()) != null) {
            throw new IllegalStateException("Student already registered: " + student.getStudentId());
        }
        students.add(student);
    }

    public synchronized boolean isRegistered(String studentId) {
        return findStudent(studentId) != null;
    }

    public synchronized int getStudentCount() {
        return students.size();
    }

    private Student findStudent(String studentId) {
        for (Student student : students) {
            if (student.getStudentId().equals(studentId)) {
                return student;
            }
        }
        return null;
    }
}
