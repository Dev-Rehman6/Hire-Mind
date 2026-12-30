package com.example.nexushr_candidates;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.speech.tts.TextToSpeech;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.nexushr_candidates.model.MockFeedbackRequest;
import com.example.nexushr_candidates.model.MockFeedbackResponse;
import com.example.nexushr_candidates.model.MockInterviewResponse;
import com.example.nexushr_candidates.model.MockQuestion;
import com.example.nexushr_candidates.network.ApiClient;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MockInterviewActivity extends AppCompatActivity implements TextToSpeech.OnInitListener {

    private static final int PERMISSION_REQUEST_RECORD_AUDIO = 101;

    private TextView tvRoleLevel, tvQuestionProgress, tvQuestionText, tvListeningStatus;
    private TextView tvFeedbackScore, tvFeedbackText;
    private EditText etAnswer;
    private MaterialCardView cardFeedback;
    private Button btnSubmitAnswer, btnNextQuestion, btnFinishSession, btnMic;

    private List<MockQuestion> questionList = new ArrayList<>();
    private int currentQuestionIndex = 0;
    private String candidateRole = "Software Engineer - AI Systems";
    private String candidateLevel = "JUNIOR";

    private TextToSpeech textToSpeech;
    private SpeechRecognizer speechRecognizer;
    private boolean isListening = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_mock_interview);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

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

        TextView tvRoleTitle = findViewById(R.id.tvRoleTitle);
        tvRoleLevel = findViewById(R.id.tvRoleLevel);
        tvQuestionProgress = findViewById(R.id.tvQuestionProgress);
        tvQuestionText = findViewById(R.id.tvQuestionText);
        tvListeningStatus = findViewById(R.id.tvListeningStatus);

        ImageView btnReadQuestion = findViewById(R.id.btnReadQuestion);
        etAnswer = findViewById(R.id.etAnswer);
        btnMic = findViewById(R.id.btnMic);

        cardFeedback = findViewById(R.id.cardFeedback);
        tvFeedbackScore = findViewById(R.id.tvFeedbackScore);
        tvFeedbackText = findViewById(R.id.tvFeedbackText);

        btnSubmitAnswer = findViewById(R.id.btnSubmitAnswer);
        btnNextQuestion = findViewById(R.id.btnNextQuestion);
        btnFinishSession = findViewById(R.id.btnFinishSession);

        tvRoleTitle.setText(candidateRole);
        tvRoleLevel.setText(candidateLevel);

        textToSpeech = new TextToSpeech(this, this);

        btnReadQuestion.setOnClickListener(v -> speakQuestion());
        btnMic.setOnClickListener(v -> checkVoicePermissionAndStart());

        btnSubmitAnswer.setOnClickListener(v -> submitAnswer());
        btnNextQuestion.setOnClickListener(v -> nextQuestion());
        btnFinishSession.setOnClickListener(v -> showSessionSummary());

        fetchInterviewQuestions();
    }

    private void fetchInterviewQuestions() {
        ApiClient.getApiService(this).getMockInterviewQuestions(candidateRole, candidateLevel).enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<MockInterviewResponse> call, @NonNull Response<MockInterviewResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    initInterview(response.body());
                } else {
                    Toast.makeText(MockInterviewActivity.this,
                            "Could not load mock interview questions (HTTP " + response.code() + ").",
                            Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<MockInterviewResponse> call, @NonNull Throwable t) {
                Toast.makeText(MockInterviewActivity.this,
                        "Unable to load mock interview questions: " + t.getLocalizedMessage(),
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    private void initInterview(MockInterviewResponse response) {
        if (response == null || response.getQuestions().isEmpty()) return;

        this.questionList = response.getQuestions();
        this.currentQuestionIndex = 0;
        displayQuestion(0);
    }

    private void displayQuestion(int index) {
        if (index < 0 || index >= questionList.size()) return;

        MockQuestion q = questionList.get(index);
        tvQuestionProgress.setText(String.format(Locale.getDefault(), "Question %d of %d", index + 1, questionList.size()));
        tvQuestionText.setText(q.getQuestionText());

        etAnswer.setText(q.getUserAnswer());
        cardFeedback.setVisibility(View.GONE);

        btnSubmitAnswer.setVisibility(View.VISIBLE);
        btnNextQuestion.setVisibility(View.GONE);
        btnFinishSession.setVisibility(View.GONE);
    }

    private void submitAnswer() {
        String answer = etAnswer.getText().toString().trim();
        if (answer.isEmpty()) {
            etAnswer.setError("Please provide an answer (text or voice) before submitting");
            etAnswer.requestFocus();
            return;
        }

        MockQuestion currentQ = questionList.get(currentQuestionIndex);
        currentQ.setUserAnswer(answer);

        MockFeedbackRequest request = new MockFeedbackRequest(
                currentQ.getId(),
                currentQ.getQuestionText(),
                answer,
                candidateRole,
                candidateLevel
        );

        ApiClient.getApiService(this).evaluateMockAnswer(request).enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<MockFeedbackResponse> call, @NonNull Response<MockFeedbackResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    showFeedback(currentQ, response.body());
                } else {
                    Toast.makeText(MockInterviewActivity.this,
                            "AI evaluation failed (HTTP " + response.code() + "). Your answer is still in the text field; try again.",
                            Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<MockFeedbackResponse> call, @NonNull Throwable t) {
                Toast.makeText(MockInterviewActivity.this,
                        "Could not reach the AI evaluation service: " + t.getLocalizedMessage(),
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    private void showFeedback(MockQuestion q, MockFeedbackResponse feedback) {
        q.setScore(feedback.getScore());
        q.setAiFeedback(feedback.getFeedbackText());

        tvFeedbackScore.setText(String.format(Locale.getDefault(), "Score: %d%%", feedback.getScore()));
        tvFeedbackText.setText(feedback.getFeedbackText() + "\n\nStrengths: " + feedback.getStrengths() + "\nImprovement: " + feedback.getImprovements());
        cardFeedback.setVisibility(View.VISIBLE);

        btnSubmitAnswer.setVisibility(View.GONE);

        if (currentQuestionIndex < questionList.size() - 1) {
            btnNextQuestion.setVisibility(View.VISIBLE);
            btnFinishSession.setVisibility(View.GONE);
        } else {
            btnNextQuestion.setVisibility(View.GONE);
            btnFinishSession.setVisibility(View.VISIBLE);
        }
    }

    private void nextQuestion() {
        if (currentQuestionIndex < questionList.size() - 1) {
            currentQuestionIndex++;
            displayQuestion(currentQuestionIndex);
        }
    }

    private void speakQuestion() {
        if (textToSpeech != null && !questionList.isEmpty() && currentQuestionIndex < questionList.size()) {
            String text = questionList.get(currentQuestionIndex).getQuestionText();
            textToSpeech.speak(text, TextToSpeech.QUEUE_FLUSH, null, "QuestionTTS");
        }
    }

    private void checkVoicePermissionAndStart() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.RECORD_AUDIO}, PERMISSION_REQUEST_RECORD_AUDIO);
        } else {
            startSpeechRecognition();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_RECORD_AUDIO) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                startSpeechRecognition();
            } else {
                Toast.makeText(this, "Microphone permission is required for voice practice", Toast.LENGTH_LONG).show();
                tvListeningStatus.setText("* Voice permission denied. Type your answer instead.");
            }
        }
    }

    private void startSpeechRecognition() {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            Toast.makeText(this, "Speech recognition is not supported on this device", Toast.LENGTH_SHORT).show();
            return;
        }

        if (speechRecognizer == null) {
            speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this);
            speechRecognizer.setRecognitionListener(new RecognitionListener() {
                @Override
                public void onReadyForSpeech(Bundle params) {
                    isListening = true;
                    tvListeningStatus.setText("Listening... Speak your answer clearly now");
                    btnMic.setText("Listening...");
                }

                @Override
                public void onBeginningOfSpeech() {}
                @Override
                public void onRmsChanged(float rmsdB) {}
                @Override
                public void onBufferReceived(byte[] buffer) {}
                @Override
                public void onEndOfSpeech() {
                    isListening = false;
                    tvListeningStatus.setText("* Processing voice input...");
                    btnMic.setText("Voice Input");
                }

                @Override
                public void onError(int error) {
                    isListening = false;
                    tvListeningStatus.setText("* Speech recognition error. Try speaking again or type response.");
                    btnMic.setText("Voice Input");
                }

                @Override
                public void onResults(Bundle results) {
                    isListening = false;
                    btnMic.setText("Voice Input");
                    ArrayList<String> matches = results.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                    if (matches != null && !matches.isEmpty()) {
                        String spokenText = matches.get(0);
                        String currentText = etAnswer.getText().toString().trim();
                        if (currentText.isEmpty()) {
                            etAnswer.setText(spokenText);
                        } else {
                            etAnswer.setText(currentText + " " + spokenText);
                        }
                        tvListeningStatus.setText("Voice recorded successfully! Review and tap Submit Answer.");
                    }
                }

                @Override
                public void onPartialResults(Bundle partialResults) {}
                @Override
                public void onEvent(int eventType, Bundle params) {}
            });
        }

        Intent speechIntent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        speechIntent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        speechIntent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault());
        speechIntent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak your answer...");

        speechRecognizer.startListening(speechIntent);
    }

    private void showSessionSummary() {
        int totalScore = 0;
        int count = 0;
        for (MockQuestion q : questionList) {
            if (q.isAnswered()) {
                totalScore += q.getScore();
                count++;
            }
        }
        int avgScore = count > 0 ? totalScore / count : 0;

        String summaryMsg = "Completed " + count + " of " + questionList.size() + " interview questions.\n\n" +
                (count > 0 ? "Average Evaluation Score: " + avgScore + "%" :
                        "No answers have received an AI evaluation yet.");

        new AlertDialog.Builder(this)
                .setTitle("Mock Interview Completed")
                .setMessage(summaryMsg)
                .setCancelable(false)
                .setPositiveButton("Return to Dashboard", (dialog, which) -> finish())
                .setNegativeButton("Restart Session", (dialog, which) -> {
                    currentQuestionIndex = 0;
                    for (MockQuestion q : questionList) {
                        q.setUserAnswer("");
                        q.setScore(0);
                    }
                    displayQuestion(0);
                })
                .show();
    }

    private void confirmExit() {
        new AlertDialog.Builder(this)
                .setTitle("Exit Mock Interview?")
                .setMessage("Your current interview practice session will end.")
                .setPositiveButton("Exit", (dialog, which) -> finish())
                .setNegativeButton("Continue", null)
                .show();
    }

    @Override
    public void onInit(int status) {
        if (status == TextToSpeech.SUCCESS) {
            textToSpeech.setLanguage(Locale.US);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (textToSpeech != null) {
            textToSpeech.stop();
            textToSpeech.shutdown();
        }
        if (speechRecognizer != null) {
            speechRecognizer.destroy();
        }
    }
}