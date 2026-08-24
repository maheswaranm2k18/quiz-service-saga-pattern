package com.example.demo.saga;

public enum QuizSagaState {

    STARTED,

    QUESTIONS_GENERATED,

    QUESTIONS_VALIDATED,

    QUESTIONS_RESERVED,

    QUIZ_CREATED,

    COMPLETED,

    COMPENSATING,

    FAILED
}