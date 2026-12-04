package com.doj0.service;

import com.doj0.domain.model.QuizResult;
import com.doj0.writer.QuizResultWriter;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor 
public class QuizResultService {

    private final QuizResultWriter resultWriter;

    public void saveResult(QuizResult result) {
        resultWriter.saveResult(result);
    }

}
