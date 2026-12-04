package com.doj0.repository;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

import com.doj0.domain.enums.QuestionType;
import com.doj0.domain.model.IdentificationQuestion;
import com.doj0.domain.model.MultipleChoiceQuestion;
import com.doj0.domain.model.Question;
import com.doj0.domain.model.TrueFalseQuestion;

public class FileQuestionRepository implements QuestionRepository {

    @Override 
    public List<Question> loadQuestions() {
        Path path = Paths.get("questions/questions.csv");

        List<Question> questions = new ArrayList<>();

        try (BufferedReader reader = Files.newBufferedReader(path)) {
            String line; 

            reader.readLine();

            while ((line = reader.readLine()) != null) {
                String[] columns = line.split(",", -1);

                // ID
                String id = columns[0];
                
                // Type
                QuestionType type;
                try {
                    type = QuestionType.valueOf(columns[1]);
                } catch (IllegalArgumentException e) {
                    continue;
                }

                // Prompt
                String prompt = columns[2];

                // Choices
                List<String> choices = new ArrayList<>(
                    List.of(columns[3], columns[4], columns[5], columns[6])
                );

                // Correct Answer
                String correctAnswer = columns[7];

                // Points
                int points = Integer.parseInt(columns[8]);

                Question question = switch (type) {
                    case MULTIPLE_CHOICE -> new MultipleChoiceQuestion(
                        id, 
                        prompt, 
                        points, 
                        choices, 
                        correctAnswer
                    );
                  

                    case TRUE_FALSE -> new TrueFalseQuestion(
                        id, 
                        prompt, 
                        points, 
                        Boolean.parseBoolean(correctAnswer)  
                    );

                    case IDENTIFICATION -> new IdentificationQuestion(
                        id, 
                        prompt, 
                        points, 
                        correctAnswer
                    );  
                };

                questions.add(question);
            }
        } catch (IOException e) {
            throw new RuntimeException("Unable to read questions file", e);
        }
        
        return questions;
    }
}
