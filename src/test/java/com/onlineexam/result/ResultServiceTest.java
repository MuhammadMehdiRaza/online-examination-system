package com.onlineexam.result;

import com.onlineexam.examination.Exam;
import com.onlineexam.submission.Submission;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Tests asynchronous result calculation with CompletableFuture. */
class ResultServiceTest {

    private ExecutorService pool;
    private Exam exam;
    private List<String> key;

    @BeforeEach
    void setUp() {
        pool = Executors.newFixedThreadPool(3);
        key = new ArrayList<>();
        key.add("A");
        key.add("B");
        key.add("C");
        key.add("D");
        exam = new Exam("E1", "Final", key, LocalDateTime.now().plusHours(1));
    }

    @AfterEach
    void tearDown() {
        pool.shutdownNow();
    }

    // ASYNC: CompletableFuture returns the correct result
    @Test
    void shouldCalculateCorrectResultAsynchronously() {
        ResultService service = new ResultService(new AiAnswerEvaluator(0), new ResultCalculator(), pool);
        List<String> answers = new ArrayList<>();
        answers.add("a");
        answers.add("B");
        answers.add("C");
        answers.add("X");

        Result result = service.evaluateAsync(new Submission("S01", "E1", answers, LocalDateTime.now()), exam).join();

        assertEquals(3, result.getCorrectAnswers());
        assertEquals(75.0, result.getPercentage(), 0.001);
        assertEquals("B", result.getGrade());
        assertEquals(1, service.getResults().size());
    }

    // MOCK: verify() the AI is called exactly once per paper
    @Test
    void shouldCallAiEvaluatorExactlyOnce() {
        AnswerEvaluator evaluatorMock = mock(AnswerEvaluator.class);
        when(evaluatorMock.countCorrectAnswers(anyList(), anyList())).thenReturn(4);
        ResultService service = new ResultService(evaluatorMock, new ResultCalculator(), pool);

        Result result = service.evaluateAsync(new Submission("S01", "E1", key, LocalDateTime.now()), exam).join();

        assertEquals("A", result.getGrade());
        verify(evaluatorMock, times(1)).countCorrectAnswers(anyList(), anyList());
    }

    // MOCK thenThrow(): AI failure is handled by exceptionally() -> no crash
    @Test
    void shouldHandleAiFailureWithoutCrashing() {
        AnswerEvaluator failingEvaluator = mock(AnswerEvaluator.class);
        when(failingEvaluator.countCorrectAnswers(anyList(), anyList()))
                .thenThrow(new IllegalStateException("AI model offline"));
        ResultService service = new ResultService(failingEvaluator, new ResultCalculator(), pool);

        Result result = service.evaluateAsync(new Submission("S01", "E1", key, LocalDateTime.now()), exam).join();

        assertNull(result);
        assertEquals(1, service.getFailedEvaluations());
        assertEquals(0, service.getResults().size());
    }
}
