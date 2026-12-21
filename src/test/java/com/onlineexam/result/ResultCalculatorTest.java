package com.onlineexam.result;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * TDD tests for result calculation (written BEFORE ResultCalculator).
 * Uses equivalence partitioning + boundary-value analysis.
 */
class ResultCalculatorTest {

    private ResultCalculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new ResultCalculator();
    }

    // ---------- Percentage calculation ----------

    // REQUIREMENT: result calculation -> 3 of 5 correct = 60%
    @Test
    void shouldCalculatePercentageForPartlyCorrectPaper() {
        assertEquals(60.0, calculator.calculatePercentage(3, 5), 0.001);
    }

    @Test
    void shouldGiveZeroPercentWhenNothingIsCorrect() {
        assertEquals(0.0, calculator.calculatePercentage(0, 5), 0.001);
    }

    @Test
    void shouldGiveHundredPercentWhenEverythingIsCorrect() {
        assertEquals(100.0, calculator.calculatePercentage(5, 5), 0.001);
    }

    // invalid input -> exception
    @Test
    void shouldRejectZeroTotalQuestions() {
        assertThrows(IllegalArgumentException.class, () -> calculator.calculatePercentage(0, 0));
    }

    @Test
    void shouldRejectMoreCorrectAnswersThanQuestions() {
        assertThrows(IllegalArgumentException.class, () -> calculator.calculatePercentage(6, 5));
    }

    @Test
    void shouldRejectNegativeCorrectAnswers() {
        assertThrows(IllegalArgumentException.class, () -> calculator.calculatePercentage(-1, 5));
    }

    // ---------- Grade: boundary-value analysis ----------

    // BVA: 49.99 -> F (just below C)
    @Test
    void shouldGiveFJustBelowPassBoundary() {
        assertEquals("F", calculator.calculateGrade(49.99));
    }

    // BVA: 50 -> C (boundary)
    @Test
    void shouldGiveCAtPassBoundary() {
        assertEquals("C", calculator.calculateGrade(50.0));
    }

    // BVA: 64.99 -> C
    @Test
    void shouldGiveCJustBelowGradeBBoundary() {
        assertEquals("C", calculator.calculateGrade(64.99));
    }

    // BVA: 65 -> B (boundary)
    @Test
    void shouldGiveBAtGradeBBoundary() {
        assertEquals("B", calculator.calculateGrade(65.0));
    }

    // BVA: 79.99 -> B
    @Test
    void shouldGiveBJustBelowGradeABoundary() {
        assertEquals("B", calculator.calculateGrade(79.99));
    }

    // BVA: 80 -> A (boundary)
    @Test
    void shouldGiveAAtGradeABoundary() {
        assertEquals("A", calculator.calculateGrade(80.0));
    }

    // BVA: lowest (0) and highest (100) valid values
    @Test
    void shouldGiveFAtZeroAndAAtHundred() {
        assertEquals("F", calculator.calculateGrade(0.0));
        assertEquals("A", calculator.calculateGrade(100.0));
    }

    // ---------- Grade: invalid partitions ----------

    // BVA: -0.01 is outside the valid range
    @Test
    void shouldRejectNegativePercentage() {
        assertThrows(IllegalArgumentException.class, () -> calculator.calculateGrade(-0.01));
    }

    // BVA: 100.01 is outside the valid range
    @Test
    void shouldRejectPercentageAboveHundred() {
        assertThrows(IllegalArgumentException.class, () -> calculator.calculateGrade(100.01));
    }
}
