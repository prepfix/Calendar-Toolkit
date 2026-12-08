package ke.prepfix.posts;
import android.content.*;
import android.content.res.AssetFileDescriptor;
import android.database.*;
import android.net.Uri;

// Lets WhatsApp, Facebook and others read a post picture straight from the app.
public class ImgProvider extends ContentProvider {
  static final String AUTH = "ke.prepfix.posts.img";
  static Uri uriFor(String path) { return Uri.parse("content://" + AUTH + "/" + path); }
  @Override public boolean onCreate() { return true; }
  @Override public AssetFileDescriptor openAssetFile(Uri uri, String mode) throws java.io.FileNotFoundException {
    String p = uri.getPath(); if (p == null) throw new java.io.FileNotFoundException();
    p = p.replaceFirst("^/", "");
    if (!p.matches("d\\d\\d_s\\d\\d\\.jpg")) throw new java.io.FileNotFoundException(p);
    try { return getContext().getAssets().openFd(p); } catch (java.io.IOException e) { throw new java.io.FileNotFoundException(p); }
  }
  @Override public String getType(Uri uri) { return "image/jpeg"; }
  @Override public Cursor query(Uri uri, String[] proj, String sel, String[] args, String sort) {
    String name = uri.getLastPathSegment();
    MatrixCursor c = new MatrixCursor(new String[]{android.provider.OpenableColumns.DISPLAY_NAME, android.provider.OpenableColumns.SIZE});
    long size = -1; try { size = getContext().getAssets().openFd(uri.getPath().replaceFirst("^/", "")).getLength(); } catch (Exception e) {}
    c.addRow(new Object[]{"Money Toolkit " + name, size}); return c;
  }
  @Override public Uri insert(Uri uri, ContentValues v) { return null; }
  @Override public int delete(Uri uri, String s, String[] a) { return 0; }
  @Override public int update(Uri uri, ContentValues v, String s, String[] a) { return 0; }
}
