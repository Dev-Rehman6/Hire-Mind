package com.example.nexushr_candidates;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class PreparationFragment extends Fragment {

    public PreparationFragment() {
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_preparation, container, false);

        // Setup Preparation Entry Point Cards
        view.findViewById(R.id.cardPrepHub).setOnClickListener(v -> {
            if (getActivity() != null) {
                android.content.Intent intent = new android.content.Intent(getActivity(), PrepHubActivity.class);
                startActivity(intent);
            }
        });

        view.findViewById(R.id.cardMockMcq).setOnClickListener(v -> {
            if (getActivity() != null) {
                android.content.Intent intent = new android.content.Intent(getActivity(), McqPracticeActivity.class);
                startActivity(intent);
            }
        });

        view.findViewById(R.id.cardMockInterview).setOnClickListener(v -> {
            if (getActivity() != null) {
                android.content.Intent intent = new android.content.Intent(getActivity(), MockInterviewActivity.class);
                startActivity(intent);
            }
        });

        view.findViewById(R.id.cardUpcomingInterview).setOnClickListener(v -> {
            if (getActivity() != null) {
                android.content.Intent intent = new android.content.Intent(getActivity(), InterviewScheduleActivity.class);
                startActivity(intent);
            }
        });

        return view;
    }
}