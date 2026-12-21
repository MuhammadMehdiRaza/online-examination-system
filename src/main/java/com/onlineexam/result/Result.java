package com.onlineexam.result;

/** Final (immutable) result of one student in one exam. */
public final class Result {

    private final String studentId;
    private final String examId;
    private final int correctAnswers;
    private final int totalQuestions;
    private final double percentage;
    private final String grade;

    public Result(String studentId, String examId, int correctAnswers,
                  int totalQuestions, double percentage, String grade) {
        this.studentId = studentId;
        this.examId = examId;
        this.correctAnswers = correctAnswers;
        this.totalQuestions = totalQuestions;
        this.percentage = percentage;
        this.grade = grade;
    }

    public String getStudentId() {
        return studentId;
    }

    public String getExamId() {
        return examId;
    }

    public int getCorrectAnswers() {
        return correctAnswers;
    }

    public int getTotalQuestions() {
        return totalQuestions;
    }

    public double getPercentage() {
        return percentage;
    }

    public String getGrade() {
        return grade;
    }
}
