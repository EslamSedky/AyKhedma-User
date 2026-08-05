package com.aykhedma.view.order;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.androidnetworking.AndroidNetworking;
import com.androidnetworking.common.ANRequest;
import com.androidnetworking.error.ANError;
import com.androidnetworking.interfaces.OkHttpResponseAndJSONObjectRequestListener;
import com.aykhedma.R;
import com.aykhedma.api.API;
import com.aykhedma.helper.AppProvider;
import com.aykhedma.helper.LocaleHelper;
import com.aykhedma.helper.Utils;
import com.aykhedma.model.Day;
import com.aykhedma.model.Order;
import com.aykhedma.model.ShipmentSlot;
import com.aykhedma.view.addresses.PaymentAddressActivity;
import com.aykhedma.view.home.HomeActivity;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.ParseException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.LinkedHashSet;

import okhttp3.Response;

public class PaymentDateActivity extends AppCompatActivity implements View.OnClickListener {

    TextView slotsUnavailableTV, timeNoteTV;
    private ImageButton backImageButton;
    private Button nowRadioButton, laterRadioButton, buttonChecked, continueButton;
    private RelativeLayout favouriteRelativeLayout;
    RecyclerView shipmentSlotsRV, daysFilterRV;
    private ShipmentSlotsRVAdapter shipmentSlotsRVAdapter;
    private SlotsDaysRVAdapter slotsDaysRVAdapter;

    Order order;

