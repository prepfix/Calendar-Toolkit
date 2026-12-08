package ke.prepfix.posts;
import android.app.Activity;
import android.content.*;
import android.os.*;
import android.webkit.*;

public class MainActivity extends Activity {
  WebView web;
  int pendingSlot = -2; // -2 = opened normally, otherwise the post the reminder is for
  boolean loaded = false;

  @Override public void onCreate(Bundle b) {
    super.onCreate(b);
    web = new WebView(this);
    WebSettings ws = web.getSettings();
    ws.setJavaScriptEnabled(true);
    ws.setDomStorageEnabled(true); // lets the page remember the day you picked
    web.addJavascriptInterface(this, "App");
    web.setWebViewClient(new WebViewClient() {
      @Override public void onPageFinished(WebView v, String url) { loaded = true; openPending(); }
    });
    setContentView(web);
    if (Build.VERSION.SDK_INT >= 33) requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 1);
    Alarm.schedule(this);
    readReminder(getIntent());
    web.loadUrl("file:///android_asset/posts.html"); // load once, so the page keeps its place after sharing
  }

  // Opened again from a reminder while the app was already running.
  @Override protected void onNewIntent(Intent i) {
    super.onNewIntent(i);
    setIntent(i);
    readReminder(i);
    openPending();
  }

  void readReminder(Intent i) {
    if (i != null && i.getBooleanExtra("fromReminder", false)) pendingSlot = i.getIntExtra("slot", -1);
  }

  // Show only the reminder's post with its Copy button.
  void openPending() {
    if (!loaded || pendingSlot == -2) return;
    web.evaluateJavascript("window.focusPost&&focusPost(" + pendingSlot + ")", null);
    pendingSlot = -2;
  }

  // Back: from the single post go to the full list; from the list close the app.
  @Override public void onBackPressed() {
    web.evaluateJavascript("window.leaveFocus?leaveFocus():false", v -> { if (!"true".equals(v)) finish(); });
  }

  @JavascriptInterface public void copy(String t) {
    runOnUiThread(() -> ((ClipboardManager) getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText("post", t)));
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
