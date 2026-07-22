package com.aykhedma.view.custom;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.util.Log;
import android.view.View;
import android.widget.ProgressBar;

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
import com.aykhedma.model.Store;
import com.aykhedma.view.home.HomeActivity;

import org.json.JSONException;
import org.json.JSONObject;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

import io.realm.Realm;


public class SplashScreenActivity extends AppCompatActivity {

    SharedPreferences prefs;
    SharedPreferences.Editor editor;
    ProgressBar indicatorPB;

    SimpleDateFormat dateFormat = new SimpleDateFormat("hh:mm a", Locale.getDefault());
    Store store;

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(LocaleHelper.onAttach(base));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
//        getWindow().setFlags(WindowManager.LayoutParams.FLAG_F´
        setContentView(R.layout.activity_splash_screen);

//        configDB();

        LocaleHelper.refreshAppLanguage(this);

        indicatorPB = findViewById(R.id.indicatorPB);
        prefs = PreferenceManager.getDefaultSharedPreferences(this);
        editor = prefs.edit();

        Date currentDate = new Date();
        String currentDateStr = dateFormat.format(currentDate);
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(currentDate);

        Realm realm = Realm.getDefaultInstance();
        store = realm.where(Store.class).findFirst();
        if (store != null && store.getStartHours() != null) {
            Date storeStartDate = currentDate;
            try {
                currentDate = dateFormat.parse(currentDateStr);
                storeStartDate = dateFormat.parse(store.getStartHours());
            } catch (ParseException e) {
                e.printStackTrace();
            }

            if (calendar.get(Calendar.HOUR_OF_DAY) >= 0 && currentDate.before(storeStartDate)) {
                clearCart();
            }
        }

        if (prefs.getBoolean("login", false)) {
            refreshToken();
        } else {
            Intent intent = new Intent(this, HomeActivity.class);
            startActivity(intent);
            finish();
        }
    }

    private void refreshToken() {

        if (!Utils.isNetworkConnected(this)) {
            Utils.showToast(getBaseContext(), getString(R.string.internet_error));
        }

        indicatorPB.setVisibility(View.VISIBLE);

        ANRequest.PostRequestBuilder postRequestBuilder = AndroidNetworking.post(API.GENERATE_TOKEN);

        postRequestBuilder
                .addHeaders("Accept-Language", LocaleHelper.getPersistedLocale(this))
                .addBodyParameter("client_id", API.CLIENT_ID)
                .addBodyParameter("client_secret", API.CLIENT_SECRET)
                .addBodyParameter("refresh_token", prefs.getString("refresh_token", ""))
                .addBodyParameter("grant_type", "refresh_token")
                .addBodyParameter("scope", "*")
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
                                editor.putString("refresh_token", response.getString("refresh_token"));
                                editor.putBoolean("login", true);
                                editor.apply();

                                Intent intent = new Intent(getBaseContext(), HomeActivity.class);
                                startActivity(intent);
                                finish();
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }

                        indicatorPB.setVisibility(View.GONE);
                    }

                    @Override
                    public void onError(ANError anError) {

//                        Log.d("loginErr", anError.getErrorBody());
                        String err = getString(R.string.something_wrong);

                        try {
                            err = new JSONObject(anError.getErrorBody()).getString("message");
                            Utils.showToast(getBaseContext(), err);

                        } catch (JSONException e) {
                            e.printStackTrace();
                            Utils.showToast(getBaseContext(), err);
                        }

                        indicatorPB.setVisibility(View.GONE);

                        Intent intent = new Intent(getBaseContext(), HomeActivity.class);
                        startActivity(intent);
                        finish();
                    }
                });
    }

    private void clearCart() {
        Realm realm = Realm.getDefaultInstance();
        realm.beginTransaction();
        realm.deleteAll();
        realm.commitTransaction();
    }
}