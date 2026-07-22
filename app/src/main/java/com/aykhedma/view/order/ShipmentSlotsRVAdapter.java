package com.aykhedma.view.order;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import com.aykhedma.helper.Utils;
import com.aykhedma.model.Day;
import com.aykhedma.model.ShipmentSlot;
import com.aykhedma.R;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class ShipmentSlotsRVAdapter extends RecyclerView.Adapter<ShipmentSlotsRVAdapter.ViewHolder> {

    Context context;
    private ArrayList<ShipmentSlot> shipmentSlots;
    private int selected = 0;
    private Day day;

    // Sun. 10/02 from 08:00 PM to 10:00 PM
    //EEEEE dd MMMMM yyyy HH:mm:ss.SSSZ
    SimpleDateFormat dateFormat = new SimpleDateFormat("EEE MM/dd", Locale.getDefault());
    SimpleDateFormat timeFormat = new SimpleDateFormat("hh:mm a", Locale.getDefault());

    public ShipmentSlotsRVAdapter(Context context, ArrayList<ShipmentSlot> shipmentSlots) {
        this.context = context;
        this.shipmentSlots = shipmentSlots;
    }

    public void setShipmentSlots(ArrayList<ShipmentSlot> shipmentSlots) {
        this.shipmentSlots = shipmentSlots;
        selected = 0;
    }

    @NonNull
    @Override
    public ShipmentSlotsRVAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.shipment_slot_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ShipmentSlotsRVAdapter.ViewHolder holder, int position) {

        ShipmentSlot shipmentSlot = shipmentSlots.get(position);
        try {
            Date date1 = Utils.dateFormat.parse(shipmentSlot.getFromTime());
            Date date2 = Utils.dateFormat.parse(shipmentSlot.getToTime());

            String date = dateFormat.format(date1)
                    + "\n"
                    + context.getString(R.string.from)
                    + " "
                    + timeFormat.format(date1)
                    + " "
                    + context.getString(R.string.to)
                    + " "
                    + timeFormat.format(date2);

            holder.slotBtn.setText(date);
        } catch (ParseException e) {
            e.printStackTrace();
        }

        holder.itemView.setOnClickListener(view -> {
            selected = position;
            Log.d("selll: ", String.valueOf(selected));
            notifyDataSetChanged();
        });

        if (position == selected) {
            holder.slotBtn.setTextColor(context.getResources().getColor(R.color.colorAppGreen));
            holder.itemView.setBackgroundResource(R.drawable.view_shape_green);
            holder.selectIV.setImageResource(R.drawable.ic_picked_green);
        }
        else {
            holder.slotBtn.setTextColor(context.getResources().getColor(R.color.colorAppGrey));
            holder.itemView.setBackgroundResource(R.drawable.view_shape_grey);
            holder.selectIV.setImageResource(R.drawable.ic_unpicked_dim);
        }
    }

    @Override
    public int getItemCount() {
        return shipmentSlots.size();
    }

    public int getSelected() {
        return selected;
    }

    public class ViewHolder extends RecyclerView.ViewHolder {

        ImageView selectIV;
        TextView slotBtn;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            selectIV = itemView.findViewById(R.id.selectIV);
            slotBtn = itemView.findViewById(R.id.slotBtn);
        }
    }
}
