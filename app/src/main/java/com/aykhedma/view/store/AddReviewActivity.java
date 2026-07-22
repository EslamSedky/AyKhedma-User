package com.aykhedma.view.store;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.RatingBar;

import androidx.appcompat.app.AppCompatActivity;

import com.androidnetworking.AndroidNetworking;
import com.androidnetworking.common.ANRequest;
import com.androidnetworking.error.ANError;
import com.androidnetworking.interfaces.OkHttpResponseAndJSONObjectRequestListener;
import com.aykhedma.R;
import com.aykhedma.api.API;
import com.aykhedma.helper.LocaleHelper;
import com.aykhedma.helper.Utils;
import com.aykhedma.view.profile.SignInActivity;

import org.json.JSONObject;

import okhttp3.Response;

public class AddReviewActivity extends AppCompatActivity {


    ImageButton backImageButton;
    EditText commentET;
    Button sendBtn;
    RatingBar ratingRB;
    ProgressBar indicatorPB;

    int vendor;

    SharedPreferences prefs;

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(LocaleHelper.onAttach(base));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_review);

        backImageButton = findViewById(R.id.backImageButton);
        commentET = findViewById(R.id.commentET);
        ratingRB = findViewById(R.id.ratingRB);
        indicatorPB = findViewById(R.id.indicatorPB);
        sendBtn = findViewById(R.id.sendBtn);

        prefs = PreferenceManager.getDefaultSharedPreferences(this);

        backImageButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });

        sendBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (prefs.getBoolean("login", false)) {
                    addReview();
                } else {
                    Intent intent = new Intent(getBaseContext(), SignInActivity.class);
                    intent.putExtra("source", "add-review");
                    startActivity(intent);
                }
            }
        });


        if (getIntent().hasExtra("vendor"))
            vendor = getIntent().getIntExtra("vendor", 0);

    }


    private void addReview() {

        String token = "Bearer " + prefs.getString("token", "");

        indicatorPB.setVisibility(View.VISIBLE);

        Log.d("revvv", API.BRANCHES + vendor + API.REVIEWS);

        ANRequest.PostRequestBuilder postRequestBuilder = AndroidNetworking.post(API.BRANCHES + vendor + API.REVIEWS);

        postRequestBuilder
                .addHeaders("Accept-Language", LocaleHelper.getPersistedLocale(this))
                .addHeaders("Accept", "application/json")
                .addHeaders("Auth", token)
                .addBodyParameter("review", commentET.getText().toString().trim())
                .addBodyParameter("rate", String.valueOf(ratingRB.getRating()))
                .build()
                .getAsOkHttpResponseAndJSONObject(new OkHttpResponseAndJSONObjectRequestListener() {
                    @Override
                    public void onResponse(Response okHttpResponse, JSONObject response) {

                        Log.d("res", response.toString());
                        Utils.showToast(getBaseContext(), getString(R.string.review_sent));
                        finish();

                        indicatorPB.setVisibility(View.GONE);

                    }

                    @Override
                    public void onError(ANError anError) {
                        indicatorPB.setVisibility(View.GONE);
                        Utils.showToast(getBaseContext(), getString(R.string.something_wrong));
                    }
                });
    }
}