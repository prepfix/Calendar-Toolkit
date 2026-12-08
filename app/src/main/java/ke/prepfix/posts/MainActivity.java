package ke.prepfix.posts;
import android.app.Activity;
import android.content.*;
import android.os.*;
import android.webkit.*;

public class MainActivity extends Activity {
  WebView web;
  @Override public void onCreate(Bundle b) {
    super.onCreate(b);
    web = new WebView(this);
    web.getSettings().setJavaScriptEnabled(true);
    web.addJavascriptInterface(this, "App");
    setContentView(web);
    if (Build.VERSION.SDK_INT >= 33) requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 1);
    Alarm.schedule(this);
  }
  @Override public void onResume() { super.onResume(); web.loadUrl("file:///android_asset/posts.html"); }
  @JavascriptInterface public void copy(String t) {
    ((ClipboardManager) getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText("post", t));
  }
  @JavascriptInterface public void share(String t) {
    Intent i = new Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, t);
    startActivity(Intent.createChooser(i, "Share post"));
  }
  @JavascriptInterface public boolean isOn(int slot) { return Alarm.prefs(this).getBoolean("s" + slot, true); }
  @JavascriptInterface public void set(int slot, boolean on) {
    Alarm.prefs(this).edit().putBoolean("s" + slot, on).apply();
    Alarm.schedule(this);
  }
}
