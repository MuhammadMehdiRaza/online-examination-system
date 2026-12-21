# AI Based Online Examination System

SE423L Software Construction and Development Lab – Final Exam, Question 1
Muhammad Mehdi Raza (2023466)

A small Java 17 / Maven system where many students submit exam answers at the same time.

## Modules (packages)

| Package | Module | Main classes |
|---|---|---|
| `com.onlineexam.student` | Student management | `Student`, `StudentService` |
| `com.onlineexam.examination` | Examination management | `Exam`, `ExamService` |
| `com.onlineexam.submission` | Submission processing | `SubmissionQueue`, `SubmissionProcessor`, `SubmissionValidator`, `DuplicateSubmissionGuard` |
| `com.onlineexam.result` | Result generation | `ResultService`, `ResultCalculator`, `AnswerEvaluator`, `AiAnswerEvaluator` |

## Concurrency used

* **ExecutorService / thread pools**: student producers, consumer workers, AI evaluator pool
* **CompletableFuture**: asynchronous answer evaluation (`supplyAsync → thenApply → exceptionally`)
* **Producer–Consumer**: `SubmissionQueue` (a `LinkedBlockingQueue`)
* **ReentrantLock**: `DuplicateSubmissionGuard` and the shared results list
* **Semaphore**: at most 3 AI evaluations at the same time

## Build commands

```bash
mvn clean compile      # compile
mvn test               # run JUnit tests
mvn package            # build target/online-examination-system-1.0-SNAPSHOT.jar
java -jar target/online-examination-system-1.0-SNAPSHOT.jar   # run the concurrent demo
```

GitHub Actions (`.github/workflows/maven-ci.yml`) builds, tests and packages the project on every push.
