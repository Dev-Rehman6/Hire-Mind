package com.example.nexushr_candidates;

import android.os.Bundle;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.nexushr_candidates.adapter.McqHistoryAdapter;
import com.example.nexushr_candidates.model.McqAttemptHistory;
import com.example.nexushr_candidates.network.ApiClient;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class McqHistoryActivity extends AppCompatActivity {

    private RecyclerView rvHistory;
    private McqHistoryAdapter historyAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_mcq_history);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ImageView ivBack = findViewById(R.id.ivBack);
        ivBack.setOnClickListener(v -> finish());

        rvHistory = findViewById(R.id.rvHistory);
        rvHistory.setLayoutManager(new LinearLayoutManager(this));

        historyAdapter = new McqHistoryAdapter();
        rvHistory.setAdapter(historyAdapter);

        fetchAttemptHistory();
    }

    private void fetchAttemptHistory() {
        ApiClient.getApiService(this).getMcqAttemptHistory().enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<List<McqAttemptHistory>> call, @NonNull Response<List<McqAttemptHistory>> response) {
                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    historyAdapter.setHistoryList(response.body());
                } else {
                    historyAdapter.setHistoryList(java.util.Collections.emptyList());
                    android.widget.Toast.makeText(McqHistoryActivity.this,
                            "No practice history returned (HTTP " + response.code() + ").",
                            android.widget.Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<McqAttemptHistory>> call, @NonNull Throwable t) {
                historyAdapter.setHistoryList(java.util.Collections.emptyList());
                android.widget.Toast.makeText(McqHistoryActivity.this,
                        "Unable to load practice history: " + t.getLocalizedMessage(),
                        android.widget.Toast.LENGTH_LONG).show();
            }
        });
    }
}