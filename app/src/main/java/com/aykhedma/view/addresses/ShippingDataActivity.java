package com.aykhedma.view.addresses;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.androidnetworking.AndroidNetworking;
import com.androidnetworking.common.ANRequest;
import com.androidnetworking.error.ANError;
import com.androidnetworking.interfaces.JSONArrayRequestListener;
import com.aykhedma.R;
import com.aykhedma.api.API;
import com.aykhedma.helper.LocaleHelper;
import com.aykhedma.model.Address;
import com.aykhedma.model.Location;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

public class ShippingDataActivity extends AppCompatActivity implements View.OnClickListener {

    private ImageButton backImageButton;
    private Button addAddressButton;
    ProgressBar indicatorPB;
    TextView noAddressesTV;

    RecyclerView addressRecyclerView;
    AddressRVAdapter addressArrayAdapter;

    ArrayList<Address> addressList;

    SharedPreferences prefs;
    SharedPreferences.Editor editor;

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(LocaleHelper.onAttach(base));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_shipping_data);

        backImageButton = findViewById(R.id.backImageButton);
        addAddressButton = findViewById(R.id.addAddressButton);
        indicatorPB = findViewById(R.id.indicatorPB);
        noAddressesTV = findViewById(R.id.noAddressesAvailable);

        addAddressButton.setOnClickListener(this);
        backImageButton.setOnClickListener(this);

        addressList = new ArrayList<>();

        addressArrayAdapter = new
                AddressRVAdapter(this, R.layout.address_payment_radio_button, addressList, false, new AddressRVAdapter.OnItemSelectedListener() {
            @Override
            public void onRemove(int position) {

                removeAddress(addressList.get(position).id);
                addressList.remove(position);
                addressArrayAdapter.notifyDataSetChanged();
            }
        });

        addressRecyclerView = findViewById(R.id.addressShippingRecycleView);
        addressRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        addressRecyclerView.setItemAnimator(new DefaultItemAnimator());
        addressRecyclerView.setAdapter(addressArrayAdapter);

        prefs = PreferenceManager.getDefaultSharedPreferences(this);
        editor = prefs.edit();

    }

    @Override
    protected void onResume() {
        super.onResume();
        getAddresses();
    }

    @Override
    public void onClick(View v) {

        Intent intent;

        if (v == backImageButton) {
            finish();
        } else if (v == addAddressButton) {
            intent = new Intent(this, ShippingDataAddNewActivity.class);
            startActivity(intent);
        }

    }


    private void getAddresses() {

        indicatorPB.setVisibility(View.VISIBLE);

        String token = "Bearer " + prefs.getString("token", "");

        ANRequest.GetRequestBuilder getRequestBuilder = AndroidNetworking.get(API.ADDRESS);

        getRequestBuilder
                .addHeaders("Accept-Language", LocaleHelper.getPersistedLocale(this))
                .addHeaders("Accept", "application/json")
                .addHeaders("Auth", token)
                .build()
                .getAsJSONArray(new JSONArrayRequestListener() {
                    @Override
                    public void onResponse(JSONArray response) {

                        Log.d("res", response.toString());
                        indicatorPB.setVisibility(View.GONE);

                        if (response.length() > 0) {

                            addressList.clear();

                            try {
                                for (int i = 0; i < response.length(); i++) {

                                    JSONObject jsonObject = response.getJSONObject(i);
                                    if (jsonObject.get("location").toString().equals("null"))
                                        continue;

                                    Location location = parseLocation(jsonObject.getJSONObject("location"));

                                    Address address = new Address();

                                    address.setId(jsonObject.getInt("id"));
                                    if (!jsonObject.get("apartment").toString().equals("null"))
                                        address.setApartment(jsonObject.getString("apartment"));

                                    if (!jsonObject.get("floor").toString().equals("null"))
                                        address.setFloor(jsonObject.getInt("floor"));

                                    if (!jsonObject.get("building").toString().equals("null"))
                                        address.setBuilding(jsonObject.getString("building"));

                                    if (!jsonObject.get("street").toString().equals("null"))
                                        address.setStreet(jsonObject.getString("street"));

                                    address.setLocation(location);

                                    addressList.add(address);
                                }

                            } catch (JSONException e) {
                                e.printStackTrace();
                            }
                            if (addressList.isEmpty()) {
                                noAddressesTV.setVisibility(View.VISIBLE);
                            } else {
                                noAddressesTV.setVisibility(View.GONE);
                            }

                            addressArrayAdapter.notifyDataSetChanged();
                            addressArrayAdapter.setSelectedPosition(prefs.getInt("address", 0));
                        }
                    }

                    @Override
                    public void onError(ANError anError) {

                        indicatorPB.setVisibility(View.GONE);
                        Log.d("addressErr", anError.getErrorBody());
                    }
                });

    }

    private void removeAddress(int addressID) {

        indicatorPB.setVisibility(View.VISIBLE);

        String token = "Bearer " + PreferenceManager.getDefaultSharedPreferences(this).getString("token", "");

        ANRequest.DeleteRequestBuilder deleteRequestBuilder = AndroidNetworking.delete(API.ADDRESS + "/" + addressID);

        deleteRequestBuilder
                .addHeaders("Accept-Language", LocaleHelper.getPersistedLocale(this))
                .addHeaders("Accept", "application/json")
                .addHeaders("Auth", token)
                .build()
                .getAsJSONArray(new JSONArrayRequestListener() {
                    @Override
                    public void onResponse(JSONArray response) {

                        indicatorPB.setVisibility(View.GONE);
                        Log.d("removeAddRes", response.toString());

                    }

                    @Override
                    public void onError(ANError anError) {

                        indicatorPB.setVisibility(View.GONE);
                        Log.d("addressErr", anError.getErrorBody());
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

        return location;
    }
}