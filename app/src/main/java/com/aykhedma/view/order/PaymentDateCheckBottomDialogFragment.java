package com.aykhedma.view.order;

import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.Spinner;

import com.aykhedma.model.Day;
import com.aykhedma.R;

import java.util.ArrayList;

public class PaymentDateCheckBottomDialogFragment extends BottomSheetDialogFragment implements View.OnClickListener, CheckBox.OnCheckedChangeListener {


    private Button saveButton, weekRadioButton, monthRadioButton, addDayButton;
    private ConstraintLayout constraintLayout, constraintLayout2;
    private CheckBox buttonSaturday, buttonSunday, buttonMonday, buttonTuesday,
            buttonWednesday, buttonThursday, buttonFriday;
    private LinearLayout saturdaySpinner, sundaySpinner, mondaySpinner, tuesdaySpinner,
            wednesdaySpinner, thursdaySpinner, fridaySpinner;
    private Spinner daySpinner;
    private ArrayList<Day> dayList;
    private DayRecyclerViewAdapter dayArrayAdapter;


    public static PaymentDateCheckBottomDialogFragment newInstance() {
        return new PaymentDateCheckBottomDialogFragment();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        // get the views and attach the listener

        return inflater.inflate(R.layout.payment_date_check_bottom_sheet, container,
                false);

    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        saveButton = view.findViewById(R.id.saveButton);
        saveButton.setOnClickListener(this);

        monthRadioButton = view.findViewById(R.id.monthRadioButton);
        monthRadioButton.setOnClickListener(this);

        weekRadioButton = view.findViewById(R.id.weekRadioButton);
        weekRadioButton.setOnClickListener(this);

        constraintLayout = view.findViewById(R.id.weekConstraintLayout);

        constraintLayout2 = view.findViewById(R.id.monthConstraintLayout);
        constraintLayout2.setVisibility(View.GONE);

        buttonSaturday = view.findViewById(R.id.buttonSaturday);
        buttonSaturday.setOnCheckedChangeListener(this);

        buttonSunday = view.findViewById(R.id.buttonSunday);
        buttonSunday.setOnCheckedChangeListener(this);

        buttonMonday = view.findViewById(R.id.buttonMonday);
        buttonMonday.setOnCheckedChangeListener(this);

        buttonTuesday = view.findViewById(R.id.buttonTuesday);
        buttonTuesday.setOnCheckedChangeListener(this);

        buttonWednesday = view.findViewById(R.id.buttonWednesday);
        buttonWednesday.setOnCheckedChangeListener(this);

        buttonThursday = view.findViewById(R.id.buttonThursday);
        buttonThursday.setOnCheckedChangeListener(this);

        buttonFriday = view.findViewById(R.id.buttonFriday);
        buttonFriday.setOnCheckedChangeListener(this);

        saturdaySpinner = view.findViewById(R.id.saturdaySpinner);
        sundaySpinner = view.findViewById(R.id.sundaySpinner);
        mondaySpinner = view.findViewById(R.id.mondaySpinner);
        tuesdaySpinner = view.findViewById(R.id.tuesdaySpinner);
        wednesdaySpinner = view.findViewById(R.id.wednesdaySpinner);
        thursdaySpinner = view.findViewById(R.id.thursdaySpinner);
        fridaySpinner = view.findViewById(R.id.fridaySpinner);

        addDayButton = view.findViewById(R.id.addDayButton2);
        addDayButton.setOnClickListener(this);

        daySpinner = view.findViewById(R.id.daySpinner);

        dayList = new ArrayList<>();

        dayArrayAdapter = new DayRecyclerViewAdapter(R.layout.day_recycler_view, dayList);
        RecyclerView dayRecyclerView = view.findViewById(R.id.dayRecyclerView);
        dayRecyclerView.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        dayRecyclerView.setItemAnimator(new DefaultItemAnimator());
        dayRecyclerView.setAdapter(dayArrayAdapter);


    }

    @Override
    public void onClick(View v) {

        if (v == weekRadioButton) {
            constraintLayout.setVisibility(View.VISIBLE);
            constraintLayout2.setVisibility(View.GONE);

            weekRadioButton.setCompoundDrawablesRelativeWithIntrinsicBounds(getResources().getDrawable(R.drawable.ic_picked_green),
                    null, null, null);
            weekRadioButton.setBackground(getResources().getDrawable(R.drawable.view_shape_green));
            weekRadioButton.setTextColor(getResources().getColor(R.color.colorAppGreen));

            monthRadioButton.setCompoundDrawablesRelativeWithIntrinsicBounds(getResources().getDrawable(R.drawable.ic_unpicked_dim),
                    null, null, null);
            monthRadioButton.setBackground(getResources().getDrawable(R.drawable.view_shape_grey));
            monthRadioButton.setTextColor(getResources().getColor(R.color.colorAppGrey));

        } else if (v == monthRadioButton) {
            constraintLayout.setVisibility(View.GONE);
            constraintLayout2.setVisibility(View.VISIBLE);

            monthRadioButton.setCompoundDrawablesRelativeWithIntrinsicBounds(getResources().getDrawable(R.drawable.ic_picked_green),
                    null, null, null);
            monthRadioButton.setBackground(getResources().getDrawable(R.drawable.view_shape_green));
            monthRadioButton.setTextColor(getResources().getColor(R.color.colorAppGreen));

            weekRadioButton.setCompoundDrawablesRelativeWithIntrinsicBounds(getResources().getDrawable(R.drawable.ic_unpicked_dim),
                    null, null, null);
            weekRadioButton.setBackground(getResources().getDrawable(R.drawable.view_shape_grey));
            weekRadioButton.setTextColor(getResources().getColor(R.color.colorAppGrey));

        } else if (v == addDayButton) {
            String i = daySpinner.getSelectedItem().toString();
            if (!i.equals("اختر الأيام المفضلة")) {
                dayList.add(new Day(i));
                dayArrayAdapter.notifyDataSetChanged();
            }
        } else if (v == saveButton) {
            this.dismiss();
        }
    }

