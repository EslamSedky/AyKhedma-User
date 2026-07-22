package com.aykhedma.view.custom;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import com.aykhedma.R;


public class CustomSpinnerAdapter extends BaseAdapter {

    Context context;
    private int marketIcons[];
    private String[] marketNames;
    private String[] productNumber;
    private LayoutInflater inflater;

    public CustomSpinnerAdapter(Context context, int[] marketIcons, String[] marketNames, String[] productNumber) {
        this.context = context;
        this.marketIcons = marketIcons;
        this.marketNames = marketNames;
        this.productNumber = productNumber;
        inflater = (LayoutInflater.from(context));
    }

    @Override
    public int getCount() {
        return marketIcons.length;
    }

    @Override
    public Object getItem(int i) {
        return null;
    }

    @Override
    public long getItemId(int i) {
        return 0;
    }

    @SuppressLint({"ViewHolder", "InflateParams"})
    @Override
    public View getView(int i, View view, ViewGroup viewGroup) {
        view = inflater.inflate(R.layout.custom_spinner_item, null);
        ImageView icon = view.findViewById(R.id.photo);
        TextView names =view.findViewById(R.id.market);
        TextView number =view.findViewById(R.id.productNumber);
        icon.setImageResource(marketIcons[i]);
        names.setText(marketNames[i]);
        number.setText("عدد المنتجات : " + productNumber[i]);
        return view;
    }
}