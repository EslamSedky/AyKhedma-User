package com.aykhedma.view.order;

import android.content.Context;
import android.content.Intent;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.aykhedma.model.Order;
import com.aykhedma.R;

import java.util.ArrayList;
import java.util.Locale;

public class OrdersRVAdapter extends RecyclerView.Adapter<OrdersRVAdapter.ViewHolder> {

    Context context;
    private int listItemLayout;
    private ArrayList<Order> itemList;

    public OrdersRVAdapter(Context context, int listItemLayout, ArrayList<Order> itemList) {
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

        final Order order = itemList.get(i);

        viewHolder.orderName.setText(String.format(Locale.getDefault(), "%s %d", context.getString(R.string.order), itemList.get(i).getId()));
        viewHolder.timeTV.setText(order.getDate());
        viewHolder.priceTV.setText(String.format(Locale.getDefault(), "%.2f %s", order.getTotalPrice() - order.getDiscount(), context.getString(R.string.egp)));
        viewHolder.statusTV.setText(order.getStatus());

        // delivered
        if (order.getStatusCode() == 6){
            viewHolder.statusTV.setBackgroundResource(R.drawable.view_shape_green_all_2_radius);
            viewHolder.statusTV.setTextColor(context.getResources().getColor(R.color.colorAppWhite));
        }
        // cancelled
        else if (order.getStatusCode() == 5){
            viewHolder.statusTV.setBackgroundResource(R.drawable.view_shape_red_all_2_radius);
            viewHolder.statusTV.setTextColor(context.getResources().getColor(R.color.colorAppWhite));
        }
        // pending
        else {
            viewHolder.statusTV.setBackgroundResource(R.drawable.view_shape_yellow_all_2_radius);
            viewHolder.statusTV.setTextColor(context.getResources().getColor(R.color.colorAppDark));
        }

        viewHolder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                Intent intent = new Intent(view.getContext(), OrderDetailsActivity.class);
                intent.putExtra("order", order);
                view.getContext().startActivity(intent);
            }
        });
    }

    @Override
    public int getItemCount() {
        return itemList.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {

        public TextView orderName, statusTV, timeTV, priceTV;

        ViewHolder(@NonNull View itemView) {
            super(itemView);

            orderName = itemView.findViewById(R.id.orderName);
            statusTV = itemView.findViewById(R.id.statusTV);
            timeTV = itemView.findViewById(R.id.time);
            priceTV = itemView.findViewById(R.id.priceTV);
        }

        @Override
        public void onClick(View v) {


        }
    }
}