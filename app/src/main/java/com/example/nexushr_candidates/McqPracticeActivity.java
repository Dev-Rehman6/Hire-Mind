package com.example.nexushr_candidates;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.nexushr_candidates.model.McqAttemptHistory;
import com.example.nexushr_candidates.model.McqAttemptRequest;
import com.example.nexushr_candidates.model.McqQuestion;
import com.example.nexushr_candidates.model.McqQuizResponse;
import com.example.nexushr_candidates.network.ApiClient;
import com.example.nexushr_candidates.utils.TokenManager;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class McqPracticeActivity extends AppCompatActivity {

    private TextView tvQuestionProgress, tvTimer, tvQuestionText;
    private ProgressBar progressQuiz;
    private RadioGroup rgOptions;
    private RadioButton rbOptionA, rbOptionB, rbOptionC, rbOptionD;
    private Button btnPrevious, btnNext, btnSubmitQuiz;

    private List<McqQuestion> questionList = new ArrayList<>();
    private int currentQuestionIndex = 0;
    private String candidateRole = "Software Engineer - AI Systems";
    private String candidateLevel = "JUNIOR";
    private CountDownTimer countDownTimer;
    private int timeLimitSeconds = 600;
    private int secondsElapsed = 0;
    private boolean isSubmitted = false;
    private TokenManager tokenManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_mcq_practice);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        tokenManager = new TokenManager(this);

        if (getIntent() != null) {
            if (getIntent().hasExtra("jobRole")) {
                candidateRole = getIntent().getStringExtra("jobRole");
            }
            if (getIntent().hasExtra("jobLevel")) {
                candidateLevel = getIntent().getStringExtra("jobLevel");
            }
        }

        ImageView ivBack = findViewById(R.id.ivBack);
        ivBack.setOnClickListener(v -> confirmExit());

        ImageView btnHistory = findViewById(R.id.btnHistory);
        btnHistory.setOnClickListener(v -> {
            Intent intent = new Intent(McqPracticeActivity.this, McqHistoryActivity.class);
            startActivity(intent);
        });

        tvQuestionProgress = findViewById(R.id.tvQuestionProgress);
        tvTimer = findViewById(R.id.tvTimer);
        progressQuiz = findViewById(R.id.progressQuiz);

        tvQuestionText = findViewById(R.id.tvQuestionText);
        rgOptions = findViewById(R.id.rgOptions);
        rbOptionA = findViewById(R.id.rbOptionA);
        rbOptionB = findViewById(R.id.rbOptionB);
        rbOptionC = findViewById(R.id.rbOptionC);
        rbOptionD = findViewById(R.id.rbOptionD);

        btnPrevious = findViewById(R.id.btnPrevious);
        btnNext = findViewById(R.id.btnNext);
        btnSubmitQuiz = findViewById(R.id.btnSubmitQuiz);

        btnPrevious.setOnClickListener(v -> {
            if (currentQuestionIndex > 0) {
                saveCurrentSelection();
                currentQuestionIndex--;
                displayQuestion(currentQuestionIndex);
            }
        });

        btnNext.setOnClickListener(v -> {
            if (currentQuestionIndex < questionList.size() - 1) {
                saveCurrentSelection();
                currentQuestionIndex++;
                displayQuestion(currentQuestionIndex);
            }
        });

        btnSubmitQuiz.setOnClickListener(v -> {
            saveCurrentSelection();
            confirmSubmit();
        });

        rgOptions.setOnCheckedChangeListener((group, checkedId) -> {
            if (isSubmitted) return;
            McqQuestion current = questionList.get(currentQuestionIndex);
            if (checkedId == R.id.rbOptionA) current.setSelectedOptionIndex(0);
            else if (checkedId == R.id.rbOptionB) current.setSelectedOptionIndex(1);
            else if (checkedId == R.id.rbOptionC) current.setSelectedOptionIndex(2);
            else if (checkedId == R.id.rbOptionD) current.setSelectedOptionIndex(3);
        });

        fetchQuizQuestions();
    }

    private void fetchQuizQuestions() {
        ApiClient.getApiService(this).getMcqQuestions(candidateRole, candidateLevel).enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<McqQuizResponse> call, @NonNull Response<McqQuizResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    initQuiz(response.body());
                } else {
                    Toast.makeText(McqPracticeActivity.this,
                            "Could not load practice questions (HTTP " + response.code() + "). Check the MCQ API with the backend team.",
                            Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<McqQuizResponse> call, @NonNull Throwable t) {
                Toast.makeText(McqPracticeActivity.this,
                        "Unable to load MCQ questions: " + t.getLocalizedMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void initQuiz(McqQuizResponse quizResponse) {
        if (quizResponse == null || quizResponse.getQuestions().isEmpty()) return;

        this.questionList = quizResponse.getQuestions();
        this.timeLimitSeconds = quizResponse.getTimeLimitSeconds();
        this.currentQuestionIndex = 0;

        progressQuiz.setMax(questionList.size());
        startTimer(timeLimitSeconds);
        displayQuestion(0);
    }

    private void displayQuestion(int index) {
        if (index < 0 || index >= questionList.size()) return;

        McqQuestion question = questionList.get(index);
        tvQuestionProgress.setText(String.format(Locale.getDefault(), "Question %d of %d", index + 1, questionList.size()));
        progressQuiz.setProgress(index + 1);

        tvQuestionText.setText(question.getQuestionText());

        rbOptionA.setText("A. " + question.getOptionA());
        rbOptionB.setText("B. " + question.getOptionB());
        rbOptionC.setText("C. " + question.getOptionC());
        rbOptionD.setText("D. " + question.getOptionD());

        rgOptions.setOnCheckedChangeListener(null);
        rgOptions.clearCheck();

        int selected = question.getSelectedOptionIndex();
        if (selected == 0) rbOptionA.setChecked(true);
        else if (selected == 1) rbOptionB.setChecked(true);
        else if (selected == 2) rbOptionC.setChecked(true);
        else if (selected == 3) rbOptionD.setChecked(true);

        rgOptions.setOnCheckedChangeListener((group, checkedId) -> {
            if (isSubmitted) return;
            if (checkedId == R.id.rbOptionA) question.setSelectedOptionIndex(0);
            else if (checkedId == R.id.rbOptionB) question.setSelectedOptionIndex(1);
            else if (checkedId == R.id.rbOptionC) question.setSelectedOptionIndex(2);
            else if (checkedId == R.id.rbOptionD) question.setSelectedOptionIndex(3);
        });

        btnPrevious.setEnabled(index > 0);

        if (index == questionList.size() - 1) {
            btnNext.setVisibility(View.GONE);
            btnSubmitQuiz.setVisibility(View.VISIBLE);
        } else {
            btnNext.setVisibility(View.VISIBLE);
            btnSubmitQuiz.setVisibility(View.GONE);
        }
    }

    private void saveCurrentSelection() {
        if (questionList.isEmpty() || currentQuestionIndex >= questionList.size()) return;
        McqQuestion current = questionList.get(currentQuestionIndex);

        int checkedId = rgOptions.getCheckedRadioButtonId();
        if (checkedId == R.id.rbOptionA) current.setSelectedOptionIndex(0);
        else if (checkedId == R.id.rbOptionB) current.setSelectedOptionIndex(1);
        else if (checkedId == R.id.rbOptionC) current.setSelectedOptionIndex(2);
        else if (checkedId == R.id.rbOptionD) current.setSelectedOptionIndex(3);
    }

    private void startTimer(int seconds) {
        if (countDownTimer != null) countDownTimer.cancel();

        countDownTimer = new CountDownTimer(seconds * 1000L, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                secondsElapsed++;
                long totalSecs = millisUntilFinished / 1000;
                long mins = totalSecs / 60;
                long secs = totalSecs % 60;
                tvTimer.setText(String.format(Locale.getDefault(), "%02d:%02d", mins, secs));
            }

            @Override
            public void onFinish() {
                tvTimer.setText("00:00");
                Toast.makeText(McqPracticeActivity.this, "Time is up! Submitting test...", Toast.LENGTH_LONG).show();
                saveCurrentSelection();
                submitQuiz();
            }
        }.start();
    }

    private void confirmSubmit() {
        int unanswered = 0;
        for (McqQuestion q : questionList) {
            if (!q.isAnswered()) unanswered++;
        }

        String msg = unanswered > 0 ?
                "You have " + unanswered + " unanswered question(s). Submit test now?" :
                "Are you sure you want to submit your test?";

        new AlertDialog.Builder(this)
                .setTitle("Submit Assessment")
                .setMessage(msg)
                .setPositiveButton("Submit", (dialog, which) -> submitQuiz())
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void submitQuiz() {
        if (isSubmitted) return;
        isSubmitted = true;
        if (countDownTimer != null) countDownTimer.cancel();

        int correctCount = 0;
        int totalQuestions = questionList.size();

        for (McqQuestion q : questionList) {
            if (q.isCorrect()) {
                correctCount++;
            }
        }

        int scorePercentage = totalQuestions > 0 ? (correctCount * 100) / totalQuestions : 0;
        String status = scorePercentage >= 70 ? "PASSED" : "NEEDS PRACTICE";
        String candidateEmail = tokenManager != null ? tokenManager.getUserEmail() : "";

        McqAttemptRequest attemptRequest = new McqAttemptRequest(
                candidateEmail,
                candidateRole,
                candidateLevel,
                scorePercentage,
                correctCount,
                totalQuestions,
                secondsElapsed,
                System.currentTimeMillis()
        );

        final int finalScorePercentage = scorePercentage;
        final int finalCorrectCount = correctCount;
        final int finalTotalQuestions = totalQuestions;
        final String finalStatus = status;

        // Submit attempt to backend practice_attempts table
        ApiClient.getApiService(this).submitMcqAttempt(attemptRequest).enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<McqAttemptHistory> call, @NonNull Response<McqAttemptHistory> response) {
                showResultsDialog(finalScorePercentage, finalCorrectCount, finalTotalQuestions, finalStatus, response.isSuccessful());
            }

            @Override
            public void onFailure(@NonNull Call<McqAttemptHistory> call, @NonNull Throwable t) {
                showResultsDialog(finalScorePercentage, finalCorrectCount, finalTotalQuestions, finalStatus, false);
            }
        });
    }

    private void showResultsDialog(int scorePercentage, int correctCount, int totalQuestions, String status, boolean savedToBackend) {
        String dbMessage = savedToBackend ?
                "Attempt accepted by the backend." :
                "Not saved to the backend. This score is only displayed here.";

        String alertMessage = "Score: " + scorePercentage + "%\n" +
                "Result: " + status + "\n" +
                "Correct Answers: " + correctCount + " / " + totalQuestions + "\n\n" +
                dbMessage;

        new AlertDialog.Builder(this)
                .setTitle("Test Results")
                .setMessage(alertMessage)
                .setCancelable(false)
                .setPositiveButton("View History", (dialog, which) -> {
                    Intent intent = new Intent(McqPracticeActivity.this, McqHistoryActivity.class);
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton("Done", (dialog, which) -> finish())
                .show();
    }

    private void confirmExit() {
        if (isSubmitted) {
            finish();
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle("Exit Test?")
                .setMessage("Your test progress will be lost if you exit now.")
                .setPositiveButton("Exit", (dialog, which) -> finish())
                .setNegativeButton("Continue Test", null)
                .show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (countDownTimer != null) countDownTimer.cancel();
    }
}