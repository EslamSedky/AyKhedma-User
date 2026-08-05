package com.aykhedma.view.profile;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.androidnetworking.AndroidNetworking;
import com.androidnetworking.common.ANRequest;
import com.androidnetworking.common.Priority;
import com.androidnetworking.error.ANError;
import com.androidnetworking.interfaces.JSONObjectRequestListener;
import com.aykhedma.R;
import com.aykhedma.api.API;
import com.aykhedma.helper.LocaleHelper;
import com.aykhedma.helper.Utils;
import com.aykhedma.view.home.HomeActivity;
import com.aykhedma.view.order.CartActivity;

import org.json.JSONException;
import org.json.JSONObject;

public class SignInActivity extends AppCompatActivity implements View.OnClickListener {

    private Button enterButton, newRegistButton;
    private TextView forgetPasswordTV;
    EditText emailET, passwordET;
    ProgressBar indicatorPB;

    SharedPreferences prefs;
    SharedPreferences.Editor editor;

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(LocaleHelper.onAttach(base));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign_in);

        enterButton = findViewById(R.id.enterButton);
        newRegistButton = findViewById(R.id.newRegistButton);
        forgetPasswordTV = findViewById(R.id.forgetPasswordTV);

        emailET = findViewById(R.id.emailEditText);
        passwordET = findViewById(R.id.neighborhoodEditText);
        indicatorPB = findViewById(R.id.indicatorPB);

        newRegistButton.setOnClickListener(this);
        enterButton.setOnClickListener(this);
        forgetPasswordTV.setOnClickListener(this);

        prefs = PreferenceManager.getDefaultSharedPreferences(this);
        editor = prefs.edit();

    }

    @Override
    public void onClick(View v) {

        Intent intent = null;

        if (v == newRegistButton) {
            intent = new Intent(this, SignUpActivity.class);
//            intent.putExtra("email", emailET.getText().toString().trim());
//            intent.putExtra("password", passwordET.getText().toString().trim());
            startActivity(intent);
        } else if (v == enterButton) {
            login();
        } else if (v == forgetPasswordTV) {

            intent = new Intent(this, ForgetPasswordActivity.class);
            startActivity(intent);
        }
    }

    private void lockView(boolean lock) {

        emailET.setEnabled(!lock);
        passwordET.setEnabled(!lock);
    }

    private void login() {

        if (!Utils.isNetworkConnected(this)) {
            Utils.showToast(getBaseContext(), getString(R.string.internet_error));
            lockView(false);
            return;
        }

        lockView(true);
        String username = emailET.getText().toString().trim();
        String password = passwordET.getText().toString().trim();

        if (username.isEmpty()) {
            Utils.showToast(getBaseContext(), getString(R.string.enter_email_phone));
            lockView(false);
            return;
        }

        if (password.isEmpty()) {
            Utils.showToast(getBaseContext(), getString(R.string.enter_password));
            lockView(false);
            return;
        }

        indicatorPB.setVisibility(View.VISIBLE);

        ANRequest.PostRequestBuilder postRequestBuilder = AndroidNetworking.post(API.LOGIN);

        postRequestBuilder
                .addHeaders("Accept-Language", LocaleHelper.getPersistedLocale(this))
                .addBodyParameter("email", username)
                .addBodyParameter("password", password)
                .setPriority(Priority.HIGH)
                .setTag("login")
                .build()
                .getAsJSONObject(new JSONObjectRequestListener() {
                    @Override
                    public void onResponse(JSONObject response) {
                        try {
                            Log.d("res", response.toString());

                            if (response.has("access_token")) {
                                editor.putString("token", response.getString("access_token"));
                                editor.putBoolean("login", true);

                                if (response.has("user")) {
                                    JSONObject userObj = response.getJSONObject("user");
                                    editor.putInt("user_id", userObj.optInt("id"));
                                    editor.putString("first_name", userObj.optString("first_name"));
                                    editor.putString("last_name", userObj.optString("last_name"));
                                    editor.putString("email", userObj.optString("email"));
                                    editor.putString("phone", userObj.optString("phone"));
                                    editor.putString("image", userObj.optString("image"));
                                }

                                editor.apply();

                                if (getIntent().hasExtra("source") && getIntent().getStringExtra("source").equals("cart")) {
                                    Intent intent = new Intent(getBaseContext(), CartActivity.class);
                                    startActivity(intent);
                                } else if (getIntent().hasExtra("source") && getIntent().getStringExtra("source").equals("add-review")) {
                                    finish();
                                } else {
                                    Intent intent = new Intent(getBaseContext(), HomeActivity.class);
                                    startActivity(intent);
                                }

                                finish();
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }

                        indicatorPB.setVisibility(View.GONE);
                        lockView(false);
                    }

                    @Override
                    public void onError(ANError anError) {

                        Log.d("loginErr", anError.getErrorBody());
                        String err = getString(R.string.something_wrong);

                        try {
                            err = new JSONObject(anError.getErrorBody()).getString("message");
                            Utils.showToast(getBaseContext(), err);

                        } catch (JSONException e) {
                            e.printStackTrace();
                            Utils.showToast(getBaseContext(), err);
                        }

                        indicatorPB.setVisibility(View.GONE);
                        lockView(false);
                    }
                });

    }
}