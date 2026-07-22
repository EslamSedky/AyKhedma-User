package com.aykhedma.view.store;


import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.aykhedma.model.Store;
import com.aykhedma.R;

import java.util.Locale;


/**
 * A simple {@link Fragment} subclass.
 */
public class StoreInfoFragment extends Fragment {


    TextView deliveryFeesTV, deliveryTimeTV, processingTimeTV, descriptionTV,
            deliveryHoursTV, workHoursTV, availableNowTV, openNowTV, addressTV;


    Store store;

    public StoreInfoFragment() {
        // Required empty public constructor
    }

    @Override
    public void setArguments(@Nullable Bundle args) {
        super.setArguments(args);

        if (args != null)
            store = args.getParcelable("store");
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment

        View view = inflater.inflate(R.layout.fragment_store_info, container, false);

        deliveryFeesTV = view.findViewById(R.id.deliveryFeesTV);
        deliveryTimeTV = view.findViewById(R.id.deliveryTimeTV);
        processingTimeTV = view.findViewById(R.id.prepareTimeTV);
        descriptionTV = view.findViewById(R.id.descriptionTV);
        deliveryHoursTV = view.findViewById(R.id.availableTimesTV);
        workHoursTV = view.findViewById(R.id.openTimesTV);
        availableNowTV = view.findViewById(R.id.availableNowTV);
        openNowTV = view.findViewById(R.id.openNowTV);
        addressTV = view.findViewById(R.id.addressTV);

        bindData();

        return view;
    }


    private void bindData() {

        deliveryFeesTV.setText(String.format("%s %s", String.format(Locale.getDefault(), "%.2f", store.getDeliveryFees()), getString(R.string.egp)));

        if (store.getDeliveryTime() != 0)
            deliveryTimeTV.setText(store.getDeliveryTime() + " " + getString(R.string.hour));
        else
            deliveryTimeTV.setText("-");

//        if (store.getProcessingTime() != 0)
//            processingTimeTV.setText(String.valueOf(store.getProcessingTime()));
//        else
//            processingTimeTV.setText("-");
//
//        if (store.getDescription() != null)
//            descriptionTV.setText(store.getDescription());
//        else
//            descriptionTV.setText("");
//
//        if (store.getDeliveryHours() != null)
//            deliveryHoursTV.setText(store.getDeliveryHours());
//        else
//            deliveryHoursTV.setText("-");

        if (store.getStartHours() != null && store.getEndHours() != null)
            workHoursTV.setText(getString(R.string.start_end_hours, store.getStartHours(), store.getEndHours()));
        else
            workHoursTV.setText("-");

//        if (store.getDeliveryHours() != null) {
//            availableNowTV.setText(getString(R.string.available_now));
//            openNowTV.setTextColor(getResources().getColor(R.color.colorAppGreen));
//        }
//        else {
//            availableNowTV.setText(getString(R.string.not_available));
//            openNowTV.setTextColor(getResources().getColor(R.color.colorAppGrey));
//        }

//        if (store.getWorkHours() != null) {
//            openNowTV.setText(getString(R.string.available_now));
//            openNowTV.setTextColor(getResources().getColor(R.color.colorAppGreen));
//        }
//        else {
//            openNowTV.setText(getString(R.string.not_available));
//            openNowTV.setTextColor(getResources().getColor(R.color.colorAppGrey));
//        }

        if (store.getAddress() != null)
            addressTV.setText(store.getAddress());
        else
            addressTV.setText("-");
    }

}
