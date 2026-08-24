package com.example.demo.saga;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class QuestionValidationResponse {
	
	 private boolean valid;

	    private List<Integer> invalidQuestionIds;

}
