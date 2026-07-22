package com.aykhedma.view.addresses;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.preference.PreferenceManager;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.TextView;

import com.androidnetworking.AndroidNetworking;
import com.androidnetworking.common.ANRequest;
import com.androidnetworking.error.ANError;
import com.androidnetworking.interfaces.JSONArrayRequestListener;
import com.aykhedma.R;
import com.aykhedma.helper.LocaleHelper;
import com.aykhedma.helper.Utils;
import com.aykhedma.model.Location;
import com.aykhedma.model.Order;
import com.aykhedma.view.order.PaymentDateActivity;
import com.aykhedma.api.API;
import com.aykhedma.model.Address;
import com.aykhedma.view.order.PaymentTypeActivity;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

public class PaymentAddressActivity extends AppCompatActivity implements View.OnClickListener {

    private ImageButton backImageButton;
    private Button addAddressButton;
    private Button continueButton;
    ProgressBar indicatorPB;
    TextView noAddressesTV, pickupAddressTV;

    RecyclerView addressRecyclerView;
    AddressRVAdapter addressArrayAdapter;

    ArrayList<Address> addressList = new ArrayList<>();

    Order order;

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(LocaleHelper.onAttach(base));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment_address);

        if (getIntent().hasExtra("order"))
            order = getIntent().getParcelableExtra("order");
        else
            finish();


        backImageButton = findViewById(R.id.backImageButton);
        indicatorPB = findViewById(R.id.indicatorPB);
        noAddressesTV = findViewById(R.id.noAddressesAvailable);
        addAddressButton = findViewById(R.id.addAddressButton);
        continueButton = findViewById(R.id.continueButton);
        pickupAddressTV = findViewById(R.id.pickupAddressTV);
        addressRecyclerView = findViewById(R.id.addressPaymentRecycleView);


        addAddressButton.setOnClickListener(this);
        backImageButton.setOnClickListener(this);

        continueButton.setOnClickListener(this);

        if (order.getShipmentSlot() != null && !order.getShipmentSlot().getAddress().equals("null")) {

            pickupAddressTV.setText(order.getShipmentSlot().getAddress());
            addAddressButton.setVisibility(View.GONE);
            pickupAddressTV.setVisibility(View.VISIBLE);
        }
        else {

            addressArrayAdapter = new AddressRVAdapter(this,
                    R.layout.address_payment_radio_button,
                    addressList, true, position -> {

                removeAddress(addressList.get(position).id);
                addressList.remove(position);
                addressArrayAdapter.notifyDataSetChanged();
            });

            addressRecyclerView.setLayoutManager(new LinearLayoutManager(this));
            addressRecyclerView.setItemAnimator(new DefaultItemAnimator());
            addressRecyclerView.setAdapter(addressArrayAdapter);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (order.getShipmentSlot() == null || order.getShipmentSlot().getAddress().equals("null"))
            getAddresses();
    }


    @Override
    public void onClick(View v) {

        if (v == backImageButton) {
            finish();
        }
        else if (v == addAddressButton) {
            Intent intent = new Intent(this, ShippingDataAddNewActivity.class);
            intent.putExtra("zone", order.getStore().getZone());
            startActivity(intent);
        }
        else if (v == continueButton) {

            if (order.getShipmentSlot() == null || order.getShipmentSlot().getAddress().equals("null")) {
                if (addressList.isEmpty()) {
                    Utils.showToast(getBaseContext(), getString(R.string.select_address));
                    return;
                }

                if (addressArrayAdapter.getSelectedPosition() == -1) {
                    Utils.showToast(getBaseContext(), getString(R.string.select_address));
                    return;
                }
                order.setAddress(addressList.get(addressArrayAdapter.getSelectedPosition()));
            }

            Intent intent = new Intent(this, PaymentTypeActivity.class);
            intent.putExtra("order", order);
            startActivity(intent);
        }

    }

    private void getAddresses() {

        indicatorPB.setVisibility(View.VISIBLE);

        String token = "Bearer " + PreferenceManager.getDefaultSharedPreferences(this).getString("token", "");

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
                                for (int i = 0; i < response.length(); i++){

                                    JSONObject jsonObject = response.getJSONObject(i);
                                    if (jsonObject.get("location").toString().equals("null"))
                                        continue;

                                    Location location = Location.parseLocation(jsonObject.getJSONObject("location"));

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

//                                    for (int zone: order.getStore().getZonesAL()) {
//                                        if (address.getLocation().id == zone) {
//                                            Log.d("zoneIn", String.valueOf(zone));
//                                            address.setInZone(true);
//                                            break;
//                                        }
//                                    }

                                    if (address.getLocation().id == order.getStore().getZone()) {
                                        Log.d("zoneIn", String.valueOf(order.getStore().getZone()));
                                        address.setInZone(true);
                                    }
                                    addressList.add(address);
                                }

                            } catch (JSONException e) {
                                e.printStackTrace();
                            }

                            if (addressList.isEmpty()) {
                                noAddressesTV.setVisibility(View.VISIBLE);
                            }
                            else {
                                noAddressesTV.setVisibility(View.GONE);
                            }

                            Collections.sort(addressList, new Comparator<Address>() {
                                @Override
                                public int compare(Address a1, Address a2) {
                                    if (a1.isInZone() == a2.isInZone())
                                        return 0;
                                    else if (a1.isInZone())
                                        return -1;
                                    else
                                        return 1;

                                }
                            });

                            addressArrayAdapter.notifyDataSetChanged();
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
}