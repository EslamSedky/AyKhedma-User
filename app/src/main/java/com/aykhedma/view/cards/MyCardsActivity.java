package com.aykhedma.view.cards;

import android.content.Context;
import android.content.Intent;
import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;

import com.aykhedma.R;
import com.aykhedma.helper.LocaleHelper;
import com.aykhedma.model.MyCards;

import java.util.ArrayList;

public class MyCardsActivity extends AppCompatActivity implements View.OnClickListener {

    private ImageButton backImageButton;
    private Button addCardButton;

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(LocaleHelper.onAttach(base));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_cards);

        backImageButton = findViewById(R.id.backImageButton);
        backImageButton.setOnClickListener(this);

        addCardButton = findViewById(R.id.addButton);
        addCardButton.setOnClickListener(this);

        ArrayList<MyCards> myCardsList = new ArrayList<>();

        MyCardsRecyclerViewAdapter myCardsRecyclerViewAdapter = new MyCardsRecyclerViewAdapter(R.layout.card_radio_button, myCardsList);
        RecyclerView myCardsRecyclerView = findViewById(R.id.cardsRecycleView);
        myCardsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        myCardsRecyclerView.setItemAnimator(new DefaultItemAnimator());
        myCardsRecyclerView.setAdapter(myCardsRecyclerViewAdapter);

//        for(int i=1; i<7; i++) {
//            myCardsList.add(new MyCards("Card " + i));
//        }

    }

    @Override
    public void onClick(View v) {

        Intent intent;

        if (v == backImageButton){
            finish();
        } else if (v == addCardButton){
            intent = new Intent(this,MyCardsAddNewActivity.class);
            startActivity(intent);
        }

    }

}