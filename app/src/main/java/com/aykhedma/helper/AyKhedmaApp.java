package com.aykhedma.helper;

import android.app.Application;

import com.androidnetworking.AndroidNetworking;
import com.androidnetworking.interceptors.HttpLoggingInterceptor;

import io.realm.Realm;
import io.realm.RealmConfiguration;

public class AyKhedmaApp extends Application {


    @Override
    public void onCreate() {
        super.onCreate();

        AndroidNetworking.initialize(getApplicationContext());
        Realm.init(getApplicationContext());

        AndroidNetworking.enableLogging(HttpLoggingInterceptor.Level.BODY);

        RealmConfiguration realmConfiguration = new RealmConfiguration.Builder()
                .allowWritesOnUiThread(true)
                .deleteRealmIfMigrationNeeded()
                .build();
        Realm.setDefaultConfiguration(realmConfiguration);
    }
}
