package com.aykhedma.view.tickets;

import android.content.Context;
import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;

import com.aykhedma.helper.LocaleHelper;
import com.aykhedma.model.Ticket;
import com.aykhedma.R;

public class TicketDetailsActivity extends AppCompatActivity {

    TextView assigneeTV, dateTV, statusTV, titleTV, contentTV;

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(LocaleHelper.onAttach(base));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_case_details);

        ImageButton backImageButton = findViewById(R.id.backImageButton);

        assigneeTV = findViewById(R.id.assigneeTV);
        dateTV = findViewById(R.id.ticketDateTV);
        statusTV = findViewById(R.id.ticketStatusTV);
        titleTV = findViewById(R.id.ticketTitleTV);
        contentTV = findViewById(R.id.ticketContentTV);

        if (getIntent().hasExtra("ticket")) {
            Ticket ticket = getIntent().getParcelableExtra("ticket");

//            assigneeTV.setText(ticket.getTitle());
            dateTV.setText(ticket.getDate());
            titleTV.setText(ticket.getTitle());
            contentTV.setText(ticket.getContent());

            switch (ticket.getStatus()) {
                case 1:
                    statusTV.setText(ticket.getStatusLbl());
                    statusTV.setTextColor(getResources().getColor(R.color.colorAppYellow));
                    break;
                case 2:
                    statusTV.setText(ticket.getStatusLbl());
                    statusTV.setTextColor(getResources().getColor(R.color.colorAppGreen));
                    break;
            }

        }

        backImageButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });
    }


}