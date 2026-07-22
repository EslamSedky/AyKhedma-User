package com.aykhedma.view.store;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import androidx.appcompat.app.AppCompatActivity;

import android.content.SharedPreferences;
import android.os.Bundle;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.preference.PreferenceManager;
import android.util.Log;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.androidnetworking.AndroidNetworking;
import com.androidnetworking.common.ANRequest;
import com.androidnetworking.error.ANError;
import com.androidnetworking.interfaces.JSONArrayRequestListener;
import com.aykhedma.api.API;
import com.aykhedma.helper.LocaleHelper;
import com.aykhedma.helper.Utils;
import com.aykhedma.model.Category;
import com.aykhedma.model.Store;
import com.aykhedma.view.custom.Fab;
import com.aykhedma.view.custom.FilterBottomDialogFragment;
import com.aykhedma.R;
import com.aykhedma.view.home.HomeActivity;
import com.gordonwong.materialsheetfab.MaterialSheetFab;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

import io.realm.Realm;

public class StoresActivity extends AppCompatActivity implements View.OnClickListener {

    private TextView deliveryTimeTV, evaluationTV, notDataTV;
    private ImageButton backImageButton, filterImageButton;
    private MaterialSheetFab materialSheetFab;
    private BroadcastReceiver localBroadcastReceiver;
    private FilterBottomDialogFragment filterBottomDialogFragment;
    ProgressBar indicatorPB;

    SharedPreferences prefs;
    SharedPreferences.Editor editor;

    RecyclerView storesRV;
    StoresRVAdapter storesRVAdapter;
    ArrayList<Store> storeArrayList = new ArrayList<>();

    int activity = -1;
    int zone = -1;
    String filter = "";

