package com.example.demo.feignclient;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.demo.dto.QuestionDTO;
import com.example.demo.dto.Response;
import com.example.demo.saga.QuestionValidationResponse;

/**
 * 
 * Here we mention the name of the service inside the @FeignClient
 * 
 **/
@FeignClient("QUESTION-SERVICE")
public interface FeignClientInterface {
	
	@GetMapping("/api/question/generate")
    ResponseEntity<List<Integer>> getQuestionsForQuiz(
            @RequestParam String category,
            @RequestParam Integer noOfQuestions);

    @PostMapping("/api/question/validate")
    QuestionValidationResponse validateQuestions(
            @RequestBody List<Integer> questionIds);

    @PostMapping("/api/question/reserve")
    ResponseEntity<Void> reserveQuestions(
            @RequestBody List<Integer> questionIds);

    @PostMapping("/api/question/release")
    ResponseEntity<Void> releaseQuestions(
            @RequestBody List<Integer> questionIds);

    @PostMapping("/api/question/getQuestions")
    ResponseEntity<List<QuestionDTO>> getQuestionFromId(
            @RequestBody List<Integer> questionIds);

    @PostMapping("/api/question/getScore")
    ResponseEntity<Integer> getScore(
            @RequestBody List<Response> response);

}
