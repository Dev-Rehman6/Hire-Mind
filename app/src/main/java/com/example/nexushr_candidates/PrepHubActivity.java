package com.example.nexushr_candidates;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.nexushr_candidates.adapter.PrepAdapter;
import com.example.nexushr_candidates.model.PrepHubResponse;
import com.example.nexushr_candidates.model.PrepTopic;
import com.example.nexushr_candidates.network.ApiClient;
import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PrepHubActivity extends AppCompatActivity implements PrepAdapter.OnProgressChangeListener {

    private TextView tvPrepJobTitle, tvPrepJobLevel, tvPrepDataSourceBadge;
    private TextView tvProgressPercent, tvProgressText;
    private ProgressBar progressIndicator;
    private RecyclerView rvPrepTopics;
    private PrepAdapter prepAdapter;

    private List<PrepTopic> allTopics = new ArrayList<>();
    private String candidateRole = "Software Engineer - AI Systems";
    private String candidateLevel = "JUNIOR";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_prep_hub);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Get candidate role/level if passed in Intent extras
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

        tvPrepJobTitle = findViewById(R.id.tvPrepJobTitle);
        tvPrepJobLevel = findViewById(R.id.tvPrepJobLevel);
        tvPrepDataSourceBadge = findViewById(R.id.tvPrepDataSourceBadge);

        tvProgressPercent = findViewById(R.id.tvProgressPercent);
        tvProgressText = findViewById(R.id.tvProgressText);
        progressIndicator = findViewById(R.id.progressIndicator);

        rvPrepTopics = findViewById(R.id.rvPrepTopics);
        rvPrepTopics.setLayoutManager(new LinearLayoutManager(this));

        prepAdapter = new PrepAdapter(this);
        rvPrepTopics.setAdapter(prepAdapter);

        ChipGroup chipGroupCategories = findViewById(R.id.chipGroupCategories);
        chipGroupCategories.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            int checkedId = checkedIds.get(0);

            if (checkedId == R.id.chipTech) {
                filterCategory("Technical Skills");
            } else if (checkedId == R.id.chipProg) {
                filterCategory("Programming Questions");
            } else if (checkedId == R.id.chipInterview) {
                filterCategory("Interview Questions");
            } else if (checkedId == R.id.chipHr) {
                filterCategory("HR Questions");
            } else if (checkedId == R.id.chipConcepts) {
                filterCategory("Important Concepts");
            } else {
                filterCategory("ALL");
            }
        });

        tvPrepJobTitle.setText(candidateRole);
        tvPrepJobLevel.setText(candidateLevel);

        fetchPrepContent();
    }

    private void fetchPrepContent() {
        ApiClient.getApiService(this).getPrepHubContent(candidateRole, candidateLevel).enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<PrepHubResponse> call, @NonNull Response<PrepHubResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    populatePrepHub(response.body());
                } else {
                    populatePrepHub(PrepHubResponse.createSampleData(candidateRole, candidateLevel));
                }
            }

            @Override
            public void onFailure(@NonNull Call<PrepHubResponse> call, @NonNull Throwable t) {
                populatePrepHub(PrepHubResponse.createSampleData(candidateRole, candidateLevel));
            }
        });
    }

    private void populatePrepHub(PrepHubResponse prepData) {
        if (prepData == null) return;

        if (prepData.getJobRole() != null) {
            candidateRole = prepData.getJobRole();
            tvPrepJobTitle.setText(candidateRole);
        }
        if (prepData.getExperienceLevel() != null) {
            candidateLevel = prepData.getExperienceLevel();
            tvPrepJobLevel.setText(candidateLevel);
        }

        if (prepData.isSampleData()) {
            tvPrepDataSourceBadge.setText("* Content tailored for " + candidateLevel + " level (Sample Data / Backend Sync Pending)");
        } else {
            tvPrepDataSourceBadge.setText("Live AI Content Synchronized");
        }

        this.allTopics = prepData.getTopics();
        prepAdapter.setTopicList(this.allTopics);
    }

    private void filterCategory(String category) {
        if ("ALL".equalsIgnoreCase(category)) {
            prepAdapter.setTopicList(allTopics);
        } else {
            List<PrepTopic> filtered = new ArrayList<>();
            for (PrepTopic topic : allTopics) {
                if (category.equalsIgnoreCase(topic.getCategory())) {
                    filtered.add(topic);
                }
            }
            prepAdapter.setTopicList(filtered);
        }
    }

    @Override
    public void onProgressChanged(int completedCount, int totalCount) {
        if (totalCount > 0) {
            int percent = (int) (((float) completedCount / totalCount) * 100);
            progressIndicator.setProgress(percent);
            tvProgressPercent.setText(percent + "%");
            tvProgressText.setText(completedCount + " of " + totalCount + " topics completed");
        } else {
            progressIndicator.setProgress(0);
            tvProgressPercent.setText("0%");
            tvProgressText.setText("0 topics completed");
        }
    }
}