    Realm realm = Realm.getDefaultInstance();

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(LocaleHelper.onAttach(base));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_stores);

        if (getIntent().hasExtra("activity"))
            activity = getIntent().getIntExtra("activity", -1);

        if (activity == -1) {
            Utils.showToast(getBaseContext(), getString(R.string.something_wrong));
            finish();
        }

        localBroadcastReceiver = new LocalBroadcastReceiver();

        setupFab();
        materialSheetFab.showFab();
        notDataTV = findViewById(R.id.noDataTV);
        backImageButton = findViewById(R.id.backImageButton);
        indicatorPB = findViewById(R.id.indicatorPB);
        filterImageButton = findViewById(R.id.filterImageButton);

        filterImageButton.setOnClickListener(this);
        backImageButton.setOnClickListener(this);

        filterBottomDialogFragment =
                FilterBottomDialogFragment.newInstance();
        filterBottomDialogFragment.setActivity(activity);
        filterBottomDialogFragment.show(getSupportFragmentManager(),
                "dialog_fragment");

        prefs = PreferenceManager.getDefaultSharedPreferences(this);
        editor = prefs.edit();

        setupStores();
    }

    @Override
    public void onClick(View v) {

        Intent intent;

        if (v == backImageButton) {

            intent = new Intent(this, HomeActivity.class);
            startActivity(intent);

        } else if (v == filterImageButton) {

            filterBottomDialogFragment =
                    FilterBottomDialogFragment.newInstance();
            filterBottomDialogFragment.setActivity(activity);
            filterBottomDialogFragment.show(getSupportFragmentManager(), "dialog_fragment");

        } else if (v == deliveryTimeTV) {

            filter = "sla";
            materialSheetFab.hideSheet();
            getStores(filter);

        } else if (v == evaluationTV) {

            filter = "rate";
            materialSheetFab.hideSheet();
            getStores(filter);
        }

    }

    @Override
    public void onBackPressed() {
        if (materialSheetFab.isSheetVisible()) {
            materialSheetFab.hideSheet();
        } else {
            super.onBackPressed();
        }
    }


    private void setupFab() {

        Fab fab = findViewById(R.id.fab);
        View sheetView = findViewById(R.id.fab_sheet);
        View overlay = findViewById(R.id.overlay);
        int sheetColor = getResources().getColor(R.color.colorAppWhite);
        int fabColor = getResources().getColor(R.color.colorAppGreen);

        // Create material sheet FAB
        materialSheetFab = new MaterialSheetFab<>(fab, sheetView, overlay, sheetColor, fabColor);


        deliveryTimeTV = findViewById(R.id.deliveryTimeTV);
        deliveryTimeTV.setOnClickListener(this);

        evaluationTV = findViewById(R.id.evaluationTV);
        evaluationTV.setOnClickListener(this);

    }

    @Override
    protected void onResume() {
        super.onResume();

        LocalBroadcastManager.getInstance(this).registerReceiver(
                localBroadcastReceiver,
                new IntentFilter("locationAction"));

    }

    @Override
    protected void onPause() {
        super.onPause();
        LocalBroadcastManager.getInstance(this).unregisterReceiver(
                localBroadcastReceiver);
    }

    private class LocalBroadcastReceiver extends BroadcastReceiver {

        @Override
        public void onReceive(Context context, Intent intent) {
            // safety check
            if (intent == null || intent.getAction() == null) {
                return;
            }

            if (intent.getAction().equals("locationAction")) {

                zone = intent.getIntExtra("location", -1);
                Log.d("recievedZone", String.valueOf(zone));

                if (zone == -1) {
                    Utils.showToast(getBaseContext(), getString(R.string.something_wrong));
                    finish();
                    return;
                }
                editor.putInt("zone", zone).apply();

                getStores(filter);
            }
        }
    }

    private void getStores(String filter) {

        if (zone == -1){

            Utils.showToast(getBaseContext(), getString(R.string.no_locations_available));
            notDataTV.setText(R.string.no_stores_available);
            notDataTV.setVisibility(View.VISIBLE);
            return;
        }


        String token = "Bearer " + PreferenceManager.getDefaultSharedPreferences(this).getString("token", "");

        indicatorPB.setVisibility(View.VISIBLE);

        storeArrayList = new ArrayList<>();

        ANRequest.GetRequestBuilder getRequestBuilder = AndroidNetworking.get(API.SEARCH_STORES);

        getRequestBuilder
                .addHeaders("Accept-Language", LocaleHelper.getPersistedLocale(this))
                .addHeaders("Accept", "application/json")
                .addHeaders("Auth", token)
                .addQueryParameter("activity", String.valueOf(activity))
                .addQueryParameter("zone", String.valueOf(zone))
                .addQueryParameter("order", filter)
                .build()
                .getAsJSONArray(new JSONArrayRequestListener() {
                    @Override
                    public void onResponse(JSONArray response) {

                        Log.d("storeCatRes", response.toString());

                        storeArrayList.clear();

                        if (response.length() > 0) {

                            try {
                                for (int i = 0; i < response.length(); i++){

                                    JSONObject storeObj = response.getJSONObject(i);
                                    Store store = Store.parseStore(storeObj);
                                    store.setActivity(activity);
                                    store.setZone(zone);

                                    storeArrayList.add(store);

                                }
                            } catch (JSONException e) {
                                e.printStackTrace();
                            }
                        }
                        if (storeArrayList.isEmpty()) {
                            notDataTV.setText(R.string.no_stores_available);
                            notDataTV.setVisibility(View.VISIBLE);
                        }
                        else if (storeArrayList.size() == 1) {
                            notDataTV.setVisibility(View.GONE);
                            Intent intent = new Intent(getBaseContext(), StoreCategoriesActivity.class);
                            intent.putExtra("store", storeArrayList.get(0));
                            startActivity(intent);
                        }
                        else {
                            notDataTV.setVisibility(View.GONE);
                        }

                        setupStores();
                        indicatorPB.setVisibility(View.GONE);

                    }

                    @Override
                    public void onError(ANError anError) {

                        indicatorPB.setVisibility(View.GONE);
                        Log.d("storeCatErr", anError.getErrorBody());
                    }
                });
    }

    private void setupStores() {

        storesRVAdapter = new StoresRVAdapter(this, R.layout.store_recycler_view, storeArrayList);
        storesRV = findViewById(R.id.storeRecycleView);
        storesRV.setLayoutManager(new GridLayoutManager(this, 2, GridLayoutManager.VERTICAL, false));
        storesRV.setItemAnimator(new DefaultItemAnimator());
        storesRV.setAdapter(storesRVAdapter);

    }
}