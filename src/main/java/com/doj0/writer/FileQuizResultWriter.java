package com.doj0.writer;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

import com.doj0.domain.model.QuizResult;

public class FileQuizResultWriter implements QuizResultWriter {

    private final Path path;

    public FileQuizResultWriter() {
        path = Path.of("results/quiz-results.csv");
    }

    public FileQuizResultWriter(Path path) {
        this.path = path;
    }

    @Override 
    public void saveResult(QuizResult result) {

        try {
            Files.createDirectories(path.getParent());

            boolean writeHeader = 
                !Files.exists(path) || Files.size(path) == 0;

            StringBuilder content = new StringBuilder();

            if (writeHeader) {
                content.append(
                    "sessionId,totalQuestions,correctAnswers," +
                    "incorrectAnswers,maxPoints,earnedPoints," +
                    "percentage,completedAt\n" 
                );
            }

            content.append(String.join(",", 
                result.getSessionId(),
                String.valueOf(result.getTotalQuestions()),
                String.valueOf(result.getCorrectAnswers()),
                String.valueOf(result.getIncorrectAnswers()),
                String.valueOf(result.getMaxPoints()),
                String.valueOf(result.getEarnedPoints()),
                String.valueOf(result.getPercentage()),
                String.valueOf(result.getCompletedAt())
            ));

            content.append(System.lineSeparator());

            Files.writeString(
                path, 
                content.toString(), 
                StandardOpenOption.CREATE,
                StandardOpenOption.APPEND
            );

        } catch (IOException e) {
            throw new RuntimeException(
                "Unable to save quiz result"
            );
        }
    }
}
