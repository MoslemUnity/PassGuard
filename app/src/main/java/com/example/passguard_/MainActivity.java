package com.example.passguard_;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

public class MainActivity extends AppCompatActivity {

    private TextView tvSuggestedPassword, tvStrengthLabel, tvFeedback;
    private TextView tvSuggestedCrackTime, tvCrackTime;
    private EditText etPassword;
    private ProgressBar strengthProgress;
    private Button btnGenerate, btnCopySuggested, btnAnalyze, btnCopyInput;
    private LinearLayout resultContainer;

    private PasswordGenerator passwordGenerator;
    private PasswordStrengthAnalyzer strengthAnalyzer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViews();
        initHelpers();

        generateAndDisplayNewPassword();

        btnGenerate.setOnClickListener(v -> generateAndDisplayNewPassword());

        btnCopySuggested.setOnClickListener(v -> {
            copyToClipboard(tvSuggestedPassword.getText().toString());
            Toast.makeText(this, "پیشنهاد کپی شد", Toast.LENGTH_SHORT).show();
        });

        btnAnalyze.setOnClickListener(v -> analyzePassword());

        btnCopyInput.setOnClickListener(v -> {
            String inputPass = etPassword.getText().toString();
            if (!inputPass.isEmpty()) {
                copyToClipboard(inputPass);
                Toast.makeText(this, "پسورد وارد شده کپی شد", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "هیچ پسوردی وارد نشده", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void initViews() {
        tvSuggestedPassword = findViewById(R.id.tvSuggestedPassword);
        btnGenerate = findViewById(R.id.btnGenerate);
        btnCopySuggested = findViewById(R.id.btnCopySuggested);
        etPassword = findViewById(R.id.etPassword);
        btnAnalyze = findViewById(R.id.btnAnalyze);
        btnCopyInput = findViewById(R.id.btnCopyInput);
        strengthProgress = findViewById(R.id.strengthProgress);
        tvStrengthLabel = findViewById(R.id.tvStrengthLabel);
        tvFeedback = findViewById(R.id.tvFeedback);
        resultContainer = findViewById(R.id.resultContainer);
        tvSuggestedCrackTime = findViewById(R.id.tvSuggestedCrackTime);
        tvCrackTime = findViewById(R.id.tvCrackTime);
    }

    private void initHelpers() {
        passwordGenerator = new PasswordGenerator();
        strengthAnalyzer = new PasswordStrengthAnalyzer();
    }

    private void generateAndDisplayNewPassword() {
        String newPass = passwordGenerator.generateStrongPassword(14);
        tvSuggestedPassword.setText(newPass);
        String crackEstimate = strengthAnalyzer.estimateCrackTime(newPass);
        tvSuggestedCrackTime.setText("⏱️ زمان تخمینی برای شکستن: " + crackEstimate);
    }

    private void analyzePassword() {
        String password = etPassword.getText().toString();
        if (password.isEmpty()) {
            Toast.makeText(this, "لطفاً پسورد خود را وارد کنید", Toast.LENGTH_SHORT).show();
            return;
        }

        PasswordStrengthAnalyzer.StrengthResult result = strengthAnalyzer.analyze(password);

        strengthProgress.setProgress(result.score);
        tvStrengthLabel.setText(result.strengthText);

        int color;
        if (result.score < 40) color = ContextCompat.getColor(this, R.color.weak);
        else if (result.score < 70) color = ContextCompat.getColor(this, R.color.moderate);
        else color = ContextCompat.getColor(this, R.color.strong);
        strengthProgress.getProgressDrawable().setColorFilter(color, android.graphics.PorterDuff.Mode.SRC_IN);

        tvFeedback.setText(result.feedback);
        tvCrackTime.setText("⏱️ زمان تخمینی برای شکستن: " + result.crackTimeEstimate);
        resultContainer.setVisibility(View.VISIBLE);
    }

    private void copyToClipboard(String text) {
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("Password", text);
        clipboard.setPrimaryClip(clip);
    }
}