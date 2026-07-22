package com.aykhedma.view.store;


import android.os.Bundle;
import android.preference.PreferenceManager;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.androidnetworking.AndroidNetworking;
import com.androidnetworking.common.ANRequest;
import com.androidnetworking.common.Priority;
import com.androidnetworking.error.ANError;
import com.androidnetworking.interfaces.JSONObjectRequestListener;
import com.aykhedma.R;
import com.aykhedma.api.API;
import com.aykhedma.helper.LocaleHelper;
import com.aykhedma.helper.Utils;
import com.aykhedma.model.Product;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Locale;


/**
 * w
 * A simple {@link Fragment} subclass.
 */
public class StoreFavoriteFragment extends Fragment {


    TextView noFavoritesTV;
    ProgressBar indicatorPB;
    RecyclerView productsRV;
    FavouriteItemRecyclerViewAdapter favouriteSRVAdapter;

    int branch = -1;

    ArrayList<Product> productArrayList = new ArrayList<>();
    SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.ENGLISH);


    public StoreFavoriteFragment() {
        // Required empty public constructor
    }

    @Override
    public void setArguments(@Nullable Bundle args) {
        super.setArguments(args);
        if (args != null) {
            branch = args.getInt("branch");
        }
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_store_favorite, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        favouriteSRVAdapter = new FavouriteItemRecyclerViewAdapter(getActivity(), R.layout.item_favourite_recycler_view, productArrayList, new FavouriteItemRecyclerViewAdapter.FavouriteProductListener() {
            @Override
            public void onFavouriteClick(int position) {
                favoriteProduct(productArrayList.get(position));
            }
        });

        noFavoritesTV = view.findViewById(R.id.noFavoritesTV);
        productsRV = view.findViewById(R.id.favouriteRV);
        indicatorPB = view.findViewById(R.id.indicatorPB);

        productsRV.setLayoutManager(new LinearLayoutManager(getActivity()));
        productsRV.setItemAnimator(new DefaultItemAnimator());
        productsRV.setAdapter(favouriteSRVAdapter);

        getProducts();
    }

    private void getProducts() {

        String token = "Bearer " + PreferenceManager.getDefaultSharedPreferences(getActivity()).getString("token", "");

        indicatorPB.setVisibility(View.VISIBLE);

        ANRequest.GetRequestBuilder getRequestBuilder = AndroidNetworking.get(API.FAVORITE_PRODUCT);

        getRequestBuilder
                .addHeaders("Accept-Language", LocaleHelper.getPersistedLocale(getActivity()))
                .addHeaders("Accept", "application/json")
                .addHeaders("Auth", token);

        if (branch != -1)
            getRequestBuilder
                    .addQueryParameter("branch", String.valueOf(branch));

        getRequestBuilder
                .build()
                .getAsJSONObject(new JSONObjectRequestListener() {
                    @Override
                    public void onResponse(JSONObject response) {

                        Log.d("res", response.toString());

                        try {
                            JSONArray productsArr = response.getJSONArray("data");

                            productArrayList.clear();

                            if (productsArr.length() > 0) {

                                try {
                                    for (int i = 0; i < productsArr.length(); i++) {

                                        JSONObject productObj = productsArr.getJSONObject(i);
//                                        if (productObj.getInt("active") == 0)
//                                            continue;

                                        Product product = new Product();

                                        product.setId(productObj.getInt("id"));
                                        product.setBranch(productObj.getInt("branch_id"));
                                        product.setName(productObj.getJSONObject("product").getString("name"));
                                        product.setDescription(productObj.getJSONObject("product").getString("description"));
                                        product.setPrice(productObj.getInt("price"));

                                        if (productObj.has("discount") && !productObj.get("discount").toString().equals("null"))
                                            product.setDiscount(productObj.getInt("discount"));

                                        if (productObj.has("discount_till") && !productObj.get("discount_till").toString().equals("null")) {
                                            String discountTill = productObj.getString("discount_till");
                                            product.setDiscountTime(dateFormat.parse(discountTill).getTime());
                                        }

                                        if (productObj.getJSONObject("product").has("image")) {
                                            product.setImg(productObj.getJSONObject("product").getJSONObject("image").getString("image"));
                                        }

                                        productArrayList.add(product);

                                    }
                                } catch (JSONException e) {
                                    e.printStackTrace();
                                } catch (ParseException e) {
                                    e.printStackTrace();
                                }

                            }

                        } catch (JSONException e) {
                            e.printStackTrace();
                        }

                        if (productArrayList.isEmpty())
                            noFavoritesTV.setVisibility(View.VISIBLE);
                        else
                            noFavoritesTV.setVisibility(View.GONE);

                        favouriteSRVAdapter.notifyDataSetChanged();
                        indicatorPB.setVisibility(View.GONE);
                    }

                    @Override
                    public void onError(ANError anError) {

                        indicatorPB.setVisibility(View.GONE);
                    }
                });
    }


    private void favoriteProduct(Product product) {

        if (!Utils.isNetworkConnected(getActivity())) {
            Utils.showToast(getActivity(), getString(R.string.internet_error));
            return;
        }

        String token = "Bearer " + PreferenceManager.getDefaultSharedPreferences(getActivity()).getString("token", "");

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

                        getProducts();

                        indicatorPB.setVisibility(View.GONE);
                    }

                    @Override
                    public void onError(ANError anError) {

                        Log.d("loginErr", anError.getErrorBody());
                        String err = getString(R.string.something_wrong);

                        try {
                            err = new JSONObject(anError.getErrorBody()).getString("message");
                            Utils.showToast(getActivity(), err);

                        } catch (JSONException e) {
                            e.printStackTrace();
                            Utils.showToast(getActivity(), err);
                        }

                        indicatorPB.setVisibility(View.GONE);
                    }
                });

    }
}