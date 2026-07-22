package com.aykhedma.view.order;

import android.content.Context;
import android.content.Intent;
import android.preference.PreferenceManager;
import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ProgressBar;

import com.androidnetworking.AndroidNetworking;
import com.androidnetworking.common.ANRequest;
import com.androidnetworking.common.Priority;
import com.androidnetworking.error.ANError;
import com.androidnetworking.interfaces.JSONObjectRequestListener;
import com.aykhedma.helper.LocaleHelper;
import com.aykhedma.model.Order;
import com.aykhedma.model.Payment;
import com.aykhedma.model.Product;
import com.aykhedma.R;
import com.aykhedma.api.API;
import com.aykhedma.helper.Utils;
import com.aykhedma.view.cards.MyCardsAddNewActivity;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import io.realm.Realm;
import io.realm.RealmResults;

public class PaymentTypeActivity extends AppCompatActivity implements View.OnClickListener {

    private ImageButton backImageButton;
    private Button handRadioButton, onlineRadioButton, addPaymentButton, sellButton;
    private RecyclerView paymentRecyclerView;
    private ProgressBar indicatorPB;

    Realm realm = Realm.getDefaultInstance();

    Order order;

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(LocaleHelper.onAttach(base));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment_type);

        if (getIntent().hasExtra("order"))
            order = getIntent().getParcelableExtra("order");

        backImageButton = findViewById(R.id.backImageButton);
        backImageButton.setOnClickListener(this);

        handRadioButton = findViewById(R.id.handRadioButton);
        handRadioButton.setOnClickListener(this);

        onlineRadioButton = findViewById(R.id.onlineRadioButton);
        onlineRadioButton.setOnClickListener(this);

        addPaymentButton = findViewById(R.id.addDayButton);
        addPaymentButton.setOnClickListener(this);

        sellButton = findViewById(R.id.sellButton);
        sellButton.setOnClickListener(this);

        indicatorPB = findViewById(R.id.indicatorPB);

        paymentRecyclerView = findViewById(R.id.paymentRecycleView);

    }

    @Override
    public void onClick(View v) {

        Intent intent;

        if (v == backImageButton) {
            finish();
        }
        else if (v == handRadioButton) {
            handRadioButton.setCompoundDrawablesRelativeWithIntrinsicBounds(getResources().getDrawable(R.drawable.ic_picked_green),
                    null, null, null);
            handRadioButton.setBackground(getResources().getDrawable(R.drawable.view_shape_green));
            handRadioButton.setTextColor(getResources().getColor(R.color.colorAppGreen));


            onlineRadioButton.setCompoundDrawablesRelativeWithIntrinsicBounds(getResources().getDrawable(R.drawable.ic_unpicked_dim),
                    null, null, null);
            onlineRadioButton.setBackground(getResources().getDrawable(R.drawable.view_shape_grey));
            onlineRadioButton.setTextColor(getResources().getColor(R.color.colorAppGrey));

            paymentRecyclerView.setVisibility(View.GONE);

        }
        else if (v == onlineRadioButton) {

            onlineRadioButton.setCompoundDrawablesRelativeWithIntrinsicBounds(getResources().getDrawable(R.drawable.ic_picked_green),
                    null, null, null);
            onlineRadioButton.setBackground(getResources().getDrawable(R.drawable.view_shape_green));
            onlineRadioButton.setTextColor(getResources().getColor(R.color.colorAppGreen));

            handRadioButton.setCompoundDrawablesRelativeWithIntrinsicBounds(getResources().getDrawable(R.drawable.ic_unpicked_dim),
                    null, null, null);
            handRadioButton.setBackground(getResources().getDrawable(R.drawable.view_shape_grey));
            handRadioButton.setTextColor(getResources().getColor(R.color.colorAppGrey));

            paymentRecyclerView.setVisibility(View.VISIBLE);

            ArrayList<Payment> paymentList = new ArrayList<>();

            PaymentRecyclerViewAdapter paymentArrayAdapter = new PaymentRecyclerViewAdapter(R.layout.payment_radio_button, paymentList);
            paymentRecyclerView.setLayoutManager(new LinearLayoutManager(this));
            paymentRecyclerView.setItemAnimator(new DefaultItemAnimator());
            paymentRecyclerView.setAdapter(paymentArrayAdapter);

        }
        else if (v == addPaymentButton) {
            intent = new Intent(this, MyCardsAddNewActivity.class);
            startActivity(intent);
        }
        else if (v == sellButton) {
            placeOrder();
        }
    }

    private void placeOrder() {

        RealmResults<Product> products = realm.where(Product.class).findAll();

        if (products == null) {
            Utils.showToast(getBaseContext(), getString(R.string.something_wrong));
            return;
        }

        if (!Utils.isNetworkConnected(this)){
            Utils.showToast(getBaseContext(), getString(R.string.internet_error));
            return;
        }

        Map<String, String> body = new HashMap<>();

        if (order.getShipmentSlot() == null || order.getShipmentSlot().getAddress().equals("null"))
            body.put("address_id", String.valueOf(order.getAddress().id));
        else
            body.put("address_id", String.valueOf(order.getShipmentSlot().getAddressId()));

        // TODO: payment type implementation
        body.put("payment_type", "1");

        if (order.getPromoCode() != null && !order.getPromoCode().isEmpty())
            body.put("code", order.getPromoCode());


        if (order.getPoints() != 0)
            body.put("points", String.valueOf(order.getPoints()));

        if (order.getStore().getType() == 2 && order.getShipmentSlot().getId() != 0)
            body.put("shipment_id", String.valueOf(order.getShipmentSlot().getId()));

        for (int i = 0; i < products.size(); i++){
            body.put("products[" + i + "][id]", String.valueOf(products.get(i).getId()));
            body.put("products[" + i + "][quantity]", String.valueOf(products.get(i).getQuantity()));
        }

        Log.d("boddyyy", body.toString());

        String token = "Bearer " + PreferenceManager.getDefaultSharedPreferences(this).getString("token", "");

        indicatorPB.setVisibility(View.VISIBLE);

        ANRequest.PostRequestBuilder postRequestBuilder = AndroidNetworking.post(API.ORDERS);

        postRequestBuilder
                .addHeaders("Accept", "application/json")
                .addHeaders("Auth", token)
                .addBodyParameter(body)
                .setPriority(Priority.HIGH)
                .build()
                .getAsJSONObject(new JSONObjectRequestListener() {
                    @Override
                    public void onResponse(JSONObject response) {

                        Log.d("res", response.toString());

                        indicatorPB.setVisibility(View.GONE);

                        if (response.has("id")) {

                            realm.beginTransaction();
                            realm.deleteAll();
                            realm.commitTransaction();

                            try {
                                order.setId(response.getInt("id"));
                                if (order.getStore().getType() == 2)
                                    order.setShipmentId(Integer.parseInt(response.get("shipment_id").toString()));
                                order.setDeliveryDate(response.getString("expected_delivery_time"));
                            } catch (JSONException e) {
                                e.printStackTrace();
                            }

                            Intent intent = new Intent(getBaseContext(), OrderStatusDoneActivity.class);
                            intent.putExtra("order", order);
                            startActivity(intent);
                            finish();
                        }
                    }

                    @Override
                    public void onError(ANError anError) {

                        Log.d("Err", anError.getErrorBody());
                        String err = getString(R.string.something_wrong);

                        Intent intent = new Intent(getBaseContext(), OrderStatusErrorActivity.class);
                        startActivity(intent);

                        indicatorPB.setVisibility(View.GONE);
                    }
                });

    }
}