package com.aykhedma.view.profile;

import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.androidnetworking.AndroidNetworking;
import com.androidnetworking.common.ANRequest;
import com.androidnetworking.common.Priority;
import com.androidnetworking.error.ANError;
import com.androidnetworking.interfaces.JSONObjectRequestListener;
import com.aykhedma.helper.LocaleHelper;
import com.aykhedma.R;
import com.aykhedma.api.API;
import com.aykhedma.helper.Utils;

import org.json.JSONException;
import org.json.JSONObject;

public class ForgetPasswordActivity extends AppCompatActivity {

    EditText emailET;
    Button sendBtn;

    ProgressBar indicatorPB;

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(LocaleHelper.onAttach(base));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forget_password);

        emailET = findViewById(R.id.emailET);
        sendBtn = findViewById(R.id.sendButton);
        indicatorPB = findViewById(R.id.indicatorPB);

        sendBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                sendPasswordReset();
            }
        });

    }

    private void lockView(boolean lock) {
        emailET.setEnabled(!lock);
    }

    private void sendPasswordReset() {

        if (!Utils.isNetworkConnected(this)){
            Utils.showToast(getBaseContext(), getString(R.string.internet_error));
            lockView(false);
            return;
        }

        lockView(true);
        String email = emailET.getText().toString().trim();

        if (email.isEmpty()) {
            Utils.showToast(getBaseContext(), getString(R.string.enter_email));
            lockView(false);
            return;
        }

        indicatorPB.setVisibility(View.VISIBLE);

        ANRequest.PostRequestBuilder postRequestBuilder = AndroidNetworking.post(API.PASSWORD_RESET);

        postRequestBuilder
                .addHeaders("Accept", "application/json")
                .addBodyParameter("email", email)
                .setPriority(Priority.HIGH)
                .setTag("passReset")
                .build()
                .getAsJSONObject(new JSONObjectRequestListener() {
                    @Override
                    public void onResponse(JSONObject response) {

                        Log.d("resetResp", response.toString());

                        indicatorPB.setVisibility(View.GONE);
                        lockView(false);

                        try {
                            if (response.has("success") && response.getBoolean("success")) {
                                Utils.showToast(getBaseContext(), getString(R.string.forget_password_reseted));
                                finish();
                            }
                            else {
                                Utils.showToast(getBaseContext(), response.getJSONObject("errors").getJSONArray("email").getString(0));
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }

                    @Override
                    public void onError(ANError anError) {

                        JSONObject errObj = null;
                        try {
                            errObj = new JSONObject(anError.getErrorBody());
                            Utils.showToast(getBaseContext(), errObj.getJSONObject("errors").getJSONArray("email").getString(0));
                        }
                        catch (JSONException e) {
                            e.printStackTrace();
                            Utils.showToast(getBaseContext(), getString(R.string.something_wrong));
                        }

                        indicatorPB.setVisibility(View.GONE);
                        lockView(false);
                        Log.d("forgetErr", anError.getErrorBody());
                    }
                });
    }
}