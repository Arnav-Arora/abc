package com.studyhq.class10;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.webkit.JavascriptInterface;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.webkit.WebViewAssetLoader;
import androidx.webkit.WebViewClientCompat;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

/**
 * Offline Android shell for STUDYHQ. All study content is bundled in app assets.
 * The JavaScript bridge only exposes backup/restore operations to this local app.
 */
public class MainActivity extends Activity {
    private static final int REQUEST_SAVE_BACKUP = 4101;
    private static final int REQUEST_OPEN_BACKUP = 4102;
    private static final String APP_ASSET_URL = "https://appassets.androidplatform.net/assets/www/index.html?native=1";

    private WebView webView;
    private WebViewAssetLoader assetLoader;
    private String pendingBackupJson;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setStatusBarColor(Color.rgb(23, 32, 51));
        getWindow().setNavigationBarColor(Color.rgb(23, 32, 51));
        getWindow().getDecorView().setSystemUiVisibility(0);

        assetLoader = new WebViewAssetLoader.Builder()
                .addPathHandler("/assets/", new WebViewAssetLoader.AssetsPathHandler(this))
                .build();

        webView = new WebView(this);
        webView.setBackgroundColor(Color.rgb(255, 248, 237));
        webView.setOverScrollMode(View.OVER_SCROLL_NEVER);

        webView.getSettings().setJavaScriptEnabled(true);
        webView.getSettings().setDomStorageEnabled(true);
        webView.getSettings().setDatabaseEnabled(true);
        webView.getSettings().setAllowFileAccess(false);
        webView.getSettings().setAllowContentAccess(true);
        webView.getSettings().setJavaScriptCanOpenWindowsAutomatically(false);
        webView.getSettings().setSupportMultipleWindows(false);
        webView.getSettings().setLoadsImagesAutomatically(true);
        webView.getSettings().setDefaultTextEncodingName("UTF-8");
        webView.getSettings().setBuiltInZoomControls(false);
        webView.getSettings().setDisplayZoomControls(false);
        webView.getSettings().setTextZoom(100);

        webView.addJavascriptInterface(new StudyHQBridge(), "StudyHQNative");
        webView.setWebViewClient(new WebViewClientCompat() {
            @Override
            public android.webkit.WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
                return assetLoader.shouldInterceptRequest(request.getUrl());
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                Uri uri = request.getUrl();
                if ("appassets.androidplatform.net".equals(uri.getHost())) {
                    return false;
                }
                openExternal(uri);
                return true;
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                Uri uri = Uri.parse(url);
                if ("appassets.androidplatform.net".equals(uri.getHost())) {
                    return false;
                }
                openExternal(uri);
                return true;
            }
        });

        setContentView(webView);
        webView.loadUrl(APP_ASSET_URL);
        WebView.setWebContentsDebuggingEnabled(BuildConfig.DEBUG);
    }

    private void openExternal(Uri uri) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, uri);
            startActivity(intent);
        } catch (ActivityNotFoundException ignored) {
            Toast.makeText(this, "No app found to open this link.", Toast.LENGTH_SHORT).show();
        }
    }

    private class StudyHQBridge {
        @JavascriptInterface
        public void saveBackup(String json) {
            runOnUiThread(() -> {
                pendingBackupJson = json;
                Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
                intent.addCategory(Intent.CATEGORY_OPENABLE);
                intent.setType("application/json");
                intent.putExtra(Intent.EXTRA_TITLE, "studyhq-progress-backup.json");
                try {
                    startActivityForResult(intent, REQUEST_SAVE_BACKUP);
                } catch (ActivityNotFoundException e) {
                    Toast.makeText(MainActivity.this, "Could not open the file saver.", Toast.LENGTH_LONG).show();
                }
            });
        }

        @JavascriptInterface
        public void openBackupPicker() {
            runOnUiThread(() -> {
                Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                intent.addCategory(Intent.CATEGORY_OPENABLE);
                intent.setType("*/*");
                intent.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{"application/json", "text/json", "text/plain"});
                try {
                    startActivityForResult(intent, REQUEST_OPEN_BACKUP);
                } catch (ActivityNotFoundException e) {
                    Toast.makeText(MainActivity.this, "Could not open the file picker.", Toast.LENGTH_LONG).show();
                }
            });
        }
    }

    @Override
    @SuppressWarnings("deprecation")
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode != RESULT_OK || data == null || data.getData() == null) {
            pendingBackupJson = null;
            return;
        }

        Uri uri = data.getData();
        if (requestCode == REQUEST_SAVE_BACKUP) {
            writeBackup(uri);
        } else if (requestCode == REQUEST_OPEN_BACKUP) {
            readBackup(uri);
        }
    }

    private void writeBackup(Uri uri) {
        if (pendingBackupJson == null) return;
        try (OutputStream out = getContentResolver().openOutputStream(uri)) {
            if (out == null) throw new IllegalStateException("Unable to open destination");
            out.write(pendingBackupJson.getBytes(StandardCharsets.UTF_8));
            out.flush();
            Toast.makeText(this, "STUDYHQ backup saved.", Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            Toast.makeText(this, "Could not save backup: " + e.getMessage(), Toast.LENGTH_LONG).show();
        } finally {
            pendingBackupJson = null;
        }
    }

    private void readBackup(Uri uri) {
        try (InputStream in = getContentResolver().openInputStream(uri);
             ByteArrayOutputStream buffer = new ByteArrayOutputStream()) {
            if (in == null) throw new IllegalStateException("Unable to open file");
            byte[] chunk = new byte[8192];
            int count;
            while ((count = in.read(chunk)) != -1) buffer.write(chunk, 0, count);
            String json = buffer.toString("UTF-8");
            String quoted = JSONObject.quote(json);
            webView.evaluateJavascript("window.studyHQImportBackupText && window.studyHQImportBackupText(" + quoted + ");", value -> {
                if (value != null && value.contains("false")) {
                    Toast.makeText(MainActivity.this, "That backup file could not be read.", Toast.LENGTH_LONG).show();
                }
            });
        } catch (Exception e) {
            Toast.makeText(this, "Could not restore backup: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public void onBackPressed() {
        if (webView != null && webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onPause() {
        if (webView != null) webView.onPause();
        super.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (webView != null) webView.onResume();
    }

    @Override
    protected void onDestroy() {
        if (webView != null) {
            webView.removeJavascriptInterface("StudyHQNative");
            webView.destroy();
            webView = null;
        }
        super.onDestroy();
    }
}