    @Override
    public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {

        if (buttonView == buttonSaturday && isChecked) {
            buttonSaturday.setBackground(getResources().getDrawable(R.drawable.view_shape_green));
            buttonSaturday.setTextColor(getResources().getColor(R.color.colorAppGreen));
            saturdaySpinner.setBackground(getResources().getDrawable(R.drawable.view_shape_green));
        } else if (buttonView == buttonSaturday) {
            buttonSaturday.setBackground(getResources().getDrawable(R.drawable.view_shape_grey));
            buttonSaturday.setTextColor(getResources().getColor(R.color.colorAppGrey));
            saturdaySpinner.setBackground(getResources().getDrawable(R.drawable.view_shape_grey));
        } else if (buttonView == buttonSunday && isChecked) {
            buttonSunday.setBackground(getResources().getDrawable(R.drawable.view_shape_green));
            buttonSunday.setTextColor(getResources().getColor(R.color.colorAppGreen));
            sundaySpinner.setBackground(getResources().getDrawable(R.drawable.view_shape_green));
        } else if (buttonView == buttonSunday) {
            buttonSunday.setBackground(getResources().getDrawable(R.drawable.view_shape_grey));
            buttonSunday.setTextColor(getResources().getColor(R.color.colorAppGrey));
            sundaySpinner.setBackground(getResources().getDrawable(R.drawable.view_shape_grey));
        } else if (buttonView == buttonMonday && isChecked) {
            buttonMonday.setBackground(getResources().getDrawable(R.drawable.view_shape_green));
            buttonMonday.setTextColor(getResources().getColor(R.color.colorAppGreen));
            mondaySpinner.setBackground(getResources().getDrawable(R.drawable.view_shape_green));
        } else if (buttonView == buttonMonday) {
            buttonMonday.setBackground(getResources().getDrawable(R.drawable.view_shape_grey));
            buttonMonday.setTextColor(getResources().getColor(R.color.colorAppGrey));
            mondaySpinner.setBackground(getResources().getDrawable(R.drawable.view_shape_grey));
        } else if (buttonView == buttonTuesday && isChecked) {
            buttonTuesday.setBackground(getResources().getDrawable(R.drawable.view_shape_green));
            buttonTuesday.setTextColor(getResources().getColor(R.color.colorAppGreen));
            tuesdaySpinner.setBackground(getResources().getDrawable(R.drawable.view_shape_green));
        } else if (buttonView == buttonTuesday) {
            buttonTuesday.setBackground(getResources().getDrawable(R.drawable.view_shape_grey));
            buttonTuesday.setTextColor(getResources().getColor(R.color.colorAppGrey));
            tuesdaySpinner.setBackground(getResources().getDrawable(R.drawable.view_shape_grey));
        } else if (buttonView == buttonWednesday && isChecked) {
            buttonWednesday.setBackground(getResources().getDrawable(R.drawable.view_shape_green));
            buttonWednesday.setTextColor(getResources().getColor(R.color.colorAppGreen));
            wednesdaySpinner.setBackground(getResources().getDrawable(R.drawable.view_shape_green));
        } else if (buttonView == buttonWednesday) {
            buttonWednesday.setBackground(getResources().getDrawable(R.drawable.view_shape_grey));
            buttonWednesday.setTextColor(getResources().getColor(R.color.colorAppGrey));
            wednesdaySpinner.setBackground(getResources().getDrawable(R.drawable.view_shape_grey));
        } else if (buttonView == buttonThursday && isChecked) {
            buttonThursday.setBackground(getResources().getDrawable(R.drawable.view_shape_green));
            buttonThursday.setTextColor(getResources().getColor(R.color.colorAppGreen));
            thursdaySpinner.setBackground(getResources().getDrawable(R.drawable.view_shape_green));
        } else if (buttonView == buttonThursday) {
            buttonThursday.setBackground(getResources().getDrawable(R.drawable.view_shape_grey));
            buttonThursday.setTextColor(getResources().getColor(R.color.colorAppGrey));
            thursdaySpinner.setBackground(getResources().getDrawable(R.drawable.view_shape_grey));
        } else if (buttonView == buttonFriday && isChecked) {
            buttonFriday.setBackground(getResources().getDrawable(R.drawable.view_shape_green));
            buttonFriday.setTextColor(getResources().getColor(R.color.colorAppGreen));
            fridaySpinner.setBackground(getResources().getDrawable(R.drawable.view_shape_green));
        } else if (buttonView == buttonFriday) {
            buttonFriday.setBackground(getResources().getDrawable(R.drawable.view_shape_grey));
            buttonFriday.setTextColor(getResources().getColor(R.color.colorAppGrey));
            fridaySpinner.setBackground(getResources().getDrawable(R.drawable.view_shape_grey));
        }
    }
}