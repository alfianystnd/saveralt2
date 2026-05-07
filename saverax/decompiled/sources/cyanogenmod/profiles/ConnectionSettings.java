package cyanogenmod.profiles;

import android.bluetooth.BluetoothAdapter;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.location.LocationManager;
import android.net.wifi.WifiManager;
import android.net.wimax.WimaxHelper;
import android.nfc.NfcAdapter;
import android.os.Parcel;
import android.os.Parcelable;
import android.provider.Settings;
import android.telephony.SubscriptionManager;
import android.telephony.TelephonyManager;
import cyanogenmod.p002os.Build;
import cyanogenmod.p002os.Concierge;
import id.icapps.savera.util.C2505GB;
import java.io.IOException;
import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;

/* loaded from: classes19.dex */
public final class ConnectionSettings implements Parcelable {
    private static final String ACTION_MODIFY_NETWORK_MODE = "com.android.internal.telephony.MODIFY_NETWORK_MODE";
    private static final int CM_MODE_2G = 0;
    private static final int CM_MODE_2G3G = 3;
    private static final int CM_MODE_3G = 1;
    private static final int CM_MODE_4G = 2;
    private static final int CM_MODE_ALL = 4;
    public static final Parcelable.Creator<ConnectionSettings> CREATOR = new Parcelable.Creator<ConnectionSettings>() { // from class: cyanogenmod.profiles.ConnectionSettings.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public ConnectionSettings createFromParcel(Parcel in) {
            return new ConnectionSettings(in);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public ConnectionSettings[] newArray(int size) {
            return new ConnectionSettings[size];
        }
    };
    private static final String EXTRA_NETWORK_MODE = "networkMode";
    private static final String EXTRA_SUB_ID = "subId";
    public static final int PROFILE_CONNECTION_2G3G4G = 9;
    public static final int PROFILE_CONNECTION_BLUETOOTH = 7;
    public static final int PROFILE_CONNECTION_GPS = 4;
    public static final int PROFILE_CONNECTION_MOBILEDATA = 0;
    public static final int PROFILE_CONNECTION_NFC = 8;
    public static final int PROFILE_CONNECTION_SYNC = 5;
    public static final int PROFILE_CONNECTION_WIFI = 1;
    public static final int PROFILE_CONNECTION_WIFIAP = 2;
    public static final int PROFILE_CONNECTION_WIMAX = 3;
    private int mConnectionId;
    private boolean mDirty;
    private boolean mOverride;
    private int mSubId;
    private int mValue;

    /* loaded from: classes19.dex */
    public static class BooleanState {
        public static final int STATE_DISALED = 0;
        public static final int STATE_ENABLED = 1;
    }

    public ConnectionSettings(Parcel parcel) {
        this.mSubId = -1;
        readFromParcel(parcel);
    }

    public ConnectionSettings(int connectionId) {
        this(connectionId, 0, false);
    }

    public ConnectionSettings(int connectionId, int value, boolean override) {
        this.mSubId = -1;
        this.mConnectionId = connectionId;
        this.mValue = value;
        this.mOverride = override;
        this.mDirty = false;
    }

    public int getConnectionId() {
        return this.mConnectionId;
    }

    public int getValue() {
        return this.mValue;
    }

    public void setValue(int value) {
        this.mValue = value;
        this.mDirty = true;
    }

    public void setOverride(boolean override) {
        this.mOverride = override;
        this.mDirty = true;
    }

    public void setSubId(int subId) {
        this.mSubId = subId;
        this.mDirty = true;
    }

    public boolean isOverride() {
        return this.mOverride;
    }

    public int getSubId() {
        return this.mSubId;
    }

