package com.example.examzen;
public class QuizQuestion {
    private String question;
    private String[] options; // Array to store options
    private String answer;

    // Constructor to handle options array
    public QuizQuestion(String question, String[] options, String answer) {
        this.question = question;
        this.options = options;
        this.answer = answer;
    }

    public String getQuestion() {
        return question;
    }

    public String[] getOptions() {
        return options;
    }

    public String getAnswer() {
        return answer;
    }
}
