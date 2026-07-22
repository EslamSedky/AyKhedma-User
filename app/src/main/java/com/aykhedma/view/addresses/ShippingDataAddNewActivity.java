package com.aykhedma.view.addresses;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.androidnetworking.AndroidNetworking;
import com.androidnetworking.common.ANRequest;
import com.androidnetworking.error.ANError;
import com.androidnetworking.interfaces.JSONArrayRequestListener;
import com.androidnetworking.interfaces.JSONObjectRequestListener;
import com.aykhedma.R;
import com.aykhedma.api.API;
import com.aykhedma.helper.LocaleHelper;
import com.aykhedma.helper.Utils;
import com.aykhedma.model.Address;
import com.aykhedma.model.Location;
import com.aykhedma.view.custom.LocationAdapter;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

public class ShippingDataAddNewActivity extends AppCompatActivity implements View.OnClickListener {

    LinearLayout locationsLL;
    Spinner locationS;

    TextView outOfZoneTV;
    private Button addButton, setLocationBtn;
    private ImageButton backImageButton;
    private EditText buildingNoET, streetET, floorET, apartmentET;
    ProgressBar indicatorPB;

    private ArrayList<Location> locations = new ArrayList<>();

    Address address = new Address();
    int locationID = -1;
    int zone = -1;

