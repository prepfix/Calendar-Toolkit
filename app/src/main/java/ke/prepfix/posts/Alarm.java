package ke.prepfix.posts;
import android.app.*;
import android.content.*;
import java.util.Calendar;

public class Alarm extends BroadcastReceiver {
  static final int[] AT = {360,450,540,630,720,810,900,990,1110,1230};
  static final String[] NAME = {"Money habit","Accounts","Income","Expenses","Bills","Goals","Debts","Assets","Reports","Offer"};

  static SharedPreferences prefs(Context c) { return c.getSharedPreferences("p", 0); }

  static void schedule(Context c) {
    AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
    long best = Long.MAX_VALUE; int slot = -1;
    for (int i = 0; i < AT.length; i++) {
      if (!prefs(c).getBoolean("s" + i, true)) continue;
      Calendar t = Calendar.getInstance();
      t.set(Calendar.HOUR_OF_DAY, AT[i] / 60); t.set(Calendar.MINUTE, AT[i] % 60);
      t.set(Calendar.SECOND, 0); t.set(Calendar.MILLISECOND, 0);
      if (t.getTimeInMillis() <= System.currentTimeMillis()) t.add(Calendar.DATE, 1);
      if (t.getTimeInMillis() < best) { best = t.getTimeInMillis(); slot = i; }
    }
    PendingIntent p = PendingIntent.getBroadcast(c, 0, new Intent(c, Alarm.class).setAction("post").putExtra("slot", slot),
        PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    am.cancel(p);
    if (slot >= 0) am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, best, p);
  }

  @Override public void onReceive(Context c, Intent in) {
    if ("post".equals(in.getAction())) {
      NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
      NotificationChannel ch = new NotificationChannel("posts_sound", "Post reminders", NotificationManager.IMPORTANCE_HIGH);
      ch.setSound(android.media.RingtoneManager.getDefaultUri(android.media.RingtoneManager.TYPE_ALARM),
          new android.media.AudioAttributes.Builder().setUsage(android.media.AudioAttributes.USAGE_ALARM).build());
      ch.enableVibration(true);
      nm.createNotificationChannel(ch);
      nm.deleteNotificationChannel("posts"); // remove the old, quieter reminder channel from version 1.0
      Intent go = new Intent(c, MainActivity.class).putExtra("fromReminder", true).putExtra("slot", in.getIntExtra("slot", -1))
          .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
      PendingIntent open = PendingIntent.getActivity(c, 1, go, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
      nm.notify(1, new Notification.Builder(c, "posts_sound").setSmallIcon(android.R.drawable.ic_popup_reminder)
          .setContentTitle("Time to post: " + NAME[in.getIntExtra("slot", 0)])
          .setContentText("Tap to copy the post").setContentIntent(open).setAutoCancel(true).build());
    }
    schedule(c);
  }
}
