package com.onlineexam.result;

/**
 * Calculates percentage and grade.
 * This feature was built with TDD (Red -> Green -> Refactor).
 *
 * Grading rules:
 *   80 - 100 -> A
 *   65 - <80 -> B
 *   50 - <65 -> C
 *    0 - <50 -> F
 *   below 0 or above 100 -> invalid
 */
public class ResultCalculator {

    // TDD REFACTOR step: magic numbers 100, 80, 65, 50 replaced by named constants
    private static final double MAX_PERCENTAGE = 100.0;
    private static final double GRADE_A_MIN = 80.0;
    private static final double GRADE_B_MIN = 65.0;
    private static final double GRADE_C_MIN = 50.0;

    // Defensive programming: invalid input -> IllegalArgumentException (fail fast)
    public double calculatePercentage(int correctAnswers, int totalQuestions) {
        if (totalQuestions <= 0) {
            throw new IllegalArgumentException("Total questions must be greater than zero.");
        }
        if (correctAnswers < 0 || correctAnswers > totalQuestions) {
            throw new IllegalArgumentException("Correct answers must be between 0 and total questions.");
        }
        return (correctAnswers * MAX_PERCENTAGE) / totalQuestions;
    }

    public String calculateGrade(double percentage) {
        validatePercentage(percentage);
        if (percentage >= GRADE_A_MIN) {
            return "A";
        }
        if (percentage >= GRADE_B_MIN) {
            return "B";
        }
        if (percentage >= GRADE_C_MIN) {
            return "C";
        }
        return "F";
    }

    // TDD REFACTOR step: repeated range check extracted into one method (Extract Method)
    private void validatePercentage(double percentage) {
        if (percentage < 0 || percentage > MAX_PERCENTAGE) {
            throw new IllegalArgumentException("Percentage must be between 0 and 100.");
        }
    }
}
