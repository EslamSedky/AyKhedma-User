package com.aykhedma.view.store;

import android.content.Context;
import android.content.Intent;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import android.graphics.Paint;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.aykhedma.api.API;
import com.aykhedma.helper.Utils;
import com.aykhedma.model.Product;
import com.aykhedma.model.Store;
import com.aykhedma.R;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;
import java.util.Locale;

import io.realm.Realm;

public class ProductsRVAdapter extends RecyclerView.Adapter<ProductsRVAdapter.ViewHolder> {

    Context context;
    private int listItemLayout;
    private ArrayList<Product> itemList;
    private Realm realm = Realm.getDefaultInstance();
    ProductListener productListener;

    interface ProductListener {
        void updateCart();
    }

    public ProductsRVAdapter(Context context, int listItemLayout, ArrayList<Product> itemList) {
        this.context = context;
        this.listItemLayout = listItemLayout;
        this.itemList = itemList;
    }

    public void setProductListener(ProductListener productListener) {
        this.productListener = productListener;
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

        if (getProductFromCart(i) != null)
            product.setQuantity(getProductFromCart(i).getQuantity());

        Picasso.get()
                .load(API.SERVER + product.getImg())
                .placeholder(R.drawable.placeholder_logo)
                .into(viewHolder.img);

        viewHolder.itemName.setText(product.getName());
        viewHolder.counterTV.setText(String.format(Locale.getDefault(), "%d", product.getQuantity()));
        viewHolder.priceTV.setText(String.format(Locale.getDefault(), "%.2f %s", product.getPrice(), context.getString(R.string.egp)));

        if (product.getQuantity() == 0){
            viewHolder.counterRelativeLayout.setVisibility(View.GONE);
            viewHolder.buttonBasket.setVisibility(View.VISIBLE);
        }
        else {
            viewHolder.counterRelativeLayout.setVisibility(View.VISIBLE);
            viewHolder.buttonBasket.setVisibility(View.GONE);
        }

        if (product.getDiscount() != 0) {
            viewHolder.discountPriceTV.setVisibility(View.VISIBLE);
            viewHolder.discountPriceTV.setText(String.format(Locale.getDefault(), "%.2f %s", product.getPrice() - product.getDiscount(), context.getString(R.string.egp)));
            viewHolder.priceTV.setTextColor(context.getResources().getColor(R.color.colorAppRed));
            viewHolder.priceTV.setPaintFlags(viewHolder.priceTV.getPaintFlags()| Paint.STRIKE_THRU_TEXT_FLAG);
        }
        else {
            viewHolder.discountPriceTV.setVisibility(View.GONE);
            viewHolder.priceTV.setTextColor(context.getResources().getColor(R.color.colorAppGreen));
        }

        if (product.getStore().getStockEnabled() == 1 && product.getStock() <= 0) {
            viewHolder.buttonBasket.setCompoundDrawablesRelativeWithIntrinsicBounds(0, 0, 0, 0);
            viewHolder.buttonBasket.setText(R.string.out_of_stock);
            viewHolder.buttonBasket.setEnabled(false);
        }
        else {
            viewHolder.buttonBasket.setCompoundDrawablesRelativeWithIntrinsicBounds(0, 0, R.drawable.ic_add_red, 0);
            viewHolder.buttonBasket.setText(R.string.add);
            viewHolder.buttonBasket.setEnabled(true);
        }

        viewHolder.buttonBasket.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                product.setQuantity(1);
                if (updateCart(viewHolder.getAdapterPosition())) {
                    product.setQuantity(0);
                    return;
                }
                viewHolder.counterTV.setText(String.valueOf(product.getQuantity()));
                viewHolder.counterRelativeLayout.setVisibility(View.VISIBLE);
                viewHolder.buttonBasket.setVisibility(View.GONE);
            }
        });

        viewHolder.imageButtonUp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                if (product.getStore().getStockEnabled() == 1 && product.getQuantity() < product.getStock()) {
                    product.setQuantity(product.getQuantity() + 1);
                }
                else if (product.getStore().getStockEnabled() == 0) {
                    product.setQuantity(product.getQuantity() + 1);
                }

                if (updateCart(viewHolder.getAdapterPosition())) {
                    product.setQuantity(product.getQuantity() - 1);
                    return;
                }
                viewHolder.counterTV.setText(String.valueOf(product.getQuantity()));
            }
        });

        viewHolder.imageButtonDown.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                if (product.getQuantity() > 0) {

                    product.setQuantity(product.getQuantity() - 1);

                    if(updateCart(viewHolder.getAdapterPosition())) {
                        product.setQuantity(product.getQuantity() + 1);
                        return;
                    }
                    viewHolder.counterTV.setText(String.valueOf(product.getQuantity()));
                }

                if (product.getQuantity() == 0) {
                    viewHolder.counterRelativeLayout.setVisibility(View.GONE);
                    viewHolder.buttonBasket.setVisibility(View.VISIBLE);
                    deleteFromCart(viewHolder.getAdapterPosition());
                }
            }
        });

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

        public TextView itemName, counterTV, priceTV, discountPriceTV;
        private Button buttonBasket;
        private RelativeLayout counterRelativeLayout;
        private ImageButton imageButtonUp, imageButtonDown;
        private ImageView img;


        ViewHolder(@NonNull View itemView) {
            super(itemView);

            itemName = itemView.findViewById(R.id.nameTV);
            buttonBasket = itemView.findViewById(R.id.buttonBasket);
            imageButtonUp = itemView.findViewById(R.id.ButtonUp);
            imageButtonDown = itemView.findViewById(R.id.ButtonDown);
            counterTV = itemView.findViewById(R.id.counterTV);
            priceTV = itemView.findViewById(R.id.priceTV);
            img = itemView.findViewById(R.id.imgIV);
            discountPriceTV = itemView.findViewById(R.id.discountPriceTV);

            counterRelativeLayout = itemView.findViewById(R.id.counterRelativeLayout);
            counterRelativeLayout.setVisibility(View.INVISIBLE);
        }
    }

    private Product getProductFromCart(int position) {
        return realm.where(Product.class).equalTo("id", itemList.get(position).getId()).findFirst();
    }

    private void deleteFromCart(int position) {

        Product productToDelete = realm.where(Product.class).equalTo("id", itemList.get(position).getId()).findFirst();

        realm.executeTransaction(new Realm.Transaction() {
            @Override
            public void execute(Realm realm) {
                if (productToDelete != null)
                    productToDelete.deleteFromRealm();

                productListener.updateCart();
            }
        });
    }

    private boolean updateCart(int position) {

        Product product = itemList.get(position);
        Store store = realm.where(Store.class).findFirst();

        if (store == null) {
            realm.executeTransaction(new Realm.Transaction() {
                @Override
                public void execute(Realm realm) {

                    realm.copyToRealmOrUpdate(itemList.get(position));
                    realm.copyToRealmOrUpdate(itemList.get(position).getStore());
                    productListener.updateCart();
                }
            });
        }
        else if (product.getStore().getId() == store.getId()) {
            realm.executeTransaction(new Realm.Transaction() {
                @Override
                public void execute(Realm realm) {
                    realm.copyToRealmOrUpdate(itemList.get(position));
                    productListener.updateCart();
                }
            });
        }
        else {
            Utils.showToast(context, context.getString(R.string.cart_has_another_store));
            return true;
        }

        return false;
    }
}