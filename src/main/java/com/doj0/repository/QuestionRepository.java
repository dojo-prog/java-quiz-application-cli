package com.doj0.repository;

import java.util.List;

import com.doj0.domain.model.Question;

public interface QuestionRepository {

    List<Question> loadQuestions();
}
