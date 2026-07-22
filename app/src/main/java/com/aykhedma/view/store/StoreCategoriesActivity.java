package com.aykhedma.view.store;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;

import com.androidnetworking.AndroidNetworking;
import com.androidnetworking.common.ANRequest;
import com.androidnetworking.error.ANError;
import com.androidnetworking.interfaces.JSONArrayRequestListener;
import com.aykhedma.api.API;
import com.aykhedma.helper.LocaleHelper;
import com.aykhedma.model.Category;
import com.aykhedma.model.Product;
import com.aykhedma.model.Store;
import com.aykhedma.view.custom.Fab;
import com.aykhedma.view.custom.FilterBottomDialogFragment;
import com.aykhedma.view.custom.StoreSpinnerAdapter;
import com.aykhedma.R;
import com.aykhedma.helper.Utils;
import com.aykhedma.view.order.CartActivity;
import com.gordonwong.materialsheetfab.MaterialSheetFab;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Locale;

import io.realm.Realm;
import io.realm.RealmResults;

public class StoreCategoriesActivity extends AppCompatActivity implements View.OnClickListener {


    ConstraintLayout cartCL;
    TextView cartCountTV;
    Spinner storesS;
    RecyclerView categoriesRV;
    private TextView deliveryTimeTV, evaluationTV, noCategoriesTV, storeNameTV;
    private ImageButton backImageButton, filterImageButton;
    EditText searchET;
    ProgressBar indicatorPB;
    private MaterialSheetFab materialSheetFab;
    private FilterBottomDialogFragment filterBottomDialogFragment;

    private BroadcastReceiver localBroadcastReceiver;

    CategoryRecyclerViewAdapter categoryArrayAdapter;

    ArrayList<Store> storeArrayList = new ArrayList<>();
    ArrayList<Category> categoryArrayList = new ArrayList<>();

    View overlay;
    RecyclerView productsRV;
    ArrayList<Product> productArrayList = new ArrayList<>();
    ProductsRVAdapter productsRVAdapter;

    SharedPreferences prefs;
    SharedPreferences.Editor editor;

    Store store;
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
        setContentView(R.layout.activity_store_categories);

        if (getIntent().hasExtra("store"))
            store = getIntent().getParcelableExtra("store");

        if (store == null) {
            Utils.showToast(getBaseContext(), getString(R.string.something_wrong));
            finish();
        }

        searchET = findViewById(R.id.searchET);
        productsRV = findViewById(R.id.productsRV);
        overlay = findViewById(R.id.overlay);
        productsRV.setLayoutManager(new LinearLayoutManager(this, RecyclerView.VERTICAL, false));
        productsRVAdapter = new ProductsRVAdapter(this, R.layout.product_search_item, productArrayList);
        productsRV.setAdapter(productsRVAdapter);

        cartCL = findViewById(R.id.cartCL);
        cartCL.setOnClickListener(this);
        cartCountTV = findViewById(R.id.cartCountTV);

        localBroadcastReceiver = new LocalBroadcastReceiver();

        storeNameTV = findViewById(R.id.storeNameTV);
        storesS = findViewById(R.id.storesS);
        backImageButton = findViewById(R.id.backImageButton);
        indicatorPB = findViewById(R.id.indicatorPB);
        filterImageButton = findViewById(R.id.filterImageButton);
        categoriesRV = findViewById(R.id.categoriesRV);
        noCategoriesTV = findViewById(R.id.noCategoryTV);

        backImageButton.setOnClickListener(this);
        filterImageButton.setOnClickListener(this);

        storeNameTV.setText(store.getName());
        categoryArrayList = store.getCategories();
        setupCategories();
//        filterBottomDialogFragment = FilterBottomDialogFragment.newInstance();
//        filterBottomDialogFragment.setActivity(activity);


        searchET.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void afterTextChanged(Editable editable) {
                if (editable.toString().trim().isEmpty()) {
                    productArrayList.clear();
                    productsRVAdapter.notifyDataSetChanged();
                    overlay.setVisibility(View.GONE);
                    productsRV.setVisibility(View.GONE);
                    return;
                }
                overlay.setVisibility(View.VISIBLE);
                productsRV.setVisibility(View.VISIBLE);
                getProducts(editable.toString());
            }
        });
        prefs = PreferenceManager.getDefaultSharedPreferences(this);
        editor = prefs.edit();

//        if (prefs.getInt("zone", -1) == -1)
//            filterBottomDialogFragment.show(getSupportFragmentManager(),"dialog_fragment");
//        else {
//
//            zone = prefs.getInt("zone", -1);
//            getStores(filter);
//        }

