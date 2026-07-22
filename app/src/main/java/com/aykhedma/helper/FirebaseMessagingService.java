package com.aykhedma.helper;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.os.CountDownTimer;
import android.preference.PreferenceManager;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;

import com.androidnetworking.AndroidNetworking;
import com.androidnetworking.common.ANRequest;
import com.androidnetworking.common.Priority;
import com.androidnetworking.error.ANError;
import com.androidnetworking.interfaces.JSONObjectRequestListener;
import com.aykhedma.R;
import com.aykhedma.api.API;
import com.aykhedma.model.Order;
import com.aykhedma.model.Ticket;
import com.aykhedma.view.home.HomeActivity;
import com.aykhedma.view.order.OrderDetailsActivity;
import com.aykhedma.view.profile.SignInActivity;
import com.aykhedma.view.tickets.TicketDetailsActivity;
import com.google.firebase.messaging.RemoteMessage;

import org.json.JSONException;
import org.json.JSONObject;

import java.text.ParseException;

public class FirebaseMessagingService extends com.google.firebase.messaging.FirebaseMessagingService {

    @Override
    public void onNewToken(@NonNull String s) {
        super.onNewToken(s);
        Log.d("fcmToken", s);
    }

    @Override
    public void onMessageReceived(RemoteMessage remoteMessage) {

        // TODO(developer): Handle FCM messages here.
        Log.d("fcmMsg", "From: " + remoteMessage.getFrom());

        // Check if message contains a data payload.
        if (remoteMessage.getData().size() > 0) {
            Log.d("fcmMsg", "Message data payload: " + remoteMessage.getData());
            sendNotification(remoteMessage.getData().get("message"), new Intent(this, HomeActivity.class));

//            if (/* Check if data needs to be processed by long running job */ true) {
//                // For long-running tasks (10 seconds or more) use WorkManager.
//                scheduleJob();
//            } else {
//                // Handle message within 10 seconds
//                handleNow();
//            }

        }

        // Check if message contains a notification payload.
        if (remoteMessage.getNotification() != null) {
            Log.d("fcmMsg", "Message Notification title: " + remoteMessage.getNotification().getTitle());
            Log.d("fcmMsg", "Message Notification Body: " + remoteMessage.getNotification().getBody());
            try {
                JSONObject jsonObject = new JSONObject(remoteMessage.getNotification().getBody());
                Intent intent;
                switch (remoteMessage.getNotification().getTitle()) {
                    case "order_delivered":
                        intent = new Intent(this, OrderDetailsActivity.class);
                        intent.putExtra("order", Order.parseOrder(jsonObject));
                        sendNotification(getString(R.string.order_delivered), intent);
                        break;
                    case "order_cancelled":
                        intent = new Intent(this, OrderDetailsActivity.class);
                        intent.putExtra("order", Order.parseOrder(jsonObject));
                        sendNotification(getString(R.string.order_cancelled), intent);
                        break;

                    case "driver_accept_order":
                        intent = new Intent(this, OrderDetailsActivity.class);
                        intent.putExtra("order", Order.parseOrder(jsonObject));
                        sendNotification(getString(R.string.order_accepted), intent);
                        break;

                    case "driver_cancel_order":
                        intent = new Intent(this, OrderDetailsActivity.class);
                        intent.putExtra("order", Order.parseOrder(jsonObject));
                        sendNotification(getString(R.string.order_cancelled_driver), intent);
                        break;

                    case "new_order":
                        intent = new Intent(this, OrderDetailsActivity.class);
                        intent.putExtra("order", Order.parseOrder(jsonObject));
                        sendNotification(getString(R.string.order_submitted), intent);
                        break;

                    case "new_ticket_opened":
                        intent = new Intent(this, TicketDetailsActivity.class);
                        intent.putExtra("ticket", Ticket.parseTicket(jsonObject));
                        sendNotification(getString(R.string.ticket_submitted), intent);
                        break;

                    default:
                        intent = new Intent(this, HomeActivity.class);
                        sendNotification(remoteMessage.getNotification().getBody(), intent);
                }
            } catch (JSONException | ParseException e) {
                e.printStackTrace();
            }
        }

        // Also if you intend on generating your own notifications as a result of a received FCM
        // message, here is where that should be initiated. See sendNotification method below.
    }

    /**
     * Create and show a simple notification containing the received FCM message.
     *
     * @param messageBody FCM message body received.
     */
    private void sendNotification(String messageBody, Intent intent) {
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pendingIntent = PendingIntent.getActivity(this, 0 /* Request code */, intent,
                PendingIntent.FLAG_ONE_SHOT | PendingIntent.FLAG_IMMUTABLE);

        String channelId = getString(R.string.default_notification_channel_id);
        Uri defaultSoundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
        NotificationCompat.Builder notificationBuilder =
                new NotificationCompat.Builder(this, channelId)
                        .setSmallIcon(R.drawable.ic_launcher)
                        .setContentTitle(getString(R.string.app_name))
                        .setContentText(messageBody)
                        .setAutoCancel(true)
                        .setSound(defaultSoundUri)
                        .setContentIntent(pendingIntent);

        NotificationManager notificationManager =
                (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);

        // Since android Oreo notification channel is needed.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(channelId,
                    "Channel human readable title",
                    NotificationManager.IMPORTANCE_DEFAULT);
            notificationManager.createNotificationChannel(channel);
        }

        notificationManager.notify(0 /* ID of notification */, notificationBuilder.build());
    }
}
