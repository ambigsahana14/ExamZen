package com.example.examzen;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class SelectTestActivity extends AppCompatActivity {

    Spinner subjectSpinner, levelSpinner;
    Button startTestButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_select_test);

        subjectSpinner = findViewById(R.id.subjectSpinner);
        levelSpinner = findViewById(R.id.levelSpinner);
        startTestButton = findViewById(R.id.startButton);

        // Subject options
        String[] subjects = {"Computer Science", "Python", "C Programming"};
        ArrayAdapter<String> subjectAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, subjects);
        subjectAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        subjectSpinner.setAdapter(subjectAdapter);

        // Level options
        String[] levels = {"Easy", "Medium", "Hard"};
        ArrayAdapter<String> levelAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, levels);
        levelAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        levelSpinner.setAdapter(levelAdapter);

        // Button click
        startTestButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String selectedSubject = subjectSpinner.getSelectedItem().toString();
                String selectedLevel = levelSpinner.getSelectedItem().toString();

                if (selectedSubject.isEmpty() || selectedLevel.isEmpty()) {
                    Toast.makeText(SelectTestActivity.this, "Please select subject and level", Toast.LENGTH_SHORT).show();
                } else {
                    Intent intent = new Intent(SelectTestActivity.this, QuizActivity.class);
                    intent.putExtra("exam_name", selectedSubject);
                    intent.putExtra("exam_level", selectedLevel);
                    startActivity(intent);
                }
            }
        });
    }
}
