package com.aykhedma.view.tickets;

import android.content.Context;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;
import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.Toast;

import com.androidnetworking.AndroidNetworking;
import com.androidnetworking.common.ANRequest;
import com.androidnetworking.error.ANError;
import com.androidnetworking.interfaces.JSONObjectRequestListener;
import com.aykhedma.helper.LocaleHelper;
import com.aykhedma.R;
import com.aykhedma.api.API;
import com.aykhedma.helper.Utils;

import org.json.JSONObject;

public class AddTicketActivity extends AppCompatActivity implements View.OnClickListener {

    private ImageButton backImageButton;
    private Button sendButton;
    private EditText titleET, contentET;
    ProgressBar indicatorPB;

    SharedPreferences prefs;

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(LocaleHelper.onAttach(base));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_new_case);

        titleET = findViewById(R.id.ticketTitleET);
        contentET = findViewById(R.id.ticketContentET);

        backImageButton = findViewById(R.id.backIB);
        backImageButton.setOnClickListener(this);

        sendButton = findViewById(R.id.sendButton);
        sendButton.setOnClickListener(this);

        indicatorPB = findViewById(R.id.indicatorPB);

        prefs = PreferenceManager.getDefaultSharedPreferences(this);

    }

    @Override
    public void onClick(View v) {

        if (v == backImageButton) {
            finish();
        }
        else if (v == sendButton) {
            addTicket();
        }

    }

    private void lockView(boolean lock) {

        titleET.setEnabled(!lock);
        contentET.setEnabled(!lock);
        sendButton.setEnabled(!lock);
    }

    private void addTicket() {

        if (!Utils.isNetworkConnected(this)){
            Utils.showToast(getBaseContext(), getString(R.string.internet_error));
            lockView(false);
            return;
        }

        if (titleET.getText().toString().trim().isEmpty()){
            Utils.showToast(getBaseContext(), getString(R.string.enter_case_title));
            return;
        }
        if (contentET.getText().toString().trim().isEmpty()){
            Utils.showToast(getBaseContext(), getString(R.string.enter_case_desc));
            return;
        }


        String token = "Bearer " + prefs.getString("token", "");

        lockView(true);
        indicatorPB.setVisibility(View.VISIBLE);

        ANRequest.PostRequestBuilder requestBuilder = AndroidNetworking.post(API.TICKETS);

        requestBuilder
                .addHeaders("Accept-Language", LocaleHelper.getPersistedLocale(this))
                .addHeaders("Accept", "application/json")
                .addHeaders("Auth", token)
                .addBodyParameter("title", titleET.getText().toString().trim())
                .addBodyParameter("description", contentET.getText().toString().trim())
                .build()
                .getAsJSONObject(new JSONObjectRequestListener() {
                    @Override
                    public void onResponse(JSONObject response) {

                        Log.d("res", response.toString());

                        indicatorPB.setVisibility(View.GONE);
                        lockView(false);

                        if (response.has("id")) {

                            Utils.showToast(getBaseContext(), getString(R.string.ticket_submitted));
                            finish();
                        }

                    }

                    @Override
                    public void onError(ANError anError) {

                        indicatorPB.setVisibility(View.GONE);
                        lockView(false);
                    }
                });

    }

}