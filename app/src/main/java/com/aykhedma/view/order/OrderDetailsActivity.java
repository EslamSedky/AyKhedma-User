package com.aykhedma.view.order;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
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
import android.widget.TextView;
import android.widget.Toast;

import com.androidnetworking.AndroidNetworking;
import com.androidnetworking.common.ANRequest;
import com.androidnetworking.common.Priority;
import com.androidnetworking.error.ANError;
import com.androidnetworking.interfaces.JSONObjectRequestListener;
import com.aykhedma.helper.LocaleHelper;
import com.aykhedma.model.Address;
import com.aykhedma.model.Order;
import com.aykhedma.api.API;
import com.aykhedma.R;
import com.aykhedma.helper.Utils;
import com.aykhedma.model.Product;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class OrderDetailsActivity extends AppCompatActivity {

    RecyclerView productsRV;
    OrderProductsRVAdapter orderProductsRVAdapter;
    TextView orderDateTV, deliveryDateTV, addressTV, paymentMethodTV, priceTV, deliveryFeesTV, totalPriceTV, discountLblTV, discountTV;
    ImageButton backImageButton;
    Button requestBtn;

    ProgressBar indicatorPB;

    SharedPreferences prefs;

    Order order;


    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(LocaleHelper.onAttach(base));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_details);

        if (getIntent().hasExtra("order")) {
            order = getIntent().getParcelableExtra("order");
        }
        else {
            Utils.showToast(getBaseContext(), getString(R.string.something_wrong));
            finish();
        }

        orderDateTV = findViewById(R.id.orderDateTV);
        deliveryDateTV = findViewById(R.id.deliveryDateTV);
        addressTV = findViewById(R.id.addressTV);
        paymentMethodTV = findViewById(R.id.paymentMethodTV);
        priceTV = findViewById(R.id.priceTV);
        deliveryFeesTV = findViewById(R.id.deliveryFeesTV);
        totalPriceTV = findViewById(R.id.totalPriceTV);
        discountLblTV = findViewById(R.id.discountLblTV);
        discountTV = findViewById(R.id.discountTV);
        backImageButton = findViewById(R.id.backIV);
        requestBtn = findViewById(R.id.requestBtn);

        productsRV = findViewById(R.id.productsRV);

        indicatorPB = findViewById(R.id.indicatorPB);

        prefs = PreferenceManager.getDefaultSharedPreferences(this);

        bindData();

        orderProductsRVAdapter = new OrderProductsRVAdapter(R.layout.order_details_recycler_view, order.getProducts());
        productsRV.setLayoutManager(new LinearLayoutManager(this));
        productsRV.setItemAnimator(new DefaultItemAnimator());
        productsRV.setAdapter(orderProductsRVAdapter);

        backImageButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });

        requestBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                if (order.getStatusCode() == 1) {
                    cancelOrder();
                }
                else {
//                    placeOrder();
                }
            }
        });

    }

    private void bindData() {

        orderDateTV.setText(order.getDate());
        deliveryDateTV.setText(order.getDeliveryDate());
        Address address = order.getAddress();
        addressTV.setText(getString(R.string.address_details, address.getApartment(), String.valueOf(address.getFloor()), address.getBuilding(), address.getStreet(), address.getLocation().name));
        double totalPrice = 0;
        for (Product product: order.getProducts()) {
            totalPrice += product.getPrice() * product.getQuantity();
        }
        order.getStore().setDeliveryFees((float) (order.getTotalPrice() - totalPrice));
        priceTV.setText(String.format(Locale.getDefault(),
                "%.2f %s",
                totalPrice,
                getResources().getString(R.string.egp)));
        discountTV.setText(String.format(Locale.getDefault(),
                "%.2f %s",
                - order.getDiscount(),
                getResources().getString(R.string.egp)));
        deliveryFeesTV.setText(String.format(Locale.getDefault(),
                "%.2f %s",
                order.getStore().getDeliveryFees(),
                getResources().getString(R.string.egp)));
        totalPriceTV.setText(String.format(Locale.getDefault(),
                "%.2f %s",
                order.getTotalPrice() - order.getDiscount(),
                getResources().getString(R.string.egp)));

        if (order.getDiscount() > 0) {
            discountTV.setVisibility(View.VISIBLE);
            discountLblTV.setVisibility(View.VISIBLE);
        }
        else {
            discountTV.setVisibility(View.GONE);
            discountLblTV.setVisibility(View.GONE);
        }
        if (order.getStatusCode() == 1) {
            requestBtn.setText(getResources().getString(R.string.cancel_order));
        }
        else {
            requestBtn.setVisibility(View.GONE);
        }
    }

    private void cancelOrder() {

        String token = "Bearer " + prefs.getString("token", "");

        indicatorPB.setVisibility(View.VISIBLE);

        ANRequest.DeleteRequestBuilder requestBuilder = AndroidNetworking.delete(API.ORDER_CANCEL + order.getId());

        requestBuilder
                .addHeaders("Accept-Language", LocaleHelper.getPersistedLocale(this))
                .addHeaders("Accept", "application/json")
                .addHeaders("Auth", token)
                .build()
                .getAsJSONObject(new JSONObjectRequestListener() {
                    @Override
                    public void onResponse(JSONObject response) {

                        Log.d("res", response.toString());

                        indicatorPB.setVisibility(View.GONE);
                        try {
                            Utils.showToast(getBaseContext(), response.getString("result"));
                            finish();
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }

                    }

                    @Override
                    public void onError(ANError anError) {

                        indicatorPB.setVisibility(View.GONE);
                    }
                });
    }

    private void placeOrder() {

        if (order.getProducts() == null) {
            Utils.showToast(getBaseContext(), getString(R.string.something_wrong));
            return;
        }

        if (!Utils.isNetworkConnected(this)){
            Utils.showToast(getBaseContext(), getString(R.string.internet_error));
            return;
        }

        Map<String, String> body = new HashMap<>();

        body.put("address_id", String.valueOf(order.getAddress().id));

        for (int i = 0; i < order.getProducts().size(); i++){
            body.put("products[" + i + "][id]", String.valueOf(order.getProducts().get(i).getId()));
            body.put("products[" + i + "][quantity]", String.valueOf(order.getProducts().get(i).getQuantity()));
        }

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

                            Intent intent = new Intent(getBaseContext(), OrderStatusDoneActivity.class);
                            startActivity(intent);
                        }
                    }

                    @Override
                    public void onError(ANError anError) {

                        Log.d("loginErr", anError.getErrorBody());
                        String err = getString(R.string.something_wrong);

                        Intent intent = new Intent(getBaseContext(), OrderStatusErrorActivity.class);
                        startActivity(intent);

                        indicatorPB.setVisibility(View.GONE);
                    }
                });

    }

}