package com.onlineexam.result;

import java.util.List;

/**
 * Abstraction for "the AI that marks the answers".
 * ResultService depends on this interface, not on a concrete class (low coupling),
 * so we can swap the AI model or use a mock in tests.
 */
public interface AnswerEvaluator {

    /** Returns how many answers are correct. */
    int countCorrectAnswers(List<String> studentAnswers, List<String> answerKey);
}
