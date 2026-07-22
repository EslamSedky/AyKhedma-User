package com.aykhedma.view.settings;

import android.content.Context;
import android.content.Intent;
import androidx.appcompat.app.AppCompatActivity;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.preference.PreferenceManager;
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
import com.aykhedma.api.API;
import com.aykhedma.helper.LocaleHelper;
import com.aykhedma.helper.AppProvider;
import com.aykhedma.R;
import com.aykhedma.helper.Utils;
import com.aykhedma.view.home.HomeActivity;

import org.json.JSONException;
import org.json.JSONObject;

public class ContactUsActivity extends AppCompatActivity implements View.OnClickListener {

    EditText emailET, msgET;
    private ImageButton backImageButton;
    private Button sendButton;
    ProgressBar indicatorPB;

    SharedPreferences prefs;

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(LocaleHelper.onAttach(base));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_contact_us);

        emailET = findViewById(R.id.emailET);
        msgET = findViewById(R.id.msgET);
        backImageButton = findViewById(R.id.backImageButton);
        backImageButton.setOnClickListener(this);

        sendButton = findViewById(R.id.sendButton);
        sendButton.setOnClickListener(this);

        indicatorPB = findViewById(R.id.indicatorPB);
        prefs = PreferenceManager.getDefaultSharedPreferences(this);

    }

    @Override
    public void onClick(View v) {

        if (v == backImageButton){
            finish();
        }
        else if (v == sendButton){

            sendMessage();
        }
    }

    private void lockView(boolean lock) {

        emailET.setEnabled(!lock);
        msgET.setEnabled(!lock);
        sendButton.setEnabled(!lock);
    }

    private void sendMessage() {

        if (!Utils.isNetworkConnected(this)){
            Utils.showToast(getBaseContext(), getString(R.string.internet_error));
            lockView(false);
            return;
        }

        if (msgET.getText().toString().trim().isEmpty()){
            Utils.showToast(getBaseContext(), getString(R.string.enter_msg));
            return;
        }

        String token = "Bearer " + prefs.getString("token", "");


        lockView(true);
        indicatorPB.setVisibility(View.VISIBLE);

        ANRequest.PostRequestBuilder requestBuilder = AndroidNetworking.post(API.CONTACT_US);

        requestBuilder
                .addHeaders("Accept-Language", LocaleHelper.getPersistedLocale(this))
                .addHeaders("Accept", "application/json")
                .addHeaders("Auth", token)
                .addBodyParameter("email", emailET.getText().toString().trim())
                .addBodyParameter("message", msgET.getText().toString().trim())
                .build()
                .getAsJSONObject(new JSONObjectRequestListener() {
                    @Override
                    public void onResponse(JSONObject response) {

                        Log.d("contactRes", response.toString());

                        indicatorPB.setVisibility(View.GONE);
                        lockView(false);

                        try {
                            if (response.has("success") && response.getBoolean("success")) {
                                Utils.showToast(getBaseContext(), response.getString("result"));

                                Intent intent = new Intent(getBaseContext(), HomeActivity.class);
                                intent.putExtra(AppProvider.fragment_key, AppProvider.settingsFragment);
                                startActivity(intent);
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }

                    @Override
                    public void onError(ANError anError) {

                        indicatorPB.setVisibility(View.GONE);
                        lockView(false);
                        Log.d("contactErr", anError.getErrorBody());
                        Utils.showToast(getBaseContext(), anError.getErrorBody());
                    }
                });

    }
}