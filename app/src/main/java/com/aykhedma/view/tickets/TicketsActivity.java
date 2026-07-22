package com.aykhedma.view.tickets;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;
import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;

import com.androidnetworking.AndroidNetworking;
import com.androidnetworking.common.ANRequest;
import com.androidnetworking.error.ANError;
import com.androidnetworking.interfaces.JSONObjectRequestListener;
import com.aykhedma.helper.LocaleHelper;
import com.aykhedma.model.Ticket;
import com.aykhedma.R;
import com.aykhedma.api.API;
import com.aykhedma.view.custom.BaseActivity;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

public class TicketsActivity extends BaseActivity implements View.OnClickListener {

    private Button addCaseButton;
    RecyclerView recyclerView;

    TicketRVAdapter ticketRVAdapter;

    ArrayList<Ticket> tickets = new ArrayList<>();


    SharedPreferences prefs;

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(LocaleHelper.onAttach(base));
    }

    @Override
    protected int getLayoutResourceId() {
        return R.layout.activity_my_cases;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        toolbarTV.setText(R.string.cases);

        addCaseButton = findViewById(R.id.addCaseButton);

        mainBtn.setTextColor(getResources().getColor(R.color.colorAppDark));
        basketBtn.setTextColor(getResources().getColor(R.color.colorAppDark));
        ticketsBtn.setTextColor(getResources().getColor(R.color.colorAppGreen));
        settingsBtn.setTextColor(getResources().getColor(R.color.colorAppDark));
        favouriteBtn.setTextColor(getResources().getColor(R.color.colorAppDark));
        ordersBtn.setTextColor(getResources().getColor(R.color.colorAppDark));
        logoutBtn.setTextColor(getResources().getColor(R.color.colorAppDark));

        prefs = PreferenceManager.getDefaultSharedPreferences(this);

        ticketRVAdapter = new TicketRVAdapter(R.layout.case_recycler_view, tickets);
        recyclerView = findViewById(R.id.caseRecycleView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setItemAnimator(new DefaultItemAnimator());
        recyclerView.setAdapter(ticketRVAdapter);

        addCaseButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                Intent intent = new Intent(getBaseContext(), AddTicketActivity.class);
                startActivity(intent);
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        getTickets();
    }

    private void getTickets() {

        String token = "Bearer " + prefs.getString("token", "");

        ANRequest.GetRequestBuilder getRequestBuilder = AndroidNetworking.get(API.TICKETS);

        getRequestBuilder
                .addHeaders("Accept-Language", LocaleHelper.getPersistedLocale(this))
                .addHeaders("Accept", "application/json")
                .addHeaders("Auth", token)
                .build()
                .getAsJSONObject(new JSONObjectRequestListener() {
                    @Override
                    public void onResponse(JSONObject response) {

                        Log.d("res", response.toString());

                        if (response.has("data")) {

                            tickets.clear();

                            try {

                                JSONArray jsonArray = response.getJSONArray("data");

                                for (int i = 0; i < jsonArray.length(); i++){

                                    JSONObject jsonObject = jsonArray.getJSONObject(i);
                                    tickets.add(Ticket.parseTicket(jsonObject));
                                }

                            } catch (JSONException e) {
                                e.printStackTrace();
                            }

                            ticketRVAdapter.notifyDataSetChanged();
                        }
                    }

                    @Override
                    public void onError(ANError anError) {

                        Log.d("ticketErr", anError.getErrorBody());
                    }
                });

    }
}