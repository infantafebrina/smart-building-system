package com.example.finalbuilding.utils;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class AlarmReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        String title = intent.getStringExtra("title");
        String message = intent.getStringExtra("message");
        
        NotificationHelper.showNotification(context, 
                title != null ? title : "BuildSmart Reminder", 
                message != null ? message : "Scheduled site inspection now.");
    }
}
