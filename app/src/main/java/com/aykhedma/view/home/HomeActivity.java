package com.aykhedma.view.home;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;
import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;

import androidx.core.view.GravityCompat;
import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.FragmentTransaction;

import android.util.Log;
import android.view.Gravity;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.androidnetworking.AndroidNetworking;
import com.androidnetworking.common.ANRequest;
import com.androidnetworking.error.ANError;
import com.androidnetworking.interfaces.OkHttpResponseListener;
import com.aykhedma.R;
import com.aykhedma.helper.LocaleHelper;
import com.aykhedma.model.Product;
import com.aykhedma.view.custom.BaseActivity;
import com.aykhedma.view.order.CartActivity;
import com.aykhedma.view.order.MyOrdersActivity;
import com.aykhedma.view.settings.DashboardFragment;
import com.aykhedma.view.settings.SettingsFragment;
import com.aykhedma.view.store.StoreFavoriteFragment;
import com.aykhedma.view.store.StoresActivity;
import com.aykhedma.api.API;
import com.aykhedma.helper.AppProvider;
import com.google.android.material.navigation.NavigationView;
import com.squareup.picasso.Picasso;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Locale;

import io.realm.Realm;
import io.realm.RealmResults;
import okhttp3.Response;

public class HomeActivity extends BaseActivity {

    private Intent intent;
    private Fragment fragment;

    ConstraintLayout cartCL;
    TextView cartCountTV;

    SharedPreferences prefs;
    SharedPreferences.Editor editor;

    Realm realm = Realm.getDefaultInstance();

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(LocaleHelper.onAttach(base));
    }

    @Override
    protected int getLayoutResourceId() {
        return R.layout.activity_home;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        prefs = PreferenceManager.getDefaultSharedPreferences(this);
        editor = prefs.edit();

        cartCL = findViewById(R.id.cartCL);
        cartCountTV = findViewById(R.id.cartCountTV);

        toolbarTV.setText(R.string.main);

        intent = getIntent();

        String fragment_name;
        if (getIntent().hasExtra(AppProvider.fragment_key)) {

            fragment_name = getIntent().getStringExtra(AppProvider.fragment_key);

            switch (fragment_name) {

                case AppProvider.homeFragment:
                    openMain();
                    break;

                case AppProvider.favoriteFragment:
                    openFavorites();
                    break;

                case AppProvider.settingsFragment:
                    openSettings();
                    break;
            }
        }
        else {
            openMain();
        }

        fragment = null;


        cartCL.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                intent = new Intent(getBaseContext(), CartActivity.class);
                startActivity(intent);
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        getCartItems();
    }

    public void getCartItems() {

        RealmResults<Product> products = realm.where(Product.class).findAll();

        if (products.isEmpty()) {
            cartCL.setVisibility(View.GONE);
        }
        else {
            cartCountTV.setText(String.format(Locale.getDefault(), "%d", products.size()));
            cartCL.setVisibility(View.VISIBLE);
        }
    }

    private void openMain() {

        Fragment homeFragment = getSupportFragmentManager().findFragmentByTag(AppProvider.homeFragment);
        if (homeFragment != null && homeFragment.isVisible()) {
            return;
        }

        fragment = new HomeFragment();
        toolbarTV.setText(R.string.main);
        mainBtn.setTextColor(getResources().getColor(R.color.colorAppGreen));
        basketBtn.setTextColor(getResources().getColor(R.color.colorAppDark));
        ordersBtn.setTextColor(getResources().getColor(R.color.colorAppDark));
        ticketsBtn.setTextColor(getResources().getColor(R.color.colorAppDark));
        settingsBtn.setTextColor(getResources().getColor(R.color.colorAppDark));
        favouriteBtn.setTextColor(getResources().getColor(R.color.colorAppDark));
        logoutBtn.setTextColor(getResources().getColor(R.color.colorAppDark));

        FragmentTransaction ft = getSupportFragmentManager().beginTransaction();
        ft.replace(R.id.content_frame, fragment, AppProvider.homeFragment);
        ft.commit();
    }

    private void openFavorites() {

        Fragment favoriteFragment = getSupportFragmentManager().findFragmentByTag(AppProvider.favoriteFragment);
        if (favoriteFragment != null && favoriteFragment.isVisible()) {
            return;
        }

        fragment = new StoreFavoriteFragment();
        toolbarTV.setText(R.string.favourite);
        mainBtn.setTextColor(getResources().getColor(R.color.colorAppDark));
        basketBtn.setTextColor(getResources().getColor(R.color.colorAppDark));
        ordersBtn.setTextColor(getResources().getColor(R.color.colorAppDark));
        ticketsBtn.setTextColor(getResources().getColor(R.color.colorAppDark));
        settingsBtn.setTextColor(getResources().getColor(R.color.colorAppDark));
        favouriteBtn.setTextColor(getResources().getColor(R.color.colorAppGreen));
        logoutBtn.setTextColor(getResources().getColor(R.color.colorAppDark));

        FragmentTransaction ft = getSupportFragmentManager().beginTransaction();
        ft.replace(R.id.content_frame, fragment, AppProvider.favoriteFragment);
        ft.commit();
    }

    private void openSettings() {

        Fragment settingsFragment = getSupportFragmentManager().findFragmentByTag(AppProvider.settingsFragment);
        if (settingsFragment != null && settingsFragment.isVisible()) {
            return;
        }

        fragment = new SettingsFragment();
        toolbarTV.setText(R.string.settings);
        mainBtn.setTextColor(getResources().getColor(R.color.colorAppDark));
        basketBtn.setTextColor(getResources().getColor(R.color.colorAppDark));
        ordersBtn.setTextColor(getResources().getColor(R.color.colorAppDark));
        ticketsBtn.setTextColor(getResources().getColor(R.color.colorAppDark));
        settingsBtn.setTextColor(getResources().getColor(R.color.colorAppGreen));
        favouriteBtn.setTextColor(getResources().getColor(R.color.colorAppDark));
        logoutBtn.setTextColor(getResources().getColor(R.color.colorAppDark));

        FragmentTransaction ft = getSupportFragmentManager().beginTransaction();
        ft.replace(R.id.content_frame, fragment, AppProvider.settingsFragment);
        ft.commit();
    }

    public void onBackPressed() {

        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        }

        finish();
    }
}