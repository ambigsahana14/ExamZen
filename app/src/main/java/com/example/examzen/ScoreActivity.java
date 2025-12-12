package com.example.examzen;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class ScoreActivity extends AppCompatActivity {

    private TextView scoreTextView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_score);

        scoreTextView = findViewById(R.id.tv_score);

        // Get the score passed from QuizActivity
        int score = getIntent().getIntExtra("score", 0);

        // Display the score with a congratulatory message
        scoreTextView.setText("Congratulations! Your score is: " + score);
    }
}
