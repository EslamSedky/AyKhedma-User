package com.aykhedma.view.tickets;

import android.content.Intent;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.aykhedma.model.Ticket;
import com.aykhedma.R;

import java.util.ArrayList;

public class TicketRVAdapter extends RecyclerView.Adapter<TicketRVAdapter.ViewHolder> {

    private int listItemLayout;
    private ArrayList<Ticket> itemList;

    public TicketRVAdapter(int listItemLayout, ArrayList<Ticket> itemList) {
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

        viewHolder.caseNumber.setText(String.valueOf(itemList.get(i).getId()));
        viewHolder.title.setText(itemList.get(i).getTitle());

        switch (itemList.get(i).getStatus()){
            case 1:
                viewHolder.status.setText(itemList.get(i).getStatusLbl());
                viewHolder.status.setBackgroundResource(R.drawable.view_shape_yellow_all_2_radius);
                break;
            case 2:
                viewHolder.status.setText(itemList.get(i).getStatusLbl());
                viewHolder.status.setBackgroundResource(R.drawable.view_shape_green_all_2_radius);
                break;
        }

        viewHolder.date.setText(itemList.get(i).getDate());

        viewHolder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                Intent intent = new Intent(view.getContext(), TicketDetailsActivity.class);
                intent.putExtra("ticket", itemList.get(viewHolder.getAdapterPosition()));
                view.getContext().startActivity(intent);
            }
        });
    }

    @Override
    public int getItemCount() {
        return itemList.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {

        public TextView caseNumber, title, status, date;

        ViewHolder(@NonNull View itemView) {
            super(itemView);

            caseNumber = itemView.findViewById(R.id.ticketNoTV);
            title = itemView.findViewById(R.id.ticketTitleTV);
            status = itemView.findViewById(R.id.ticketStatusTV);
            date = itemView.findViewById(R.id.ticketDateTV);
        }

    }
}