//        setupFab();
//        materialSheetFab.showFab();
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

    @Override
    public void onClick(View v) {

        if (v == backImageButton) {
            finish();
        }
        else if (v == filterImageButton){

//            filterBottomDialogFragment = FilterBottomDialogFragment.newInstance();
//            filterBottomDialogFragment.setActivity(activity);
//            filterBottomDialogFragment.show(getSupportFragmentManager(), "dialog_fragment");
        }
        else if (v == deliveryTimeTV) {

            filter = "sla";
            materialSheetFab.hideSheet();
//            getStores(filter);

        } else if (v == evaluationTV) {

            filter = "rate";
            materialSheetFab.hideSheet();

//            getStores(filter);
        }
        else if (v == cartCL) {
            Intent intent = new Intent(getBaseContext(), CartActivity.class);
            startActivity(intent);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();

        LocalBroadcastManager.getInstance(this).registerReceiver(
                localBroadcastReceiver,
                new IntentFilter("locationAction"));

        getCartItems();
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

            Log.d("recievedBroadcast", "asfsfsdf");

            if (intent.getAction().equals("locationAction")) {

                zone = intent.getIntExtra("location", -1);
                Log.d("recievedZone", String.valueOf(zone));

                if (zone == -1) {
                    Utils.showToast(getBaseContext(), getString(R.string.something_wrong));
                    finish();
                    return;
                }
                editor.putInt("zone", zone).apply();

//                getStores(filter);
            }
        }
    }

    private void setupStores() {

        final StoreSpinnerAdapter storeSpinnerAdapter = new StoreSpinnerAdapter(this,
                android.R.layout.simple_spinner_dropdown_item,
                storeArrayList);

        storesS.setAdapter(storeSpinnerAdapter);

        storesS.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {

            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view,
                                       int position, long id) {

                Store store = storeSpinnerAdapter.getItem(position);
                if (store != null)
                    categoryArrayList = store.getCategories();

                if (categoryArrayList.isEmpty()) {
                    noCategoriesTV.setText(R.string.no_categories_available);
                    noCategoriesTV.setVisibility(View.VISIBLE);
                }
                else {
                    noCategoriesTV.setVisibility(View.GONE);
                }

                setupCategories();
            }
            @Override
            public void onNothingSelected(AdapterView<?> adapter) {  }
        });
    }

    private void setupCategories() {

        Log.d("categ", String.valueOf(categoryArrayList.size()));
        if (categoryArrayList.isEmpty()) {
            noCategoriesTV.setText(R.string.no_categories_available);
            noCategoriesTV.setVisibility(View.VISIBLE);
            return;
        }
        else {
            noCategoriesTV.setVisibility(View.GONE);
        }

        categoryArrayAdapter = new CategoryRecyclerViewAdapter(R.layout.category_recycler_view, categoryArrayList, new CategoryRecyclerViewAdapter.CategoryClickListener() {
            @Override
            public void onCategorySelected(Category category) {

                Intent intent = new Intent(getBaseContext(), StoreAllActivity.class);
                intent.putExtra("category", category.getId());
                intent.putExtra("store", store);
                startActivity(intent);
            }
        });
        categoriesRV.setLayoutManager(new GridLayoutManager(this, 2, GridLayoutManager.VERTICAL, false));
        categoriesRV.setItemAnimator(new DefaultItemAnimator());
        categoriesRV.setAdapter(categoryArrayAdapter);
    }

    private void getProducts(String keyword) {

        String token = "Bearer " + PreferenceManager.getDefaultSharedPreferences(this).getString("token", "");

        indicatorPB.setVisibility(View.VISIBLE);

        ANRequest.GetRequestBuilder getRequestBuilder = AndroidNetworking.get(API.SEARCH_PRODUCTS);

        getRequestBuilder
                .addHeaders("Accept-Language", LocaleHelper.getPersistedLocale(this))
                .addHeaders("Accept", "application/json")
                .addHeaders("Auth", token)
                .addQueryParameter("branch", String.valueOf(store.getBranch()))
                .addQueryParameter("keyword", keyword)
                .build()
                .getAsJSONArray(new JSONArrayRequestListener() {
                    @Override
                    public void onResponse(JSONArray response) {

                        Log.d("productsRes", response.toString());

                        if (response.length() > 0) {

                            productArrayList.clear();

                            try {
                                for (int i = 0; i < response.length(); i++){

                                    JSONObject jsonObj = response.getJSONObject(i);

                                    Product product = Product.parseProduct(jsonObj);
                                    product.setStore(store);

                                    productArrayList.add(product);

                                }
                            } catch (JSONException e) {
                                e.printStackTrace();
                            } catch (ParseException e) {
                                e.printStackTrace();
                            }

                        } else {
                            productArrayList.clear();
                        }

                        productsRVAdapter.notifyDataSetChanged();
                        indicatorPB.setVisibility(View.GONE);
                    }

                    @Override
                    public void onError(ANError anError) {

                        indicatorPB.setVisibility(View.GONE);
                    }
                });
    }

