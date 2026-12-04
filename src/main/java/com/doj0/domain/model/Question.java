package com.doj0.domain.model;

import com.doj0.domain.enums.QuestionType;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter 
@AllArgsConstructor 
public abstract class Question {

    private String id; 
    private String prompt; 
    private int points; 
    private QuestionType type; 
    
    public abstract boolean isCorrect(String answer);
}
