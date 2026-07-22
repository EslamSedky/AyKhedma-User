package com.aykhedma.view.store;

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
import com.aykhedma.R;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;

public class SimilarProductsRVAdapter extends RecyclerView.Adapter<SimilarProductsRVAdapter.ViewHolder> {

    private int listItemLayout;
    private ArrayList<Product> itemList;

    public SimilarProductsRVAdapter(int listItemLayout, ArrayList<Product> itemList) {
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

        final Product product = itemList.get(i);

        Picasso.get()
                .load(API.SERVER + product.getImg())
                .into(viewHolder.imgIV);

        viewHolder.productName.setText(product.getName());
        viewHolder.priceTV.setText(String.valueOf(product.getPrice()));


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

    public class ViewHolder extends RecyclerView.ViewHolder{

        TextView productName, priceTV;
        ImageView imgIV;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            productName = itemView.findViewById(R.id.nameTV);
            priceTV = itemView.findViewById(R.id.priceTV);
            imgIV = itemView.findViewById(R.id.imgIV);
        }

    }

}