//    private void getStores(String filter) {
//
//        if (zone == -1){
//
//            Toast.makeText(this, getString(R.string.no_locations_available), Toast.LENGTH_SHORT).show();
//            noCategoriesTV.setText(R.string.no_stores_available);
//            noCategoriesTV.setVisibility(View.VISIBLE);
//            return;
//        }
//
//
//        String token = "Bearer " + PreferenceManager.getDefaultSharedPreferences(this).getString("token", "");
//
//        indicatorPB.setVisibility(View.VISIBLE);
//
//        storeArrayList = new ArrayList<>();
//
//        ANRequest.GetRequestBuilder getRequestBuilder = AndroidNetworking.get(API.SEARCH_STORES);
//
//        getRequestBuilder
//                .addHeaders("Accept-Language", LocaleHelper.getPersistedLocale(this))
//                .addHeaders("Accept", "application/json")
//                .addHeaders("Auth", token)
//                .addQueryParameter("activity", String.valueOf(activity))
//                .addQueryParameter("zone", String.valueOf(zone))
//                .addQueryParameter("order", filter)
//                .build()
//                .getAsJSONArray(new JSONArrayRequestListener() {
//                    @Override
//                    public void onResponse(JSONArray response) {
//
//                        Log.d("storeCatRes", response.toString());
//
//                        storeArrayList.clear();
//                        categoryArrayList.clear();
//
//                        if (response.length() > 0) {
//
//                            try {
//                                for (int i = 0; i < response.length(); i++){
//
//                                    JSONObject storeObj = response.getJSONObject(i);
//                                    Store store = new Store();
//
//                                    store.setId(storeObj.getInt("id"));
//                                    store.setBranch(storeObj.getJSONArray("translations").getJSONObject(0).getInt("branch_id"));
//                                    store.setVendor(storeObj.getInt("vendor_id"));
//                                    store.setType(storeObj.getInt("type"));
//                                    store.setName(storeObj.getString("name"));
//                                    store.setAddress(storeObj.getString("address"));
//                                    store.setActivity(activity);
//                                    store.setZone(zone);
//
//                                    if (storeObj.has("lat") && !storeObj.get("lat").toString().equals("null")) {
//                                        store.setLat(storeObj.getDouble("lat"));
//                                    }
//                                    if (storeObj.has("lng") && !storeObj.get("lng").toString().equals("null")) {
//                                        store.setLng(storeObj.getDouble("lng"));
//                                    }
//                                    if (storeObj.has("delivery_sla") && !storeObj.get("delivery_sla").toString().equals("null")) {
//                                        store.setDeliveryTime(storeObj.getInt("delivery_sla"));
//                                    }
//                                    if (storeObj.has("delivery_fee") && !storeObj.get("delivery_fee").toString().equals("null")) {
//                                        store.setDeliveryFees(storeObj.getInt("delivery_fee"));
//                                    }
//
//                                    if (storeObj.has("start_working_hours") && !storeObj.get("start_working_hours").toString().equals("null")) {
//
//                                        String startHours = Utils.changeDateFormat(storeObj.getString("start_working_hours"), "HH:mm:ss", "hh:mm a");
//                                        String endHours = "";
//
//                                        if (storeObj.has("end_working_hours") && !storeObj.get("end_working_hours").toString().equals("null")) {
//                                            endHours = Utils.changeDateFormat(storeObj.getString("end_working_hours"), "HH:mm:ss", "hh:mm a");
//                                        }
//
//                                        String workHours = startHours + " - " + endHours;
//
//                                        store.setWorkHours(workHours);
//                                    }
//
//                                    if (storeObj.has("zones") && !storeObj.get("zones").toString().equals("null")) {
//
//                                        JSONArray zonesArr = storeObj.getJSONArray("zones");
//                                        StringBuilder zones = new StringBuilder();
//                                        for (int j = 0; j < zonesArr.length(); j++) {
//                                            JSONObject zoneObj = zonesArr.getJSONObject(j);
//                                            zones.append(zoneObj.getInt("id"));
//                                            if (j != zonesArr.length() - 1)
//                                                zones.append(",");
//                                        }
//                                        store.setZones(zones.toString());
//                                    }
//
//                                    JSONArray categoriesArr = storeObj.getJSONArray("categories");
//                                    ArrayList<Category> categories = new ArrayList<>();
//
//                                    for (int j = 0; j < categoriesArr.length(); j++){
//
//                                        JSONObject categoryObj = categoriesArr.getJSONObject(j);
//                                        Category category = new Category();
//
//                                        category.setId(categoryObj.getInt("id"));
//                                        category.setName(categoryObj.getString("name"));
//
//                                        if (categoryObj.has("image"))
//                                            category.setImg(categoryObj.getString("image"));
//
//                                        if (categoryObj.getInt("active") == 1)
//                                            categories.add(category);
//                                    }
//
//                                    store.setCategories(categories);
//
//                                    if (storeObj.getInt("active") == 1)
//                                        storeArrayList.add(store);
//
//                                }
//                            } catch (JSONException e) {
//                                e.printStackTrace();
//                            }
//                        }
//                        if (storeArrayList.isEmpty()) {
//                            noCategoriesTV.setText(R.string.no_stores_available);
//                            noCategoriesTV.setVisibility(View.VISIBLE);
//                            setupCategories();
//                        }
//                        else {
//                            noCategoriesTV.setVisibility(View.GONE);
//                        }
//
//                        setupStores();
//                        indicatorPB.setVisibility(View.GONE);
//
//                    }
//
//                    @Override
//                    public void onError(ANError anError) {
//
//                        indicatorPB.setVisibility(View.GONE);
//
//                        Log.d("storeCatErr", anError.getErrorBody());
//                    }
//                });
//    }
}