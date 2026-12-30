package com.example.nexushr_candidates;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.nexushr_candidates.model.ApplicationSummary;
import com.example.nexushr_candidates.network.ApiClient;
import com.example.nexushr_candidates.utils.TokenManager;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DashboardFragment extends Fragment {

    private TextView tvCandidateName, tvJobTitle, tvStatus, tvJobLevel, tvAppliedDate, tvDataSourceBadge;
    private TokenManager tokenManager;

    public DashboardFragment() {
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_dashboard, container, false);

        if (getContext() != null) {
            tokenManager = new TokenManager(getContext());
        }

        tvCandidateName = view.findViewById(R.id.tvCandidateName);
        tvJobTitle = view.findViewById(R.id.tvJobTitle);
        tvStatus = view.findViewById(R.id.tvStatus);
        tvJobLevel = view.findViewById(R.id.tvJobLevel);
        tvAppliedDate = view.findViewById(R.id.tvAppliedDate);
        tvDataSourceBadge = view.findViewById(R.id.tvDataSourceBadge);

        if (tokenManager != null) {
            String name = tokenManager.getUserFullName();
            if (name != null && !name.isEmpty()) {
                tvCandidateName.setText(name);
            } else {
                tvCandidateName.setText("Candidate User");
            }
        }

        // Setup Preparation Navigation Entry Point Cards
        view.findViewById(R.id.cardPrepHub).setOnClickListener(v -> {
            if (getActivity() != null) {
                android.content.Intent intent = new android.content.Intent(getActivity(), PrepHubActivity.class);
                intent.putExtra("jobRole", tvJobTitle.getText().toString());
                intent.putExtra("jobLevel", tvJobLevel.getText().toString());
                startActivity(intent);
            }
        });

        view.findViewById(R.id.cardMockMcq).setOnClickListener(v -> {
            if (getActivity() != null) {
                android.content.Intent intent = new android.content.Intent(getActivity(), McqPracticeActivity.class);
                intent.putExtra("jobRole", tvJobTitle.getText().toString());
                intent.putExtra("jobLevel", tvJobLevel.getText().toString());
                startActivity(intent);
            }
        });

        view.findViewById(R.id.cardMockInterview).setOnClickListener(v -> {
            if (getActivity() != null) {
                android.content.Intent intent = new android.content.Intent(getActivity(), MockInterviewActivity.class);
                intent.putExtra("jobRole", tvJobTitle.getText().toString());
                intent.putExtra("jobLevel", tvJobLevel.getText().toString());
                startActivity(intent);
            }
        });

        view.findViewById(R.id.cardUpcomingInterview).setOnClickListener(v -> {
            if (getActivity() != null) {
                android.content.Intent intent = new android.content.Intent(getActivity(), InterviewScheduleActivity.class);
                intent.putExtra("jobRole", tvJobTitle.getText().toString());
                intent.putExtra("jobLevel", tvJobLevel.getText().toString());
                startActivity(intent);
            }
        });

        fetchApplicationSummary();

        return view;
    }

    private void fetchApplicationSummary() {
        ApiClient.getApiService(getContext()).getApplicationSummary().enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<ApplicationSummary> call, @NonNull Response<ApplicationSummary> response) {
                if (response.isSuccessful() && response.body() != null) {
                    populateSummaryData(response.body());
                } else {
                    // Fallback to sample data when backend endpoint returns non-200 or is pending
                    populateSummaryData(ApplicationSummary.createSampleData());
                }
            }

            @Override
            public void onFailure(@NonNull Call<ApplicationSummary> call, @NonNull Throwable t) {
                // Fallback to clearly identified sample data on network offline
                populateSummaryData(ApplicationSummary.createSampleData());
            }
        });
    }

    private void populateSummaryData(ApplicationSummary summary) {
        if (summary == null) return;
        tvJobTitle.setText(summary.getJobTitle());
        tvStatus.setText(summary.getStatus());
        tvJobLevel.setText(summary.getJobLevel());
        tvAppliedDate.setText(summary.getAppliedDate());

        if (summary.isSampleData()) {
            tvDataSourceBadge.setText("* Showing sample application data (Backend Sync Pending)");
        } else {
            tvDataSourceBadge.setText("Live Backend Synchronized");
        }
        tvDataSourceBadge.setVisibility(View.VISIBLE);
    }
}