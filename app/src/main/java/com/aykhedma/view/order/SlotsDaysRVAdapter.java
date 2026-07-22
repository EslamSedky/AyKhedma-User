package com.aykhedma.view.order;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.aykhedma.R;
import com.aykhedma.helper.Utils;
import com.aykhedma.model.Day;
import com.aykhedma.model.ShipmentSlot;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class SlotsDaysRVAdapter extends RecyclerView.Adapter<SlotsDaysRVAdapter.ViewHolder> {

    Context context;
    private ArrayList<Day> dayArrayList;
    int selected = -1;
    private OnItemClickListener onItemClickListener;

    public interface OnItemClickListener {
        void onClick(int position);
    }

    public SlotsDaysRVAdapter(Context context, ArrayList<Day> dayArrayList, OnItemClickListener onItemClickListener) {
        this.context = context;
        this.dayArrayList = dayArrayList;
        this.onItemClickListener = onItemClickListener;
    }

    @NonNull
    @Override
    public SlotsDaysRVAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.shipment_day_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SlotsDaysRVAdapter.ViewHolder holder, int position) {

        Day day = dayArrayList.get(position);
        holder.dayBtn.setText(day.getName());

        holder.itemView.setOnClickListener(view -> {
            selected = position;
            onItemClickListener.onClick(position);
        });

        if (position == selected) {
            holder.dayBtn.setTextColor(context.getResources().getColor(R.color.colorAppWhite));
            holder.itemView.setBackgroundResource(R.drawable.view_shape_green_all);
        }
        else {
            holder.itemView.setBackgroundResource(R.drawable.view_shape_green);
            holder.dayBtn.setTextColor(context.getResources().getColor(R.color.colorAppGreen));
        }
    }

    @Override
    public int getItemCount() {
        return dayArrayList.size();
    }

    public int getSelected() {
        return selected;
    }

    public class ViewHolder extends RecyclerView.ViewHolder {

        Button dayBtn;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            dayBtn = itemView.findViewById(R.id.dayBtn);
        }
    }
}
