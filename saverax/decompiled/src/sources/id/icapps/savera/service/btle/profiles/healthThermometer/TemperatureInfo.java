package id.icapps.savera.service.btle.profiles.healthThermometer;

import android.os.Parcel;
import android.os.Parcelable;
import java.util.Date;

/* loaded from: classes10.dex */
public class TemperatureInfo implements Parcelable {
    public static final Parcelable.Creator<TemperatureInfo> CREATOR = new Parcelable.Creator<TemperatureInfo>() { // from class: id.icapps.savera.service.btle.profiles.healthThermometer.TemperatureInfo.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public TemperatureInfo createFromParcel(Parcel in) {
            return new TemperatureInfo(in);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public TemperatureInfo[] newArray(int size) {
            return new TemperatureInfo[size];
        }
    };
    private float temperature;
    private int temperatureType;
    private Date timestamp;

    public TemperatureInfo() {
    }

    protected TemperatureInfo(Parcel in) {
        this.timestamp = new Date(in.readLong());
        this.temperature = in.readFloat();
        this.temperatureType = in.readInt();
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeLong(this.timestamp.getTime());
        dest.writeFloat(this.temperature);
        dest.writeInt(this.temperatureType);
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    public float getTemperature() {
        return this.temperature;
    }

    public Date getTimestamp() {
        return this.timestamp;
    }

    public void setTimestamp(Date date) {
        this.timestamp = date;
    }

    public void setTemperature(float temperature) {
        this.temperature = temperature;
    }

    public int getTemperatureType() {
        return this.temperatureType;
    }

    public void setTemperatureType(int temperatureType) {
        this.temperatureType = temperatureType;
    }
}
