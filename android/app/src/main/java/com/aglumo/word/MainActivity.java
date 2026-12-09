package com.aglumo.word;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Base64;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import androidx.activity.OnBackPressedCallback;
import androidx.webkit.WebViewAssetLoader;

import java.io.InputStream;
import java.io.OutputStream;
import java.util.Locale;

public final class MainActivity extends Activity {
    private static final int REQUEST_OPEN = 4101;
    private static final int REQUEST_SAVE = 4102;
    private WebView webView;
    private ValueCallback<Uri[]> openFileCallback;
    private byte[] pendingSaveBytes;
    private String pendingSaveName = "Document.docx";
    private String pendingSaveMime = "application/octet-stream";

    private final WebViewAssetLoader assetLoader = new WebViewAssetLoader.Builder()
            .addPathHandler("/assets/", path -> {
                try {
                    InputStream stream = getAssets().open("www/" + path);
                    return new WebResourceResponse(mimeType(path), "UTF-8", stream);
                } catch (Exception error) {
                    return new WebResourceResponse("text/plain", "UTF-8", 404, "Not Found", null, null);
                }
            })
            .build();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        webView = new WebView(this);
        webView.setBackgroundColor(0xFFF4F6F4);
        webView.getSettings().setJavaScriptEnabled(true);
        webView.getSettings().setDomStorageEnabled(true);
        webView.getSettings().setAllowFileAccess(false);
        webView.getSettings().setAllowContentAccess(true);
        webView.getSettings().setSupportMultipleWindows(false);
        webView.addJavascriptInterface(new AndroidFiles(), "AglumoAndroid");

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
                return assetLoader.shouldInterceptRequest(request.getUrl());
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                String host = request.getUrl().getHost();
                return host == null || !host.equals("appassets.androidplatform.net");
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                installSaveBridge();
            }
        });

        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> callback, FileChooserParams params) {
                if (openFileCallback != null) openFileCallback.onReceiveValue(null);
                openFileCallback = callback;
                Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                intent.addCategory(Intent.CATEGORY_OPENABLE);
                intent.setType("*/*");
                intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                startActivityForResult(intent, REQUEST_OPEN);
                return true;
            }
        });

        setContentView(webView);
        webView.loadUrl("https://appassets.androidplatform.net/assets/www/index.html");

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override public void handleOnBackPressed() {
                if (webView.canGoBack()) webView.goBack();
                else finish();
            }
        });
    }

    private void installSaveBridge() {
        String script = "(function(){"
                + "if(window.__aglumoSaveBridge)return;window.__aglumoSaveBridge=true;"
                + "const oldClick=HTMLAnchorElement.prototype.click;"
                + "HTMLAnchorElement.prototype.click=function(){"
                + "const a=this;if(a.href&&a.href.startsWith('blob:')&&a.hasAttribute('download')){"
                + "fetch(a.href).then(r=>r.blob()).then(b=>{const fr=new FileReader();"
                + "fr.onload=()=>{const s=String(fr.result).split(',')[1]||'';"
                + "AglumoAndroid.saveFile(s,a.download||'Document.bin',b.type||'application/octet-stream');};"
                + "fr.readAsDataURL(b);});return;}oldClick.call(a);};})();";
        webView.evaluateJavascript(script, null);
    }

    private static String mimeType(String path) {
        String p = path.toLowerCase(Locale.ROOT);
        if (p.endsWith(".html")) return "text/html";
        if (p.endsWith(".js") || p.endsWith(".mjs")) return "text/javascript";
        if (p.endsWith(".css")) return "text/css";
        if (p.endsWith(".wasm")) return "application/wasm";
        if (p.endsWith(".json")) return "application/json";
        if (p.endsWith(".svg")) return "image/svg+xml";
        if (p.endsWith(".png")) return "image/png";
        if (p.endsWith(".jpg") || p.endsWith(".jpeg")) return "image/jpeg";
        if (p.endsWith(".woff2")) return "font/woff2";
        if (p.endsWith(".woff")) return "font/woff";
        return "application/octet-stream";
    }

    private final class AndroidFiles {
        @JavascriptInterface
        public void saveFile(String base64, String filename, String mime) {
            try {
                pendingSaveBytes = Base64.decode(base64, Base64.DEFAULT);
                pendingSaveName = (filename == null || filename.isEmpty()) ? "Document.bin" : filename;
                pendingSaveMime = (mime == null || mime.isEmpty()) ? "application/octet-stream" : mime;
                runOnUiThread(() -> {
                    Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
                    intent.addCategory(Intent.CATEGORY_OPENABLE);
                    intent.setType(pendingSaveMime);
                    intent.putExtra(Intent.EXTRA_TITLE, pendingSaveName);
                    startActivityForResult(intent, REQUEST_SAVE);
                });
            } catch (Exception ignored) {
                pendingSaveBytes = null;
            }
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_OPEN) {
            if (openFileCallback != null) {
                Uri[] result = resultCode == RESULT_OK && data != null && data.getData() != null
                        ? new Uri[]{data.getData()} : null;
                openFileCallback.onReceiveValue(result);
                openFileCallback = null;
            }
        } else if (requestCode == REQUEST_SAVE && resultCode == RESULT_OK && data != null && data.getData() != null) {
            try (OutputStream output = getContentResolver().openOutputStream(data.getData())) {
                if (output != null && pendingSaveBytes != null) output.write(pendingSaveBytes);
            } catch (Exception ignored) {
                // The document provider owns the save destination; a future UI bridge will surface errors.
            } finally {
                pendingSaveBytes = null;
            }
        }
    }

    @Override
    protected void onDestroy() {
        if (openFileCallback != null) openFileCallback.onReceiveValue(null);
        if (webView != null) {
            webView.removeJavascriptInterface("AglumoAndroid");
            webView.destroy();
        }
        super.onDestroy();
    }
}
