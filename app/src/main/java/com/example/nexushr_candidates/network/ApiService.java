package com.example.nexushr_candidates.network;

import com.example.nexushr_candidates.model.ApplicationSummary;
import com.example.nexushr_candidates.model.AuthResponse;
import com.example.nexushr_candidates.model.InterviewScheduleResponse;
import com.example.nexushr_candidates.model.LoginRequest;
import com.example.nexushr_candidates.model.McqAttemptHistory;
import com.example.nexushr_candidates.model.McqAttemptRequest;
import com.example.nexushr_candidates.model.McqQuizResponse;
import com.example.nexushr_candidates.model.MockFeedbackRequest;
import com.example.nexushr_candidates.model.MockFeedbackResponse;
import com.example.nexushr_candidates.model.MockInterviewResponse;
import com.example.nexushr_candidates.model.PrepHubResponse;
import com.example.nexushr_candidates.model.RegisterRequest;

import java.util.List;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Query;

public interface ApiService {

    @POST("api/auth/login")
    Call<AuthResponse> login(@Body LoginRequest loginRequest);

    @POST("api/auth/register")
    Call<ResponseBody> register(@Body RegisterRequest registerRequest);

    @GET("api/candidate/application-summary")
    Call<ApplicationSummary> getApplicationSummary();

    @GET("api/candidate/prep-hub")
    Call<PrepHubResponse> getPrepHubContent(
            @Query("role") String role,
            @Query("level") String level
    );

    @GET("api/candidate/mcq/questions")
    Call<McqQuizResponse> getMcqQuestions(
            @Query("role") String role,
            @Query("level") String level
    );

    @POST("api/candidate/practice-attempts")
    Call<McqAttemptHistory> submitMcqAttempt(@Body McqAttemptRequest request);

    @GET("api/candidate/practice-attempts")
    Call<List<McqAttemptHistory>> getMcqAttemptHistory();

    @GET("api/candidate/mock-interview/questions")
    Call<MockInterviewResponse> getMockInterviewQuestions(
            @Query("role") String role,
            @Query("level") String level
    );

    @POST("api/candidate/mock-interview/evaluate")
    Call<MockFeedbackResponse> evaluateMockAnswer(@Body MockFeedbackRequest request);

    @GET("api/candidate/interview-schedule")
    Call<InterviewScheduleResponse> getInterviewSchedule();
}