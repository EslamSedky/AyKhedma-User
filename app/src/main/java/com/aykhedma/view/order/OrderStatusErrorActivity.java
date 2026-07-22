package com.aykhedma.view.order;

import android.content.Context;
import android.content.Intent;
import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import com.aykhedma.helper.LocaleHelper;
import com.aykhedma.R;
import com.aykhedma.helper.AppProvider;
import com.aykhedma.view.home.HomeActivity;

public class OrderStatusErrorActivity extends AppCompatActivity implements View.OnClickListener {

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(LocaleHelper.onAttach(base));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_status_error);

        Button goToBasketButton = findViewById(R.id.goToBasketButton);
        goToBasketButton.setOnClickListener(this);

    }

    @Override
    public void onClick(View v) {

        Intent intent = new Intent(this, HomeActivity.class);
        intent.putExtra(AppProvider.fragment_key,AppProvider.myCartFragment);
        startActivity(intent);

    }
}