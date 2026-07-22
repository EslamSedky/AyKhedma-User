package com.aykhedma.view.order;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import com.aykhedma.model.Payment;
import com.aykhedma.R;

import java.util.ArrayList;

public class PaymentRecyclerViewAdapter extends RecyclerView.Adapter<PaymentRecyclerViewAdapter.ViewHolder> {

    private int listItemLayout;
    private ArrayList<Payment> itemList;
    private int selectedPosition = 0;

    public PaymentRecyclerViewAdapter(int listItemLayout, ArrayList<Payment> itemList) {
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
        TextView item = viewHolder.payment;
        item.setText(itemList.get(i).getName());
        ImageView image = viewHolder.selectImage;
        image.setImageDrawable(itemList.get(i).getImage());


        if (i == selectedPosition){

            image.setImageDrawable(viewHolder.itemView.getResources().getDrawable(R.drawable.ic_picked_green));

            item.setTextColor(viewHolder.itemView.getResources().getColor(R.color.colorAppGreen));

        }else{

            image.setImageDrawable(viewHolder.itemView.getResources().getDrawable(R.drawable.ic_unpicked_dim));

            item.setTextColor(viewHolder.itemView.getResources().getColor(R.color.colorAppGrey));

        }
    }

    @Override
    public int getItemCount() {
        return itemList.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {

        private TextView payment;
        private ImageView selectImage;

        ViewHolder(@NonNull View itemView) {
            super(itemView);

            itemView.setOnClickListener(this);
            payment = itemView.findViewById(R.id.name);
            selectImage = itemView.findViewById(R.id.selectImage);

        }

        @Override
        public void onClick(View v) {

            selectedPosition = getAdapterPosition();
            notifyDataSetChanged();

        }

    }
}