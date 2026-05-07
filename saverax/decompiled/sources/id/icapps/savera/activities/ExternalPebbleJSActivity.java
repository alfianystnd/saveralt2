package id.icapps.savera.activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.widget.FrameLayout;
import androidx.core.app.NavUtils;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.devices.DeviceManager;
import id.icapps.savera.devices.pebble.PebbleCoordinator;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.DeviceService;
import id.icapps.savera.model.DeviceType;
import id.icapps.savera.service.DeviceCommunicationService;
import id.icapps.savera.service.devices.pebble.webview.GBChromeClient;
import id.icapps.savera.service.devices.pebble.webview.GBWebClient;
import id.icapps.savera.service.devices.pebble.webview.JSInterface;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.GBPrefs;
import id.icapps.savera.util.WebViewSingleton;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import p010j$.util.Objects;

/* loaded from: classes5.dex */
public class ExternalPebbleJSActivity extends AbstractGBActivity {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) ExternalPebbleJSActivity.class);
    public static final String SHOW_CONFIG = "configure";
    public static final String START_BG_WEBVIEW = "start_webview";
    private Uri confUri;
    private WebView myWebView;

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.AbstractGBActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Bundle extras = getIntent().getExtras();
        boolean showConfig = false;
        UUID currentUUID = null;
        GBDevice currentDevice = null;
        if (extras == null) {
            this.confUri = getIntent().getData();
            if (this.confUri.getScheme().equals(C2505GB.NOTIFICATION_CHANNEL_ID)) {
                try {
                    currentUUID = UUID.fromString(this.confUri.getHost());
                } catch (IllegalArgumentException e) {
                    LOG.error("UUID in incoming configuration is not a valid UUID: " + this.confUri.toString());
                }
                DeviceManager deviceManager = ((GBApplication) getApplication()).getDeviceManager();
                List<GBDevice> deviceList = deviceManager.getDevices();
                Iterator<GBDevice> it = deviceList.iterator();
                while (true) {
                    if (!it.hasNext()) {
                        break;
                    }
                    GBDevice device = it.next();
                    if (device.getState() == GBDevice.State.INITIALIZED && device.getType().equals(DeviceType.PEBBLE)) {
                        currentDevice = device;
                        break;
                    }
                }
                if (currentDevice == null) {
                    Set<String> lastDeviceAddresses = GBApplication.getPrefs().getStringSet(GBPrefs.LAST_DEVICE_ADDRESSES, Collections.emptySet());
                    Iterator<GBDevice> it2 = deviceList.iterator();
                    while (true) {
                        if (!it2.hasNext()) {
                            break;
                        }
                        GBDevice device2 = it2.next();
                        if (!device2.isConnected() && device2.getType() == DeviceType.PEBBLE && lastDeviceAddresses.contains(device2.getAddress())) {
                            Intent intent = new Intent(this, (Class<?>) DeviceCommunicationService.class).setAction(DeviceService.ACTION_CONNECT).putExtra(GBDevice.EXTRA_DEVICE, device2);
                            startService(intent);
                            currentDevice = device2;
                            break;
                        }
                    }
                }
                showConfig = true;
            }
        } else {
            currentDevice = (GBDevice) extras.getParcelable(GBDevice.EXTRA_DEVICE);
            currentUUID = (UUID) extras.getSerializable(DeviceService.EXTRA_APP_UUID);
            if (currentDevice == null || !extras.getBoolean(START_BG_WEBVIEW, false) || !((PebbleCoordinator) currentDevice.getDeviceCoordinator()).isBackgroundJsEnabled(currentDevice)) {
                showConfig = extras.getBoolean(SHOW_CONFIG, false);
            } else {
                startBackgroundWebViewAndFinish();
                return;
            }
        }
        if (currentDevice != null && ((PebbleCoordinator) currentDevice.getDeviceCoordinator()).isBackgroundJsEnabled(currentDevice)) {
            if (showConfig) {
                Objects.requireNonNull(currentDevice, "Must provide a device when invoking this activity");
                Objects.requireNonNull(currentUUID, "Must provide a uuid when invoking this activity");
                WebViewSingleton.getInstance().runJavascriptInterface(this, currentDevice, currentUUID);
            }
            setupBGWebView();
            return;
        }
        Objects.requireNonNull(currentDevice, "Must provide a device when invoking this activity without bgjs");
        Objects.requireNonNull(currentUUID, "Must provide a uuid when invoking this activity without bgjs");
        setupLegacyWebView(currentDevice, currentUUID);
    }

    private void startBackgroundWebViewAndFinish() {
        WebViewSingleton.ensureCreated(this);
        finish();
    }

    private void setupBGWebView() {
        setContentView(C1661R.layout.activity_external_pebble_js);
        this.myWebView = WebViewSingleton.getInstance().getWebView(this);
        if (this.myWebView.getParent() != null) {
            ((ViewGroup) this.myWebView.getParent()).removeView(this.myWebView);
        }
        this.myWebView.setWillNotDraw(false);
        this.myWebView.removeJavascriptInterface("GBActivity");
        this.myWebView.addJavascriptInterface(new ActivityJSInterface(), "GBActivity");
        FrameLayout fl = (FrameLayout) findViewById(C1661R.id.webview_placeholder);
        fl.addView(this.myWebView);
        this.myWebView.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() { // from class: id.icapps.savera.activities.ExternalPebbleJSActivity.1
            @Override // android.view.View.OnAttachStateChangeListener
            public void onViewAttachedToWindow(View v) {
                v.setLayerType(2, null);
            }

            @Override // android.view.View.OnAttachStateChangeListener
            public void onViewDetachedFromWindow(View v) {
                v.removeOnAttachStateChangeListener(this);
                FrameLayout fl2 = (FrameLayout) ExternalPebbleJSActivity.this.findViewById(C1661R.id.webview_placeholder);
                fl2.removeAllViews();
            }
        });
    }

    private void setupLegacyWebView(GBDevice device, UUID uuid) {
        setContentView(C1661R.layout.activity_legacy_external_pebble_js);
        this.myWebView = (WebView) findViewById(C1661R.id.configureWebview);
        this.myWebView.clearCache(true);
        this.myWebView.setWebViewClient(new GBWebClient());
        this.myWebView.setWebChromeClient(new GBChromeClient());
        WebSettings webSettings = this.myWebView.getSettings();
        webSettings.setJavaScriptEnabled(true);
        webSettings.setDomStorageEnabled(true);
        webSettings.setDatabaseEnabled(true);
        webSettings.setAllowFileAccess(true);
        JSInterface gbJSInterface = new JSInterface(device, uuid);
        this.myWebView.addJavascriptInterface(gbJSInterface, "GBjs");
        this.myWebView.addJavascriptInterface(new ActivityJSInterface(), "GBActivity");
        this.myWebView.loadUrl("file:///android_asset/app_config/configure.html");
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.AbstractGBActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onResume() {
        super.onResume();
        String queryString = "";
        if (this.confUri != null) {
            LOG.debug("WEBVIEW returned config: " + this.confUri.toString());
            try {
                queryString = this.confUri.getEncodedQuery();
            } catch (IllegalArgumentException e) {
                C2505GB.toast("returned uri: " + this.confUri.toString(), 1, 3);
            }
            this.myWebView.stopLoading();
            this.myWebView.loadUrl("file:///android_asset/app_config/configure.html?" + queryString);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.activity.ComponentActivity, android.app.Activity
    public void onNewIntent(Intent incoming) {
        incoming.setFlags(268468224);
        super.onNewIntent(incoming);
        this.confUri = incoming.getData();
    }

    @Override // android.app.Activity
    public boolean onOptionsItemSelected(MenuItem item) {
        int itemId = item.getItemId();
        if (itemId == 16908332) {
            NavUtils.navigateUpFromSameTask(this);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes5.dex */
    public class ActivityJSInterface {
        private ActivityJSInterface() {
        }

        @JavascriptInterface
        public void closeActivity() {
            NavUtils.navigateUpFromSameTask(ExternalPebbleJSActivity.this);
        }
    }
}
