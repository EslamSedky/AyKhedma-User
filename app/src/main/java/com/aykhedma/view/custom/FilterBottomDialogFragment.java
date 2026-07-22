package com.aykhedma.view.custom;

import android.content.Intent;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;

import com.androidnetworking.AndroidNetworking;
import com.androidnetworking.common.ANRequest;
import com.androidnetworking.error.ANError;
import com.androidnetworking.interfaces.JSONArrayRequestListener;
import com.aykhedma.R;
import com.aykhedma.api.API;
import com.aykhedma.helper.LocaleHelper;
import com.aykhedma.model.Location;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashSet;

public class FilterBottomDialogFragment extends BottomSheetDialogFragment implements View.OnClickListener {

    TextView noLocationsLbl;
    LinearLayout locationsLL;
    Spinner locationS;
    Button searchButton;
    ProgressBar indicatorPB;

    private HashSet<Location> locations = new HashSet<>();

    int locationID = -1;
    int activity = -1;

    public int getLocationID() {
        return locationID;
    }

    public void setActivity(int activity) {
        this.activity = activity;
    }

    public static FilterBottomDialogFragment newInstance() {
        return new FilterBottomDialogFragment();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {


        return inflater.inflate(R.layout.filter_bottom_sheet, container,
                false);

    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        noLocationsLbl = view.findViewById(R.id.noLocationsLbl);
        locationsLL = view.findViewById(R.id.locationsLL);
        locationS = view.findViewById(R.id.locationS);
        searchButton = view.findViewById(R.id.searchButton);
        indicatorPB = view.findViewById(R.id.indicatorPB);
        searchButton.setOnClickListener(this);

        getLocations();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        AndroidNetworking.cancel("Locations");
    }

    @Override
    public void onClick(View v) {
        if (locationID != -1) {
            this.dismiss();

            Intent intent = new Intent("locationAction");
            intent.putExtra("location", locationID);
            LocalBroadcastManager.getInstance(getActivity()).sendBroadcast(intent);
        }
    }

    private Spinner addSpinner() {

        Spinner spinner = new Spinner(getActivity());
        spinner.setBackgroundResource(R.drawable.view_shape_grey);
        ViewGroup.LayoutParams params = locationS.getLayoutParams();

        locationsLL.addView(spinner, params);

        return spinner;
    }

    private void setupLocations(final Spinner spinner, ArrayList<Location> locationArrayList) {

        switch (locationsLL.getChildCount()) {
            case 2:
                locationArrayList.add(0, new Location(-1, -1, getString(R.string.choose_city)));
                break;
            case 3:
                locationArrayList.add(0, new Location(-1, -1, getString(R.string.choose_area)));
                break;
            case 4:
                locationArrayList.add(0, new Location(-1, -1, getString(R.string.choose_district)));
                break;
        }

        final LocationAdapter locationAdapter = new LocationAdapter(getActivity(),
                android.R.layout.simple_spinner_dropdown_item,
                locationArrayList);

        spinner.setAdapter(locationAdapter);

        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {

            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view,
                                       int position, long id) {

                Location location = locationAdapter.getItem(position);
                if (location != null) {
                    locationID = location.id;
                    if (locationID != -1 && location.children.size() == 0) {
                        searchButton.setBackgroundResource(R.drawable.view_shape_pink_all);
                    }

                } else {
                    searchButton.setBackgroundResource(R.drawable.view_shape_gray_all);
                }

                int index = locationsLL.indexOfChild(spinner);
                int spinnerCount = locationsLL.getChildCount();

                for (int i = spinnerCount - 1; i > index; i--) {
                    locationsLL.removeViewAt(i);
                }

                if (location != null && location.id != -1 && location.children.size() > 0) {
                    setupLocations(addSpinner(), removeDuplicates(location.children));
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapter) {
            }
        });

    }

    private void getLocations() {

        indicatorPB.setVisibility(View.VISIBLE);

        String token = "Bearer " + PreferenceManager.getDefaultSharedPreferences(getActivity()).getString("token", "");

        ANRequest.GetRequestBuilder getRequestBuilder = AndroidNetworking.get(API.LOCATIONS);

        getRequestBuilder
                .addHeaders("Accept-Language", LocaleHelper.getPersistedLocale(getActivity()))
                .addHeaders("Accept", "application/json")
                .addHeaders("Auth", token)
                .setTag("Locations");

        if (activity != -1) {
            getRequestBuilder.addQueryParameter("activity_id", String.valueOf(activity));
        }
        Log.d("activityyy", String.valueOf(activity));

        getRequestBuilder
                .build()
                .getAsJSONArray(new JSONArrayRequestListener() {
                    @Override
                    public void onResponse(JSONArray response) {

                        Log.d("res", response.toString());

                        if (response.length() > 0) {

                            try {
                                for (int i = 0; i < response.length(); i++) {

                                    JSONObject jsonObject = response.getJSONObject(i);

                                    if (!jsonObject.has("ancestors") || jsonObject.getJSONArray("ancestors").length() == 0)
                                        continue;

                                    Location location = parseLocation(jsonObject);

                                    locations.add(location);
                                }

                            } catch (JSONException e) {
                                e.printStackTrace();
                            }

                        }

                        reorderLocations();

                        if (locations.isEmpty()) {
                            noLocationsLbl.setVisibility(View.VISIBLE);
                            locationS.setVisibility(View.GONE);
                            searchButton.setEnabled(false);
                            searchButton.setAlpha((float) 0.5);
                        } else {
                            noLocationsLbl.setVisibility(View.GONE);
                            setupLocations(locationS, new ArrayList<>(locations));
                            searchButton.setEnabled(true);
                            searchButton.setAlpha(1);
                        }

                        indicatorPB.setVisibility(View.GONE);
                    }

                    @Override
                    public void onError(ANError anError) {

                        noLocationsLbl.setVisibility(View.VISIBLE);
                        locationS.setVisibility(View.GONE);
                        searchButton.setEnabled(false);
                        searchButton.setAlpha((float) 0.5);
                        indicatorPB.setVisibility(View.GONE);
                    }
                });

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
        else
            location.parent_id = -1;

        if (jsonObject.has("ancestors")) {

            for (int j = 0; j < jsonObject.getJSONArray("ancestors").length(); j++) {
                JSONObject ancestor = jsonObject.getJSONArray("ancestors").getJSONObject(j);
                locations.add(parseLocation(ancestor));
            }
        }

        return location;
    }

    private void reorderLocations() {

        ArrayList<Location> locations = new ArrayList<>(this.locations);

        for (int i = 0; i < locations.size(); i++) {
            for (int j = 0; j < locations.size(); j++) {

                if (locations.get(j).parent_id == -1)
                    continue;

                if (locations.get(j).parent_id == locations.get(i).id) {
                    locations.get(i).children.add(locations.get(j));
                }

            }
        }

        for (int i = locations.size() - 1; i >= 0; i--) {
            if (locations.get(i).parent_id != -1) {
                Log.d("locRem", locations.get(i).name);
                locations.remove(i);
            }
        }

        this.locations = new HashSet<>(locations);

    }

    public static ArrayList<Location> removeDuplicates(ArrayList<Location> list) {
        HashSet<Location> uniqueElements = new HashSet<>(list);
        return new ArrayList<>(uniqueElements);
    }
}