    public boolean isDirty() {
        return this.mDirty;
    }

    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r7v1 */
    /* JADX WARN: Type inference failed for: r7v2, types: [boolean, int] */
    /* JADX WARN: Type inference failed for: r7v3 */
    public void processOverride(Context context) {
        NfcAdapter nfcAdapter;
        BluetoothAdapter defaultAdapter = BluetoothAdapter.getDefaultAdapter();
        LocationManager locationManager = (LocationManager) context.getSystemService("location");
        WifiManager wifiManager = (WifiManager) context.getSystemService("wifi");
        TelephonyManager telephonyManager = (TelephonyManager) context.getSystemService("phone");
        try {
            nfcAdapter = NfcAdapter.getNfcAdapter(context);
        } catch (UnsupportedOperationException e) {
            nfcAdapter = null;
        }
        boolean z = true;
        ?? r7 = getValue() == 1 ? 1 : 0;
        switch (getConnectionId()) {
            case 0:
                if (r7 != telephonyManager.getDataEnabled()) {
                    int phoneCount = telephonyManager.getPhoneCount();
                    for (int i = 0; i < phoneCount; i++) {
                        Settings.Global.putInt(context.getContentResolver(), "mobile_data" + i, r7);
                        telephonyManager.setDataEnabled(SubscriptionManager.getSubId(i)[0], r7);
                    }
                    return;
                }
                return;
            case 1:
                int wifiApState = wifiManager.getWifiApState();
                if (wifiManager.isWifiEnabled() != r7) {
                    if ((r7 != 0 && wifiApState == 12) || wifiApState == 13) {
                        wifiManager.setWifiApEnabled(null, false);
                    }
                    wifiManager.setWifiEnabled(r7);
                    return;
                }
                return;
            case 2:
                int wifiState = wifiManager.getWifiState();
                if (wifiManager.isWifiApEnabled() != r7) {
                    if ((r7 != 0 && wifiState == 2) || wifiState == 3) {
                        wifiManager.setWifiEnabled(false);
                    }
                    wifiManager.setWifiApEnabled(null, r7);
                    return;
                }
                return;
            case 3:
                if (WimaxHelper.isWimaxSupported(context) && WimaxHelper.isWimaxEnabled(context) != r7) {
                    WimaxHelper.setWimaxEnabled(context, (boolean) r7);
                    return;
                }
                return;
            case 4:
                if (locationManager.isProviderEnabled(C2505GB.NOTIFICATION_CHANNEL_ID_GPS) != r7) {
                    Settings.Secure.setLocationProviderEnabled(context.getContentResolver(), C2505GB.NOTIFICATION_CHANNEL_ID_GPS, r7);
                    return;
                }
                return;
            case 5:
                if (r7 != ContentResolver.getMasterSyncAutomatically()) {
                    ContentResolver.setMasterSyncAutomatically(r7);
                    return;
                }
                return;
            case 6:
            default:
                return;
            case 7:
                int state = defaultAdapter.getState();
                if (r7 != 0 && (state == 10 || state == 13)) {
                    defaultAdapter.enable();
                    return;
                } else {
                    if (r7 == 0) {
                        if (state == 12 || state == 11) {
                            defaultAdapter.disable();
                            return;
                        }
                        return;
                    }
                    return;
                }
            case 8:
                if (nfcAdapter != null) {
                    int adapterState = nfcAdapter.getAdapterState();
                    if (adapterState != 3 && adapterState != 2) {
                        z = false;
                    }
                    if (z != r7) {
                        if (r7 != 0) {
                            nfcAdapter.enable();
                            return;
                        } else {
                            if (r7 == 0 && adapterState != 4) {
                                nfcAdapter.disable();
                                return;
                            }
                            return;
                        }
                    }
                    return;
                }
                return;
            case 9:
                if (Build.CM_VERSION.SDK_INT >= 5) {
                    Intent intent = new Intent(ACTION_MODIFY_NETWORK_MODE);
                    intent.putExtra(EXTRA_NETWORK_MODE, getValue());
                    intent.putExtra(EXTRA_SUB_ID, getSubId());
                    context.sendBroadcast(intent, "com.android.phone.CHANGE_NETWORK_MODE");
                    return;
                }
                Intent intent2 = new Intent(ACTION_MODIFY_NETWORK_MODE);
                switch (getValue()) {
                    case 0:
                        intent2.putExtra(EXTRA_NETWORK_MODE, 1);
                        break;
                    case 1:
                        intent2.putExtra(EXTRA_NETWORK_MODE, 2);
                        break;
                    case 2:
                        intent2.putExtra(EXTRA_NETWORK_MODE, 11);
                        break;
                    case 3:
                        intent2.putExtra(EXTRA_NETWORK_MODE, 0);
                        break;
                    case 4:
                        intent2.putExtra(EXTRA_NETWORK_MODE, 9);
                        break;
                    default:
                        return;
                }
                context.sendBroadcast(intent2);
                return;
        }
    }

    public static ConnectionSettings fromXml(XmlPullParser xpp, Context context) throws XmlPullParserException, IOException {
        int event = xpp.next();
        ConnectionSettings connectionDescriptor = new ConnectionSettings(0);
        while (true) {
            if (event != 3 || !xpp.getName().equals("connectionDescriptor")) {
                if (event == 2) {
                    String name = xpp.getName();
                    if (name.equals("connectionId")) {
                        connectionDescriptor.mConnectionId = Integer.parseInt(xpp.nextText());
                    } else if (name.equals("value")) {
                        connectionDescriptor.mValue = Integer.parseInt(xpp.nextText());
                    } else if (name.equals("override")) {
                        connectionDescriptor.mOverride = Boolean.parseBoolean(xpp.nextText());
                    } else if (name.equals(EXTRA_SUB_ID)) {
                        connectionDescriptor.mSubId = Integer.parseInt(xpp.nextText());
                    }
                } else if (event == 1) {
                    throw new IOException("Premature end of file while parsing connection settings");
                }
                event = xpp.next();
            } else {
                return connectionDescriptor;
            }
        }
    }

    public void getXmlString(StringBuilder builder, Context context) {
        builder.append("<connectionDescriptor>\n<connectionId>");
        builder.append(this.mConnectionId);
        builder.append("</connectionId>\n<value>");
        builder.append(this.mValue);
        builder.append("</value>\n<override>");
        builder.append(this.mOverride);
        builder.append("</override>\n");
        if (Build.CM_VERSION.SDK_INT >= 5 && this.mConnectionId == 9 && this.mSubId != -1) {
            builder.append("<subId>").append(this.mSubId).append("</subId>\n");
        }
        builder.append("</connectionDescriptor>\n");
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel parcel, int i) {
        Concierge.ParcelInfo prepareParcel = Concierge.prepareParcel(parcel);
        parcel.writeInt(this.mConnectionId);
        parcel.writeInt(this.mOverride ? 1 : 0);
        parcel.writeInt(this.mValue);
        parcel.writeInt(this.mDirty ? 1 : 0);
        if (this.mConnectionId == 9) {
            parcel.writeInt(this.mSubId);
        }
        prepareParcel.complete();
    }

    public void readFromParcel(Parcel in) {
        Concierge.ParcelInfo parcelInfo = Concierge.receiveParcel(in);
        int parcelableVersion = parcelInfo.getParcelVersion();
        if (parcelableVersion >= 2) {
            this.mConnectionId = in.readInt();
            this.mOverride = in.readInt() != 0;
            this.mValue = in.readInt();
            this.mDirty = in.readInt() != 0;
        }
        if (parcelableVersion >= 5 && this.mConnectionId == 9) {
            this.mSubId = in.readInt();
        }
        parcelInfo.complete();
    }
}
