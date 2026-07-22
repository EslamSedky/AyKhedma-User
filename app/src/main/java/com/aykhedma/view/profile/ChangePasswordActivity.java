package com.aykhedma.view.profile;

import android.content.Context;
import android.content.Intent;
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
import com.androidnetworking.common.Priority;
import com.androidnetworking.error.ANError;
import com.androidnetworking.interfaces.OkHttpResponseAndJSONObjectRequestListener;
import com.aykhedma.helper.LocaleHelper;
import com.aykhedma.api.API;
import com.aykhedma.helper.AppProvider;
import com.aykhedma.R;
import com.aykhedma.helper.Utils;
import com.aykhedma.view.home.HomeActivity;

import org.json.JSONException;
import org.json.JSONObject;

import okhttp3.Response;

public class ChangePasswordActivity extends AppCompatActivity implements View.OnClickListener {

    EditText currentPasswordET, newPasswordET, confirmPasswordET;
    private ImageButton backImageButton;
    private Button saveButton;
    ProgressBar indicatorPB;

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(LocaleHelper.onAttach(base));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_change_password);

        currentPasswordET = findViewById(R.id.currentPasswordET);
        newPasswordET = findViewById(R.id.newPasswordET);
        confirmPasswordET = findViewById(R.id.confirmPasswordET);

        backImageButton = findViewById(R.id.backImageButton);
        backImageButton.setOnClickListener(this);

        saveButton = findViewById(R.id.saveButton);
        saveButton.setOnClickListener(this);

        indicatorPB = findViewById(R.id.indicatorPB);

    }

    @Override
    public void onClick(View v) {

        Intent intent;

        if (v == backImageButton){
            finish();
        }
        else if (v == saveButton){
            updatePassword();
        }
    }

    private boolean validateData() {


        if (!Utils.isNetworkConnected(this)){
            Utils.showToast(getBaseContext(), getString(R.string.internet_error));
            return false;
        }

        String currentPass = currentPasswordET.getText().toString().trim();
        String newPass = newPasswordET.getText().toString().trim();
        String confirmPass = confirmPasswordET.getText().toString().trim();

        if (currentPass.isEmpty()) {
            Utils.showToast(getBaseContext(), getString(R.string.enter_current_pass));
            lockView(false);
            return false;
        }

        if (newPass.isEmpty()) {
            Utils.showToast(getBaseContext(), getString(R.string.enter_new_pass));
            lockView(false);
            return false;
        }

        if (confirmPass.isEmpty()) {
            Utils.showToast(getBaseContext(), getString(R.string.confirm_new_pass));
            lockView(false);
            return false;
        }

        return true;
    }

    private void lockView(boolean lock) {

        currentPasswordET.setEnabled(!lock);
        newPasswordET.setEnabled(!lock);
        confirmPasswordET.setEnabled(!lock);
        if (lock)
            indicatorPB.setVisibility(View.VISIBLE);
        else
            indicatorPB.setVisibility(View.GONE);
    }

    private void updatePassword() {

        lockView(true);

        if (!validateData())
            return;

        String token = "Bearer " + PreferenceManager.getDefaultSharedPreferences(this).getString("token", "");

        ANRequest.PutRequestBuilder putRequestBuilder = AndroidNetworking.put(API.PASSWORD_CHANGE);

        putRequestBuilder
                .addHeaders("Accept", "application/json")
                .addHeaders("Content-Type", "application/json")
                .addHeaders("auth", token)
                .addHeaders("Accept-Language", LocaleHelper.getPersistedLocale(this))
                .addBodyParameter("old_password", currentPasswordET.getText().toString())
                .addBodyParameter("password", newPasswordET.getText().toString())
                .addBodyParameter("password_confirmation", confirmPasswordET.getText().toString())
                .setPriority(Priority.HIGH)
                .setTag("profile")
                .build()
                .getAsOkHttpResponseAndJSONObject(new OkHttpResponseAndJSONObjectRequestListener() {
                    @Override
                    public void onResponse(Response okHttpResponse, JSONObject response) {

                        Log.d("resProfile", response.toString());

                        try {

                            Utils.showToast(getBaseContext(), response.getString("result"));

                            if (response.getBoolean("success")) {

                                Intent intent = new Intent(ChangePasswordActivity.this, HomeActivity.class);
                                intent.putExtra(AppProvider.fragment_key,AppProvider.settingsFragment);
                                startActivity(intent);
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }

                        lockView(false);
                    }

                    @Override
                    public void onError(ANError anError) {

                        Log.d("errProfile", anError.getErrorBody());
                        String err = getString(R.string.something_wrong);

                        try {
                            JSONObject errObj = new JSONObject(anError.getErrorBody()).getJSONObject("errors");
                            if (errObj.has("password")){
                                err = errObj.getJSONArray("password").getString(0);
                                Utils.showToast(getBaseContext(), err);
                            }
                            else {
                                Utils.showToast(getBaseContext(), err);
                            }

                        } catch (JSONException e) {
                            e.printStackTrace();
                        }

                        lockView(false);
                    }
                });
    }

}
