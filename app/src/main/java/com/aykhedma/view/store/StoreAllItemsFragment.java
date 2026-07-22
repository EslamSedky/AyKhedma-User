package com.aykhedma.view.store;


import android.os.Bundle;
import android.preference.PreferenceManager;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;

import com.androidnetworking.AndroidNetworking;
import com.androidnetworking.common.ANRequest;
import com.androidnetworking.error.ANError;
import com.androidnetworking.interfaces.JSONArrayRequestListener;
import com.aykhedma.helper.LocaleHelper;
import com.aykhedma.model.Product;
import com.aykhedma.model.Store;
import com.aykhedma.R;
import com.aykhedma.api.API;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Locale;


/**
 * A simple {@link Fragment} subclass.
 */
public class StoreAllItemsFragment extends Fragment {


    ProgressBar indicatorPB;
    RecyclerView productsRV;
    ProductsRVAdapter productsRVAdapter;

    Store store;
    int category;

    ArrayList<Product> productArrayList = new ArrayList<>();
    SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.ENGLISH);

    public StoreAllItemsFragment() {
        // Required empty public constructor
    }

    @Override
    public void setArguments(@Nullable Bundle args) {
        super.setArguments(args);
        if (args != null) {
            store = args.getParcelable("store");
            category = args.getInt("category");
        }
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_store_all_items, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        indicatorPB = view.findViewById(R.id.indicatorPB);
        productsRVAdapter = new ProductsRVAdapter(getActivity(), R.layout.product_list_item, productArrayList);
        productsRVAdapter.setProductListener(new ProductsRVAdapter.ProductListener() {
            @Override
            public void updateCart() {

                StoreAllActivity storeAllActivity = (StoreAllActivity) getActivity();
                if (storeAllActivity != null)
                    storeAllActivity.getCartItems();
            }
        });
        productsRV = view.findViewById(R.id.itemRecycleView);
        productsRV.setLayoutManager(new LinearLayoutManager(getActivity()));
        productsRV.setItemAnimator(new DefaultItemAnimator());
        productsRV.setAdapter(productsRVAdapter);

    }

    @Override
    public void onResume() {
        super.onResume();
        getProducts();
    }

    private void getProducts() {

        String token = "Bearer " + PreferenceManager.getDefaultSharedPreferences(getActivity()).getString("token", "");

        indicatorPB.setVisibility(View.VISIBLE);

        ANRequest.GetRequestBuilder getRequestBuilder = AndroidNetworking.get(API.SEARCH_PRODUCTS);

        getRequestBuilder
                .addHeaders("Accept-Language", LocaleHelper.getPersistedLocale(getActivity()))
                .addHeaders("Accept", "application/json")
                .addHeaders("Auth", token)
                .addQueryParameter("branch", String.valueOf(store.getBranch()))
                .addQueryParameter("category", String.valueOf(category))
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

}