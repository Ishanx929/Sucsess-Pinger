package com.ishansandeepa.zeropinger;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.os.Build;
import android.os.IBinder;

import androidx.core.app.NotificationCompat;

import java.net.InetAddress;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class PingService extends Service {
    public static final String CHANNEL_ID = "ZeroPingerChannel";
    public static final String ACTION_LOG = "com.ishansandeepa.zeropinger.LOG";
    public static volatile boolean isRunning = false;

    private Thread pingThread;

    @Override
    public void onCreate() {
        super.onCreate();
        createNotificationChannel();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        String host = intent != null ? intent.getStringExtra("HOST") : "hutch.lk";
        long intervalMs = intent != null ? intent.getLongExtra("INTERVAL", 1500L) : 1500L;

        Notification notification = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle("Zero Pinger Active")
                .setContentText("Pinging " + host + "...")
                .setSmallIcon(android.R.drawable.stat_notify_sync)
                .setOngoing(true)
                .build();

        startForeground(1, notification);
        isRunning = true;

        if (pingThread != null) {
            pingThread.interrupt();
        }

        pingThread = new Thread(() -> {
            SimpleDateFormat sdf = new SimpleDateFormat("HH:mm:ss", Locale.getDefault());
            while (isRunning && !Thread.currentThread().isInterrupted()) {
                String time = sdf.format(new Date());
                try {
                    long start = System.currentTimeMillis();
                    boolean reachable = InetAddress.getByName(host).isReachable(2000);
                    long rtt = System.currentTimeMillis() - start;
                    if (reachable) {
                        sendLog("[" + time + "] Reply from " + host + " time=" + rtt + "ms");
                    } else {
                        sendLog("[" + time + "] Ping timeout (" + host + ")");
                    }
                } catch (Exception e) {
                    sendLog("[" + time + "] Error: " + host);
                }

                try {
                    Thread.sleep(intervalMs);
                } catch (InterruptedException e) {
                    break;
                }
            }
        });
        pingThread.start();

        return START_STICKY;
    }

    private void sendLog(String msg) {
        Intent logIntent = new Intent(ACTION_LOG);
        logIntent.putExtra("MSG", msg);
        logIntent.setPackage(getPackageName());
        sendBroadcast(logIntent);
    }

    @Override
    public void onDestroy() {
        isRunning = false;
        if (pingThread != null) {
            pingThread.interrupt();
        }
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID, "Zero Pinger Service", NotificationManager.IMPORTANCE_LOW);
            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }
}
