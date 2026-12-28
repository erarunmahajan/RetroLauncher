package com.arun.retro;
import android.service.notification.NotificationListenerService;

public class Notes extends NotificationListenerService {
  static Notes self;
  @Override public void onListenerConnected() { self = this; }
  @Override public void onListenerDisconnected() { self = null; }
}