    ArrayList<ShipmentSlot> shipmentSlots = new ArrayList<>();
    ArrayList<ShipmentSlot> filteredShipmentSlots = new ArrayList<>();
    ArrayList<Day> dayArrayList = new ArrayList<>();

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(LocaleHelper.onAttach(base));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment_date);

        if (getIntent().hasExtra("order")) {
            Log.d("order", "Yes Has Extra");
            order = getIntent().getParcelableExtra("order");
        }

        if (order == null || order.getStore() == null) {
            finish();
            return;
        }

        backImageButton = findViewById(R.id.backImageButton);
        backImageButton.setOnClickListener(this);

        nowRadioButton = findViewById(R.id.nowRadioButton);
        nowRadioButton.setOnClickListener(this);

        laterRadioButton = findViewById(R.id.laterRadioButton);
        laterRadioButton.setOnClickListener(this);

        buttonChecked = findViewById(R.id.buttonChecked);
        buttonChecked.setOnClickListener(this);

        continueButton = findViewById(R.id.continueButton);
        continueButton.setOnClickListener(this);

        favouriteRelativeLayout = findViewById(R.id.favouriteRelativeLayout);
        favouriteRelativeLayout.setVisibility(View.GONE);

        shipmentSlotsRV = findViewById(R.id.timeSlotsRV);
        slotsUnavailableTV = findViewById(R.id.slotsUnavailableTV);
        timeNoteTV = findViewById(R.id.timeNoteTV);
        daysFilterRV = findViewById(R.id.dayFilterRV);

        if (order.getStore().getDeliveryTime() != 0) {
            String timeStr = getResources().getString(R.string.delivery_time_within) + " " + order.getStore().getDeliveryTime() + " " + getResources().getString(R.string.delivery_time2);
            nowRadioButton.setText(timeStr);
        }

        // Big Supplier
        if (order.getStore().getType() == 2) {

            shipmentSlotsRV.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false));
            shipmentSlotsRVAdapter = new ShipmentSlotsRVAdapter(this, filteredShipmentSlots);
            shipmentSlotsRV.setAdapter(shipmentSlotsRVAdapter);

            daysFilterRV.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
            slotsDaysRVAdapter = new SlotsDaysRVAdapter(this, dayArrayList, new SlotsDaysRVAdapter.OnItemClickListener() {
                @Override
                public void onClick(int position) {
                    try {

                        filterShipments(dayArrayList.get(position));
                        shipmentSlotsRVAdapter.notifyDataSetChanged();
                        slotsDaysRVAdapter.notifyDataSetChanged();

                    } catch (ParseException e) {
                        e.printStackTrace();
                    }
                }
            });
            daysFilterRV.setAdapter(slotsDaysRVAdapter);

            nowRadioButton.setVisibility(View.GONE);

            getShipmentTime();
        } else {
            Date currentDate = new Date();
            String currentDateStr = Utils.timeFormat.format(currentDate);

            try {
                if (currentDateStr != null) {
                    currentDate = Utils.timeFormat.parse(currentDateStr);
                }

                String startHours = order.getStore().getStartHours();
                String endHours = order.getStore().getEndHours();

                if (startHours != null && endHours != null) {
                    Date storeStartDate = Utils.timeFormat.parse(startHours);
                    Date storeEndDate = Utils.timeFormat.parse(endHours);

                    if (currentDate.after(storeStartDate) && currentDate.before(storeEndDate)) {
                        timeNoteTV.setVisibility(View.GONE);
                    } else {
                        timeNoteTV.setVisibility(View.VISIBLE);
                        nowRadioButton.setText(R.string.delivery_time_within_next);
                    }
                } else {
                    timeNoteTV.setVisibility(View.GONE);
                }
            } catch (ParseException e) {
                e.printStackTrace();
            }
        }
    }

    private void getShipmentTime() {

        String token = "Bearer " + PreferenceManager.getDefaultSharedPreferences(this).getString("token", "");

        ANRequest.GetRequestBuilder getRequestBuilder = AndroidNetworking.get(API.SHIPPING_TIMES);

        getRequestBuilder
                .addHeaders("Accept-Language", LocaleHelper.getPersistedLocale(this))
                .addHeaders("Accept", "application/json")
                .addHeaders("Auth", token)
                .addQueryParameter("user_address", String.valueOf(order.getStore().getZone()))
                .addQueryParameter("load", String.valueOf(order.getLoad()))
                .addQueryParameter("branch_id", String.valueOf(order.getStore().getBranch()))
                .build()
                .getAsOkHttpResponseAndJSONObject(new OkHttpResponseAndJSONObjectRequestListener() {
                    @Override
                    public void onResponse(Response okHttpResponse, JSONObject response) {

                        Log.d("shipmentRes", response.toString());

                        shipmentSlots.clear();

                        try {
                            if (response.has("success") && response.getBoolean("success")) {

                                JSONArray shipmentsArr = response.getJSONArray("result");

                                for (int i = 0; i < shipmentsArr.length(); i++) {

                                    JSONObject jsonObject = shipmentsArr.getJSONObject(i);

                                    ShipmentSlot shipmentSlot = new ShipmentSlot();
                                    shipmentSlot.setId(jsonObject.getInt("id"));
                                    shipmentSlot.setTitle(jsonObject.getString("title"));
                                    shipmentSlot.setFromTime(jsonObject.getString("from_time"));
                                    shipmentSlot.setToTime(jsonObject.getString("to_time"));
                                    shipmentSlot.setCapacity(jsonObject.getInt("capacity"));
                                    shipmentSlot.setLoad(jsonObject.getInt("load"));
                                    shipmentSlot.setAddress(jsonObject.get("one_address").toString());
                                    if (jsonObject.has("one_delivery_address_id") && !jsonObject.get("one_delivery_address_id").toString().equals("null"))
                                        shipmentSlot.setAddressId(jsonObject.getInt("one_delivery_address_id"));

                                    shipmentSlots.add(shipmentSlot);

                                    try {

                                        Date date = Utils.dateFormat.parse(shipmentSlot.getFromTime());
                                        Utils.calendar.setTime(date);
                                        dayArrayList.add(new Day(Utils.calendar.get(Calendar.DAY_OF_WEEK),
                                                Utils.dayOfWeekFormat.format(date)));

                                    } catch (ParseException e) {
                                        e.printStackTrace();
                                    }
                                }

                                dayArrayList = new ArrayList<>(new LinkedHashSet<>(dayArrayList));
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }

                        if (shipmentSlots.isEmpty())
                            slotsUnavailableTV.setVisibility(View.VISIBLE);
                        else
                            slotsUnavailableTV.setVisibility(View.GONE);

                        shipmentSlotsRVAdapter.setShipmentSlots(shipmentSlots);
                        shipmentSlotsRVAdapter.notifyDataSetChanged();
                        slotsDaysRVAdapter.notifyDataSetChanged();
                    }

                    @Override
                    public void onError(ANError anError) {

                        Log.d("shippingErr", anError.getErrorBody());
                    }
                });

    }

    private void filterShipments(Day day) throws ParseException {

        filteredShipmentSlots = new ArrayList<>();

        for (ShipmentSlot shipmentSlot : shipmentSlots) {

            Log.d("slotz1", day.getName());
            Log.d("slotz2", shipmentSlot.getFromTime());

            Date date = Utils.dateFormat.parse(shipmentSlot.getFromTime());
            if (Utils.dayOfWeekFormat.format(date).equals(day.getName())) {
                Log.d("slotz3", date.toString());
                Log.d("slotz4", day.getName());
                filteredShipmentSlots.add(shipmentSlot);
            }
        }

        shipmentSlotsRVAdapter.setShipmentSlots(filteredShipmentSlots);
    }

    @Override
    public void onClick(View v) {

        Intent intent;

        if (v == backImageButton) {
            intent = new Intent(this, HomeActivity.class);
            intent.putExtra(AppProvider.fragment_key, AppProvider.myCartFragment);
            startActivity(intent);
        } else if (v == nowRadioButton) {

            favouriteRelativeLayout.setVisibility(View.GONE);

            nowRadioButton.setCompoundDrawablesRelativeWithIntrinsicBounds(getResources().getDrawable(R.drawable.ic_picked_green),
                    null, null, null);
            nowRadioButton.setBackground(getResources().getDrawable(R.drawable.view_shape_green));
            nowRadioButton.setTextColor(getResources().getColor(R.color.colorAppGreen));


            laterRadioButton.setCompoundDrawablesRelativeWithIntrinsicBounds(getResources().getDrawable(R.drawable.ic_unpicked_dim),
                    null, null, null);
            laterRadioButton.setBackground(getResources().getDrawable(R.drawable.view_shape_grey));
            laterRadioButton.setTextColor(getResources().getColor(R.color.colorAppGrey));
            nowRadioButton.setText(getResources().getString(R.string.the_earliest_delivery_date));

        } else if (v == laterRadioButton) {

            favouriteRelativeLayout.setVisibility(View.VISIBLE);

            laterRadioButton.setCompoundDrawablesRelativeWithIntrinsicBounds(getResources().getDrawable(R.drawable.ic_picked_green),
                    null, null, null);
            laterRadioButton.setBackground(getResources().getDrawable(R.drawable.view_shape_green));
            laterRadioButton.setTextColor(getResources().getColor(R.color.colorAppGreen));

            nowRadioButton.setCompoundDrawablesRelativeWithIntrinsicBounds(getResources().getDrawable(R.drawable.ic_unpicked_dim),
                    null, null, null);
            nowRadioButton.setBackground(getResources().getDrawable(R.drawable.view_shape_grey));
            nowRadioButton.setTextColor(getResources().getColor(R.color.colorAppGrey));
            nowRadioButton.setText(getResources().getString(R.string.the_earliest_delivery_date_2));

        } else if (v == buttonChecked) {

            PaymentDateCheckBottomDialogFragment paymentDateCheckBottomDialogFragment =
                    PaymentDateCheckBottomDialogFragment.newInstance();
            paymentDateCheckBottomDialogFragment.show(getSupportFragmentManager(),
                    "dialog_fragment");

        } else if (v == continueButton) {
            intent = new Intent(this, PaymentAddressActivity.class);

            if (order.getStore().getType() == 2 && shipmentSlotsRVAdapter.getSelected() == -1) {
                Utils.showToast(getBaseContext(), getString(R.string.shipment_slot_unselect));
                return;
            } else if (order.getStore().getType() == 2)
                order.setShipmentSlot(shipmentSlots.get(shipmentSlotsRVAdapter.getSelected()));

            intent.putExtra("order", order);
            startActivity(intent);

        }
    }
}