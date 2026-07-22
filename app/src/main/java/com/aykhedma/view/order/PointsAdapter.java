package com.aykhedma.view.order;

import android.content.Context;
import android.graphics.Color;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import com.aykhedma.model.Settings;
import com.aykhedma.R;

import java.util.ArrayList;

public class PointsAdapter extends ArrayAdapter<Integer> {

    private Context context;
    ArrayList<Integer> values;
    Settings settings;

    public PointsAdapter(Context context, int textViewResourceId,
                         ArrayList<Integer> values, Settings settings) {

        super(context, textViewResourceId, values);
        this.context = context;
        this.values = values;
        this.settings = settings;
    }

    @Override
    public int getCount(){
        return values.size();
    }

    @Override
    public Integer getItem(int position){
        return values.get(position);
    }

    @Override
    public long getItemId(int position){
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {

        TextView label = (TextView) super.getView(position, convertView, parent);
        label.setTextColor(Color.BLACK);

        String pointsDiscount = values.get(position) + " " + context.getString(R.string.points)
                + " - " + (float) values.get(position) / (float) settings.getPointsRedeem()
                + " " + context.getString(R.string.egp);

        label.setText(pointsDiscount);

        return label;
    }

    @Override
    public View getDropDownView(int position, View convertView, ViewGroup parent) {

        TextView label = (TextView) super.getDropDownView(position, convertView, parent);
        label.setTextColor(Color.BLACK);

        String pointsDiscount = values.get(position) + " " + context.getString(R.string.points)
                + " - " + (float) values.get(position) / (float) settings.getPointsRedeem()
                + " " + context.getString(R.string.egp);

        label.setText(pointsDiscount);

        return label;
    }
}