package com.doj0.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.doj0.domain.model.Question;

public class FileQuestionRepositoryTest {

    private FileQuestionRepository fileQuestionRepository;

    @BeforeEach 
    void setup() {
        fileQuestionRepository = new FileQuestionRepository();
    }

    @Test 
    public void shouldLoadQuestions() {
        List<Question> questions =
            fileQuestionRepository.loadQuestions();

        assertNotNull(questions);
        assertEquals(20, questions.size());
    }
    
}
