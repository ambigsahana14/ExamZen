package com.example.examzen;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

public class ProfileActivity extends AppCompatActivity {

    EditText nameEditText, dobEditText, contactEditText, educationEditText;
    RadioGroup genderGroup;
    Button saveButton;
    DBHelper dbHelper;
    String userEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        nameEditText = findViewById(R.id.nameEditText);
        dobEditText = findViewById(R.id.dobEditText);
        contactEditText = findViewById(R.id.contactEditText);
        educationEditText = findViewById(R.id.educationEditText);
        genderGroup = findViewById(R.id.genderGroup);
        saveButton = findViewById(R.id.saveButton);

        dbHelper = new DBHelper(this);

        userEmail = getIntent().getStringExtra("email");

        if (userEmail == null || userEmail.isEmpty()) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(ProfileActivity.this, LoginActivity.class));
            finish();
            return;
        }

        Cursor cursor = dbHelper.getUserProfile(userEmail);
        if (cursor != null && cursor.moveToFirst()) {
            nameEditText.setText(cursor.getString(cursor.getColumnIndexOrThrow("name")));
            dobEditText.setText(cursor.getString(cursor.getColumnIndexOrThrow("dob")));
            contactEditText.setText(cursor.getString(cursor.getColumnIndexOrThrow("contact")));
            educationEditText.setText(cursor.getString(cursor.getColumnIndexOrThrow("education")));

            String gender = cursor.getString(cursor.getColumnIndexOrThrow("gender"));
            if ("Male".equalsIgnoreCase(gender)) genderGroup.check(R.id.male);
            else if ("Female".equalsIgnoreCase(gender)) genderGroup.check(R.id.female);

            cursor.close();
        }

        saveButton.setOnClickListener(v -> {
            String name = nameEditText.getText().toString().trim();
            String dob = dobEditText.getText().toString().trim();
            String contact = contactEditText.getText().toString().trim();
            String education = educationEditText.getText().toString().trim();
            int selectedId = genderGroup.getCheckedRadioButtonId();
            RadioButton selectedGender = findViewById(selectedId);
            String gender = selectedGender != null ? selectedGender.getText().toString() : "";

            if (name.isEmpty() || dob.isEmpty() || contact.isEmpty() || education.isEmpty() || gender.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            boolean updated = dbHelper.updateUserProfile(userEmail, name, contact, dob, education, gender);
            if (updated) {
                Toast.makeText(this, "Profile updated successfully", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(ProfileActivity.this, SelectTestActivity.class).putExtra("email", userEmail));
                finish();
            } else {
                Toast.makeText(this, "Failed to update profile", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
