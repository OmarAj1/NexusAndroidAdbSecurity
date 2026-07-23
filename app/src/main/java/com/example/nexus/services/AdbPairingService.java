package com.example.nexus.services;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.os.IBinder;
import androidx.core.app.NotificationCompat;
import androidx.core.app.RemoteInput;
import com.example.nexus.UserMainActivity;

public class AdbPairingService extends Service {
    private static final String CHANNEL_ID = "adb_pairing_channel";
    private static final int NOTIFICATION_ID = 999;
    public static final String ACTION_STOP = "com.example.nexus.STOP_PAIRING_SERVICE";

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && ACTION_STOP.equals(intent.getAction())) {
            stopForeground(true);
            stopSelf();
            return START_NOT_STICKY;
        }

        createNotificationChannel();
        startForeground(NOTIFICATION_ID, createNotification());
        return START_STICKY;
    }

    private void createNotificationChannel() {
        NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID, "ADB Pairing Service", NotificationManager.IMPORTANCE_HIGH);
        channel.setLockscreenVisibility(Notification.VISIBILITY_PUBLIC);
        NotificationManager manager = getSystemService(NotificationManager.class);
        if (manager != null) manager.createNotificationChannel(channel);
    }

    private Notification createNotification() {
        RemoteInput remoteInput = new RemoteInput.Builder(UserMainActivity.KEY_TEXT_REPLY)
                .setLabel("Type 6-digit Code...")
                .build();

        Intent replyIntent = new Intent(UserMainActivity.ACTION_PAIR_REPLY);
        replyIntent.setPackage(getPackageName());
        PendingIntent replyPendingIntent = PendingIntent.getBroadcast(
                this, 0, replyIntent, PendingIntent.FLAG_MUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);

        NotificationCompat.Action action = new NotificationCompat.Action.Builder(
                android.R.drawable.ic_menu_send, "SEND CODE", replyPendingIntent)
                .addRemoteInput(remoteInput)
                .setAllowGeneratedReplies(true)
                .build();

        return new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(com.example.nexus.R.mipmap.ic_launcher)
                .setContentTitle("Pairing Service Active")
                .setContentText("Enter the code from Wireless Debugging")
                .setPriority(NotificationCompat.PRIORITY_MAX)
                .setCategory(NotificationCompat.CATEGORY_SERVICE)
                .setOngoing(true)
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .addAction(action)
                .build();
    }

    @Override
    public IBinder onBind(Intent intent) { return null; }
}