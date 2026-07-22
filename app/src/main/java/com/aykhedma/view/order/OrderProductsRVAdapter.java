package com.aykhedma.view.order;

import android.content.Intent;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import com.aykhedma.api.API;
import com.aykhedma.model.Product;
import com.aykhedma.view.store.ItemDetailsActivity;
import com.aykhedma.R;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;
import java.util.Locale;

import io.realm.Realm;

public class OrderProductsRVAdapter extends RecyclerView.Adapter<OrderProductsRVAdapter.ViewHolder> {

    private int listItemLayout;
    private ArrayList<Product> itemList;
    private Realm realm = Realm.getDefaultInstance();


    public OrderProductsRVAdapter(int listItemLayout, ArrayList<Product> itemList) {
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
    public void onBindViewHolder(@NonNull final ViewHolder viewHolder, int i) {

        final Product product = itemList.get(i);

        Picasso.get()
                .load(API.SERVER + product.getImg())
                .placeholder(R.drawable.placeholder_logo)
                .into(viewHolder.img);

        viewHolder.itemName.setText(product.getName());
        viewHolder.counterTV.setText(String.format(Locale.getDefault(), "%d", product.getQuantity()));
        viewHolder.priceTV.setText(String.format(Locale.getDefault(), "%.2f", product.getPrice() * product.getQuantity()));

        viewHolder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                Intent intent = new Intent(view.getContext(), ItemDetailsActivity.class);
                intent.putExtra("product", product);
                view.getContext().startActivity(intent);
            }
        });
    }

    @Override
    public int getItemCount() {
        return itemList.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {

        public TextView itemName, counterTV, priceTV;
        private ImageView img;

        ViewHolder(@NonNull View itemView) {
            super(itemView);

            itemName = itemView.findViewById(R.id.nameTV);
            counterTV = itemView.findViewById(R.id.quantityTV);
            priceTV = itemView.findViewById(R.id.priceTV);
            img = itemView.findViewById(R.id.imgIV);
        }
    }

}