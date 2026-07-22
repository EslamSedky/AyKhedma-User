package com.aykhedma.view.store;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Paint;
import android.os.Handler;
import android.preference.PreferenceManager;
import androidx.viewpager.widget.ViewPager;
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

import com.androidnetworking.AndroidNetworking;
import com.androidnetworking.common.ANRequest;
import com.androidnetworking.common.Priority;
import com.androidnetworking.error.ANError;
import com.androidnetworking.interfaces.JSONObjectRequestListener;
import com.aykhedma.helper.LocaleHelper;
import com.aykhedma.model.Product;
import com.aykhedma.model.Store;
import com.aykhedma.view.custom.ProductImagesAdapter;
import com.aykhedma.R;
import com.aykhedma.api.API;
import com.aykhedma.helper.Utils;
import com.viewpagerindicator.CirclePageIndicator;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.ParseException;
import java.util.ArrayList;
import java.util.Locale;
import java.util.Timer;
import java.util.TimerTask;

import io.realm.Realm;

public class ItemDetailsActivity extends AppCompatActivity implements View.OnClickListener {

    @SuppressLint("StaticFieldLeak")
    private static ViewPager mPager;
    private static int currentPage = 0;

    private ImageButton backImageButton, favouriteImageButton, imageButtonUp , imageButtonDown;
    private TextView nameTV, descriptionTV, storeNameTV, counterTextView, priceTV, discountPriceTV;
    private Button addButton;
    private ProgressBar indicatorPB;

    RecyclerView similarProductsRV;
    SimilarProductsRVAdapter similarProductsRVAdapter;

    Product product = new Product();

