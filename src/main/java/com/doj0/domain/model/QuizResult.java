package com.doj0.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter 
@Setter 
@AllArgsConstructor 
public class QuizResult {

    private String sessionId; 
    private int totalQuestions; 
    private int correctAnswers; 
    private int incorrectAnswers; 
    private int maxPoints; 
    private int earnedPoints; 
    private BigDecimal percentage; 
    private LocalDateTime completedAt; 
}
