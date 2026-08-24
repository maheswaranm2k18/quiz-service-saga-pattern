package com.example.demo;

import org.springframework.boot.SpringApplication;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

//┌────────────────┬──────────────────────────────────┐
//│ Pattern        │ Purpose                          │
//├────────────────┼──────────────────────────────────┤
//│ Retry          │ Try failed request again         │
//│ CircuitBreaker │ Stop calling failing service    │
//│ RateLimiter    │ Limit requests per time period  │
//│ TimeLimiter    │ Limit execution time             │
//│ Bulkhead       │ Limit concurrent executions     │
//└────────────────┴──────────────────────────────────┘

@SpringBootApplication
@EnableFeignClients
public class QuizServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(QuizServiceApplication.class, args);
	}

}
