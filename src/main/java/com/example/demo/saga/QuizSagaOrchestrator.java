package com.example.demo.saga;

import java.util.Collections;
import java.util.List;

import org.springframework.stereotype.Service;

import com.example.demo.dto.QuizDTO;
import com.example.demo.entity.Quiz;
import com.example.demo.feignclient.FeignClientInterface;
import com.example.demo.repo.QuizRepo;

@Service
public class QuizSagaOrchestrator {

    private final FeignClientInterface questionClient;
    private final QuizRepo quizRepo;

    public QuizSagaOrchestrator(
            FeignClientInterface questionClient,
            QuizRepo quizRepo) {

        this.questionClient = questionClient;
        this.quizRepo = quizRepo;
    }

    public Quiz createQuiz(QuizDTO request) {

        List<Integer> questionIds =
                Collections.emptyList();

        QuizSagaState state =
                QuizSagaState.STARTED;

        try {

            // =====================================
            // STEP 1: Generate Questions
            // =====================================

            questionIds =
                    questionClient
                            .getQuestionsForQuiz(
                                    request.getCategoryName(),
                                    request.getNoOfQuestion())
                            .getBody();

            if (questionIds == null ||
                    questionIds.size() != request.getNoOfQuestion()) {

                throw new RuntimeException(
                        "Unable to generate required questions");
            }

            state = QuizSagaState.QUESTIONS_GENERATED;

            System.out.println(
                    "SAGA STEP 1 COMPLETED: "
                            + questionIds);


            // =====================================
            // STEP 2: Validate Questions
            // =====================================

            QuestionValidationResponse validation =
                    questionClient.validateQuestions(
                            questionIds);

            if (!validation.isValid()) {

                throw new RuntimeException(
                        "Invalid question IDs: "
                                + validation.getInvalidQuestionIds());
            }

            state = QuizSagaState.QUESTIONS_VALIDATED;

            System.out.println(
                    "SAGA STEP 2 COMPLETED");


            // =====================================
            // STEP 3: Reserve Questions
            // =====================================

            questionClient.reserveQuestions(
                    questionIds);

            state = QuizSagaState.QUESTIONS_RESERVED;

            System.out.println(
                    "SAGA STEP 3 COMPLETED");


            // =====================================
            // STEP 4: Create Quiz
            // =====================================

            Quiz quiz = new Quiz();

            quiz.setTitle(request.getTitle());

            quiz.setQuestion(questionIds);

            Quiz savedQuiz =
                    quizRepo.save(quiz);

            state = QuizSagaState.QUIZ_CREATED;

            System.out.println(
                    "SAGA STEP 4 COMPLETED");


            // =====================================
            // SUCCESS
            // =====================================

            state = QuizSagaState.COMPLETED;

            System.out.println(
                    "QUIZ CREATION SAGA COMPLETED");

            return savedQuiz;

        } catch (Exception ex) {

            System.out.println(
                    "QUIZ SAGA FAILED AT STATE: "
                            + state);

            // =====================================
            // COMPENSATION
            // =====================================

            compensate(
                    state,
                    questionIds);

            throw new RuntimeException(
                    "Quiz creation Saga failed",
                    ex);
        }
    }


    private void compensate(
            QuizSagaState state,
            List<Integer> questionIds) {

        System.out.println(
                "Starting Saga compensation...");

        try {

            if (state ==
                    QuizSagaState.QUESTIONS_RESERVED) {

                System.out.println(
                        "Compensating reserved questions");

                questionClient.releaseQuestions(
                        questionIds);
            }

            System.out.println(
                    "Saga compensation completed");

        } catch (Exception compensationException) {

            System.err.println(
                    "CRITICAL: Compensation failed");

            compensationException.printStackTrace();
        }
    }
}







//import java.util.UUID;
//
//import org.springframework.stereotype.Service;
//
//import com.example.demo.dto.QuizDTO;
//import com.example.demo.entity.Quiz;
//import com.example.demo.feignclient.FeignClientInterface;
//import com.example.demo.repo.QuizRepo;
//
//@Service
//public class QuizSagaOrchestrator {
//
//    private final FeignClientInterface questionClient;
//    private final QuizSagaRepository sagaRepository;
//    private final QuizRepo quizRepository;
//
//    public QuizSagaOrchestrator(
//    		FeignClientInterface questionClient,
//            QuizSagaRepository sagaRepository,
//            QuizRepo quizRepository) {
//
//        this.questionClient = questionClient;
//        this.sagaRepository = sagaRepository;
//        this.quizRepository = quizRepository;
//    }
//
//    public Quiz createQuiz(QuizDTO request) {
//
//        String sagaId = UUID.randomUUID().toString();
//
//        QuizSaga saga = new QuizSaga();
//        saga.setSagaId(sagaId);
//        saga.setStatus(SagaStatus.STARTED);
//
//        sagaRepository.save(saga);
//
//        try {
//
//            // STEP 1
//            QuestionValidationResponse response =
//                    questionClient.validateQuestions(
//                            request.getQuestionIds());
//
//            if (!response.isValid()) {
//
//                saga.setStatus(SagaStatus.FAILED);
//                saga.setFailureReason(
//                        "Invalid questions: "
//                                + response.getInvalidQuestionIds());
//
//                sagaRepository.save(saga);
//
//                throw new RuntimeException(
//                        "Question validation failed");
//            }
//
//            saga.setStatus(SagaStatus.QUESTIONS_VALIDATED);
//            sagaRepository.save(saga);
//
//            // STEP 2
//            Quiz quiz = new Quiz();
//            quiz.setTitle(request.getTitle());
//
//            Quiz savedQuiz = quizRepository.save(quiz);
//
//            saga.setQuizId(savedQuiz.getId().toString());
//            saga.setStatus(SagaStatus.QUIZ_CREATED);
//
//            sagaRepository.save(saga);
//
//            // STEP 3
//            saga.setStatus(SagaStatus.COMPLETED);
//            sagaRepository.save(saga);
//
//            return savedQuiz;
//
//        } catch (Exception e) {
//
//            saga.setStatus(SagaStatus.COMPENSATING);
//            saga.setFailureReason(e.getMessage());
//
//            sagaRepository.save(saga);
//
//            compensate(saga);
//
//            throw e;
//        }
//    }
//
//    private void compensate(QuizSaga saga) {
//
//        // compensation logic
//
//        saga.setStatus(SagaStatus.COMPENSATED);
//
//        sagaRepository.save(saga);
//    }
//}
