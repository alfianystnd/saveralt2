package id.icapps.savera.devices.banglejs;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.Uri;
import android.os.Bundle;
import android.util.Base64;
import android.webkit.DownloadListener;
import android.webkit.JavascriptInterface;
import android.webkit.PermissionRequest;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.AbstractGBActivity;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.devices.DeviceCoordinator;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.service.devices.banglejs.BangleJSDeviceSupport;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.Prefs;
import java.io.IOException;
import java.io.OutputStream;
import org.json.JSONArray;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes6.dex */
public class AppsManagementActivity extends AbstractGBActivity {
    private static final int CHOOSE_FILE = 0;
    private static final int CREATE_FILE = 1;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) AppsManagementActivity.class);
    private int deviceRxSeq = -1;
    BroadcastReceiver deviceUpdateReceiver = new BroadcastReceiver() { // from class: id.icapps.savera.devices.banglejs.AppsManagementActivity.1
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            char c;
            String action = intent.getAction();
            switch (action.hashCode()) {
                case 1290321503:
                    if (action.equals(BangleJSDeviceSupport.BANGLEJS_COMMAND_RX)) {
                        c = 0;
                        break;
                    }
                default:
                    c = 65535;
                    break;
            }
            switch (c) {
                case 0:
                    String data = String.valueOf(intent.getExtras().get("DATA"));
                    int seq = intent.getIntExtra("SEQ", 0);
                    AppsManagementActivity.LOG.info("WebView TX: " + data + "(" + seq + ")");
                    if (seq == AppsManagementActivity.this.deviceRxSeq) {
                        AppsManagementActivity.LOG.info("WebView TX DUPLICATE AND IGNORED");
                        return;
                    } else {
                        AppsManagementActivity.this.deviceRxSeq = seq;
                        AppsManagementActivity.this.bangleRxData(data);
                        return;
                    }
                default:
                    return;
            }
        }
    };
    private ValueCallback<Uri[]> fileChooserCallback;
    private byte[] fileSaveData;
    private DeviceCoordinator mCoordinator;
    private GBDevice mGBDevice;
    private WebView webView;

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.AbstractGBActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(C1661R.layout.activity_banglejs_apps_management);
        Intent intent = getIntent();
        Bundle bundle = intent.getExtras();
        if (bundle != null) {
            this.mGBDevice = (GBDevice) bundle.getParcelable(GBDevice.EXTRA_DEVICE);
            this.mCoordinator = this.mGBDevice.getDeviceCoordinator();
            return;
        }
        throw new IllegalArgumentException("Must provide a device when invoking this activity");
    }

    private void toast(String data) {
        C2505GB.toast(data, 1, 1);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onPause() {
        super.onPause();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.AbstractGBActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onResume() {
        super.onResume();
        if (this.webView != null) {
            return;
        }
        IntentFilter commandFilter = new IntentFilter();
        commandFilter.addAction(GBDevice.ACTION_DEVICE_CHANGED);
        commandFilter.addAction(BangleJSDeviceSupport.BANGLEJS_COMMAND_RX);
        LocalBroadcastManager.getInstance(this).registerReceiver(this.deviceUpdateReceiver, commandFilter);
        initViews();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.AbstractGBActivity, androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onDestroy() {
        this.webView.destroy();
        this.webView = null;
        LocalBroadcastManager.getInstance(this).unregisterReceiver(this.deviceUpdateReceiver);
        super.onDestroy();
        finish();
    }

    /* loaded from: classes6.dex */
    public class WebViewInterface {
        Context mContext;

        WebViewInterface(Context c) {
            this.mContext = c;
        }

        @JavascriptInterface
        public void bangleTx(String data) {
            AppsManagementActivity.LOG.info("WebView RX: " + data);
            AppsManagementActivity.this.bangleTxData(data);
        }

        @JavascriptInterface
        public void saveFile(String filename, String mimetype, String b64) {
            AppsManagementActivity.LOG.info("WebView save file: {}", filename);
            AppsManagementActivity.this.showSaveFileDialog(filename, mimetype, Base64.decode(b64, 0));
        }
    }

    public void bangleRxData(String data) {
        JSONArray s = new JSONArray();
        s.put(data);
        String ss = s.toString();
        final String js = "bangleRx(" + ss.substring(1, ss.length() - 1) + ");";
        LOG.info("WebView TX cmd: " + js);
        if (this.webView != null) {
            this.webView.post(new Runnable() { // from class: id.icapps.savera.devices.banglejs.AppsManagementActivity.2
                @Override // java.lang.Runnable
                public void run() {
                    if (AppsManagementActivity.this.webView == null) {
                        return;
                    }
                    AppsManagementActivity.this.webView.evaluateJavascript(js, null);
                }
            });
        }
    }

    public void bangleTxData(String data) {
        Intent intent = new Intent(BangleJSDeviceSupport.BANGLEJS_COMMAND_TX);
        intent.putExtra("DATA", data);
        LocalBroadcastManager.getInstance(this).sendBroadcast(intent);
    }

    public void showSaveFileDialog(String fileName, String mimeType, byte[] data) {
        Intent intent = new Intent("android.intent.action.CREATE_DOCUMENT");
        intent.addCategory("android.intent.category.OPENABLE");
        if (mimeType != null) {
            intent.setType(mimeType);
        }
        if (fileName != null) {
            intent.putExtra("android.intent.extra.TITLE", fileName);
        }
        this.fileSaveData = data;
        startActivityForResult(intent, 1);
    }

    private void initViews() {
        this.webView = (WebView) findViewById(C1661R.id.webview);
        this.webView.setWebViewClient(new WebViewClient());
        WebSettings settings = this.webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setUseWideViewPort(true);
        settings.setLoadWithOverviewMode(true);
        String databasePath = getApplicationContext().getDir("database", 0).getPath();
        settings.setDatabasePath(databasePath);
        this.webView.addJavascriptInterface(new WebViewInterface(this), "Android");
        WebView.setWebContentsDebuggingEnabled(true);
        Prefs devicePrefs = new Prefs(GBApplication.getDeviceSpecificSharedPrefs(this.mGBDevice.getAddress()));
        String url = devicePrefs.getString(DeviceSettingsPreferenceConst.PREF_BANGLEJS_WEBVIEW_URL, "").trim();
        if (url.isEmpty()) {
            url = "https://banglejs.com/apps/android.html";
        }
        this.webView.loadUrl(url);
        this.webView.setWebViewClient(new WebViewClient() { // from class: id.icapps.savera.devices.banglejs.AppsManagementActivity.3
            @Override // android.webkit.WebViewClient
            public void onPageFinished(WebView view, String weburl) {
            }

            @Override // android.webkit.WebViewClient
            public boolean shouldOverrideUrlLoading(WebView vw, WebResourceRequest request) {
                Intent intent = new Intent("android.intent.action.VIEW", request.getUrl());
                vw.getContext().startActivity(intent);
                return true;
            }

            @Override // android.webkit.WebViewClient
            public void onReceivedError(WebView view, int errorCode, String description, String failingUrl) {
                Toast.makeText(AppsManagementActivity.this, "Error:" + description, 0).show();
                view.loadUrl("about:blank");
            }
        });
        this.webView.setWebChromeClient(new WebChromeClient() { // from class: id.icapps.savera.devices.banglejs.AppsManagementActivity.4
            @Override // android.webkit.WebChromeClient
            public void onPermissionRequest(PermissionRequest request) {
                request.grant(request.getResources());
            }

            @Override // android.webkit.WebChromeClient
            public boolean onShowFileChooser(WebView vw, ValueCallback<Uri[]> filePathCallback, WebChromeClient.FileChooserParams fileChooserParams) {
                if (AppsManagementActivity.this.fileChooserCallback != null) {
                    AppsManagementActivity.this.fileChooserCallback.onReceiveValue(null);
                }
                AppsManagementActivity.this.fileChooserCallback = filePathCallback;
                Intent selectionIntent = new Intent("android.intent.action.GET_CONTENT");
                selectionIntent.addCategory("android.intent.category.OPENABLE");
                String[] acceptedTypes = fileChooserParams.getAcceptTypes();
                if (acceptedTypes != null && acceptedTypes.length > 0 && acceptedTypes[0].contains("/")) {
                    selectionIntent.setType(acceptedTypes[0]);
                } else {
                    selectionIntent.setType("*/*");
                }
                Intent chooserIntent = new Intent("android.intent.action.CHOOSER");
                chooserIntent.putExtra("android.intent.extra.INTENT", selectionIntent);
                AppsManagementActivity.this.startActivityForResult(chooserIntent, 0);
                return true;
            }
        });
        this.webView.setDownloadListener(new DownloadListener() { // from class: id.icapps.savera.devices.banglejs.AppsManagementActivity.5
            @Override // android.webkit.DownloadListener
            public void onDownloadStart(String url2, String userAgent, String contentDisposition, String mimetype, long contentLength) {
                if (url2 == null) {
                    return;
                }
                if (url2.startsWith("blob:")) {
                    AppsManagementActivity.LOG.error("WebView blob: download requested, but not supported");
                    return;
                }
                if (url2.startsWith("data:") && url2.contains(";base64,")) {
                    int commaIdx = url2.indexOf(";base64,");
                    if (commaIdx < 0) {
                        AppsManagementActivity.LOG.error("WebView data: download requested, but not base64");
                        return;
                    }
                    String b64 = url2.substring(commaIdx + 8);
                    byte[] data = Base64.decode(b64, 0);
                    AppsManagementActivity.this.showSaveFileDialog(null, mimetype, data);
                    return;
                }
                Intent i = new Intent("android.intent.action.VIEW");
                i.setData(Uri.parse(url2));
                AppsManagementActivity.this.startActivity(i);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, android.app.Activity
    public void onActivityResult(int requestCode, int resultCode, Intent intent) {
        super.onActivityResult(requestCode, resultCode, intent);
        if (requestCode == 0) {
            if (this.fileChooserCallback == null) {
                return;
            }
            Uri[] results = resultCode == -1 ? new Uri[]{Uri.parse(intent.getDataString())} : null;
            this.fileChooserCallback.onReceiveValue(results);
            this.fileChooserCallback = null;
        }
        if (requestCode != 1 || resultCode == 0 || intent == null || intent.getData() == null) {
            return;
        }
        OutputStream os = null;
        try {
            try {
                try {
                    os = getContentResolver().openOutputStream(intent.getData());
                    os.write(this.fileSaveData);
                    os.close();
                    os.close();
                } catch (IOException e) {
                    e.printStackTrace();
                    os.close();
                }
            } catch (Throwable th) {
                try {
                    os.close();
                } catch (IOException e2) {
                }
                throw th;
            }
        } catch (IOException e3) {
        }
        this.fileSaveData = null;
    }
}
