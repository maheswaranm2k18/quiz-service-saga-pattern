package com.example.demo.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.QuestionDTO;
import com.example.demo.dto.QuizDTO;
import com.example.demo.dto.Response;
import com.example.demo.entity.Quiz;
import com.example.demo.feignclient.FeignClientInterface;
import com.example.demo.saga.QuizSagaOrchestrator;
import com.example.demo.service.QuizService;

@RestController
@RequestMapping("/api/quiz")
public class QuizController {

    private final QuizService quizService;
    private final QuizSagaOrchestrator sagaOrchestrator;

    public QuizController(
            QuizService quizService,
            QuizSagaOrchestrator sagaOrchestrator) {

        this.quizService = quizService;
        this.sagaOrchestrator = sagaOrchestrator;
    }

    @PostMapping
    public ResponseEntity<Quiz> createQuiz(
            @RequestBody QuizDTO request) {

        Quiz quiz =
                sagaOrchestrator.createQuiz(request);

        return ResponseEntity.ok(quiz);
    }

    @GetMapping("/getQuiz/{id}")
    public ResponseEntity<List<QuestionDTO>> getQuizQuestion(
            @PathVariable Integer id) {

        return quizService.getQuizQuestions(id);
    }

    @PostMapping("/submit/{id}")
    public ResponseEntity<Integer> submitQuiz(
            @PathVariable Integer id,
            @RequestBody List<Response> response) {

        return quizService.calculateResult(id, response);
    }
}
