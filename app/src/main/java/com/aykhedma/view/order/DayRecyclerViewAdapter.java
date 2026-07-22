package com.aykhedma.view.order;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.aykhedma.R;
import com.aykhedma.model.Day;

import java.util.ArrayList;

public class DayRecyclerViewAdapter extends RecyclerView.Adapter<DayRecyclerViewAdapter.ViewHolder> {

    private int listItemLayout;
    private ArrayList<Day> itemList;

    public DayRecyclerViewAdapter(int listItemLayout, ArrayList<Day> itemList) {
        this.listItemLayout = listItemLayout;
        this.itemList = itemList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        View view = LayoutInflater.from(viewGroup.getContext()).inflate(listItemLayout, viewGroup, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder viewHolder, int i) {
        TextView dayTV = viewHolder.dayTV;
        dayTV.setText(itemList.get(i).getName());
    }

    @Override
    public int getItemCount() {
        return itemList.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {

        private TextView dayTV;

        ViewHolder(@NonNull View itemView) {
            super(itemView);

            dayTV = itemView.findViewById(R.id.dayTV);
            itemView.setOnClickListener(this);

        }

        @Override
        public void onClick(View v) {
            itemList.remove(getAdapterPosition());
            notifyItemRemoved(getAdapterPosition());
            notifyItemRangeChanged(getAdapterPosition(),itemList.size());
        }
    }

}