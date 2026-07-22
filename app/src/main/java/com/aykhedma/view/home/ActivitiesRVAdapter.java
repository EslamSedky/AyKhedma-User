package com.aykhedma.view.home;

import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.aykhedma.R;
import com.aykhedma.model.Activity;
import com.aykhedma.api.API;
import com.aykhedma.view.store.StoreCategoriesActivity;
import com.aykhedma.view.store.StoresActivity;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;

public class ActivitiesRVAdapter extends RecyclerView.Adapter<ActivitiesRVAdapter.ViewHolder> {

    private Context context;
    private ArrayList<Activity> activityArrayList;

    public ActivitiesRVAdapter(Context context, ArrayList<Activity> activityArrayList) {
        this.context = context;
        this.activityArrayList = activityArrayList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        return new ViewHolder(LayoutInflater.from(context).inflate(R.layout.activity_item, viewGroup, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder viewHolder, int i) {

        final Activity activity = activityArrayList.get(i);

        viewHolder.nameTV.setText(activity.name);
        Picasso.get().load(API.SERVER + activity.image).into(viewHolder.iconIV);

        viewHolder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                Intent intent = new Intent(context, StoresActivity.class);
                intent.putExtra("activity", activity.id);
                context.startActivity(intent);
            }
        });
    }

    @Override
    public int getItemCount() {
        return activityArrayList.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {

        ImageView iconIV;
        TextView nameTV;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            iconIV = itemView.findViewById(R.id.iconIV);
            nameTV = itemView.findViewById(R.id.nameTV);
        }
    }
}
