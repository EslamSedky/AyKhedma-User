package com.aykhedma.view.store;

import android.content.Context;
import android.content.Intent;

import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.Fragment;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentTransaction;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;

import com.aykhedma.helper.LocaleHelper;
import com.aykhedma.helper.Utils;
import com.aykhedma.model.Product;
import com.aykhedma.model.Store;
import com.aykhedma.R;
import com.aykhedma.view.order.CartActivity;

import java.util.Locale;

import io.realm.Realm;
import io.realm.RealmResults;

public class StoreAllActivity extends AppCompatActivity implements View.OnClickListener {

    private Fragment fragment;
    private ImageButton backImageButton, cartIB, allItemImageButton, infoImageButton, reviewsImageButton, favouriteImageButton;
    private TextView storeNameTV;
    ConstraintLayout cartCL;
    TextView cartCountTV;

    Store store;
    int category = -1;

    Realm realm = Realm.getDefaultInstance();

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(LocaleHelper.onAttach(base));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_store_all);

        Intent intent = getIntent();

        if (intent.hasExtra("store") && intent.hasExtra("category")) {
            store = intent.getParcelableExtra("store");
            category = intent.getIntExtra("category", -1);
        }

        if (category == -1){
            Utils.showToast(getBaseContext(), getString(R.string.something_wrong));
            finish();
        }

        cartCL = findViewById(R.id.cartCL);
        cartCL.setOnClickListener(this);
        cartCountTV = findViewById(R.id.cartCountTV);

        storeNameTV = findViewById(R.id.storeNameTV);
        storeNameTV.setText(store.getName());

        backImageButton = findViewById(R.id.backIB);
        backImageButton.setOnClickListener(this);

        cartIB = findViewById(R.id.cartIB);
        cartIB.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                Intent intent = new Intent(getBaseContext(), CartActivity.class);
                startActivity(intent);
            }
        });

        allItemImageButton = findViewById(R.id.productsIB);
        allItemImageButton.setOnClickListener(this);

        infoImageButton = findViewById(R.id.infoIB);
        infoImageButton.setOnClickListener(this);

        reviewsImageButton = findViewById(R.id.reviewsIB);
        reviewsImageButton.setOnClickListener(this);

        favouriteImageButton = findViewById(R.id.favouriteIB);
        favouriteImageButton.setOnClickListener(this);


        fragment = new StoreAllItemsFragment();
        Bundle bundle = new Bundle();
        bundle.putParcelable("store", store);
        bundle.putInt("category", category);
        fragment.setArguments(bundle);

        FragmentTransaction ft = getSupportFragmentManager().beginTransaction();
        ft.add(R.id.fragment_container, fragment);
        ft.commit();


        fragment = null;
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
    protected void onResume() {
        super.onResume();
        getCartItems();
    }

    @Override
    public void onClick(View v) {

        if (v == backImageButton) {
            finish();
        }
        else if (v == allItemImageButton) {
            fragment = new StoreAllItemsFragment();
            Bundle bundle = new Bundle();
            bundle.putParcelable("store", store);
            bundle.putInt("category", category);
            fragment.setArguments(bundle);

            allItemImageButton.setImageDrawable(getResources().getDrawable(R.drawable.ic_view_list_green));
            infoImageButton.setImageDrawable(getResources().getDrawable(R.drawable.ic_info_dim));
            reviewsImageButton.setImageDrawable(getResources().getDrawable(R.drawable.ic_reviews_dim));
            favouriteImageButton.setImageDrawable(getResources().getDrawable(R.drawable.ic_favorite_item_dim));

        }
        else if (v == infoImageButton) {
            fragment = new StoreInfoFragment();
            Bundle bundle = new Bundle();
            bundle.putParcelable("store", store);
            fragment.setArguments(bundle);

            allItemImageButton.setImageDrawable(getResources().getDrawable(R.drawable.ic_view_list_dim));
            infoImageButton.setImageDrawable(getResources().getDrawable(R.drawable.ic_info_green));
            reviewsImageButton.setImageDrawable(getResources().getDrawable(R.drawable.ic_reviews_dim));
            favouriteImageButton.setImageDrawable(getResources().getDrawable(R.drawable.ic_favorite_item_dim));

        }
        else if (v == reviewsImageButton) {
            fragment = new StoreReviewsFragment();
            Bundle bundle = new Bundle();
            bundle.putInt("branch", store.getBranch());
            bundle.putInt("vendorId", store.getVendor());
            bundle.putParcelable("store", store);
            fragment.setArguments(bundle);

            allItemImageButton.setImageDrawable(getResources().getDrawable(R.drawable.ic_view_list_dim));
            infoImageButton.setImageDrawable(getResources().getDrawable(R.drawable.ic_info_dim));
            reviewsImageButton.setImageDrawable(getResources().getDrawable(R.drawable.ic_reviews_green));
            favouriteImageButton.setImageDrawable(getResources().getDrawable(R.drawable.ic_favorite_item_dim));

        }
        else if (v == favouriteImageButton) {
            fragment = new StoreFavoriteFragment();
            Bundle bundle = new Bundle();
            bundle.putInt("branch", store.getBranch());
            fragment.setArguments(bundle);

            allItemImageButton.setImageDrawable(getResources().getDrawable(R.drawable.ic_view_list_dim));
            infoImageButton.setImageDrawable(getResources().getDrawable(R.drawable.ic_info_dim));
            reviewsImageButton.setImageDrawable(getResources().getDrawable(R.drawable.ic_reviews_dim));
            favouriteImageButton.setImageDrawable(getResources().getDrawable(R.drawable.ic_favorite_item_green));
        }
        else if (v == cartCL) {
            Intent intent = new Intent(getBaseContext(), CartActivity.class);
            startActivity(intent);
        }

        if (fragment != null) {
            FragmentTransaction ft = getSupportFragmentManager().beginTransaction();
            ft.replace(R.id.fragment_container, fragment);
            ft.commit();
        }
    }
}