package com.aykhedma.view.order;


import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.preference.PreferenceManager;
import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.core.view.GravityCompat;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.appcompat.widget.Toolbar;
import android.util.Log;
import android.view.Gravity;
import android.view.MenuItem;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.CheckedTextView;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.Spinner;
import android.widget.TextView;

import com.androidnetworking.AndroidNetworking;
import com.androidnetworking.common.ANRequest;
import com.androidnetworking.error.ANError;
import com.androidnetworking.interfaces.OkHttpResponseAndJSONObjectRequestListener;
import com.androidnetworking.interfaces.OkHttpResponseListener;
import com.aykhedma.R;
import com.aykhedma.helper.LocaleHelper;
import com.aykhedma.helper.Utils;
import com.aykhedma.model.Order;
import com.aykhedma.model.Product;
import com.aykhedma.model.Settings;
import com.aykhedma.model.Store;
import com.aykhedma.view.addresses.PaymentAddressActivity;
import com.aykhedma.view.custom.BaseActivity;
import com.aykhedma.view.profile.SignInActivity;
import com.aykhedma.view.store.StoresActivity;
import com.aykhedma.api.API;
import com.aykhedma.helper.AppProvider;
import com.aykhedma.view.home.HomeActivity;
import com.google.android.material.navigation.NavigationView;
import com.squareup.picasso.Picasso;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Locale;

import io.realm.Realm;
import io.realm.RealmChangeListener;
import io.realm.RealmResults;
import okhttp3.Response;

/**
 * A simple {@link Fragment} subclass.
 */

public class CartActivity extends BaseActivity {

    private TextView priceTV, deliveryFeesTV, totalPriceTV;
    private CheckedTextView usePointsCTV;
    private Spinner pointsS;
    private Button paymentButton, addPromoBtn, clearAllBtn;

    private TextView discountLblTV, discountTV;
    ImageView userIV;
    private EditText promoCodeET;

    private RelativeLayout pointsRL;

    RecyclerView basketRV;
    BasketRVAdapter basketRVAdapter;

    Store store;


    Realm realm = Realm.getDefaultInstance();

    ArrayList<Product> itemList = new ArrayList<>();

    float price = 0, discount = 0;
    int points = 0, pointsUsed = 0;
    int load = 0;
    Settings pointsSettings;

