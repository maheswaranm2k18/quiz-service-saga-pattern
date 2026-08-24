package com.example.demo.entity;

import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Data;

@Entity
@Data
public class Quiz {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id")
	private Integer id;
	
	private String title;
	
//	@ManyToMany
//	private List<Question> question;
	
	@ElementCollection
//	Here we use element collection instead of ManyToMany bcz ElementCollection is used for same data type, ManyToMany used for entity relationship
	private List<Integer> question;

}
