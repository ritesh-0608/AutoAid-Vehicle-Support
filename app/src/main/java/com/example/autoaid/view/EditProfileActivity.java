package com.example.autoaid.view;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.autoaid.database.DatabaseHelper;
import com.example.autoaid.databinding.ActivityEditProfileBinding;
import com.example.autoaid.model.User;
import com.google.android.material.snackbar.Snackbar;

public class EditProfileActivity extends AppCompatActivity {
    private ActivityEditProfileBinding binding;
    private DatabaseHelper dbHelper;
    private String userEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityEditProfileBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        dbHelper = new DatabaseHelper(this);

        // Session Management: Get logged in email
        SharedPreferences prefs = getSharedPreferences("AutoAidPrefs", Context.MODE_PRIVATE);
        userEmail = prefs.getString("logged_in_email", null);

        if (userEmail != null) {
            loadUserProfile();
        } else {
            Toast.makeText(this, "Session Error. Please login again.", Toast.LENGTH_SHORT).show();
            finish();
        }

        binding.btnSaveProfile.setOnClickListener(v -> {
            updateUserProfile();
        });
    }

    private void loadUserProfile() {
        User user = dbHelper.getUserDetails(userEmail);
        if (user != null) {
            binding.etName.setText(user.getFullName());
            binding.etEmail.setText(user.getEmail());
            binding.etPhone.setText(user.getPhone());
            binding.etAge.setText(String.valueOf(user.getAge()));
            binding.etCarModel.setText(user.getCarModel());
        }
    }

    private void updateUserProfile() {
        String name = binding.etName.getText().toString().trim();
        String ageStr = binding.etAge.getText().toString().trim();
        String car = binding.etCarModel.getText().toString().trim();
        
        // Note: Email and Phone are read-only in UI, we use the session/stored values
        
        if (name.isEmpty() || ageStr.isEmpty() || car.isEmpty()) {
            Snackbar.make(binding.getRoot(), "All editable fields are required", Snackbar.LENGTH_SHORT).show();
            return;
        }

        int age;
        try {
            age = Integer.parseInt(ageStr);
        } catch (NumberFormatException e) {
            Snackbar.make(binding.getRoot(), "Invalid age", Snackbar.LENGTH_SHORT).show();
            return;
        }

        User userToUpdate = dbHelper.getUserDetails(userEmail);
        if (userToUpdate != null) {
            userToUpdate.setFullName(name);
            userToUpdate.setAge(age);
            userToUpdate.setCarModel(car);

            if (dbHelper.updateUser(userToUpdate)) {
                Snackbar.make(binding.getRoot(), "Profile Updated Successfully", Snackbar.LENGTH_LONG).show();
                binding.getRoot().postDelayed(this::finish, 1500);
            } else {
                Snackbar.make(binding.getRoot(), "Update Failed", Snackbar.LENGTH_SHORT).show();
            }
        }
    }
}
