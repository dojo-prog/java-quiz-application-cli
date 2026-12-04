package com.doj0.domain.model;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import com.doj0.domain.enums.QuizSessionStatus;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter 
@AllArgsConstructor 
public class QuizSession {
    
    private String sessionId;
    private List<Question> questions;
    private Map<String, String> answers;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
    private QuizSessionStatus status;
    
    public void addAnswer(String questionId, String answer) {
        answers.put(questionId, answer);
    }

    public void complete() {
        completedAt = LocalDateTime.now();
        status = QuizSessionStatus.COMPLETED;
    }
}
