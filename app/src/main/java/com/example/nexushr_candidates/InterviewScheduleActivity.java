package com.example.nexushr_candidates;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.nexushr_candidates.model.InterviewScheduleResponse;
import com.example.nexushr_candidates.network.ApiClient;

import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class InterviewScheduleActivity extends AppCompatActivity {

    private TextView tvRoleTitle, tvRoleLevel, tvCountdownTimer;
    private TextView tvScheduleStatus, tvScheduleDateTime, tvScheduleType, tvMeetingLink;
    private LinearLayout layoutScheduledContent, layoutEmptyState;
    private ProgressBar progressBar;

    private String candidateRole = "Software Engineer - AI Systems";
    private String candidateLevel = "JUNIOR";
    private CountDownTimer countDownTimer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_interview_schedule);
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
        ivBack.setOnClickListener(v -> finish());

        ImageView btnRefresh = findViewById(R.id.btnRefresh);
        btnRefresh.setOnClickListener(v -> fetchSchedule());

        tvRoleTitle = findViewById(R.id.tvRoleTitle);
        tvRoleLevel = findViewById(R.id.tvRoleLevel);
        tvCountdownTimer = findViewById(R.id.tvCountdownTimer);

        tvScheduleStatus = findViewById(R.id.tvScheduleStatus);
        tvScheduleDateTime = findViewById(R.id.tvScheduleDateTime);
        tvScheduleType = findViewById(R.id.tvScheduleType);
        tvMeetingLink = findViewById(R.id.tvMeetingLink);

        layoutScheduledContent = findViewById(R.id.layoutScheduledContent);
        layoutEmptyState = findViewById(R.id.layoutEmptyState);
        progressBar = findViewById(R.id.progressBar);
        Button btnJoinMeeting = findViewById(R.id.btnJoinMeeting);

        tvRoleTitle.setText(candidateRole);
        tvRoleLevel.setText(candidateLevel);

        btnJoinMeeting.setOnClickListener(v -> {
            String url = tvMeetingLink.getText().toString();
            if (url.startsWith("http://") || url.startsWith("https://")) {
                Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                startActivity(browserIntent);
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Requirement 6: Automatically refresh interview information when screen opens
        fetchSchedule();
    }

    private void fetchSchedule() {
        showLoading(true);
        ApiClient.getApiService(this).getInterviewSchedule().enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<InterviewScheduleResponse> call, @NonNull Response<InterviewScheduleResponse> response) {
                showLoading(false);
                if (response.isSuccessful() && response.body() != null) {
                    displaySchedule(response.body());
                } else {
                    displaySchedule(null);
                    android.widget.Toast.makeText(InterviewScheduleActivity.this,
                            "Could not retrieve interview schedule (HTTP " + response.code() + ").",
                            android.widget.Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<InterviewScheduleResponse> call, @NonNull Throwable t) {
                showLoading(false);
                displaySchedule(null);
                android.widget.Toast.makeText(InterviewScheduleActivity.this,
                        "Unable to retrieve interview schedule: " + t.getLocalizedMessage(),
                        android.widget.Toast.LENGTH_LONG).show();
            }
        });
    }

    private void displaySchedule(InterviewScheduleResponse schedule) {
        if (schedule == null || !schedule.isHasScheduledInterview()) {
            layoutScheduledContent.setVisibility(View.GONE);
            layoutEmptyState.setVisibility(View.VISIBLE);
            if (countDownTimer != null) countDownTimer.cancel();
            return;
        }

        layoutScheduledContent.setVisibility(View.VISIBLE);
        layoutEmptyState.setVisibility(View.GONE);

        if (schedule.getJobTitle() != null && !schedule.getJobTitle().isEmpty()) {
            candidateRole = schedule.getJobTitle();
            tvRoleTitle.setText(candidateRole);
        }
        if (schedule.getJobLevel() != null && !schedule.getJobLevel().isEmpty()) {
            candidateLevel = schedule.getJobLevel();
            tvRoleLevel.setText(candidateLevel);
        }

        tvScheduleDateTime.setText(schedule.getFormattedDateTime());
        tvScheduleType.setText(schedule.getInterviewType());
        tvScheduleStatus.setText(schedule.getStatus());
        tvMeetingLink.setText(schedule.getMeetingLink());

        startCountdownTimer(schedule.getTargetTimestamp());
    }

    private void startCountdownTimer(long targetTimestampMillis) {
        if (countDownTimer != null) countDownTimer.cancel();

        long now = System.currentTimeMillis();
        long diff = targetTimestampMillis - now;

        if (diff <= 0) {
            tvCountdownTimer.setText("Interview is Starting Now!");
            return;
        }

        countDownTimer = new CountDownTimer(diff, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                long totalSeconds = millisUntilFinished / 1000;
                long days = totalSeconds / (24 * 3600);
                long hours = (totalSeconds % (24 * 3600)) / 3600;
                long mins = (totalSeconds % 3600) / 60;
                long secs = totalSeconds % 60;

                if (days > 0) {
                    tvCountdownTimer.setText(String.format(Locale.getDefault(), "%d Days, %02d:%02d:%02d", days, hours, mins, secs));
                } else {
                    tvCountdownTimer.setText(String.format(Locale.getDefault(), "%02d:%02d:%02d", hours, mins, secs));
                }
            }

            @Override
            public void onFinish() {
                tvCountdownTimer.setText("Interview Session In Progress");
            }
        }.start();
    }

    private void showLoading(boolean loading) {
        if (progressBar != null) {
            progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
    }
}