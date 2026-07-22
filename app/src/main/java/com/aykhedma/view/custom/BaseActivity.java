package com.aykhedma.view.custom;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.androidnetworking.AndroidNetworking;
import com.androidnetworking.common.ANRequest;
import com.androidnetworking.error.ANError;
import com.androidnetworking.interfaces.OkHttpResponseListener;
import com.aykhedma.R;
import com.aykhedma.api.API;
import com.aykhedma.helper.AppProvider;
import com.aykhedma.helper.LocaleHelper;
import com.aykhedma.view.home.HomeActivity;
import com.aykhedma.view.home.HomeFragment;
import com.aykhedma.view.order.CartActivity;
import com.aykhedma.view.order.MyOrdersActivity;
import com.aykhedma.view.profile.SignInActivity;
import com.aykhedma.view.tickets.TicketsActivity;
import com.google.android.material.navigation.NavigationView;
import com.squareup.picasso.Picasso;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;

import okhttp3.Response;

public abstract class BaseActivity extends AppCompatActivity implements View.OnClickListener {

    protected TextView toolbarTV;
    protected DrawerLayout drawerLayout;
    protected ActionBarDrawerToggle drawerToggle;
    protected Toolbar toolbar;
    protected NavigationView navigationView;
    protected Button mainBtn, favouriteBtn, basketBtn, ticketsBtn, settingsBtn, ordersBtn, logoutBtn;
    protected TextView usernameTV, emailTV;
    protected ImageView userIV;

    SharedPreferences prefs;
    SharedPreferences.Editor editor;

    protected abstract int getLayoutResourceId();

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(getLayoutResourceId());

        prefs = PreferenceManager.getDefaultSharedPreferences(this);
        editor = prefs.edit();

        toolbar = findViewById(R.id.homeToolbar);
        setSupportActionBar(toolbar);

