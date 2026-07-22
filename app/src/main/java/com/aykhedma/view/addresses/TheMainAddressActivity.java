package com.aykhedma.view.addresses;

import android.content.Context;
import android.content.Intent;
import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;

import com.aykhedma.R;
import com.aykhedma.helper.LocaleHelper;
import com.aykhedma.helper.AppProvider;
import com.aykhedma.view.home.HomeActivity;

public class TheMainAddressActivity extends AppCompatActivity implements View.OnClickListener {

    private ImageButton backImageButton;
    private Button saveButton, homeButton, workButton;

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(LocaleHelper.onAttach(base));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_the_main_address);

        backImageButton = findViewById(R.id.backImageButton);
        backImageButton.setOnClickListener(this);

        saveButton = findViewById(R.id.saveButton);
        saveButton.setOnClickListener(this);

        homeButton = findViewById(R.id.homeButton);
        homeButton.setOnClickListener(this);

        workButton = findViewById(R.id.workButton);
        workButton.setOnClickListener(this);

    }

    @Override
    public void onClick(View v) {

        Intent intent;

        if (v == backImageButton) {
            finish();
        } else if (v == saveButton) {
            intent = new Intent(this, HomeActivity.class);
            intent.putExtra(AppProvider.fragment_key, AppProvider.settingsFragment);
            startActivity(intent);
        }else if (v == homeButton) {
            homeButton.setCompoundDrawablesRelativeWithIntrinsicBounds(getResources().getDrawable(R.drawable.ic_picked_green)
                    ,null,null,null);
            workButton.setCompoundDrawablesRelativeWithIntrinsicBounds(getResources().getDrawable(R.drawable.ic_unpicked_dim)
                    ,null,null,null);
            homeButton.setTextColor(getResources().getColor(R.color.colorAppGreen));
            workButton.setTextColor(getResources().getColor(R.color.colorAppDark));
        } else if (v == workButton) {
            workButton.setCompoundDrawablesRelativeWithIntrinsicBounds(getResources().getDrawable(R.drawable.ic_picked_green)
                    ,null,null,null);
            homeButton.setCompoundDrawablesRelativeWithIntrinsicBounds(getResources().getDrawable(R.drawable.ic_unpicked_dim)
                    ,null,null,null);
            workButton.setTextColor(getResources().getColor(R.color.colorAppGreen));
            homeButton.setTextColor(getResources().getColor(R.color.colorAppDark));
        }
    }
}