    SharedPreferences prefs;


    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(LocaleHelper.onAttach(base));
    }

    @Override
    protected int getLayoutResourceId() {
        return R.layout.activity_cart;
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        prefs = PreferenceManager.getDefaultSharedPreferences(this);
        store = realm.where(Store.class).findFirst();

        priceTV = findViewById(R.id.priceTV);
        discountLblTV = findViewById(R.id.discountLblTV);
        discountTV = findViewById(R.id.discountTV);
        deliveryFeesTV = findViewById(R.id.deliveryFeesTV);
        totalPriceTV = findViewById(R.id.totalPriceTV);

        promoCodeET = findViewById(R.id.promoCodeET);

        usePointsCTV = findViewById(R.id.userPointsCTV);
        pointsRL = findViewById(R.id.pointsRL);
        pointsS = findViewById(R.id.pointsS);
        addPromoBtn = findViewById(R.id.addCodeBtn);
        clearAllBtn = findViewById(R.id.clearCartBtn);

        paymentButton = findViewById(R.id.paymentButton);

        toolbarTV.setText(R.string.basket);

        mainBtn.setTextColor(getResources().getColor(R.color.colorAppDark));
        basketBtn.setTextColor(getResources().getColor(R.color.colorAppGreen));
        ticketsBtn.setTextColor(getResources().getColor(R.color.colorAppDark));
        settingsBtn.setTextColor(getResources().getColor(R.color.colorAppDark));
        favouriteBtn.setTextColor(getResources().getColor(R.color.colorAppDark));
        ordersBtn.setTextColor(getResources().getColor(R.color.colorAppDark));
        logoutBtn.setTextColor(getResources().getColor(R.color.colorAppDark));

        paymentButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                proceedOrder();
            }
        });

        addPromoBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                if (promoCodeET.isEnabled())
                    checkPromoCode();
                else {
                    discount = 0;
                    updateOrderDetails();
                }
            }
        });

        clearAllBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                realm.beginTransaction();
                realm.deleteAll();
                realm.commitTransaction();
                itemList.clear();
                basketRVAdapter.notifyDataSetChanged();
                updateOrderDetails();
            }
        });

        usePointsCTV.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                if (usePointsCTV.isChecked()) {
                    usePointsCTV.setChecked(false);
                    usePointsCTV.setCompoundDrawablesRelativeWithIntrinsicBounds(R.drawable.ic_unchecked_dim, 0, 0, 0);
                    pointsRL.setVisibility(View.GONE);
                    pointsUsed = 0;
                }
                else {
                    if (pointsSettings == null) {
                        Utils.showToast(getBaseContext(), getString(R.string.something_wrong));
                        getSettings();
                        return;
                    }
                    if (points == 0 || points < pointsSettings.getMinPoints()) {
                        Utils.showToast(getBaseContext(), getString(R.string.dont_have_points));
                        return;
                    }


                    setupPointsSpinner();
                    usePointsCTV.setChecked(true);
                    usePointsCTV.setCompoundDrawablesRelativeWithIntrinsicBounds(R.drawable.ic_checked_green, 0, 0, 0);
                    pointsRL.setVisibility(View.VISIBLE);
                }
            }
        });

        basketRVAdapter = new BasketRVAdapter(getBaseContext(), R.layout.basket_recycler_view, itemList, new BasketRVAdapter.CartListener() {
            @Override
            public void onUpdate(Product product) {
                updateCart(product);
                getCartItems();
            }

            @Override
            public void onDelete(int position) {
                deleteFromCart(position);
                itemList.remove(position);
                basketRVAdapter.notifyDataSetChanged();
                getCartItems();
            }
        });

        basketRV = findViewById(R.id.basketRecycleView);
        basketRV.setLayoutManager(new LinearLayoutManager(getBaseContext()));
        basketRV.setItemAnimator(new DefaultItemAnimator());
        basketRV.setAdapter(basketRVAdapter);

        getCartItems();
        getSettings();
        getUserPoints();

    }

    public void getCartItems() {

        RealmResults<Product> products = realm.where(Product.class).findAll();

        if (products.isEmpty()) {
            realm.executeTransaction(new Realm.Transaction() {
                @Override
                public void execute(Realm realm) {
                    realm.deleteAll();
                    updateOrderDetails();
                }
            });
            clearAllBtn.setEnabled(false);
            clearAllBtn.setAlpha((float) 0.5);
        }
        else {

            itemList = new ArrayList<>(realm.copyFromRealm(products));
            basketRVAdapter.setItemList(itemList);
            basketRVAdapter.setStore(store);
            updateOrderDetails();
            clearAllBtn.setEnabled(true);
            clearAllBtn.setAlpha(1);
        }
    }

    private void updateOrderDetails() {

        price = 0;
        load = 0;

        for (Product product : itemList) {
            price += (product.getPrice() - product.getDiscount()) * product.getQuantity();
            load += product.getQuantity() * product.getKilosPerUnit();

            Log.d("ProductUpdate", String.valueOf(price));
        }

        priceTV.setText(String.format(Locale.getDefault(), "%.2f", price));

        if (discount != 0) {
            discountTV.setVisibility(View.VISIBLE);
            discountLblTV.setVisibility(View.VISIBLE);
            addPromoBtn.setBackgroundResource(R.drawable.view_shape_red_all);
            addPromoBtn.setText(R.string.remove);
            promoCodeET.setEnabled(false);
        }
        else {
            discountTV.setVisibility(View.GONE);
            discountLblTV.setVisibility(View.GONE);
            addPromoBtn.setBackgroundResource(R.drawable.view_shape_green_all);
            addPromoBtn.setText(R.string.add);
            promoCodeET.setEnabled(true);
        }

        discountTV.setText(String.format(Locale.getDefault(), "%.2f", -discount));
        if (store != null && !itemList.isEmpty()) {
            deliveryFeesTV.setText(String.format(Locale.getDefault(), "%.2f", store.getDeliveryFees()));
            float totalPrice = price - discount + store.getDeliveryFees();
            totalPriceTV.setText(String.format(Locale.getDefault(), "%.2f %s", totalPrice, getString(R.string.egp)));
        }
        else {
            deliveryFeesTV.setText(String.format(Locale.getDefault(), "%.2f", 0.0f));
            float totalPrice = price - discount;
            totalPriceTV.setText(String.format(Locale.getDefault(), "%.2f %s", totalPrice, getString(R.string.egp)));
        }
        setupPointsSpinner();
    }

    // Realm
    private void updateCart(Product product) {

        realm.beginTransaction();
        realm.copyToRealmOrUpdate(product);
        realm.commitTransaction();
    }

    private void deleteFromCart(int position) {

        final Product product = realm.where(Product.class).equalTo("id", itemList.get(position).getId()).findFirst();

        realm.executeTransaction(new Realm.Transaction() {
            @Override
            public void execute(Realm realm) {

                if (product != null)
                    product.deleteFromRealm();
            }
        });
    }

    private void checkPromoCode() {

        String promoCode = promoCodeET.getText().toString().trim();
        float orderAmount = price;
        Utils.hideKeyboard(this, promoCodeET);

        if (promoCode.isEmpty()){
            Utils.showToast(this, getString(R.string.enter_promo_code));
            return;
        }

        if (price == 0) {
            Utils.showToast(this, getString(R.string.must_have_product));
            return;
        }

        String token = "Bearer " + PreferenceManager.getDefaultSharedPreferences(this).getString("token", "");

        ANRequest.GetRequestBuilder getRequestBuilder = AndroidNetworking.get(API.PROMO_CODE_VALIDATE);

        getRequestBuilder
                .addHeaders("Accept-Language", LocaleHelper.getPersistedLocale(this))
                .addHeaders("Content-Type", "application/json")
                .addHeaders("Accept", "application/json")
                .addHeaders("Auth", token)
                .addQueryParameter("code", promoCode)
                .addQueryParameter("amount", String.valueOf(orderAmount))
                .addQueryParameter("vendor_id", String.valueOf(store.getVendor()))
                .addQueryParameter("branch_id", String.valueOf(store.getBranch()))
                .addQueryParameter("activity_id", String.valueOf(store.getActivity()))
                .build()
                .getAsOkHttpResponse(new OkHttpResponseListener() {
                    @Override
                    public void onResponse(Response response) {

                        Log.d("promoRes", response.toString());

                        if (response.isSuccessful()) {

                            try {
                                JSONObject jsonObject = new JSONObject(response.body().string());

                                Log.d("promoRes", jsonObject.toString());

                                if (jsonObject.getBoolean("success") && !jsonObject.get("result").toString().equals("false")) {

                                    double result = jsonObject.getDouble("result");
                                    discount = price - (float) result;
                                    updateOrderDetails();
                                }
                                else {
                                    Utils.showToast(getBaseContext(), jsonObject.get("result").toString());
                                }

                            } catch (JSONException e) {
                                e.printStackTrace();
                            } catch (IOException e) {
                                e.printStackTrace();
                            }

                        }
                    }

                    @Override
                    public void onError(ANError anError) {

                        Log.d("promoErr", anError.getErrorDetail());
                        Utils.showToast(getBaseContext(), getString(R.string.something_wrong));
                    }
                });
    }

    private void getSettings() {

        String token = "Bearer " + PreferenceManager.getDefaultSharedPreferences(this).getString("token", "");

        ANRequest.GetRequestBuilder getRequestBuilder = AndroidNetworking.get(API.SETTINGS);

        getRequestBuilder
                .addHeaders("Accept-Language", LocaleHelper.getPersistedLocale(this))
                .addHeaders("Content-Type", "application/json")
                .addHeaders("Accept", "application/json")
                .addHeaders("Auth", token)
                .build()
                .getAsOkHttpResponseAndJSONObject(new OkHttpResponseAndJSONObjectRequestListener() {
                    @Override
                    public void onResponse(Response okHttpResponse, JSONObject response) {

                        Log.d("settingsResp", response.toString());

                        try {
                            if (response.has("status") && response.getBoolean("status")) {

                                JSONArray settingsArr = response.getJSONArray("result");
                                pointsSettings = new Settings();
                                pointsSettings.setPointsAquired(settingsArr.getJSONObject(0).getInt("value"));
                                pointsSettings.setPointsRedeem(settingsArr.getJSONObject(1).getInt("value"));
                                pointsSettings.setMinPoints(settingsArr.getJSONObject(2).getInt("value"));

                            }
                        }
                        catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }

                    @Override
                    public void onError(ANError anError) {
                        Log.d("settingsErr", anError.getErrorDetail());
                    }
                });
    }

    private void getUserPoints() {

        String token = "Bearer " + PreferenceManager.getDefaultSharedPreferences(this).getString("token", "");

        ANRequest.GetRequestBuilder getRequestBuilder = AndroidNetworking.get(API.POINTS);

        getRequestBuilder
                .addHeaders("Accept-Language", LocaleHelper.getPersistedLocale(this))
                .addHeaders("Content-Type", "application/json")
                .addHeaders("Accept", "application/json")
                .addHeaders("Auth", token)
                .build()
                .getAsOkHttpResponse(new OkHttpResponseListener() {
                    @Override
                    public void onResponse(Response response) {

                        Log.d("pointsRes", response.toString());

                        if (response.isSuccessful()) {

                            try {
                                JSONObject jsonObject = new JSONObject(response.body().string());
                                if (jsonObject.has("result"))
                                    points = jsonObject.getInt("result");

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
                    }
                });
    }

    private void setupPointsSpinner() {

        if (pointsSettings == null)
            return;

        final ArrayList<Integer> pointsToRedeem = new ArrayList<>();

        int factor = 1;
        while (true) {

            int discount = pointsSettings.getMinPoints() * factor;

            if (discount <= points
                    && (float) discount / pointsSettings.getPointsRedeem() <= price)
                pointsToRedeem.add(pointsSettings.getMinPoints() * factor);
            else
                break;

            factor++;
        }


        final PointsAdapter pointsAdapter = new PointsAdapter(getBaseContext(),
                android.R.layout.simple_spinner_dropdown_item,
                pointsToRedeem, pointsSettings);

        pointsS.setAdapter(pointsAdapter);

        pointsS.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {

            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view,
                                       int position, long id) {

                pointsUsed = pointsToRedeem.get(position);
            }
            @Override
            public void onNothingSelected(AdapterView<?> adapter) {  }
        });

    }

    private void proceedOrder() {
        Intent intent = null;
        if (!prefs.getBoolean("login", false)) {
            intent = new Intent(getBaseContext(), SignInActivity.class);
            intent.putExtra("source", "cart");
        }
        else if (price < store.getMinAmount()) {
            Utils.showToast(this, getString(R.string.min_order_amount, store.getMinAmount()));
            return;
        }
        else {
            intent = new Intent(getBaseContext(), PaymentDateActivity.class);
            Order order = new Order();

            if (pointsUsed != 0)
                order.setPoints(pointsUsed);
            if (discount != 0)
                order.setPromoCode(promoCodeET.getText().toString().trim());
            if (itemList != null && !itemList.isEmpty())
                order.setProducts(itemList);

            if (store == null) {
                Utils.showToast(this, getString(R.string.something_wrong));
                return;
            }
            order.setStore(store);
            order.setLoad(load);

            intent.putExtra("order", order);
        }
        startActivity(intent);
    }
}