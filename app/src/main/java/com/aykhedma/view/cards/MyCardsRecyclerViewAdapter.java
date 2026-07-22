package com.aykhedma.view.cards;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.aykhedma.R;
import com.aykhedma.model.MyCards;

import java.util.ArrayList;

public class MyCardsRecyclerViewAdapter extends RecyclerView.Adapter<MyCardsRecyclerViewAdapter.ViewHolder> {

    private int listItemLayout;
    private ArrayList<MyCards> cardList;

    public MyCardsRecyclerViewAdapter(int listItemLayout, ArrayList<MyCards> cardList) {
        this.listItemLayout = listItemLayout;
        this.cardList = cardList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        View view = LayoutInflater.from(viewGroup.getContext()).inflate(listItemLayout, viewGroup, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder viewHolder, int i) {
        TextView card = viewHolder.cardsNumber;
        card.setText(cardList.get(i).getNumber());
    }

    @Override
    public int getItemCount() {
        return cardList.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener{

        public TextView cardsNumber;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            itemView.setOnClickListener(this);
            cardsNumber = itemView.findViewById(R.id.cardsNumber);
        }

        @Override
        public void onClick(View v) {


        }
    }
}