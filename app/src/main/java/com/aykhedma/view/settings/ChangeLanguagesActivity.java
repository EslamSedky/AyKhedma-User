package com.aykhedma.view.settings;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;
import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;

import com.aykhedma.helper.LocaleHelper;
import com.aykhedma.R;
import com.aykhedma.view.custom.SplashScreenActivity;

public class ChangeLanguagesActivity extends AppCompatActivity implements View.OnClickListener {

    private ImageButton backImageButton;
    private Button saveButton;
    private LinearLayout relativeLayoutEnglish , relativeLayoutArabic;

    SharedPreferences prefs;
    SharedPreferences.Editor editor;
    String lang;

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(LocaleHelper.onAttach(base));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_change_languages);

        backImageButton = findViewById(R.id.backIB);
        backImageButton.setOnClickListener(this);

        saveButton = findViewById(R.id.saveButton);
        saveButton.setOnClickListener(this);

        relativeLayoutEnglish = findViewById(R.id.relativeLayoutEnglish);
        relativeLayoutEnglish.setOnClickListener(this);

        relativeLayoutArabic = findViewById(R.id.relativeLayoutArabic);
        relativeLayoutArabic.setOnClickListener(this);

        prefs = PreferenceManager.getDefaultSharedPreferences(this);
        editor = prefs.edit();

        lang = prefs.getString("lang", LocaleHelper.getPersistedLocale(this));

        if (prefs.getString("lang", lang).equals("ar")) {
            relativeLayoutArabic.setBackground(getResources().getDrawable(R.drawable.view_shape_green));
            relativeLayoutEnglish.setBackground(getResources().getDrawable(R.drawable.view_shape_white));
        }
        else {
            relativeLayoutEnglish.setBackground(getResources().getDrawable(R.drawable.view_shape_green));
            relativeLayoutArabic.setBackground(getResources().getDrawable(R.drawable.view_shape_white));
        }

    }

    @Override
    public void onClick(View v) {

        if (v == backImageButton){
            finish();
        }
        else if (v == saveButton){

            LocaleHelper.setLocale(ChangeLanguagesActivity.this, lang);

            editor.putString("lang", lang);
            editor.commit();

            Intent intent = new Intent(getBaseContext(), SplashScreenActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK|Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();

        }
        else if (v == relativeLayoutEnglish){
            relativeLayoutEnglish.setBackground(getResources().getDrawable(R.drawable.view_shape_green));
            relativeLayoutArabic.setBackground(getResources().getDrawable(R.drawable.view_shape_white));
            lang = "en";
        }
        else if (v == relativeLayoutArabic){
            relativeLayoutArabic.setBackground(getResources().getDrawable(R.drawable.view_shape_green));
            relativeLayoutEnglish.setBackground(getResources().getDrawable(R.drawable.view_shape_white));
            lang = "ar";
        }
    }
}