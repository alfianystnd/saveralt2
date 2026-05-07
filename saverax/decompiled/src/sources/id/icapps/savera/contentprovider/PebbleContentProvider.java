package id.icapps.savera.contentprovider;

import android.content.BroadcastReceiver;
import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import id.icapps.savera.GBApplication;
import id.icapps.savera.devices.miband.MiBandConst;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.DeviceType;
import id.icapps.savera.util.preferences.DevicePrefs;

/* loaded from: classes7.dex */
public class PebbleContentProvider extends ContentProvider {
    public static final int COLUMN_APPMSG_SUPPORT = 1;
    public static final int COLUMN_CONNECTED = 0;
    public static final int COLUMN_DATALOGGING_SUPPORT = 2;
    public static final int COLUMN_VERSION_MAJOR = 3;
    public static final int COLUMN_VERSION_MINOR = 4;
    public static final int COLUMN_VERSION_POINT = 5;
    public static final int COLUMN_VERSION_TAG = 6;
    static final String PROVIDER_NAME = "com.getpebble.android.provider";
    private GBDevice mGBDevice = null;
    private final BroadcastReceiver mReceiver = new BroadcastReceiver() { // from class: id.icapps.savera.contentprovider.PebbleContentProvider.1
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            if (action.equals(GBDevice.ACTION_DEVICE_CHANGED)) {
                PebbleContentProvider.this.mGBDevice = (GBDevice) intent.getParcelableExtra(GBDevice.EXTRA_DEVICE);
            }
        }
    };
    public static final String[] columnNames = {"0", MiBandConst.MI_1, "2", "3", "4", "5", "6"};
    static final String URL = "content://com.getpebble.android.provider/state";
    static final Uri CONTENT_URI = Uri.parse(URL);

    @Override // android.content.ContentProvider
    public boolean onCreate() {
        LocalBroadcastManager.getInstance(getContext()).registerReceiver(this.mReceiver, new IntentFilter(GBDevice.ACTION_DEVICE_CHANGED));
        return true;
    }

    @Override // android.content.ContentProvider
    public Cursor query(Uri uri, String[] projection, String selection, String[] selectionArgs, String sortOrder) {
        if (uri.equals(CONTENT_URI)) {
            MatrixCursor mc = new MatrixCursor(columnNames);
            int connected = 0;
            int pebbleKit = 0;
            String fwString = "unknown";
            if (this.mGBDevice != null && this.mGBDevice.getType() == DeviceType.PEBBLE && this.mGBDevice.isInitialized()) {
                DevicePrefs deviceSpecificSharedPrefsrefs = GBApplication.getDevicePrefs(this.mGBDevice);
                if (deviceSpecificSharedPrefsrefs.getBoolean("third_party_apps_set_settings", false)) {
                    pebbleKit = 1;
                }
                connected = 1;
                fwString = this.mGBDevice.getFirmwareVersion();
            }
            mc.addRow(new Object[]{Integer.valueOf(connected), Integer.valueOf(pebbleKit), Integer.valueOf(pebbleKit), 3, 8, 2, fwString});
            return mc;
        }
        return null;
    }

    @Override // android.content.ContentProvider
    public String getType(Uri uri) {
        return null;
    }

    @Override // android.content.ContentProvider
    public Uri insert(Uri uri, ContentValues values) {
        return null;
    }

    @Override // android.content.ContentProvider
    public int delete(Uri uri, String selection, String[] selectionArgs) {
        return 0;
    }

    @Override // android.content.ContentProvider
    public int update(Uri uri, ContentValues values, String selection, String[] selectionArgs) {
        return 0;
    }
}
