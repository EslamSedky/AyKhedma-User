package com.aykhedma.view.store;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RatingBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.aykhedma.R;
import com.aykhedma.model.Review;

import java.util.ArrayList;

public class ReviewsRVAdapter extends RecyclerView.Adapter<ReviewsRVAdapter.ViewHolder> {

    private int listItemLayout;
    private ArrayList<Review> itemList;

    public ReviewsRVAdapter(int listItemLayout, ArrayList<Review> itemList) {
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

        Review review = itemList.get(i);

        viewHolder.contentTV.setText(review.getContent());
        viewHolder.dateTimeTV.setText(review.getDateTime());
        viewHolder.ratingRB.setRating(review.getRating());
    }

    @Override
    public int getItemCount() {
        return itemList.size();
    }

    class ViewHolder extends RecyclerView.ViewHolder {

        TextView contentTV, dateTimeTV;
        RatingBar ratingRB;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            contentTV = itemView.findViewById(R.id.contentTV);
            dateTimeTV = itemView.findViewById(R.id.dateTimeTV);
            ratingRB = itemView.findViewById(R.id.ratingRB);
        }

    }

}