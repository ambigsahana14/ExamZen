package com.example.examzen;

import android.content.Intent;
import android.content.res.AssetManager;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class QuizActivity extends AppCompatActivity {

    private List<QuizQuestion> questionList = new ArrayList<>();
    private String subject;
    private String level;

    private TextView questionText;
    private RadioGroup optionsGroup;
    private Button nextButton;
    private Button previousButton;
    private Button submitButton;

    private int currentQuestionIndex = 0;
    private int score = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz);

        subject = getIntent().getStringExtra("exam_name");
        level = getIntent().getStringExtra("level");

        questionText = findViewById(R.id.question_text);
        optionsGroup = findViewById(R.id.options_group);
        nextButton = findViewById(R.id.btn_next);
        previousButton = findViewById(R.id.btn_previous);
        submitButton = findViewById(R.id.btn_submit);

        loadQuestionsFromJSON(subject, level);

        nextButton.setOnClickListener(v -> {
            checkAnswer();
            currentQuestionIndex++;
            if (currentQuestionIndex < questionList.size()) {
                displayQuestion(currentQuestionIndex);
            } else {
                nextButton.setVisibility(View.GONE);
                submitButton.setVisibility(View.VISIBLE);
            }
            if (currentQuestionIndex > 0) {
                previousButton.setVisibility(View.VISIBLE);
            }
        });

        previousButton.setOnClickListener(v -> {
            currentQuestionIndex--;
            if (currentQuestionIndex >= 0) {
                displayQuestion(currentQuestionIndex);
            }
            if (currentQuestionIndex == 0) {
                previousButton.setVisibility(View.GONE);
            }
            nextButton.setVisibility(View.VISIBLE);
            submitButton.setVisibility(View.GONE);
        });

        submitButton.setOnClickListener(v -> {
            checkAnswer();
            Intent intent = new Intent(QuizActivity.this, ScoreActivity.class);
            intent.putExtra("score", score);
            startActivity(intent);
            finish();
        });
    }

    private void loadQuestionsFromJSON(String subject, String level) {
        String fileName = "";
        switch (subject) {
            case "Computer science":
                fileName = "computer_science.json";
                break;
            case "Python":
                fileName = "python.json";
                break;
            case "C Programming":
                fileName = "c_programming.json";
                break;
            default:
                Toast.makeText(this, "Invalid subject", Toast.LENGTH_SHORT).show();
                return;
        }

        try {
            AssetManager assetManager = getAssets();
            InputStream inputStream = assetManager.open(fileName);
            int size = inputStream.available();
            byte[] buffer = new byte[size];
            inputStream.read(buffer);
            inputStream.close();

            String jsonStr = new String(buffer, StandardCharsets.UTF_8);
            JSONObject jsonObject = new JSONObject(jsonStr);
            JSONArray questions = jsonObject.getJSONArray("questions");

            for (int i = 0; i < questions.length(); i++) {
                JSONObject obj = questions.getJSONObject(i);
                String qLevel = obj.optString("level", "basic"); // Default is basic

                if (qLevel.equalsIgnoreCase(level)) {
                    JSONArray optionsArray = obj.getJSONArray("options");
                    String[] options = new String[optionsArray.length()];
                    for (int j = 0; j < optionsArray.length(); j++) {
                        options[j] = optionsArray.getString(j);
                    }
                    questionList.add(new QuizQuestion(
                            obj.getString("question"),
                            options,
                            obj.getString("answer")
                    ));
                }
            }

            if (!questionList.isEmpty()) {
                displayQuestion(currentQuestionIndex);
            } else {
                Toast.makeText(this, "No " + level + " questions found.", Toast.LENGTH_SHORT).show();
            }

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error loading questions", Toast.LENGTH_SHORT).show();
        }
    }

    private void displayQuestion(int index) {
        if (index < 0 || index >= questionList.size()) return;

        QuizQuestion currentQuestion = questionList.get(index);
        questionText.setText(currentQuestion.getQuestion());
        optionsGroup.clearCheck();

        String[] options = currentQuestion.getOptions();
        for (int i = 0; i < options.length; i++) {
            RadioButton radioButton = (RadioButton) optionsGroup.getChildAt(i);
            radioButton.setText(options[i]);
        }

        previousButton.setVisibility(index == 0 ? View.GONE : View.VISIBLE);
    }

    private void checkAnswer() {
        RadioButton selectedRadioButton = findViewById(optionsGroup.getCheckedRadioButtonId());
        if (selectedRadioButton != null) {
            String selectedAnswer = selectedRadioButton.getText().toString();
            QuizQuestion currentQuestion = questionList.get(currentQuestionIndex);
            if (selectedAnswer.equals(currentQuestion.getAnswer())) {
                score++;
            }
        }
    }
}
