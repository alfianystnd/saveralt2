package cyanogenmod.profiles;

import android.content.Context;
import android.os.Parcel;
import android.os.Parcelable;
import cyanogenmod.p002os.Concierge;
import java.io.IOException;
import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;

/* loaded from: classes19.dex */
public final class StreamSettings implements Parcelable {
    public static final Parcelable.Creator<StreamSettings> CREATOR = new Parcelable.Creator<StreamSettings>() { // from class: cyanogenmod.profiles.StreamSettings.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public StreamSettings createFromParcel(Parcel in) {
            return new StreamSettings(in);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public StreamSettings[] newArray(int size) {
            return new StreamSettings[size];
        }
    };
    private boolean mDirty;
    private boolean mOverride;
    private int mStreamId;
    private int mValue;

    public StreamSettings(Parcel parcel) {
        readFromParcel(parcel);
    }

    public StreamSettings(int streamId) {
        this(streamId, 0, false);
    }

    public StreamSettings(int streamId, int value, boolean override) {
        this.mStreamId = streamId;
        this.mValue = value;
        this.mOverride = override;
        this.mDirty = false;
    }

    public int getStreamId() {
        return this.mStreamId;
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

    public static StreamSettings fromXml(XmlPullParser xpp, Context context) throws XmlPullParserException, IOException {
        int event = xpp.next();
        StreamSettings streamDescriptor = new StreamSettings(0);
        while (true) {
            if (event != 3 || !xpp.getName().equals("streamDescriptor")) {
                if (event == 2) {
                    String name = xpp.getName();
                    if (name.equals("streamId")) {
                        streamDescriptor.mStreamId = Integer.parseInt(xpp.nextText());
                    } else if (name.equals("value")) {
                        streamDescriptor.mValue = Integer.parseInt(xpp.nextText());
                    } else if (name.equals("override")) {
                        streamDescriptor.mOverride = Boolean.parseBoolean(xpp.nextText());
                    }
                } else if (event == 1) {
                    throw new IOException("Premature end of file while parsing stream settings");
                }
                event = xpp.next();
            } else {
                return streamDescriptor;
            }
        }
    }

    public void getXmlString(StringBuilder builder, Context context) {
        builder.append("<streamDescriptor>\n<streamId>");
        builder.append(this.mStreamId);
        builder.append("</streamId>\n<value>");
        builder.append(this.mValue);
        builder.append("</value>\n<override>");
        builder.append(this.mOverride);
        builder.append("</override>\n</streamDescriptor>\n");
        this.mDirty = false;
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel parcel, int i) {
        Concierge.ParcelInfo prepareParcel = Concierge.prepareParcel(parcel);
        parcel.writeInt(this.mStreamId);
        parcel.writeInt(this.mOverride ? 1 : 0);
        parcel.writeInt(this.mValue);
        parcel.writeInt(this.mDirty ? 1 : 0);
        prepareParcel.complete();
    }

    public void readFromParcel(Parcel in) {
        Concierge.ParcelInfo parcelInfo = Concierge.receiveParcel(in);
        int parcelableVersion = parcelInfo.getParcelVersion();
        if (parcelableVersion >= 2) {
            this.mStreamId = in.readInt();
            this.mOverride = in.readInt() != 0;
            this.mValue = in.readInt();
            this.mDirty = in.readInt() != 0;
        }
        parcelInfo.complete();
    }
}
