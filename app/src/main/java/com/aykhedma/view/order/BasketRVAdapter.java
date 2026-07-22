package com.aykhedma.view.order;

import android.content.Context;
import android.content.Intent;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import com.aykhedma.R;
import com.aykhedma.api.API;
import com.aykhedma.model.Product;
import com.aykhedma.model.Store;
import com.aykhedma.view.store.ItemDetailsActivity;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;
import java.util.Locale;

import io.realm.Realm;

public class BasketRVAdapter extends RecyclerView.Adapter<BasketRVAdapter.ViewHolder> {

    private Context context;
    private int listItemLayout;
    private ArrayList<Product> itemList;
    private Store store;
    private CartListener cartListener;

    public interface CartListener {
        void onUpdate(Product product);
        void onDelete(int position);
    }


    public BasketRVAdapter(Context context, int listItemLayout, ArrayList<Product> itemList, CartListener cartListener) {
        this.context = context;
        this.listItemLayout = listItemLayout;
        this.itemList = itemList;
        this.cartListener = cartListener;
    }

    public void setItemList(ArrayList<Product> itemList) {
        this.itemList = itemList;
        notifyDataSetChanged();
    }

    public void setStore(Store store) {
        this.store = store;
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
                .into(viewHolder.photoIV);

        viewHolder.itemName.setText(product.getName());
        viewHolder.counterTV.setText(String.format(Locale.getDefault(), "%d", product.getQuantity()));

        viewHolder.priceTV.setText(String.format(Locale.getDefault(), "%.2f",
                (product.getPrice() - product.getDiscount()) * product.getQuantity()));

        viewHolder.imageButtonUp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                if (store.getStockEnabled() == 1 && product.getQuantity() < product.getStock()) {
                    product.setQuantity(product.getQuantity() + 1);
                }
                else if (store.getStockEnabled() == 0) {
                    product.setQuantity(product.getQuantity() + 1);
                }

                viewHolder.counterTV.setText(String.format(Locale.getDefault(), "%d", product.getQuantity()));
                cartListener.onUpdate(product);

                notifyDataSetChanged();
            }
        });

        viewHolder.imageButtonDown.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {


                if (product.getQuantity() > 0){
                    product.setQuantity(product.getQuantity() - 1);
                    viewHolder.counterTV.setText(String.format(Locale.getDefault(), "%d", product.getQuantity()));
                    cartListener.onUpdate(product);

                    notifyDataSetChanged();
                }
            }
        });

        viewHolder.deleteItem.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                cartListener.onDelete(viewHolder.getAdapterPosition());
            }
        });

        viewHolder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(context, ItemDetailsActivity.class);
                intent.putExtra("product", product);
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(intent);
            }
        });
    }

    @Override
    public int getItemCount() {
        return itemList.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {

        ImageView photoIV;
        public TextView itemName, counterTV, priceTV;
        private ImageButton imageButtonUp, imageButtonDown, deleteItem ;


        ViewHolder(@NonNull View itemView) {
            super(itemView);

            photoIV = itemView.findViewById(R.id.photoIV);
            itemName = itemView.findViewById(R.id.nameTV);
            priceTV = itemView.findViewById(R.id.priceTV);
            imageButtonUp = itemView.findViewById(R.id.upIB);
            imageButtonDown = itemView.findViewById(R.id.downIB);
            counterTV = itemView.findViewById(R.id.quantityTV);
            deleteItem = itemView.findViewById(R.id.deleteIB);
        }
    }
}