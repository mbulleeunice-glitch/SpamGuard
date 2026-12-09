package com.supptic.spamguard.network;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitClient {

    public static final String HOSTED_URL = "https://spamguard.sikapal.org/";
    public static final String LOCAL_URL = "http://192.168.93.37:8000/";
    private static final String PREFS_NAME = "SpamGuardPrefs";
    private static final String KEY_BASE_URL = "base_url";

    private static ApiService api;
    private static String currentBaseUrl;

    public static synchronized ApiService getApi() {
        if (api == null) {
            return getApi(HOSTED_URL);
        }
        return api;
    }

    public static synchronized ApiService getApi(Context context) {
        String url = getSavedBaseUrl(context);
        if (api == null || !url.equals(currentBaseUrl)) {
            return getApi(url);
        }
        return api;
    }

    public static synchronized ApiService getApi(String baseUrl) {
        if (!baseUrl.endsWith("/")) {
            baseUrl += "/";
        }
        currentBaseUrl = baseUrl;
        OkHttpClient client = new OkHttpClient.Builder()
                .connectTimeout(10, TimeUnit.SECONDS)
                .readTimeout(10, TimeUnit.SECONDS)
                .build();
        api = new Retrofit.Builder()
                .baseUrl(baseUrl)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(ApiService.class);
        return api;
    }

    public static String getSavedBaseUrl(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.getString(KEY_BASE_URL, HOSTED_URL);
    }

    public static void setSavedBaseUrl(Context context, String url) {
        if (!url.endsWith("/")) {
            url += "/";
        }
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().putString(KEY_BASE_URL, url).apply();
        getApi(url);
    }
}
