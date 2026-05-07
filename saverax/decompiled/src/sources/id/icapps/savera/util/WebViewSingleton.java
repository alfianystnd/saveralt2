package id.icapps.savera.util;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.MutableContextWrapper;
import android.content.ServiceConnection;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.Message;
import android.os.Messenger;
import android.os.RemoteException;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.service.devices.pebble.webview.GBChromeClient;
import id.icapps.savera.service.devices.pebble.webview.GBWebClient;
import id.icapps.savera.service.devices.pebble.webview.JSInterface;
import java.io.ByteArrayInputStream;
import java.nio.charset.Charset;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.Marker;

/* loaded from: classes3.dex */
public class WebViewSingleton {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) WebViewSingleton.class);
    private static final WebViewSingleton instance = new WebViewSingleton();
    private MutableContextWrapper contextWrapper;
    private UUID currentRunningUUID;
    public boolean internetHelperBound;
    private boolean internetHelperInstalled;
    private Messenger internetHelperListener;
    private WebResourceResponse internetResponse;
    private CountDownLatch latch;
    private Looper mainLooper;
    private WebView webView = null;
    private Messenger internetHelper = null;
    private final ServiceConnection internetHelperConnection = new ServiceConnection() { // from class: id.icapps.savera.util.WebViewSingleton.1
        @Override // android.content.ServiceConnection
        public void onServiceConnected(ComponentName className, IBinder service) {
            WebViewSingleton.LOG.info("internet helper service bound");
            WebViewSingleton.this.internetHelperBound = true;
            WebViewSingleton.this.internetHelper = new Messenger(service);
        }

        @Override // android.content.ServiceConnection
        public void onServiceDisconnected(ComponentName className) {
            WebViewSingleton.LOG.info("internet helper service unbound");
            WebViewSingleton.this.internetHelper = null;
            WebViewSingleton.this.internetHelperBound = false;
        }
    };

    /* loaded from: classes3.dex */
    public interface WebViewRunnable {
        void invoke(WebView webView);
    }

    private WebViewSingleton() {
    }

    public static synchronized void ensureCreated(Activity context) {
        synchronized (WebViewSingleton.class) {
            if (instance.webView == null) {
                instance.contextWrapper = new MutableContextWrapper(context);
                instance.mainLooper = context.getMainLooper();
                instance.webView = new WebView(instance.contextWrapper);
                WebView.setWebContentsDebuggingEnabled(true);
                instance.webView.setWillNotDraw(true);
                instance.webView.clearCache(true);
                instance.webView.setWebViewClient(new GBWebClient());
                instance.webView.setWebChromeClient(new GBChromeClient());
                WebSettings webSettings = instance.webView.getSettings();
                webSettings.setJavaScriptEnabled(true);
                webSettings.setDomStorageEnabled(true);
                webSettings.setDatabaseEnabled(true);
                webSettings.setAllowFileAccess(true);
            }
        }
    }

    public static WebViewSingleton getInstance() {
        return instance;
    }

    public WebResourceResponse send(Message webRequest) throws RemoteException, InterruptedException {
        webRequest.replyTo = this.internetHelperListener;
        this.latch = new CountDownLatch(1);
        this.internetHelper.send(webRequest);
        this.latch.await();
        return this.internetResponse;
    }

    /* loaded from: classes3.dex */
    private class IncomingHandler extends Handler {
        public IncomingHandler(Looper looper) {
            super(looper);
        }

        private String getCharsetFromHeaders(String contentType) {
            if (contentType != null && contentType.toLowerCase().trim().contains("charset=")) {
                String[] parts = contentType.toLowerCase().trim().split("=");
                if (parts.length > 0) {
                    return parts[1];
                }
                return null;
            }
            return null;
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            Bundle data = msg.getData();
            WebViewSingleton.LOG.debug("WEBVIEW: internet helper returned: " + data.getString("response"));
            Map<String, String> headers = new HashMap<>();
            headers.put("Access-Control-Allow-Origin", Marker.ANY_MARKER);
            WebViewSingleton.this.internetResponse = new WebResourceResponse(data.getString("content-type"), data.getString("content-encoding"), 200, "OK", headers, new ByteArrayInputStream(data.getString("response").getBytes(Charset.forName(getCharsetFromHeaders(data.getString("content-type"))))));
            WebViewSingleton.this.latch.countDown();
        }
    }

    public WebView getWebView(Context context) {
        this.contextWrapper.setBaseContext(context);
        return this.webView;
    }

    public void checkAppRunning(UUID uuid) {
        if (this.webView == null) {
            throw new IllegalStateException("instance.webView is null!");
        }
        if (!uuid.equals(this.currentRunningUUID)) {
            throw new IllegalStateException("Expected app " + uuid + " is not running, but " + this.currentRunningUUID + " is.");
        }
    }

    public void runJavascriptInterface(Activity context, GBDevice device, UUID uuid) {
        ensureCreated(context);
        runJavascriptInterface(device, uuid);
    }

    public void runJavascriptInterface(GBDevice device, UUID uuid) {
        if (uuid.equals(this.currentRunningUUID)) {
            LOG.debug("WEBVIEW uuid not changed keeping the old context");
            return;
        }
        final JSInterface jsInterface = new JSInterface(device, uuid);
        LOG.debug("WEBVIEW uuid changed, restarting");
        this.currentRunningUUID = uuid;
        invokeWebview(new WebViewRunnable() { // from class: id.icapps.savera.util.WebViewSingleton.2
            @Override // id.icapps.savera.util.WebViewSingleton.WebViewRunnable
            public void invoke(WebView webView) {
                webView.onResume();
                webView.removeJavascriptInterface("GBjs");
                webView.addJavascriptInterface(jsInterface, "GBjs");
                webView.loadUrl("file:///android_asset/app_config/configure.html?rand=" + (Math.random() * 500.0d));
            }
        });
        if (this.contextWrapper != null && !this.internetHelperBound && !this.internetHelperInstalled) {
            String internetHelperCls = "id.icapps.internethelper.MyService";
            try {
                this.contextWrapper.getPackageManager().getApplicationInfo("id.icapps.internethelper", 0);
                Intent intent = new Intent();
                intent.setComponent(new ComponentName("id.icapps.internethelper", internetHelperCls));
                this.contextWrapper.getApplicationContext().bindService(intent, this.internetHelperConnection, 1);
                Thread thread = new Thread(new Runnable() { // from class: id.icapps.savera.util.WebViewSingleton.3
                    @Override // java.lang.Runnable
                    public void run() {
                        Looper.prepare();
                        WebViewSingleton.this.internetHelperListener = new Messenger(new IncomingHandler(Looper.myLooper()));
                        Looper.loop();
                    }
                });
                thread.start();
                this.internetHelperInstalled = true;
            } catch (PackageManager.NameNotFoundException e) {
                this.internetHelperInstalled = false;
                LOG.info("WEBVIEW: Internet helper not installed, only mimicked HTTP requests will work.");
            }
        }
    }

    public void stopJavascriptInterface() {
        invokeWebview(new WebViewRunnable() { // from class: id.icapps.savera.util.WebViewSingleton.4
            @Override // id.icapps.savera.util.WebViewSingleton.WebViewRunnable
            public void invoke(WebView webView) {
                webView.removeJavascriptInterface("GBjs");
                webView.loadUrl("about:blank");
            }
        });
    }

    public void disposeWebView() {
        if (this.internetHelperBound) {
            LOG.debug("WEBVIEW: will unbind the internet helper");
            this.contextWrapper.getApplicationContext().unbindService(this.internetHelperConnection);
            this.internetHelperBound = false;
        }
        this.currentRunningUUID = null;
        invokeWebview(new WebViewRunnable() { // from class: id.icapps.savera.util.WebViewSingleton.5
            @Override // id.icapps.savera.util.WebViewSingleton.WebViewRunnable
            public void invoke(WebView webView) {
                webView.removeJavascriptInterface("GBjs");
                webView.clearHistory();
                webView.clearCache(true);
                webView.loadUrl("about:blank");
                webView.pauseTimers();
            }
        });
    }

    public void invokeWebview(final WebViewRunnable runnable) {
        if (this.webView == null || this.mainLooper == null) {
            LOG.warn("Webview already disposed, ignoring runnable");
        } else {
            new Handler(this.mainLooper).post(new Runnable() { // from class: id.icapps.savera.util.WebViewSingleton.6
                @Override // java.lang.Runnable
                public void run() {
                    if (WebViewSingleton.this.webView == null) {
                        WebViewSingleton.LOG.warn("Webview already disposed, cannot invoke runnable");
                    } else {
                        runnable.invoke(WebViewSingleton.this.webView);
                    }
                }
            });
        }
    }
}
