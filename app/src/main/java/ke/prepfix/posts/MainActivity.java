package ke.prepfix.posts;
import android.app.Activity;
import android.content.*;
import android.os.*;
import android.webkit.*;
import android.content.ContentValues;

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
  // Share the post picture with the post text (WhatsApp keeps the text as the caption).
  @JavascriptInterface public void shareImg(String path, String t) {
    runOnUiThread(() -> {
      boolean has = true;
      try { getAssets().openFd(path).close(); } catch (Exception e) { has = false; }
      if (!has) { share(t); return; }
      ((ClipboardManager) getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText("post", t));
      Intent i = new Intent(Intent.ACTION_SEND).setType("image/jpeg")
          .putExtra(Intent.EXTRA_STREAM, ImgProvider.uriFor(path)).putExtra(Intent.EXTRA_TEXT, t)
          .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
      i.setClipData(ClipData.newRawUri("post", ImgProvider.uriFor(path)));
      startActivity(Intent.createChooser(i, "Share post with picture"));
      android.widget.Toast.makeText(this, "Text copied too: paste it if the app leaves it out", android.widget.Toast.LENGTH_LONG).show();
    });
  }
  // Save the post picture to the phone's Pictures/Money Posts folder.
  @JavascriptInterface public void saveImg(String path) {
    runOnUiThread(() -> {
      try {
        String name = "Money Toolkit " + path.replaceAll(".*/", "");
        java.io.OutputStream out;
        if (Build.VERSION.SDK_INT >= 29) {
          ContentValues v = new ContentValues();
          v.put(android.provider.MediaStore.Images.Media.DISPLAY_NAME, name);
          v.put(android.provider.MediaStore.Images.Media.MIME_TYPE, "image/jpeg");
          v.put(android.provider.MediaStore.Images.Media.RELATIVE_PATH, "Pictures/Money Posts");
          android.net.Uri u = getContentResolver().insert(android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI, v);
          out = getContentResolver().openOutputStream(u);
        } else {
          java.io.File dir = new java.io.File(getExternalFilesDir(android.os.Environment.DIRECTORY_PICTURES), "Money Posts"); dir.mkdirs();
          out = new java.io.FileOutputStream(new java.io.File(dir, name));
        }
        java.io.InputStream in = getAssets().open(path); byte[] b = new byte[16384]; int n;
        while ((n = in.read(b)) > 0) out.write(b, 0, n); in.close(); out.close();
        android.widget.Toast.makeText(this, "Picture saved to Gallery (Money Posts)", android.widget.Toast.LENGTH_SHORT).show();
      } catch (Exception e) {
        android.widget.Toast.makeText(this, "Could not save the picture", android.widget.Toast.LENGTH_SHORT).show();
      }
    });
  }
  @JavascriptInterface public boolean isOn(int slot) { return Alarm.prefs(this).getBoolean("s" + slot, true); }
  @JavascriptInterface public void set(int slot, boolean on) {
    Alarm.prefs(this).edit().putBoolean("s" + slot, on).apply();
    Alarm.schedule(this);
  }
}
