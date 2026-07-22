package com.aykhedma.view.profile;

import android.app.DatePickerDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.preference.PreferenceManager;
import androidx.appcompat.app.AppCompatActivity;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import com.androidnetworking.AndroidNetworking;
import com.androidnetworking.common.ANRequest;
import com.androidnetworking.common.Priority;
import com.androidnetworking.error.ANError;
import com.androidnetworking.interfaces.JSONObjectRequestListener;
import com.androidnetworking.interfaces.OkHttpResponseAndJSONArrayRequestListener;
import com.aykhedma.helper.LocaleHelper;
import com.aykhedma.R;
import com.aykhedma.api.API;
import com.aykhedma.helper.Utils;
import com.aykhedma.view.settings.PersonalInfoActivity;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

import okhttp3.Response;

public class SignUpActivity extends AppCompatActivity implements View.OnClickListener {

    private Button enterButton, newRegistButton , femaleButton, maleButton;
    EditText firstNameET, lastNameET, mobileET, emailET, passwordET, birthDateET;
    ProgressBar indicatorPB;

    int gender = 1;

    String token = "";

    SharedPreferences prefs;
    SharedPreferences.Editor editor;

    final Calendar calendar = Calendar.getInstance();
    SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.US);

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(LocaleHelper.onAttach(base));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign_up);

        enterButton = findViewById(R.id.enterButton);
        newRegistButton = findViewById(R.id.newRegistButton);


        enterButton.setOnClickListener(this);
        newRegistButton.setOnClickListener(this);

        femaleButton = findViewById(R.id.femaleButton);
        femaleButton.setOnClickListener(this);

        maleButton = findViewById(R.id.maleButton);
        maleButton.setOnClickListener(this);

        firstNameET = findViewById(R.id.firstNameET);
        lastNameET = findViewById(R.id.lastNameET);
        mobileET = findViewById(R.id.phoneET);
        emailET = findViewById(R.id.emailET);
        passwordET = findViewById(R.id.passET);
        birthDateET = findViewById(R.id.birthdateET);

        indicatorPB = findViewById(R.id.indicatorPB);

        if (getIntent().hasExtra("email"))
            emailET.setText(getIntent().getStringExtra("email"));

        if (getIntent().hasExtra("password"))
            passwordET.setText(getIntent().getStringExtra("password"));


        prefs = PreferenceManager.getDefaultSharedPreferences(this);
        editor = prefs.edit();

        final DatePickerDialog.OnDateSetListener date = new DatePickerDialog.OnDateSetListener() {

            @Override
            public void onDateSet(DatePicker view, int year, int monthOfYear,
                                  int dayOfMonth) {
                // TODO Auto-generated method stub
                calendar.set(Calendar.YEAR, year);
                calendar.set(Calendar.MONTH, monthOfYear);
                calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                birthDateET.setText(dateFormat.format(calendar.getTime()));
            }

        };

        birthDateET.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {
                // TODO Auto-generated method stub
                DatePickerDialog dialog = new DatePickerDialog(SignUpActivity.this, date, calendar
                        .get(Calendar.YEAR), calendar.get(Calendar.MONTH),
                        calendar.get(Calendar.DAY_OF_MONTH));

                dialog.getDatePicker().setMaxDate(System.currentTimeMillis());
                dialog.show();
            }
        });


    }

    @Override
    public void onClick(View v) {

        if (v == newRegistButton) {
            generateToken();
        }
        else if (v == enterButton) {
            finish();
        }
        else if (v == femaleButton) {
            femaleButton.setCompoundDrawablesRelativeWithIntrinsicBounds(getResources().getDrawable(R.drawable.ic_picked_green)
                    ,null,null,null);
            maleButton.setCompoundDrawablesRelativeWithIntrinsicBounds(getResources().getDrawable(R.drawable.ic_unpicked_dim)
                    ,null,null,null);
            femaleButton.setTextColor(getResources().getColor(R.color.colorAppGreen));
            maleButton.setTextColor(getResources().getColor(R.color.colorAppGrey));
            gender = 2;
        }
        else if (v == maleButton) {
            maleButton.setCompoundDrawablesRelativeWithIntrinsicBounds(getResources().getDrawable(R.drawable.ic_picked_green)
                    ,null,null,null);
            femaleButton.setCompoundDrawablesRelativeWithIntrinsicBounds(getResources().getDrawable(R.drawable.ic_unpicked_dim)
                    ,null,null,null);
            maleButton.setTextColor(getResources().getColor(R.color.colorAppGreen));
            femaleButton.setTextColor(getResources().getColor(R.color.colorAppGrey));
            gender = 1;
        }
    }

    private void lockView(boolean lock) {

        firstNameET.setEnabled(!lock);
        lastNameET.setEnabled(!lock);
        emailET.setEnabled(!lock);
        passwordET.setEnabled(!lock);
        mobileET.setEnabled(!lock);
        if (lock)
            indicatorPB.setVisibility(View.VISIBLE);
        else
            indicatorPB.setVisibility(View.GONE);
    }

    private void signup() {

        lockView(true);

        ANRequest.PostRequestBuilder postRequestBuilder = AndroidNetworking.post(API.REGISTER);

        postRequestBuilder
                .addHeaders("Accept", "application/json")
                .addHeaders("Content-Type", "application/json")
                .addHeaders("auth", "Bearer " + token)
                .addHeaders("Accept-Language", LocaleHelper.getPersistedLocale(this))
                .addBodyParameter("first_name", firstNameET.getText().toString())
                .addBodyParameter("last_name", lastNameET.getText().toString())
                .addBodyParameter("birthdate", birthDateET.getText().toString())
                .addBodyParameter("email", emailET.getText().toString())
                .addBodyParameter("phone", mobileET.getText().toString())
                .addBodyParameter("password", passwordET.getText().toString().trim())
                .addBodyParameter("confirm_password", passwordET.getText().toString().trim())
                .addBodyParameter("gender", String.valueOf(gender))
                .addBodyParameter("type", "1")
                .setPriority(Priority.HIGH)
                .setTag("register")
                .build()
                .getAsOkHttpResponseAndJSONArray(new OkHttpResponseAndJSONArrayRequestListener() {
                    @Override
                    public void onResponse(Response okHttpResponse, JSONArray response) {

                        Log.d("resReg", response.toString());

                        if (response.length() > 0) {
//                            Utils.showToast(getBaseContext(), getString(R.string.reg_successful));
                            finish();
                        }

                        lockView(false);
                    }

                    @Override
                    public void onError(ANError anError) {

                        Log.d("regErr", anError.getErrorBody());

                        String err = getString(R.string.something_wrong);

                        try {
                            JSONObject errObj = new JSONObject(anError.getErrorBody()).getJSONObject("errors");
                            if (errObj.has("password")){
                                err = errObj.getJSONArray("password").getString(0);
                            }
                            else if (errObj.has("email")){
                                err = errObj.getJSONArray("email").getString(0);
                            }
                            else if (errObj.has("first_name")){
                                err = errObj.getJSONArray("first_name").getString(0);
                            }
                            else if (errObj.has("last_name")){
                                err = errObj.getJSONArray("last_name").getString(0);
                            }
                            else if (errObj.has("phone")){
                                err = errObj.getJSONArray("phone").getString(0);
                            }

                            Utils.showToast(getBaseContext(), err);

                        } catch (JSONException e) {
                            e.printStackTrace();
                        }

                        lockView(false);
                    }
                });
    }

    private void generateToken() {

        if (!validateData())
            return;

        ANRequest.PostRequestBuilder postRequestBuilder = AndroidNetworking.post(API.GENERATE_TOKEN);

        postRequestBuilder
                .addBodyParameter("client_id", API.CLIENT_ID)
                .addBodyParameter("client_secret", API.CLIENT_SECRET)
                .addBodyParameter("grant_type", "client_credentials")
                .addBodyParameter("scope", "*")
                .setPriority(Priority.IMMEDIATE)
                .build()
                .getAsJSONObject(new JSONObjectRequestListener() {
                    @Override
                    public void onResponse(JSONObject response) {
                        try {
                            Log.d("resToken", response.toString());

                            if (response.has("access_token")) {

                                token = response.getString("access_token");
                                editor.putString("token", token);
                                editor.apply();
                                signup();

                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }

                    @Override
                    public void onError(ANError anError) {

                        Log.d("genTokErr", anError.getErrorBody());

                        Utils.showToast(getBaseContext(), getString(R.string.something_wrong));

                        lockView(false);
                    }
                });
    }

    private boolean validateData() {

        lockView(true);

        if (!Utils.isNetworkConnected(this)){
            Utils.showToast(getBaseContext(), getString(R.string.internet_error));
            lockView(false);
            return false;
        }

        String firstName = firstNameET.getText().toString().trim();
        String lastName = lastNameET.getText().toString().trim();
        String phone = mobileET.getText().toString().trim();
        String email = emailET.getText().toString().trim();
        String username = emailET.getText().toString().trim();
        String password = passwordET.getText().toString().trim();


        if (firstName.isEmpty()) {
            Utils.showToast(getBaseContext(), getString(R.string.enter_first_name));
            lockView(false);
            return false;
        }

        if (lastName.isEmpty()) {
            Utils.showToast(getBaseContext(), getString(R.string.enter_last_name));
            lockView(false);
            return false;
        }

        if (phone.isEmpty()) {
            Utils.showToast(getBaseContext(), getString(R.string.enter_phone_no));
            lockView(false);
            return false;
        }

//        if (email.isEmpty()) {
//            Toast.makeText(this, getString(R.string.enter_email), Toast.LENGTH_SHORT).show();
//            lockView(false);
//            return false;
//        }

        if (!Utils.isValidEmaill(email)) {
            Utils.showToast(getBaseContext(), getString(R.string.enter_correct_email));
            lockView(false);
            return false;
        }

        if (password.isEmpty()) {
            Utils.showToast(getBaseContext(), getString(R.string.enter_password));
            lockView(false);
            return false;
        }

//        if (!Utils.isValidPassword(password)) {
//            Toast.makeText(this, "برجاء ادخال كلمة سر مناسبة", Toast.LENGTH_SHORT).show();
//            lockView(false);
//            return false;
//        }

        return true;
    }
}