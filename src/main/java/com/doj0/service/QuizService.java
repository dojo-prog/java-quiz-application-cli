package com.doj0.service;

import com.doj0.domain.model.QuizResult;
import com.doj0.domain.model.QuizSession;
import com.doj0.repository.QuestionRepository;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor 
public class QuizService {

    private QuestionRepository questionRepository;

    private QuizSession currentSession;

    public void startQuiz() {}

    public void submitAnswer() {}

    public QuizResult completeQuiz() {
        return null;
    }

    public QuizSession getCurrentSession() {
        return null; 
    }

    // Helper

    public String generateSessionId() {
        return "";
    }
}
