package com.example.nexushr_candidates.network;

import android.content.Context;

import com.example.nexushr_candidates.utils.TokenManager;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/** Central Retrofit configuration.
 * Emulator: 10.0.2.2 reaches the development machine's localhost.
 * Physical device: replace BASE_URL with the development machine's LAN IP.
 */
public final class ApiClient {

    private static final String BASE_URL = "http://10.0.2.2:8080/";
    private static Retrofit retrofit;

    private ApiClient() { }

    public static synchronized ApiService getApiService(Context context) {
        if (context == null) {
            throw new IllegalArgumentException("A Context is required to initialize the API client.");
        }

        if (retrofit == null) {
            Context appContext = context.getApplicationContext();
            TokenManager tokenManager = new TokenManager(appContext);

            HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
            // BODY logging exposes passwords and candidate data. Never log request bodies.
            logging.setLevel(HttpLoggingInterceptor.Level.BASIC);

            OkHttpClient client = new OkHttpClient.Builder()
                    .addInterceptor(chain -> {
                        Request original = chain.request();
                        String token = tokenManager.getAuthToken();
                        Request.Builder request = original.newBuilder();
                        if (token != null && !token.trim().isEmpty()) {
                            request.header("Authorization", "Bearer " + token);
                        }
                        return chain.proceed(request.build());
                    })
                    .addInterceptor(logging)
                    .connectTimeout(15, TimeUnit.SECONDS)
                    .readTimeout(20, TimeUnit.SECONDS)
                    .writeTimeout(20, TimeUnit.SECONDS)
                    .callTimeout(25, TimeUnit.SECONDS)
                    .build();

            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(client)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit.create(ApiService.class);
    }
}
