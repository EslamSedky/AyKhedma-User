package com.aykhedma.view.order;

import android.content.Context;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.util.Log;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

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
import com.aykhedma.model.Order;
import com.aykhedma.model.Product;
import com.aykhedma.model.Store;
import com.aykhedma.view.custom.BaseActivity;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class MyOrdersActivity extends BaseActivity {


    RecyclerView ordersRV;
    OrdersRVAdapter ordersRVAdapter;
    ProgressBar indicatorPB;
    TextView noOrdersTV;

    ArrayList<Order> orders = new ArrayList<>();

    SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
    SimpleDateFormat minimizedDateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(LocaleHelper.onAttach(base));
    }

    @Override
    protected int getLayoutResourceId() {
        return R.layout.activity_my_orders;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        noOrdersTV = findViewById(R.id.noOrdersTV);
        indicatorPB = findViewById(R.id.indicatorPB);
        ordersRV = findViewById(R.id.orderRecycleView);

        toolbarTV.setText(R.string.my_orders);

        mainBtn.setTextColor(getResources().getColor(R.color.colorAppDark));
        basketBtn.setTextColor(getResources().getColor(R.color.colorAppDark));
        ticketsBtn.setTextColor(getResources().getColor(R.color.colorAppDark));
        settingsBtn.setTextColor(getResources().getColor(R.color.colorAppDark));
        favouriteBtn.setTextColor(getResources().getColor(R.color.colorAppDark));
        ordersBtn.setTextColor(getResources().getColor(R.color.colorAppGreen));
        logoutBtn.setTextColor(getResources().getColor(R.color.colorAppDark));

        ordersRV.setLayoutManager(new LinearLayoutManager(this));
        ordersRV.setItemAnimator(new DefaultItemAnimator());
        ordersRVAdapter = new OrdersRVAdapter(this, R.layout.order_recycler_view, orders);
        ordersRV.setAdapter(ordersRVAdapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        getOrders();
    }

    private void getOrders() {

        String token = "Bearer " + PreferenceManager.getDefaultSharedPreferences(this).getString("token", "");

        indicatorPB.setVisibility(View.VISIBLE);

        ANRequest.GetRequestBuilder getRequestBuilder = AndroidNetworking.get(API.ORDERS);

        getRequestBuilder
                .addHeaders("Accept-Language", LocaleHelper.getPersistedLocale(this))
                .addHeaders("Accept", "application/json")
                .addHeaders("Auth", token)
                .build()
                .getAsJSONArray(new JSONArrayRequestListener() {
                    @Override
                    public void onResponse(JSONArray response) {

                        Log.d("ordersRes", response.toString());

                        if (response.length() > 0) {

                            orders.clear();

                            try {
                                for (int i = 0; i < response.length(); i++) {
                                    Order order = new Order();
                                    JSONObject orderObj = response.getJSONObject(i);

                                    order.setId(orderObj.getInt("id"));

                                    String dateStr = orderObj.getString("created_at");
                                    Date date = dateFormat.parse(dateStr);
                                    order.setDate(minimizedDateFormat.format(date));

                                    if (!orderObj.getString("expected_delivery_time").toString().equals("null")) {
                                        String deliveryDateStr = orderObj.getString("expected_delivery_time");
                                        order.setDeliveryDate(minimizedDateFormat.format(dateFormat.parse(deliveryDateStr)));
                                    }

                                    if (orderObj.has("total_price")
                                            && !orderObj.get("total_price").toString().equals("null")) {

                                        order.setTotalPrice(orderObj.getInt("total_price"));
                                    }

                                    if (orderObj.has("final_amount")
                                            && !orderObj.get("final_amount").toString().equals("null")) {

                                        order.setDiscount(order.getTotalPrice() - orderObj.getDouble("final_amount"));
                                    }

                                    if (orderObj.has("address") && !orderObj.get("address").toString().equals("null")) {

                                        JSONObject addressObj = orderObj.getJSONObject("address");
                                        Location location = parseLocation(addressObj.getJSONObject("location"));

                                        Address address = new Address();

                                        address.setId(addressObj.getInt("id"));
                                        if (!addressObj.get("apartment").toString().equals("null"))
                                            address.setApartment(addressObj.getString("apartment"));

                                        if (!addressObj.get("floor").toString().equals("null"))
                                            address.setFloor(addressObj.getInt("floor"));

                                        if (!addressObj.get("building").toString().equals("null"))
                                            address.setBuilding(addressObj.getString("building"));

                                        if (!addressObj.get("street").toString().equals("null"))
                                            address.setStreet(addressObj.getString("street"));

                                        address.setLocation(location);

                                        order.setAddress(address);
                                    }

                                    if (orderObj.has("branch") && !orderObj.get("branch").toString().equals("null")) {

                                        JSONObject storeObj = orderObj.getJSONObject("branch");

                                        Store store = new Store();
                                        store.setId(storeObj.getInt("id"));
                                        store.setVendor(storeObj.getInt("vendor_id"));
                                        store.setType(storeObj.getInt("type"));
                                        store.setName(storeObj.getString("name"));
                                        store.setAddress(storeObj.getString("address"));

                                        if (storeObj.has("lat") && !storeObj.get("lat").toString().equals("null")) {
                                            store.setLat(storeObj.getDouble("lat"));
                                        }
                                        if (storeObj.has("lng") && !storeObj.get("lng").toString().equals("null")) {
                                            store.setLng(storeObj.getDouble("lng"));
                                        }
                                        if (storeObj.has("delivery_sla") && !storeObj.get("delivery_sla").toString().equals("null")) {
                                            store.setDeliveryTime((float) storeObj.getDouble("delivery_sla"));
                                        }
                                        if (storeObj.has("delivery_fee") && !storeObj.get("delivery_fee").toString().equals("null")) {
                                            store.setDeliveryFees(storeObj.getInt("delivery_fee"));
                                        }

                                        order.setStore(store);
                                    }

                                    if (orderObj.has("products")) {
                                        JSONArray productsArr = orderObj.getJSONArray("products");

                                        for (int j = 0; j < productsArr.length(); j++) {
                                            Product product = parseProduct(productsArr.getJSONObject(j));
                                            product.setStore(order.getStore());
                                            order.getProducts().add(product);
                                        }
                                    }

                                    order.setStatusCode(orderObj.getInt("status"));
                                    order.setStatus(orderObj.getString("status_label"));

                                    if (orderObj.getInt("status") == 2)
                                        order.setStatus(getString(R.string.under_delivery));

                                    orders.add(order);
                                }
                            } catch (JSONException e) {
                                e.printStackTrace();
                            } catch (ParseException e) {
                                e.printStackTrace();
                            }

                            if (orders.isEmpty())
                                noOrdersTV.setVisibility(View.VISIBLE);
                            else
                                noOrdersTV.setVisibility(View.GONE);

                            ordersRVAdapter.notifyDataSetChanged();
                        }

                        indicatorPB.setVisibility(View.GONE);

                    }

                    @Override
                    public void onError(ANError anError) {

                        indicatorPB.setVisibility(View.GONE);
                    }
                });

    }

    private Product parseProduct(JSONObject productObj) throws JSONException {

        Product product = new Product();


        product.setId(productObj.getInt("id"));
        product.setBranch(productObj.getInt("branch_id"));

        if (!productObj.get("product").toString().equals("null")) {
            if (!productObj.getJSONObject("product").get("name").toString().equals("null"))
                product.setName(productObj.getJSONObject("product").getString("name"));

            product.setDescription(productObj.getJSONObject("product").getString("description"));

            if (productObj.getJSONObject("product").has("images")) {

                JSONArray imagesArr = productObj.getJSONObject("product").getJSONArray("images");
                ArrayList<String> images = new ArrayList<>();

                for (int j = 0; j < imagesArr.length(); j++)
                    images.add(imagesArr.getJSONObject(j).getString("image"));

                product.setImages(images);

                if (!product.getImages().isEmpty())
                    product.setImg(product.getImages().get(0));
            }
        }

        product.setQuantity(productObj.getJSONObject("pivot").getInt("quantity"));
        product.setPrice(productObj.getInt("price"));

        if (productObj.has("discount") && !productObj.get("discount").toString().equals("null"))
            product.setDiscount(productObj.getInt("discount"));

        if (productObj.has("discount_till") && !productObj.get("discount_till").toString().equals("null")) {

            String discountTill = productObj.getString("discount_till");
            try {
                product.setDiscountTime(dateFormat.parse(discountTill).getTime());
            } catch (ParseException e) {
                e.printStackTrace();
            }
        }

        return product;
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
}