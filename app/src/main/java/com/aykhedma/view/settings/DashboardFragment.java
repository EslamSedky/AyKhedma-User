package com.aykhedma.view.settings;


import android.content.Intent;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RelativeLayout;
import android.widget.Toast;

import com.aykhedma.helper.Utils;
import com.aykhedma.view.addresses.ShippingDataActivity;
import com.aykhedma.R;
import com.aykhedma.view.tickets.TicketsActivity;
import com.aykhedma.view.order.MyOrdersActivity;

/**
 * A simple {@link Fragment} subclass.
 */

public class DashboardFragment extends Fragment implements View.OnClickListener {


    private RelativeLayout myOrdersRelativeLayout, shippingDataRelativeLayout, myCardRelativeLayout, casesRelativeLayout;


    public DashboardFragment() {
        // Required empty public constructor
    }


    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_dashboard, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        myOrdersRelativeLayout = view.findViewById(R.id.myOrdersRelativeLayout);
        myOrdersRelativeLayout.setOnClickListener(this);

        shippingDataRelativeLayout = view.findViewById(R.id.shippingDataRelativeLayout);
        shippingDataRelativeLayout.setOnClickListener(this);

        myCardRelativeLayout = view.findViewById(R.id.myCardRelativeLayout);
        myCardRelativeLayout.setOnClickListener(this);

        casesRelativeLayout = view.findViewById(R.id.casesRelativeLayout);
        casesRelativeLayout.setOnClickListener(this);

    }

    @Override
    public void onClick(View v) {

        Intent intent = null;

        if (v == myOrdersRelativeLayout) {
            intent = new Intent(getActivity(), MyOrdersActivity.class);
        }
        else if (v == shippingDataRelativeLayout) {
            intent = new Intent(getActivity(), ShippingDataActivity.class);
        }
        else if (v == myCardRelativeLayout) {
            Utils.showToast(getActivity(), getString(R.string.not_available_yet));
            return;
//            intent = new Intent(getActivity(), MyCardsActivity.class);
        }
        else if (v == casesRelativeLayout) {
            intent = new Intent(getActivity(), TicketsActivity.class);
        }
        startActivity(intent);
    }

}