package com.aykhedma.view.cards;

import android.content.Context;
import android.content.Intent;
import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;

import com.aykhedma.R;
import com.aykhedma.helper.LocaleHelper;
import com.aykhedma.view.order.PaymentTypeActivity;

public class MyCardsAddNewActivity extends AppCompatActivity implements View.OnClickListener {

    private ImageButton backImageButton;
    private Button visaButton, masterCardButton, addNewCardButton;

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(LocaleHelper.onAttach(base));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_cards_add_new);

        backImageButton = findViewById(R.id.backImageButton);
        backImageButton.setOnClickListener(this);

        addNewCardButton = findViewById(R.id.addNewCardButton);
        addNewCardButton.setOnClickListener(this);

        visaButton = findViewById(R.id.visaButton);
        visaButton.setOnClickListener(this);

        masterCardButton = findViewById(R.id.masterCardButton);
        masterCardButton.setOnClickListener(this);
    }

    @Override
    public void onClick(View v) {

        Intent intent;

        if (v == backImageButton) {
            finish();
        } else if (v == addNewCardButton) {
            intent = new Intent(this, PaymentTypeActivity.class);
            startActivity(intent);
        } else if (v == visaButton) {
            visaButton.setCompoundDrawablesRelativeWithIntrinsicBounds(getResources().getDrawable(R.drawable.ic_picked_green),
                    null, getResources().getDrawable(R.drawable.ic_visa_logo), null);
            masterCardButton.setCompoundDrawablesRelativeWithIntrinsicBounds(getResources().getDrawable(R.drawable.ic_unpicked_dim),
                    null, getResources().getDrawable(R.drawable.ic_mastercard_logo), null);

        } else if (v == masterCardButton) {
            masterCardButton.setCompoundDrawablesRelativeWithIntrinsicBounds(getResources().getDrawable(R.drawable.ic_picked_green),
                    null, getResources().getDrawable(R.drawable.ic_mastercard_logo), null);
            visaButton.setCompoundDrawablesRelativeWithIntrinsicBounds(getResources().getDrawable(R.drawable.ic_unpicked_dim),
                    null, getResources().getDrawable(R.drawable.ic_visa_logo), null);
        }

    }

}