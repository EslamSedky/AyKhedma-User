package com.aykhedma.view.store;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import com.aykhedma.api.API;
import com.aykhedma.model.Category;
import com.aykhedma.R;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;

public class CategoryRecyclerViewAdapter extends RecyclerView.Adapter<CategoryRecyclerViewAdapter.ViewHolder> {

    private int listItemLayout;
    private ArrayList<Category> itemList;

    CategoryClickListener categoryClickListener;

    public interface CategoryClickListener {
        void onCategorySelected(Category category);
    }

    public CategoryRecyclerViewAdapter(int listItemLayout, ArrayList<Category> itemList, CategoryClickListener categoryClickListener) {
        this.listItemLayout = listItemLayout;
        this.itemList = itemList;
        this.categoryClickListener = categoryClickListener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        View view = LayoutInflater.from(viewGroup.getContext()).inflate(listItemLayout, viewGroup, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull final ViewHolder viewHolder, int i) {

        viewHolder.categoryName.setText(itemList.get(i).getName());

        Picasso.get()
                .load(API.SERVER + itemList.get(i).getImg())
                .placeholder(R.drawable.placeholder_logo)
                .into(viewHolder.imageIV);

        viewHolder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                categoryClickListener.onCategorySelected(itemList.get(viewHolder.getAdapterPosition()));
            }
        });
    }

    @Override
    public int getItemCount() {
        return itemList.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {

        private TextView categoryName;
        private ImageView imageIV;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            categoryName = itemView.findViewById(R.id.nameTV);
            imageIV = itemView.findViewById(R.id.imageIV);
        }

    }
}