    SharedPreferences prefs;

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(LocaleHelper.onAttach(base));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_shipping_data_add_new);

        if (getIntent().hasExtra("zone"))
            zone = getIntent().getIntExtra("zone", zone);

        outOfZoneTV = findViewById(R.id.outOfZoneTV);
        locationsLL = findViewById(R.id.locationsLL);
        locationS = findViewById(R.id.locationS);

        backImageButton = findViewById(R.id.backImageButton);
        backImageButton.setOnClickListener(this);

        buildingNoET = findViewById(R.id.buildingNoET);
        streetET = findViewById(R.id.streetET);
        floorET = findViewById(R.id.floorET);
        apartmentET = findViewById(R.id.apartmentET);

        setLocationBtn = findViewById(R.id.setMapLocationBtn);
        addButton = findViewById(R.id.addBtn);
        addButton.setOnClickListener(this);
        setLocationBtn.setOnClickListener(this);

        indicatorPB = findViewById(R.id.indicatorPB);

        prefs = PreferenceManager.getDefaultSharedPreferences(this);

        getLocations();

    }

    private Spinner addSpinner() {

        Spinner spinner = new Spinner(this);
        spinner.setBackgroundResource(R.drawable.view_shape_grey);
        ViewGroup.LayoutParams params = locationS.getLayoutParams();

        locationsLL.addView(spinner, params);

        return spinner;
    }

    private void setupLocations(final Spinner spinner, ArrayList<Location> locationArrayList) {

        switch (locationsLL.getChildCount()) {
            case 1:
                locationArrayList.add(0, new Location(-1, -1, getString(R.string.choose_city)));
                break;
            case 2:
                locationArrayList.add(0, new Location(-1, -1, getString(R.string.choose_area)));
                break;
            case 3:
                locationArrayList.add(0, new Location(-1, -1, getString(R.string.choose_district)));
                break;
        }

        final LocationAdapter locationAdapter = new LocationAdapter(this,
                android.R.layout.simple_spinner_dropdown_item,
                locationArrayList);

        spinner.setAdapter(locationAdapter);

        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {

            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view,
                                       int position, long id) {

                Location location = locationAdapter.getItem(position);
                if (location != null)
                    locationID = location.id;

                if (zone != -1 && locationID != zone) {
                    outOfZoneTV.setVisibility(View.VISIBLE);
                } else {
                    outOfZoneTV.setVisibility(View.GONE);
                }

                int index = locationsLL.indexOfChild(spinner);
                int spinnerCount = locationsLL.getChildCount();

                for (int i = spinnerCount - 1; i > index; i--) {
                    locationsLL.removeViewAt(i);
                }

                if (location != null && location.children.size() > 0) {
                    setupLocations(addSpinner(), location.children);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapter) {
            }
        });

    }

    @Override
    public void onClick(View v) {

        if (v == backImageButton) {
            finish();
        } else if (v == addButton) {
            addAddress();
        } else if (v == setLocationBtn) {
            Intent intent = new Intent(getBaseContext(), MapsActivity.class);
            Log.d("latt11", String.valueOf(address.getLat()));
            Log.d("lngg11", String.valueOf(address.getLng()));
            intent.putExtra("lat", address.getLat());
            intent.putExtra("lng", address.getLng());
            startActivityForResult(intent, 1);
        }
    }

    private void lockView(boolean lock) {

        addButton.setEnabled(!lock);
        buildingNoET.setEnabled(!lock);
        streetET.setEnabled(!lock);
        floorET.setEnabled(!lock);
        apartmentET.setEnabled(!lock);
        locationsLL.setEnabled(!lock);
    }

    private void getLocations() {

        String token = "Bearer " + prefs.getString("token", "");

        indicatorPB.setVisibility(View.VISIBLE);

        ANRequest.GetRequestBuilder getRequestBuilder = AndroidNetworking.get(API.LOCATIONS);

        getRequestBuilder
                .addHeaders("Accept-Language", LocaleHelper.getPersistedLocale(this))
                .addHeaders("Accept", "application/json")
                .addHeaders("Auth", token)
                .build()
                .getAsJSONArray(new JSONArrayRequestListener() {
                    @Override
                    public void onResponse(JSONArray response) {

                        Log.d("res", response.toString());

                        if (response.length() > 0) {

                            try {
                                for (int i = 0; i < response.length(); i++) {

                                    JSONObject jsonObject = response.getJSONObject(i);
                                    Location location = parseLocation(jsonObject);

                                    locations.add(location);
                                }

                            } catch (JSONException e) {
                                e.printStackTrace();
                            }

                            setupLocations(locationS, locations);

                            indicatorPB.setVisibility(View.GONE);
                        }
                    }

                    @Override
                    public void onError(ANError anError) {

                        indicatorPB.setVisibility(View.GONE);
                    }
                });

    }

    private void addAddress() {

        if (!Utils.isNetworkConnected(this)) {
            Utils.showToast(getBaseContext(), getString(R.string.internet_error));
            lockView(false);
            return;
        }

        if (locationID == -1) {
            Utils.showToast(getBaseContext(), getString(R.string.select_location));
            return;
        }
        if (buildingNoET.getText().toString().trim().isEmpty()) {
            Utils.showToast(getBaseContext(), getString(R.string.enter_building_no));
            return;
        }
        if (streetET.getText().toString().trim().isEmpty()) {
            Utils.showToast(getBaseContext(), getString(R.string.enter_street));
            return;
        }
        if (floorET.getText().toString().trim().isEmpty()) {
            Utils.showToast(getBaseContext(), getString(R.string.enter_floor));
            return;
        }
        if (apartmentET.getText().toString().trim().isEmpty()) {
            Utils.showToast(getBaseContext(), getString(R.string.enter_apartment));
            return;
        }
        if (address.getLat() <= 0 || address.getLng() <= 0) {
            Utils.showToast(getBaseContext(), getString(R.string.set_location_on_map));
            return;
        }

        String token = "Bearer " + prefs.getString("token", "");

        lockView(true);
        indicatorPB.setVisibility(View.VISIBLE);

        ANRequest.PostRequestBuilder requestBuilder = AndroidNetworking.post(API.ADDRESS);

        requestBuilder
                .addHeaders("Accept-Language", LocaleHelper.getPersistedLocale(this))
                .addHeaders("Accept", "application/json")
                .addHeaders("Auth", token)
                .addBodyParameter("location_id", String.valueOf(locationID))
                .addBodyParameter("building", buildingNoET.getText().toString().trim())
                .addBodyParameter("street", streetET.getText().toString().trim())
                .addBodyParameter("floor", floorET.getText().toString().trim())
                .addBodyParameter("apartment", apartmentET.getText().toString().trim())
                .addBodyParameter("lat", String.valueOf(address.getLat()))
                .addBodyParameter("lng", String.valueOf(address.getLng()))
                .build()
                .getAsJSONObject(new JSONObjectRequestListener() {
                    @Override
                    public void onResponse(JSONObject response) {

                        Log.d("res", response.toString());

                        indicatorPB.setVisibility(View.GONE);
                        lockView(false);

                        if (response.has("id"))
                            finish();
                    }

                    @Override
                    public void onError(ANError anError) {

                        indicatorPB.setVisibility(View.GONE);
                        lockView(false);
                    }
                });

    }

    private Location parseLocation(JSONObject jsonObject) throws JSONException {
        Location location = new Location();

        location.id = jsonObject.getInt("id");
        location.name = jsonObject.getString("name");
        location.active = jsonObject.getInt("active");

        if (jsonObject.has("lat"))
            location.lat = jsonObject.getDouble("lat");
        if (jsonObject.has("long"))
            location.lng = jsonObject.getDouble("long");

        if (jsonObject.has("parent_id") && !jsonObject.get("parent_id").toString().equals("null"))
            location.parent_id = jsonObject.getInt("parent_id");

        if (jsonObject.has("children")) {

            for (int j = 0; j < jsonObject.getJSONArray("children").length(); j++) {
                JSONObject child = jsonObject.getJSONArray("children").getJSONObject(j);
                location.children.add(parseLocation(child));
            }
        }

        return location;
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 1 && resultCode == RESULT_OK && data != null) {
            double lat = data.getDoubleExtra("lat", 0);
            double lng = data.getDoubleExtra("lng", 0);
            if (lat > 0 && lng > 0) {
                address.setLat(lat);
                address.setLng(lng);
                Log.d("lattt", String.valueOf(address.getLat()));
                Log.d("lnggg", String.valueOf(address.getLng()));
                setLocationBtn.setCompoundDrawablesRelativeWithIntrinsicBounds(R.drawable.google_map_marker, 0, R.drawable.check_icn, 0);
            }
        }
    }
}