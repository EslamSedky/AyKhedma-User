package com.aykhedma.view.store;

import android.content.Context;
import android.content.Intent;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import com.aykhedma.api.API;
import com.aykhedma.model.Product;
import com.aykhedma.R;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;
import java.util.Locale;

public class FavouriteItemRecyclerViewAdapter extends RecyclerView.Adapter<FavouriteItemRecyclerViewAdapter.ViewHolder> {

    Context context;
    private int listItemLayout;
    private ArrayList<Product> itemList;

    FavouriteProductListener favouriteProductListener;

    public interface FavouriteProductListener {
        void onFavouriteClick(int position);
    }

    public FavouriteItemRecyclerViewAdapter(Context context, int listItemLayout, ArrayList<Product> itemList, FavouriteProductListener favouriteProductListener) {
        this.context = context;
        this.listItemLayout = listItemLayout;
        this.itemList = itemList;
        this.favouriteProductListener = favouriteProductListener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        View view = LayoutInflater.from(viewGroup.getContext()).inflate(listItemLayout, viewGroup, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull final ViewHolder viewHolder, int i) {

        Picasso.get()
                .load(API.SERVER + itemList.get(i).getImg())
                .placeholder(R.drawable.placeholder_logo)
                .into(viewHolder.img);

        viewHolder.itemName.setText(itemList.get(i).getName());
        viewHolder.priceTV.setText(String.format(Locale.getDefault(), "%.2f %s", itemList.get(i).getPrice(), context.getString(R.string.egp)));

        viewHolder.favouriteIB.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                favouriteProductListener.onFavouriteClick(viewHolder.getAdapterPosition());
            }
        });

        viewHolder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                Intent intent = new Intent(view.getContext(), ItemDetailsActivity.class);
                intent.putExtra("product", itemList.get(viewHolder.getAdapterPosition()));
                view.getContext().startActivity(intent);

            }
        });
    }

    @Override
    public int getItemCount() {
        return itemList.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {

        public TextView itemName, priceTV;
        private ImageButton favouriteIB;
        private ImageView img;


        ViewHolder(@NonNull View itemView) {
            super(itemView);

            itemName = itemView.findViewById(R.id.itemName);
            favouriteIB = itemView.findViewById(R.id.favouriteIB);
            img = itemView.findViewById(R.id.imgIV);
            priceTV = itemView.findViewById(R.id.priceTV);
        }
    }
}