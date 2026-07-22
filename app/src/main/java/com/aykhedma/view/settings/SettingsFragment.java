package com.aykhedma.view.settings;


import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.preference.PreferenceManager;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import com.aykhedma.view.addresses.ShippingDataActivity;
import com.aykhedma.R;
import com.aykhedma.view.profile.ChangePasswordActivity;


/**
 * A simple {@link Fragment} subclass.
 */
public class SettingsFragment extends Fragment implements View.OnClickListener{

    private Button personalInfoButton,shippingInfoBtn,changePasswordButton,
            changeLanguageButton,contactUsButton;

    SharedPreferences prefs;

    public SettingsFragment() {
        // Required empty public constructor
    }


    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_settings, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        prefs = PreferenceManager.getDefaultSharedPreferences(getActivity());

        personalInfoButton = view.findViewById(R.id.personalInfoButton);
        personalInfoButton.setOnClickListener(this);

        shippingInfoBtn = view.findViewById(R.id.shippingInfoBtn);
        shippingInfoBtn.setOnClickListener(this);

        changePasswordButton = view.findViewById(R.id.changePasswordButton);
        changePasswordButton.setOnClickListener(this);

        changeLanguageButton = view.findViewById(R.id.changeLanguageButton);
        changeLanguageButton.setOnClickListener(this);

        contactUsButton = view.findViewById(R.id.contactUsButton);
        contactUsButton.setOnClickListener(this);

        if (!prefs.getBoolean("login", false)) {
            personalInfoButton.setVisibility(View.GONE);
            changePasswordButton.setVisibility(View.GONE);
            contactUsButton.setVisibility(View.GONE);
            shippingInfoBtn.setVisibility(View.GONE);
        }
        else {
            personalInfoButton.setVisibility(View.VISIBLE);
            changePasswordButton.setVisibility(View.VISIBLE);
            contactUsButton.setVisibility(View.VISIBLE);
            shippingInfoBtn.setVisibility(View.VISIBLE);
        }

    }

    @Override
    public void onClick(View v) {

        Intent intent = null;

        if (v == personalInfoButton){
            intent = new Intent(getActivity(), PersonalInfoActivity.class);
        }
        else if (v == shippingInfoBtn){
            intent = new Intent(getActivity(), ShippingDataActivity.class);
        }
        else if (v == changePasswordButton){
            intent = new Intent(getActivity(), ChangePasswordActivity.class);
        }
        else if (v == changeLanguageButton){
            intent = new Intent(getActivity(), ChangeLanguagesActivity.class);
        }
        else if (v == contactUsButton){
            intent = new Intent(getActivity(), ContactUsActivity.class);
        }
        startActivity(intent);
    }
}