    Realm realm = Realm.getDefaultInstance();

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(LocaleHelper.onAttach(base));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.product_details_activity);

        if (getIntent().hasExtra("product")){
            product = getIntent().getParcelableExtra("product");
        }

        backImageButton = findViewById(R.id.backIB);
        backImageButton.setOnClickListener(this);

        favouriteImageButton = findViewById(R.id.favouriteIB);
        favouriteImageButton.setOnClickListener(this);

        imageButtonUp = findViewById(R.id.imageButtonUp);
        imageButtonUp.setOnClickListener(this);

        imageButtonDown = findViewById(R.id.imageButtonDown);
        imageButtonDown.setOnClickListener(this);

        counterTextView = findViewById(R.id.counterTV);
        nameTV = findViewById(R.id.nameTV);
        descriptionTV = findViewById(R.id.descriptionTV);
        storeNameTV = findViewById(R.id.storeNameTV);
        mPager = findViewById(R.id.pager_details);
        indicatorPB = findViewById(R.id.indicatorPB);
        priceTV = findViewById(R.id.priceTV);
        discountPriceTV = findViewById(R.id.discountPriceTV);


        addButton = findViewById(R.id.addButton);
        addButton.setOnClickListener(this);

        similarProductsRV = findViewById(R.id.similarProductRV);

        setupProduct();
    }

    @Override
    public void onClick(View v) {


        if (v == backImageButton){
            finish();
        }
        else if (v == favouriteImageButton){
            favoriteProduct();
        }
        else if (v == imageButtonUp){

            Log.d("stockEnabled", String.valueOf(product.getStore().getStockEnabled()));
            Log.d("stock", String.valueOf(product.getStock()));
            Log.d("quantity", String.valueOf(product.getQuantity()));

            if (product.getStore().getStockEnabled() == 1 && product.getQuantity() < product.getStock()) {
                product.setQuantity(product.getQuantity() + 1);
            }
            else if (product.getStore().getStockEnabled() == 0) {
                product.setQuantity(product.getQuantity() + 1);
            }
            counterTextView.setText(String.valueOf(product.getQuantity()));
            imageButtonUp.setImageDrawable(getResources().getDrawable(R.drawable.ic_quantity_up_green));
            imageButtonDown.setImageDrawable(getResources().getDrawable(R.drawable.ic_quantity_down_dim));
        }
        else if (v == imageButtonDown && product.getQuantity() > 0) {
            product.setQuantity(product.getQuantity() - 1);
            counterTextView.setText(String.valueOf(product.getQuantity()));
            imageButtonUp.setImageDrawable(getResources().getDrawable(R.drawable.ic_quantity_up_dim));
            imageButtonDown.setImageDrawable(getResources().getDrawable(R.drawable.ic_quantity_down_green));
        }
        else if (v == addButton){

            if (updateCart(this.product)) {
                return;
            }

//            Utils.showToast(this, getString(R.string.added_to_cart));
            finish();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
//        getProductInfo();
    }

    private boolean updateCart(Product product) {

        Store store = realm.where(Store.class).findFirst();

        if (store == null) {
            realm.beginTransaction();
            realm.copyToRealmOrUpdate(product);
            realm.copyToRealmOrUpdate(product.getStore());
            realm.commitTransaction();
        }
        else if (product.getStore() != null && product.getStore().getId() == store.getId()) {
            realm.beginTransaction();
            realm.copyToRealmOrUpdate(product);
            realm.commitTransaction();
        }
        else {
            Utils.showToast(getBaseContext(), getString(R.string.cart_has_another_store));
            return true;
        }

        return false;
    }

    private void setupProduct() {

        product.setQuantity(1);

        if (getProductFromCart(product) != null)
            product.setQuantity(getProductFromCart(product).getQuantity());

        nameTV.setText(product.getName());
        storeNameTV.setText(product.getName());
        descriptionTV.setText(product.getDescription());
        counterTextView.setText(String.format(Locale.getDefault(), "%d", product.getQuantity()));

        if (product.getDiscount() != 0) {
            discountPriceTV.setText(String.format(Locale.getDefault(), "%.2f %s", product.getPrice() - product.getDiscount(), getString(R.string.egp)));
            priceTV.setTextColor(getResources().getColor(R.color.colorAppRed));
            priceTV.setPaintFlags(priceTV.getPaintFlags()| Paint.STRIKE_THRU_TEXT_FLAG);
            priceTV.setText(String.format(Locale.getDefault(), "%.2f", product.getPrice()));
        }
        else {
            discountPriceTV.setText("");
            priceTV.setTextColor(getResources().getColor(R.color.colorAppGreen));
            priceTV.setText(String.format(Locale.getDefault(), "%.2f %s", product.getPrice(), getString(R.string.egp)));
        }

        if (product.getStore() != null && product.getStore().getStockEnabled() == 1 && product.getStock() <= 0) {
            imageButtonUp.setEnabled(false);
            imageButtonDown.setEnabled(false);
            counterTextView.setText(R.string.out_of_stock);
            addButton.setVisibility(View.GONE);
        }
        else {
            imageButtonUp.setEnabled(true);
            imageButtonDown.setEnabled(true);
            counterTextView.setText(String.valueOf(product.getQuantity()));
            addButton.setVisibility(View.VISIBLE);
        }

        mPager.setAdapter(new ProductImagesAdapter(this, product.getImages()));
//        CirclePageIndicator indicator = findViewById(R.id.indicator_details);
//        indicator.setViewPager(mPager);

        final float density = getResources().getDisplayMetrics().density;
//        indicator.setRadius(5 * density);

        final Handler handler = new Handler();
        final Runnable Update = new Runnable() {
            public void run() {
                if (currentPage == product.getImages().size()) {
                    currentPage = 0;
                }
                mPager.setCurrentItem(currentPage++, true);
            }
        };
        Timer swipeTimer = new Timer();
        swipeTimer.schedule(new TimerTask() {
            @Override
            public void run() {
                handler.post(Update);
            }
        }, 5000, 5000);

        // Pager listener over indicator
//        indicator.setOnPageChangeListener(new ViewPager.OnPageChangeListener() {
//
//            @Override
//            public void onPageSelected(int position) {
//                currentPage = position;
//            }
//
//            @Override
//            public void onPageScrolled(int pos, float arg1, int arg2) {
//
//            }
//
//            @Override
//            public void onPageScrollStateChanged(int pos) {
//
//            }
//        });

    }

    private void setupSimilarProducts() {

        similarProductsRVAdapter = new SimilarProductsRVAdapter(R.layout.product_recycler_view, product.getSimilarProducts());
        similarProductsRV.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL,false));
        similarProductsRV.setItemAnimator(new DefaultItemAnimator());
        similarProductsRV.setAdapter(similarProductsRVAdapter);
    }

    private void getProductInfo() {

        String token = "Bearer " + PreferenceManager.getDefaultSharedPreferences(this).getString("token", "");

        indicatorPB.setVisibility(View.VISIBLE);

        ANRequest.GetRequestBuilder getRequestBuilder = AndroidNetworking.get(API.PRODUCT_INFO + product.getId());

        getRequestBuilder
                .addHeaders("Accept-Language", LocaleHelper.getPersistedLocale(this))
                .addHeaders("Accept", "application/json")
                .addHeaders("Auth", token)
                .build()
                .getAsJSONObject(new JSONObjectRequestListener() {
                    @Override
                    public void onResponse(JSONObject response) {

                        Log.d("productRes", response.toString());

                        if (response.has("product")) {

                            try {

                                JSONObject productObj = response.getJSONObject("product");
                                product = Product.parseProduct(productObj);
                            }
                            catch (JSONException e) {
                                e.printStackTrace();
                            }
                            catch (ParseException e) {
                                e.printStackTrace();
                            }
                        }

                        if (response.has("similar")) {

                            try {

                                JSONArray jsonArray = response.getJSONArray("similar");
                                ArrayList<Product> similarProducts = new ArrayList<>();

                                for (int i = 0; i < jsonArray.length(); i++) {

                                    JSONObject productObj = jsonArray.getJSONObject(i);
                                    Product product = Product.parseProduct(productObj);
                                    similarProducts.add(product);
                                }

                                product.setSimilarProducts(similarProducts);
                            }
                            catch (JSONException e) {
                                e.printStackTrace();
                            }
                            catch (ParseException e) {
                                e.printStackTrace();
                            }
                        }

                        setupProduct();
                        setupSimilarProducts();
                        indicatorPB.setVisibility(View.GONE);
                    }

                    @Override
                    public void onError(ANError anError) {
                        indicatorPB.setVisibility(View.GONE);
                    }
                });
    }

    private void favoriteProduct() {

        if (!Utils.isNetworkConnected(this)){
            Utils.showToast(getBaseContext(), getString(R.string.internet_error));
            return;
        }

        String token = "Bearer " + PreferenceManager.getDefaultSharedPreferences(this).getString("token", "");

        indicatorPB.setVisibility(View.VISIBLE);

        ANRequest.PostRequestBuilder postRequestBuilder = AndroidNetworking.post(API.FAVORITE_PRODUCT);

        postRequestBuilder
                .addHeaders("Accept", "application/json")
                .addHeaders("Auth", token)
                .addBodyParameter("branch_product_id", String.valueOf(product.getId()))
                .setPriority(Priority.HIGH)
                .setTag("favourite")
                .build()
                .getAsJSONObject(new JSONObjectRequestListener() {
                    @Override
                    public void onResponse(JSONObject response) {
                        try {
                            Log.d("res", response.toString());

                            if (response.has("success") && response.getBoolean("success")) {
                                Utils.showToast(getBaseContext(), getString(R.string.added_to_favorites));
                                favouriteImageButton.setImageResource(R.drawable.ic_favorite_pink);
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }

                        indicatorPB.setVisibility(View.GONE);
                    }

                    @Override
                    public void onError(ANError anError) {

                        Log.d("loginErr", anError.getErrorBody());
                        String err = getString(R.string.something_wrong);

                        try {
                            err = new JSONObject(anError.getErrorBody()).getString("message");
                            Utils.showToast(getBaseContext(), err);

                        } catch (JSONException e) {
                            e.printStackTrace();
                            Utils.showToast(getBaseContext(), err);
                        }

                        indicatorPB.setVisibility(View.GONE);
                    }
                });

    }

    private Product getProductFromCart(Product product) {

        product = realm.where(Product.class).equalTo("id", product.getId()).findFirst();
        return product;
    }
}