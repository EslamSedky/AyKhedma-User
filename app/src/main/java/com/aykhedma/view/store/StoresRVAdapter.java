package com.aykhedma.view.store;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.aykhedma.R;
import com.aykhedma.api.API;
import com.aykhedma.model.Store;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;

public class StoresRVAdapter extends RecyclerView.Adapter<StoresRVAdapter.ViewHolder> {

    Context context;
    private int listItemLayout;
    private ArrayList<Store> itemList;

    public StoresRVAdapter(Context context, int listItemLayout, ArrayList<Store> itemList) {
        this.listItemLayout = listItemLayout;
        this.itemList = itemList;
        this.context = context;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        View view = LayoutInflater.from(viewGroup.getContext()).inflate(listItemLayout, viewGroup, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder viewHolder, int i) {

        Picasso.get()
                .load(API.SERVER + itemList.get(i).getLogo())
                .placeholder(R.drawable.placeholder_logo)
                .into(viewHolder.logoIV);

        viewHolder.storeName.setText(itemList.get(i).getName());
        String timeStr = itemList.get(i).getDeliveryTime() + " " + context.getString(R.string.delivery_time2);
        viewHolder.deliveryTimeTV.setText(timeStr);

        viewHolder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(context, StoreCategoriesActivity.class);
                intent.putExtra("store", itemList.get(i));
                context.startActivity(intent);
            }
        });
    }

    @Override
    public int getItemCount() {
        return itemList.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {

        public TextView storeName, deliveryTimeTV;
        ImageView logoIV;
        RatingBar ratingBar;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            storeName = itemView.findViewById(R.id.storeName);
            deliveryTimeTV = itemView.findViewById(R.id.deliveryTimeTV);
            logoIV = itemView.findViewById(R.id.logoIV);
            ratingBar = itemView.findViewById(R.id.ratingRB);
        }

    }
}