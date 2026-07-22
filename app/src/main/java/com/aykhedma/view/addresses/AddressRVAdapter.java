package com.aykhedma.view.addresses;

import android.content.Context;
import android.preference.PreferenceManager;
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
import com.aykhedma.model.Address;

import java.util.ArrayList;
import java.util.Locale;

public class AddressRVAdapter extends RecyclerView.Adapter<AddressRVAdapter.ViewHolder> {

    Context context;
    private int listItemLayout;
    private ArrayList<Address> itemList;
    private int selectedPosition = -1;
    private boolean selectable = false;
    OnItemSelectedListener onItemSelectedListener;

    public interface OnItemSelectedListener{
        void onRemove(int position);
    }

    public AddressRVAdapter(Context context, int listItemLayout, ArrayList<Address> itemList, boolean selectable, OnItemSelectedListener onItemSelectedListener) {
        this.context = context;
        this.listItemLayout = listItemLayout;
        this.itemList = itemList;
        this.selectable = selectable;
        this.onItemSelectedListener = onItemSelectedListener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        View view = LayoutInflater.from(viewGroup.getContext()).inflate(listItemLayout, viewGroup, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull final ViewHolder viewHolder, int i) {

        Address address = itemList.get(i);

        String addressDetails = context.getString(R.string.address_details, address.getApartment(),
                String.valueOf(address.getFloor()), address.getBuilding(), address.getStreet(), address.getLocation().name);
        viewHolder.details.setText(addressDetails);
        viewHolder.selectImage.setImageDrawable(itemList.get(i).getImage());

        viewHolder.deleteIB.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onItemSelectedListener.onRemove(viewHolder.getAdapterPosition());
            }
        });

        if (selectable) {

            if (i == selectedPosition){
                viewHolder.selectImage.setImageDrawable(viewHolder.itemView.getResources().getDrawable(R.drawable.ic_picked_green));
                viewHolder.details.setTextColor(viewHolder.itemView.getResources().getColor(R.color.colorAppGreen));
            }
            else{
                viewHolder.selectImage.setImageDrawable(viewHolder.itemView.getResources().getDrawable(R.drawable.ic_unpicked_dim));
                viewHolder.details.setTextColor(viewHolder.itemView.getResources().getColor(R.color.colorAppGrey));
            }

            if (itemList.get(i).isInZone()) {
                viewHolder.itemView.setEnabled(true);
                viewHolder.outOfZoneTV.setVisibility(View.GONE);
            }
            else {
                viewHolder.itemView.setEnabled(false);
                viewHolder.outOfZoneTV.setVisibility(View.VISIBLE);
            }

            viewHolder.selectImage.setVisibility(View.VISIBLE);
        }
        else {
            viewHolder.selectImage.setVisibility(View.GONE);
            viewHolder.details.setTextColor(viewHolder.itemView.getResources().getColor(R.color.colorAppGreen));
        }

        viewHolder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                selectedPosition = viewHolder.getAdapterPosition();
                notifyDataSetChanged();
                PreferenceManager.getDefaultSharedPreferences(context)
                        .edit()
                        .putInt("address", itemList.get(selectedPosition).id)
                        .apply();
            }
        });
    }

    @Override
    public int getItemCount() {
        return itemList.size();
    }

    public int getSelectedPosition() {
        return selectedPosition;
    }

    public void setSelectedPosition(int selectedPosition) {
        this.selectedPosition = selectedPosition;
    }

    public class ViewHolder extends RecyclerView.ViewHolder {

        private TextView outOfZoneTV;
        private TextView details;
        private ImageView selectImage;
        private ImageButton deleteIB;

        ViewHolder(@NonNull View itemView) {
            super(itemView);

            outOfZoneTV = itemView.findViewById(R.id.outOfZoneTV);
            details = itemView.findViewById(R.id.details);
            selectImage = itemView.findViewById(R.id.selectIV);
            deleteIB = itemView.findViewById(R.id.deleteIB);

        }
    }
}