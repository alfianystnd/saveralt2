package cyanogenmod.profiles;

import android.content.Context;
import android.media.AudioManager;
import android.os.Parcel;
import android.os.Parcelable;
import cyanogenmod.p002os.Concierge;
import java.io.IOException;
import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;

/* loaded from: classes19.dex */
public final class RingModeSettings implements Parcelable {
    public static final Parcelable.Creator<RingModeSettings> CREATOR = new Parcelable.Creator<RingModeSettings>() { // from class: cyanogenmod.profiles.RingModeSettings.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public RingModeSettings createFromParcel(Parcel in) {
            return new RingModeSettings(in);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public RingModeSettings[] newArray(int size) {
            return new RingModeSettings[size];
        }
    };
    public static final String RING_MODE_MUTE = "mute";
    public static final String RING_MODE_NORMAL = "normal";
    public static final String RING_MODE_VIBRATE = "vibrate";
    private boolean mDirty;
    private boolean mOverride;
    private String mValue;

    public RingModeSettings(Parcel parcel) {
        readFromParcel(parcel);
    }

    public RingModeSettings() {
        this(RING_MODE_NORMAL, false);
    }

    public RingModeSettings(String value, boolean override) {
        this.mValue = value;
        this.mOverride = override;
        this.mDirty = false;
    }

    public String getValue() {
        return this.mValue;
    }

    public void setValue(String value) {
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
            int ringerMode = 2;
            if (this.mValue.equals(RING_MODE_MUTE)) {
                ringerMode = 0;
            } else if (this.mValue.equals("vibrate")) {
                ringerMode = 1;
            }
            AudioManager amgr = (AudioManager) context.getSystemService("audio");
            amgr.setRingerModeInternal(ringerMode);
        }
    }

    public static RingModeSettings fromXml(XmlPullParser xpp, Context context) throws XmlPullParserException, IOException {
        int event = xpp.next();
        RingModeSettings ringModeDescriptor = new RingModeSettings();
        while (true) {
            if ((event != 3 && event != 1) || !xpp.getName().equals("ringModeDescriptor")) {
                if (event == 2) {
                    String name = xpp.getName();
                    if (name.equals("value")) {
                        ringModeDescriptor.mValue = xpp.nextText();
                    } else if (name.equals("override")) {
                        ringModeDescriptor.mOverride = Boolean.parseBoolean(xpp.nextText());
                    }
                } else if (event == 1) {
                    throw new IOException("Premature end of file while parsing ring mode settings");
                }
                event = xpp.next();
            } else {
                return ringModeDescriptor;
            }
        }
    }

    public void getXmlString(StringBuilder builder, Context context) {
        builder.append("<ringModeDescriptor>\n<value>");
        builder.append(this.mValue);
        builder.append("</value>\n<override>");
        builder.append(this.mOverride);
        builder.append("</override>\n</ringModeDescriptor>\n");
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel parcel, int i) {
        Concierge.ParcelInfo prepareParcel = Concierge.prepareParcel(parcel);
        parcel.writeInt(this.mOverride ? 1 : 0);
        parcel.writeString(this.mValue);
        parcel.writeInt(this.mDirty ? 1 : 0);
        prepareParcel.complete();
    }

    public void readFromParcel(Parcel in) {
        Concierge.ParcelInfo parcelInfo = Concierge.receiveParcel(in);
        int parcelableVersion = parcelInfo.getParcelVersion();
        if (parcelableVersion >= 2) {
            this.mOverride = in.readInt() != 0;
            this.mValue = in.readString();
            this.mDirty = in.readInt() != 0;
        }
        parcelInfo.complete();
    }
}