        toolbarTV = findViewById(R.id.toolbarTV);

        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.navigationView);

        userIV = navigationView.findViewById(R.id.userImageView);
        usernameTV = navigationView.findViewById(R.id.userNameTextView);
        emailTV = navigationView.findViewById(R.id.mailTextView);
        mainBtn = navigationView.findViewById(R.id.mainBtn);
        favouriteBtn = navigationView.findViewById(R.id.favouriteBtn);
        basketBtn = navigationView.findViewById(R.id.cartBtn);
        ordersBtn = navigationView.findViewById(R.id.ordersBtn);
        ticketsBtn = navigationView.findViewById(R.id.ticketsBtn);
        settingsBtn = navigationView.findViewById(R.id.settingsBtn);
        logoutBtn = navigationView.findViewById(R.id.logoutBtn);

        usernameTV.setText(prefs.getString("name", ""));
        emailTV.setText(prefs.getString("email", ""));
        Picasso.get()
                .load(API.SERVER + prefs.getString("photo", ""))
                .placeholder(R.drawable.placeholder_logo)
                .into(userIV);

        mainBtn.setOnClickListener(this);
        favouriteBtn.setOnClickListener(this);
        basketBtn.setOnClickListener(this);
        ticketsBtn.setOnClickListener(this);
        ordersBtn.setOnClickListener(this);
        settingsBtn.setOnClickListener(this);
        logoutBtn.setOnClickListener(this);

        // Default setup
        mainBtn.setTextColor(getResources().getColor(R.color.colorAppGreen));
        basketBtn.setTextColor(getResources().getColor(R.color.colorAppDark));
        ticketsBtn.setTextColor(getResources().getColor(R.color.colorAppDark));
        settingsBtn.setTextColor(getResources().getColor(R.color.colorAppDark));
        favouriteBtn.setTextColor(getResources().getColor(R.color.colorAppDark));
        ordersBtn.setTextColor(getResources().getColor(R.color.colorAppDark));
        logoutBtn.setTextColor(getResources().getColor(R.color.colorAppDark));

        if (!prefs.getBoolean("login", false)) {
            favouriteBtn.setVisibility(View.GONE);
            ordersBtn.setVisibility(View.GONE);
            ticketsBtn.setVisibility(View.GONE);
            logoutBtn.setText(R.string.enter);
        }
        else {
            favouriteBtn.setVisibility(View.VISIBLE);
            ordersBtn.setVisibility(View.VISIBLE);
            ticketsBtn.setVisibility(View.VISIBLE);
            logoutBtn.setText(R.string.exit);
        }

        getProfileInfo();
    }

    private void getProfileInfo() {

        String token = "Bearer " + PreferenceManager.getDefaultSharedPreferences(this).getString("token", "");

        ANRequest.GetRequestBuilder getRequestBuilder = AndroidNetworking.get(API.PROFILE_INFO);

        getRequestBuilder
                .addHeaders("Accept-Language", LocaleHelper.getPersistedLocale(this))
                .addHeaders("Content-Type", "application/json")
                .addHeaders("Accept", "application/json")
                .addHeaders("Auth", token)
                .build()
                .getAsOkHttpResponse(new OkHttpResponseListener() {
                    @Override
                    public void onResponse(Response response) {


                        if (response.isSuccessful()) {

                            try {
                                JSONObject jsonObject = new JSONObject(response.body().string());
                                Log.d("profileRes", jsonObject.toString());

                                int userId = jsonObject.getJSONObject("user").getInt("id");
                                String name = jsonObject.getJSONObject("user").getString("first_name")
                                        + " " + jsonObject.getJSONObject("user").getString("last_name");
                                String email = jsonObject.getJSONObject("user").getString("email");
                                String photo = jsonObject.getJSONObject("user").getString("image");

                                Picasso.get()
                                        .load(API.SERVER + photo)
                                        .placeholder(R.drawable.placeholder_logo)
                                        .into(userIV);

                                editor.putInt("user_id", userId);
                                editor.putString("name", name);
                                editor.putString("email", email);
                                editor.putString("photo", photo);
                                editor.apply();

                                usernameTV.setText(name);
                                emailTV.setText(email);

                            } catch (JSONException e) {
                                e.printStackTrace();
                            } catch (IOException e) {
                                e.printStackTrace();
                            }

                        }
                    }

                    @Override
                    public void onError(ANError anError) {

                        Log.d("pointsErr", anError.getErrorDetail());
//                        Toast.makeText(getBaseContext(), getString(R.string.something_wrong), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    @Override
    protected void onPostCreate(@Nullable Bundle savedInstanceState) {
        super.onPostCreate(savedInstanceState);

        ActionBar actionBar = getSupportActionBar();
        actionBar.setDisplayHomeAsUpEnabled(true);
        actionBar.setDisplayShowHomeEnabled(true);
        actionBar.setDisplayShowTitleEnabled(false);
        actionBar.setDisplayUseLogoEnabled(true);
        actionBar.setHomeAsUpIndicator(R.mipmap.avatar);

        if (drawerToggle == null) {
            drawerToggle = new ActionBarDrawerToggle(this, drawerLayout, toolbar, R.string.navigation_drawer_open, R.string.navigation_drawer_close) {
                public void onDrawerClosed(View view) {
                }

                public void onDrawerOpened(View drawerView) {

                }

                public void onDrawerSlide(View drawerView, float slideOffset) {
                }

                public void onDrawerStateChanged(int newState) {

                }

            };
            drawerLayout.setDrawerListener(drawerToggle);
        }

        drawerToggle.syncState();

        drawerToggle.getDrawerArrowDrawable().setColor(getResources().getColor(R.color.colorAppGreen));
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {

        if (drawerToggle.onOptionsItemSelected(item)) {
            return true;
        }
        // Handle action buttons
        switch (item.getItemId()) {
            default:
                return super.onOptionsItemSelected(item);
        }
    }

    @Override
    public void onClick(View v) {

        Intent intent = null;
        if (v == logoutBtn) {

            if (prefs.getBoolean("login", false)) {
                intent = new Intent(getBaseContext(), SplashScreenActivity.class);
                SharedPreferences.Editor editor = PreferenceManager.getDefaultSharedPreferences(getBaseContext()).edit();
                editor.remove("login");
                editor.remove("token");
                editor.remove("refresh_token");
                editor.remove("name");
                editor.remove("email");
                editor.apply();

                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);

            }
            else {
                intent = new Intent(getBaseContext(), SignInActivity.class);
                startActivity(intent);
            }

        }
        else if (v == basketBtn) {
            intent = new Intent(getBaseContext(), CartActivity.class);
        }
        else if (v == ordersBtn) {
            intent = new Intent(this, MyOrdersActivity.class);
        }
        else if (v == ticketsBtn) {
            intent = new Intent(this, TicketsActivity.class);
        }
        else if (v == mainBtn) {
            intent = new Intent(getBaseContext(), HomeActivity.class);
            intent.putExtra(AppProvider.fragment_key, AppProvider.homeFragment);
        }
        else if (v == favouriteBtn) {
            intent = new Intent(getBaseContext(), HomeActivity.class);
            intent.putExtra(AppProvider.fragment_key, AppProvider.favoriteFragment);
        }
        else if (v == settingsBtn) {
            intent = new Intent(getBaseContext(), HomeActivity.class);
            intent.putExtra(AppProvider.fragment_key, AppProvider.settingsFragment);
        }

        startActivity(intent);

        drawerLayout.closeDrawer(GravityCompat.START);
    }

    public void onBackPressed() {

        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }
}
