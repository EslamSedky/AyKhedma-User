package com.aykhedma.view.store;


import android.content.Intent;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.RatingBar;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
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
import com.aykhedma.helper.Utils;
import com.aykhedma.model.Review;
import com.aykhedma.model.Store;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;


/**
 * A simple {@link Fragment} subclass.
 */
public class StoreReviewsFragment extends Fragment implements View.OnClickListener {

    private RatingBar ratingBar;
    RecyclerView reviewsRV;
    Button evaluationButton;
    private ProgressBar indicatorPB;

    ReviewsRVAdapter reviewsRVAdapter;

    ArrayList<Review> reviewArrayList = new ArrayList<>();

    int vendorId;
    Store store;

    public StoreReviewsFragment() {
        // Required empty public constructor
    }

    @Override
    public void setArguments(@Nullable Bundle args) {
        super.setArguments(args);
        if (args != null) {
            vendorId = args.getInt("vendorId");
            store = args.getParcelable("store");
        }
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_store_reviews, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ratingBar = view.findViewById(R.id.ratingRB);

        evaluationButton = view.findViewById(R.id.evaluationButton);
        evaluationButton.setOnClickListener(this);
        indicatorPB = view.findViewById(R.id.indicatorPB);

        reviewsRVAdapter = new ReviewsRVAdapter(R.layout.reviews_recycler_view, reviewArrayList);
        reviewsRV = view.findViewById(R.id.reviewsRecycleView);
        reviewsRV.setLayoutManager(new LinearLayoutManager(getActivity()));
        reviewsRV.setItemAnimator(new DefaultItemAnimator());
        reviewsRV.setAdapter(reviewsRVAdapter);
    }

    @Override
    public void onResume() {
        super.onResume();
        getReviews();
    }

    @Override
    public void onClick(View v) {

        Intent intent = new Intent(getActivity(), AddReviewActivity.class);
        intent.putExtra("vendor", store.getBranch());
        startActivity(intent);

    }

    private void getReviews() {

        String token = "Bearer " + PreferenceManager.getDefaultSharedPreferences(getActivity()).getString("token", "");

        indicatorPB.setVisibility(View.VISIBLE);
        reviewArrayList.clear();

        ANRequest.GetRequestBuilder getRequestBuilder = AndroidNetworking.get(API.VENDORS + vendorId + API.REVIEWS);

        getRequestBuilder
                .addHeaders("Accept-Language", LocaleHelper.getPersistedLocale(getActivity()))
                .addHeaders("Accept", "application/json")
                .addHeaders("Auth", token)
                .build()
                .getAsJSONArray(new JSONArrayRequestListener() {
                    @Override
                    public void onResponse(JSONArray response) {

                        Log.d("res", response.toString());
                        int totalRates = 0;
                        int count = 0;

                        if (response.length() > 0) {
                            try {
                                for (int i = 0; i < response.length(); i++) {
                                    JSONObject reviewObj = response.getJSONObject(i);
                                    Review review = new Review();
                                    review.setId(reviewObj.getInt("id"));
                                    review.setContent(reviewObj.getString("review"));
                                    review.setReviewerName("User");
                                    review.setDateTime(Utils.changeDateFormat(reviewObj.getString("created_at"), "yyyy-MM-dd HH:mm:ss", "dd MMM yyyy"));
                                    review.setRating(reviewObj.getInt("rate"));

                                    reviewArrayList.add(review);
                                    totalRates += review.getRating();
                                    count++;

                                }
                            } catch (JSONException e) {
                                e.printStackTrace();
                            }

                            float avg = (float) totalRates / count;
                            ratingBar.setRating(avg);

                            reviewsRVAdapter.notifyDataSetChanged();
                        }

                        indicatorPB.setVisibility(View.GONE);

                    }

                    @Override
                    public void onError(ANError anError) {

                        Log.d("reviewsErr", anError.getErrorBody());

                        indicatorPB.setVisibility(View.GONE);
                    }
                });

    }
}