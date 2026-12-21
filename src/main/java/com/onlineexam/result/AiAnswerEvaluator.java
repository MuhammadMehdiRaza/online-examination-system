package com.onlineexam.result;

import java.util.List;

/**
 * Simulated AI answer evaluator.
 * It "understands" small differences: it ignores upper/lower case and extra spaces.
 * The delay simulates the time a real AI model takes to mark one paper.
 */
// IMPLEMENTS the interface (the result module only knows the interface)
public class AiAnswerEvaluator implements AnswerEvaluator {

    private final long delayMillis;

    public AiAnswerEvaluator(long delayMillis) {
        this.delayMillis = delayMillis;
    }

    @Override
    public int countCorrectAnswers(List<String> studentAnswers, List<String> answerKey) {
        simulateAiThinkingTime();   // slow AI call -> this is why evaluation runs asynchronously
        int correct = 0;
        for (int i = 0; i < answerKey.size(); i++) {
            if (i < studentAnswers.size() && isSameAnswer(studentAnswers.get(i), answerKey.get(i))) {
                correct++;
            }
        }
        return correct;
    }

    private boolean isSameAnswer(String studentAnswer, String correctAnswer) {
        if (studentAnswer == null) {
            return false;
        }
        return normalize(studentAnswer).equals(normalize(correctAnswer));
    }

    private String normalize(String text) {
        return text.trim().replaceAll("\\s+", " ").toLowerCase();
    }

    private void simulateAiThinkingTime() {
        if (delayMillis <= 0) {
            return;
        }
        try {
            Thread.sleep(delayMillis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
