package com.example.demo.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.example.demo.dto.QuestionDTO;
import com.example.demo.dto.Response;
import com.example.demo.entity.Quiz;
import com.example.demo.feignclient.FeignClientInterface;
import com.example.demo.repo.QuizRepo;

@Service
public class QuizService {
	
	@Autowired
	QuizRepo quizRepo;
	
	@Autowired
	FeignClientInterface feignClient;
	
	public ResponseEntity<String> createQuiz(String category, int noOfQuestion, String title) {
		List<Integer> question = feignClient.getQuestionsForQuiz(category, noOfQuestion).getBody();
		Quiz quiz = new Quiz();
		quiz.setTitle(title);
		quiz.setQuestion(question);
		quizRepo.save(quiz);
		return new ResponseEntity<>("Quiz created successfully", HttpStatus.OK);
	}
	
	public ResponseEntity<List<QuestionDTO>> getQuizQuestions(Integer id) {
		// TODO Auto-generated method stub
		Quiz quiz = quizRepo.findById(id).get();
		List<Integer> ids = quiz.getQuestion();

		ResponseEntity<List<QuestionDTO>> questionList = feignClient.getQuestionFromId(ids);

		return questionList;
	}

	public ResponseEntity<Integer> calculateResult(Integer id, List<Response> response) {
		// TODO Auto-generated method stub
		ResponseEntity<Integer> score = feignClient.getScore(response);
		return score;
	}

}
