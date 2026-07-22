package com.aykhedma.view.home;


import android.annotation.SuppressLint;
import android.os.Bundle;
import android.os.Handler;
import android.preference.PreferenceManager;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager.widget.ViewPager;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;

import com.androidnetworking.AndroidNetworking;
import com.androidnetworking.common.ANRequest;
import com.androidnetworking.error.ANError;
import com.androidnetworking.interfaces.JSONArrayRequestListener;
import com.androidnetworking.interfaces.JSONObjectRequestListener;
import com.aykhedma.R;
import com.aykhedma.helper.LocaleHelper;
import com.aykhedma.model.Activity;
import com.aykhedma.model.Banner;
import com.aykhedma.view.custom.SlidingImageAdapter;
import com.aykhedma.api.API;
import com.viewpagerindicator.CirclePageIndicator;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Timer;
import java.util.TimerTask;

/**
 * A simple {@link Fragment} subclass.
 */

public class HomeFragment extends Fragment implements View.OnClickListener {

    @SuppressLint("StaticFieldLeak")
    private static ViewPager mPager;
    private static int currentPage = 0;
    private static int NUM_PAGES = 0;
    private View v;

    ProgressBar activitiesPB;
    RecyclerView activitiesRV;
    ActivitiesRVAdapter activitiesRVAdapter;
    ArrayList<Activity> activityArrayList = new ArrayList<>();
    ArrayList<Banner> bannerArrayList = new ArrayList<>();

    public HomeFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        v = view;

        setupActivities(v);

        setupBanners();

//        ArrayList<Shop> shopList = new ArrayList<>();
//
//        ShopRecyclerViewAdapter shopArrayAdapter = new ShopRecyclerViewAdapter(R.layout.shop_recycler_view, shopList);
//        RecyclerView shopRecyclerView = view.findViewById(R.id.shopRecycleView);
//        shopRecyclerView.setLayoutManager(new LinearLayoutManager(getContext(),LinearLayoutManager.HORIZONTAL,false));
//        shopRecyclerView.setItemAnimator(new DefaultItemAnimator());
//        shopRecyclerView.setAdapter(shopArrayAdapter);
//
//        for(int i=1; i<7; i++) {
//            shopList.add(new Shop("ماركت " + i));
//        }

    }

    @Override
    public void onClick(View v) {

    }


    private void setupBanners() {

//        ImagesArray.addAll(Arrays.asList(IMAGES));

        mPager = v.findViewById(R.id.pager);

        mPager.setAdapter(new SlidingImageAdapter(getActivity(), bannerArrayList));

//        CirclePageIndicator indicator = v.findViewById(R.id.indicator);

//        indicator.setViewPager(mPager);

        final float density = getResources().getDisplayMetrics().density;

//        indicator.setRadius(5 * density);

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

        getBanners();

    }

    private void setupActivities(View view) {

        activitiesRV = view.findViewById(R.id.activitiesRV);
        activitiesPB = view.findViewById(R.id.activitiesPB);
//        activitiesRV.setLayoutManager(new GridLayoutManager(getActivity(), 2, LinearLayoutManager.VERTICAL, false));
        activitiesRV.setLayoutManager(new GridLayoutManager(getActivity(), 2) {
            @Override
            public boolean checkLayoutParams(RecyclerView.LayoutParams lp) {
                // force height of viewHolder here, this will override layout_height from xml
                lp.width = (int) (getWidth() * 0.45);
                return true;
            }
        });
        activitiesRVAdapter = new ActivitiesRVAdapter(getActivity(), activityArrayList);
        activitiesRV.setAdapter(activitiesRVAdapter);
        getActivities();
    }

    private void getBanners() {

        String token = "Bearer " + PreferenceManager.getDefaultSharedPreferences(getActivity()).getString("token", "");

        activitiesPB.setVisibility(View.VISIBLE);

        ANRequest.GetRequestBuilder getRequestBuilder = AndroidNetworking.get(API.BANNERS);

        getRequestBuilder
                .addHeaders("Accept-Language", LocaleHelper.getPersistedLocale(getActivity()))
                .addHeaders("Accept", "application/json")
                .addHeaders("Auth", token)
                .build()
                .getAsJSONObject(new JSONObjectRequestListener() {
                    @Override
                    public void onResponse(JSONObject response) {
                        Log.d("res", response.toString());

                        if (response.length() > 0) {

                            bannerArrayList.clear();

                            try {
                                JSONArray bannersArr = response.getJSONArray("data");

                                for (int i = 0; i < bannersArr.length(); i++){

                                    JSONObject bannerObj = bannersArr.getJSONObject(i);

                                    Banner banner = new Banner();
                                    banner.id = bannerObj.getInt("id");

                                    if (!bannerObj.get("branch_id").toString().equals("null"))
                                        banner.brandID = bannerObj.getInt("branch_id");

                                    banner.image = bannerObj.getString("image");

                                    bannerArrayList.add(banner);
                                }

                            } catch (JSONException e) {
                                e.printStackTrace();
                            }

                            mPager.getAdapter().notifyDataSetChanged();


                            NUM_PAGES = bannerArrayList.size();

                            final Handler handler = new Handler();
                            final Runnable Update = new Runnable() {
                                public void run() {
                                    if (currentPage == NUM_PAGES) {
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

                        }

                        activitiesPB.setVisibility(View.GONE);
                    }

                    @Override
                    public void onError(ANError anError) {

                        activitiesPB.setVisibility(View.GONE);
                    }
                });

    }

    private void getActivities() {

        String token = "Bearer " + PreferenceManager.getDefaultSharedPreferences(getActivity()).getString("token", "");

        activitiesPB.setVisibility(View.VISIBLE);

        ANRequest.GetRequestBuilder getRequestBuilder = AndroidNetworking.get(API.ACTIVITIES);

        getRequestBuilder
                .addHeaders("Accept-Language", LocaleHelper.getPersistedLocale(getActivity()))
                .addHeaders("Accept", "application/json")
                .addHeaders("Auth", token)
                .build()
                .getAsJSONArray(new JSONArrayRequestListener() {
                    @Override
                    public void onResponse(JSONArray response) {

                        Log.d("res", response.toString());

                        if (response.length() > 0) {

                            activityArrayList.clear();

                            try {
                                for (int i = 0; i < response.length(); i++){
                                    Activity activity = new Activity();
                                    activity.id = response.getJSONObject(i).getInt("id");
                                    activity.name = response.getJSONObject(i).getString("name");
                                    activity.active = response.getJSONObject(i).getInt("active");
                                    activity.description = response.getJSONObject(i).getString("description");
                                    activity.image = response.getJSONObject(i).getString("image");

                                    activityArrayList.add(activity);
                                }
                            } catch (JSONException e) {
                                e.printStackTrace();
                            }

                            activitiesRVAdapter.notifyDataSetChanged();
                        }

                        activitiesPB.setVisibility(View.GONE);
                    }

                    @Override
                    public void onError(ANError anError) {

                        activitiesPB.setVisibility(View.GONE);
                    }
                });

    }

}