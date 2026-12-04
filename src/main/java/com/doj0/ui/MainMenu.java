package com.doj0.ui;

import java.util.Scanner;

public class MainMenu {

    private final Scanner scanner;
    private final QuizMenu quizMenu;
    private boolean running;

    public MainMenu(Scanner scanner, QuizMenu quizMenu) {
        this.scanner = scanner;
        this.quizMenu = quizMenu;
        this.running = true;
    }

    public void start() {
        while (running) {
            printMenu();

            if (!scanner.hasNextLine()) {
                running = false;
                return;
            }

            String input = scanner.nextLine().trim();

            switch (input) {
                case "1" -> quizMenu.startQuiz();
                case "2" -> running = false;
                default -> System.out.println(
                    "Invalid choice. Please enter 1 or 2."
                );
            }
        }
    }

    private void printMenu() {
        System.out.println();
        System.out.println("=== Quiz Application ===");
        System.out.println("1) Start Quiz");
        System.out.println("2) Exit");
        System.out.print("Choose an option: ");
    }
}
