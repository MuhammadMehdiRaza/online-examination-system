package com.onlineexam.result;

/**
 * TDD - GREEN phase.
 * The minimum code needed to make all the tests pass.
 * (Numbers are still hard-coded; they are cleaned up in the REFACTOR step.)
 */
public class ResultCalculator {

    public double calculatePercentage(int correctAnswers, int totalQuestions) {
        if (totalQuestions <= 0 || correctAnswers < 0 || correctAnswers > totalQuestions) {
            throw new IllegalArgumentException("Invalid answer count.");
        }
        return correctAnswers * 100.0 / totalQuestions;
    }

    public String calculateGrade(double percentage) {
        if (percentage < 0 || percentage > 100) {
            throw new IllegalArgumentException("Invalid percentage.");
        }
        if (percentage >= 80) {
            return "A";
        }
        if (percentage >= 65) {
            return "B";
        }
        if (percentage >= 50) {
            return "C";
        }
        return "F";
    }
}
