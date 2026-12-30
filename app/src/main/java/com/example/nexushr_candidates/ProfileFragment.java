package com.example.nexushr_candidates;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.nexushr_candidates.utils.TokenManager;

public class ProfileFragment extends Fragment {

    private TextView tvProfileName, tvProfileEmail;
    private Button btnLogout;
    private TokenManager tokenManager;

    public ProfileFragment() {
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        if (getContext() != null) {
            tokenManager = new TokenManager(getContext());
        }

        tvProfileName = view.findViewById(R.id.tvProfileName);
        tvProfileEmail = view.findViewById(R.id.tvProfileEmail);
        btnLogout = view.findViewById(R.id.btnLogout);

        if (tokenManager != null) {
            String name = tokenManager.getUserFullName();
            String email = tokenManager.getUserEmail();

            if (name != null && !name.isEmpty()) {
                tvProfileName.setText(name);
            } else {
                tvProfileName.setText("Candidate User");
            }

            if (email != null && !email.isEmpty()) {
                tvProfileEmail.setText(email);
            } else {
                tvProfileEmail.setText("candidate@nexushr.com");
            }
        }

        btnLogout.setOnClickListener(v -> {
            if (tokenManager != null) {
                tokenManager.clear();
            }
            if (getActivity() != null) {
                Toast.makeText(getActivity(), "Logged out successfully", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(getActivity(), MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                getActivity().finish();
            }
        });

        return view;
    }
}