package com.aykhedma.helper;

import android.app.Application;

import com.androidnetworking.AndroidNetworking;

import io.realm.Realm;
import io.realm.RealmConfiguration;
import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;

public class AyKhedmaApp extends Application {


    @Override
    public void onCreate() {
        super.onCreate();

        // Initialize OkHttp Logging Interceptor
        HttpLoggingInterceptor loggingInterceptor = new HttpLoggingInterceptor(
                message -> android.util.Log.d("API_LOG", message));
        loggingInterceptor.setLevel(HttpLoggingInterceptor.Level.BODY);

        // Build OkHttpClient with Logging Interceptor
        OkHttpClient okHttpClient = new OkHttpClient.Builder()
                .addInterceptor(loggingInterceptor)
                .build();

        // Initialize AndroidNetworking with the custom OkHttpClient
        AndroidNetworking.initialize(getApplicationContext(), okHttpClient);

        Realm.init(getApplicationContext());

        RealmConfiguration realmConfiguration = new RealmConfiguration.Builder()
                .allowWritesOnUiThread(true)
                .deleteRealmIfMigrationNeeded()
                .build();
        Realm.setDefaultConfiguration(realmConfiguration);
    }
}
