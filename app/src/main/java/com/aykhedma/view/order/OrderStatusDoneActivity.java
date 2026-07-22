package com.aykhedma.view.order;

import android.content.Context;
import android.content.Intent;
import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import com.aykhedma.helper.LocaleHelper;
import com.aykhedma.R;
import com.aykhedma.model.Order;
import com.aykhedma.view.home.HomeActivity;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class OrderStatusDoneActivity extends AppCompatActivity {

    TextView orderMsgTV;
    Button goToMainBtn, goToOrdersBtn;
    Order order;

    SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
    SimpleDateFormat minimizedDateFormat = new SimpleDateFormat("EEE, dd/MM hh:mm a", Locale.getDefault());

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(LocaleHelper.onAttach(base));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_status_done);

        if (getIntent().hasExtra("order"))
            order = getIntent().getParcelableExtra("order");

        goToMainBtn = findViewById(R.id.goToMainButton);
        orderMsgTV = findViewById(R.id.orderMsgTV);
        goToOrdersBtn = findViewById(R.id.goToOrdersBtn);

        goToMainBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(getBaseContext(), HomeActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                finish();
            }
        });

        goToOrdersBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(getBaseContext(), MyOrdersActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                finish();
            }
        });

        String deliveryTime = "";
        try {
            Date date = dateFormat.parse(order.getDeliveryDate());
            deliveryTime = minimizedDateFormat.format(date);
        } catch (ParseException e) {
            e.printStackTrace();
        }
        String msg = getString(R.string.order_no, order.getId());
        if (order.getStore().getType() == 2)
            msg += "\n" + getString(R.string.shipment_no, order.getShipmentId());

        msg += "\n" + getString(R.string.expected_delivery_time, deliveryTime);

        orderMsgTV.setText(msg);
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        Intent intent = new Intent(this, HomeActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }
}