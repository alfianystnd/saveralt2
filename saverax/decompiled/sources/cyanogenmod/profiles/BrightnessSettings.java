package cyanogenmod.profiles;

import android.content.Context;
import android.os.Parcel;
import android.os.Parcelable;
import android.provider.Settings;
import cyanogenmod.p002os.Concierge;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import java.io.IOException;
import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;

/* loaded from: classes19.dex */
public final class BrightnessSettings implements Parcelable {
    public static final Parcelable.Creator<BrightnessSettings> CREATOR = new Parcelable.Creator<BrightnessSettings>() { // from class: cyanogenmod.profiles.BrightnessSettings.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public BrightnessSettings createFromParcel(Parcel in) {
            return new BrightnessSettings(in);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public BrightnessSettings[] newArray(int size) {
            return new BrightnessSettings[size];
        }
    };
    private boolean mDirty;
    private boolean mOverride;
    private int mValue;

    public BrightnessSettings(Parcel parcel) {
        readFromParcel(parcel);
    }

    public BrightnessSettings() {
        this(0, false);
    }

    public BrightnessSettings(int value, boolean override) {
        this.mValue = value;
        this.mOverride = override;
        this.mDirty = false;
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

    public boolean isOverride() {
        return this.mOverride;
    }

    public boolean isDirty() {
        return this.mDirty;
    }

    public void processOverride(Context context) {
        if (isOverride()) {
            boolean automatic = Settings.System.getInt(context.getContentResolver(), "screen_brightness_mode", 0) == 1;
            if (automatic) {
                float current = Settings.System.getFloat(context.getContentResolver(), "screen_auto_brightness_adj", -2.0f);
                float adj = (this.mValue / 127.5f) - 1.0f;
                if (current != adj) {
                    Settings.System.putFloat(context.getContentResolver(), "screen_auto_brightness_adj", adj);
                    return;
                }
                return;
            }
            int current2 = Settings.System.getInt(context.getContentResolver(), DeviceSettingsPreferenceConst.PREF_SCREEN_BRIGHTNESS, -1);
            if (current2 != this.mValue) {
                Settings.System.putInt(context.getContentResolver(), DeviceSettingsPreferenceConst.PREF_SCREEN_BRIGHTNESS, this.mValue);
            }
        }
    }

    public static BrightnessSettings fromXml(XmlPullParser xpp, Context context) throws XmlPullParserException, IOException {
        int event = xpp.next();
        BrightnessSettings brightnessDescriptor = new BrightnessSettings();
        while (true) {
            if (event != 3 || !xpp.getName().equals("brightnessDescriptor")) {
                if (event == 2) {
                    String name = xpp.getName();
                    if (name.equals("value")) {
                        brightnessDescriptor.mValue = Integer.parseInt(xpp.nextText());
                    } else if (name.equals("override")) {
                        brightnessDescriptor.mOverride = Boolean.parseBoolean(xpp.nextText());
                    }
                }
                event = xpp.next();
            } else {
                return brightnessDescriptor;
            }
        }
    }

    public void getXmlString(StringBuilder builder, Context context) {
        builder.append("<brightnessDescriptor>\n<value>");
        builder.append(this.mValue);
        builder.append("</value>\n<override>");
        builder.append(this.mOverride);
        builder.append("</override>\n</brightnessDescriptor>\n");
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel parcel, int i) {
        Concierge.ParcelInfo prepareParcel = Concierge.prepareParcel(parcel);
        parcel.writeInt(this.mOverride ? 1 : 0);
        parcel.writeInt(this.mValue);
        parcel.writeInt(this.mDirty ? 1 : 0);
        prepareParcel.complete();
    }

    public void readFromParcel(Parcel in) {
        Concierge.ParcelInfo parcelInfo = Concierge.receiveParcel(in);
        int parcelableVersion = parcelInfo.getParcelVersion();
        if (parcelableVersion >= 2) {
            this.mOverride = in.readInt() != 0;
            this.mValue = in.readInt();
            this.mDirty = in.readInt() != 0;
        }
        parcelInfo.complete();
    }
}
