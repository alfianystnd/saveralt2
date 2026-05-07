package cyanogenmod.hardware;

import android.os.Parcel;
import android.os.Parcelable;
import android.util.Range;
import cyanogenmod.p002os.Concierge;
import java.util.Arrays;
import java.util.BitSet;
import java.util.List;

/* loaded from: classes19.dex */
public class LiveDisplayConfig implements Parcelable {
    public static final Parcelable.Creator<LiveDisplayConfig> CREATOR = new Parcelable.Creator<LiveDisplayConfig>() { // from class: cyanogenmod.hardware.LiveDisplayConfig.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public LiveDisplayConfig createFromParcel(Parcel in) {
            return new LiveDisplayConfig(in);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public LiveDisplayConfig[] newArray(int size) {
            return new LiveDisplayConfig[size];
        }
    };
    private final BitSet mAllModes;
    private final BitSet mCapabilities;
    private final Range<Integer> mColorBalanceRange;
    private final Range<Integer> mColorTemperatureRange;
    private final Range<Float> mContrastRange;
    private final boolean mDefaultAutoContrast;
    private final boolean mDefaultAutoOutdoorMode;
    private final boolean mDefaultCABC;
    private final boolean mDefaultColorEnhancement;
    private final int mDefaultDayTemperature;
    private final int mDefaultMode;
    private final int mDefaultNightTemperature;
    private final Range<Float> mHueRange;
    private final Range<Float> mIntensityRange;
    private final Range<Float> mSaturationRange;
    private final Range<Float> mSaturationThresholdRange;

    public LiveDisplayConfig(BitSet capabilities, int defaultMode, int defaultDayTemperature, int defaultNightTemperature, boolean defaultAutoOutdoorMode, boolean defaultAutoContrast, boolean defaultCABC, boolean defaultColorEnhancement, Range<Integer> colorTemperatureRange, Range<Integer> colorBalanceRange, Range<Float> hueRange, Range<Float> saturationRange, Range<Float> intensityRange, Range<Float> contrastRange, Range<Float> saturationThresholdRange) {
        this.mAllModes = new BitSet();
        this.mCapabilities = (BitSet) capabilities.clone();
        this.mAllModes.set(0, 4);
        this.mDefaultMode = defaultMode;
        this.mDefaultDayTemperature = defaultDayTemperature;
        this.mDefaultNightTemperature = defaultNightTemperature;
        this.mDefaultAutoContrast = defaultAutoContrast;
        this.mDefaultAutoOutdoorMode = defaultAutoOutdoorMode;
        this.mDefaultCABC = defaultCABC;
        this.mDefaultColorEnhancement = defaultColorEnhancement;
        this.mColorTemperatureRange = colorTemperatureRange;
        this.mColorBalanceRange = colorBalanceRange;
        this.mHueRange = hueRange;
        this.mSaturationRange = saturationRange;
        this.mIntensityRange = intensityRange;
        this.mContrastRange = contrastRange;
        this.mSaturationThresholdRange = saturationThresholdRange;
    }

    private LiveDisplayConfig(Parcel parcel) {
        this.mAllModes = new BitSet();
        Concierge.ParcelInfo parcelInfo = Concierge.receiveParcel(parcel);
        int parcelableVersion = parcelInfo.getParcelVersion();
        int defaultMode = 0;
        int defaultDayTemperature = -1;
        int defaultNightTemperature = -1;
        boolean defaultAutoContrast = false;
        boolean defaultAutoOutdoorMode = false;
        boolean defaultCABC = false;
        boolean defaultColorEnhancement = false;
        int minColorTemperature = 0;
        int maxColorTemperature = 0;
        int minColorBalance = 0;
        int maxColorBalance = 0;
        long capabilities = 0;
        float[] paRanges = new float[10];
        if (parcelableVersion >= 6) {
            capabilities = parcel.readLong();
            defaultMode = parcel.readInt();
            defaultDayTemperature = parcel.readInt();
            defaultNightTemperature = parcel.readInt();
            defaultAutoContrast = parcel.readInt() == 1;
            defaultAutoOutdoorMode = parcel.readInt() == 1;
            defaultCABC = parcel.readInt() == 1;
            defaultColorEnhancement = parcel.readInt() == 1;
            minColorTemperature = parcel.readInt();
            maxColorTemperature = parcel.readInt();
            minColorBalance = parcel.readInt();
            maxColorBalance = parcel.readInt();
            parcel.readFloatArray(paRanges);
        }
        this.mCapabilities = BitSet.valueOf(new long[]{capabilities});
        this.mAllModes.set(0, 4);
        this.mDefaultMode = defaultMode;
        this.mDefaultDayTemperature = defaultDayTemperature;
        this.mDefaultNightTemperature = defaultNightTemperature;
        this.mDefaultAutoContrast = defaultAutoContrast;
        this.mDefaultAutoOutdoorMode = defaultAutoOutdoorMode;
        this.mDefaultCABC = defaultCABC;
        this.mDefaultColorEnhancement = defaultColorEnhancement;
        this.mColorTemperatureRange = Range.create(Integer.valueOf(minColorTemperature), Integer.valueOf(maxColorTemperature));
        this.mColorBalanceRange = Range.create(Integer.valueOf(minColorBalance), Integer.valueOf(maxColorBalance));
        this.mHueRange = Range.create(Float.valueOf(paRanges[0]), Float.valueOf(paRanges[1]));
        this.mSaturationRange = Range.create(Float.valueOf(paRanges[2]), Float.valueOf(paRanges[3]));
        this.mIntensityRange = Range.create(Float.valueOf(paRanges[4]), Float.valueOf(paRanges[5]));
        this.mContrastRange = Range.create(Float.valueOf(paRanges[6]), Float.valueOf(paRanges[7]));
        this.mSaturationThresholdRange = Range.create(Float.valueOf(paRanges[8]), Float.valueOf(paRanges[9]));
        parcelInfo.complete();
    }

    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("capabilities=").append(this.mCapabilities.toString());
        sb.append(" defaultMode=").append(this.mDefaultMode);
        sb.append(" defaultDayTemperature=").append(this.mDefaultDayTemperature);
        sb.append(" defaultNightTemperature=").append(this.mDefaultNightTemperature);
        sb.append(" defaultAutoOutdoorMode=").append(this.mDefaultAutoOutdoorMode);
        sb.append(" defaultAutoContrast=").append(this.mDefaultAutoContrast);
        sb.append(" defaultCABC=").append(this.mDefaultCABC);
        sb.append(" defaultColorEnhancement=").append(this.mDefaultColorEnhancement);
        sb.append(" colorTemperatureRange=").append(this.mColorTemperatureRange);
        if (this.mCapabilities.get(16)) {
            sb.append(" colorBalanceRange=").append(this.mColorBalanceRange);
        }
        if (this.mCapabilities.get(17)) {
            sb.append(" hueRange=").append(this.mHueRange);
            sb.append(" saturationRange=").append(this.mSaturationRange);
            sb.append(" intensityRange=").append(this.mIntensityRange);
            sb.append(" contrastRange=").append(this.mContrastRange);
            sb.append(" saturationThresholdRange=").append(this.mSaturationThresholdRange);
        }
        return sb.toString();
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel parcel, int i) {
        Concierge.ParcelInfo prepareParcel = Concierge.prepareParcel(parcel);
        long[] longArray = this.mCapabilities.toLongArray();
        parcel.writeLong((longArray == null || longArray.length <= 0) ? 0L : longArray[0]);
        parcel.writeInt(this.mDefaultMode);
        parcel.writeInt(this.mDefaultDayTemperature);
        parcel.writeInt(this.mDefaultNightTemperature);
        parcel.writeInt(this.mDefaultAutoContrast ? 1 : 0);
        parcel.writeInt(this.mDefaultAutoOutdoorMode ? 1 : 0);
        parcel.writeInt(this.mDefaultCABC ? 1 : 0);
        parcel.writeInt(this.mDefaultColorEnhancement ? 1 : 0);
        parcel.writeInt(this.mColorTemperatureRange.getLower().intValue());
        parcel.writeInt(this.mColorTemperatureRange.getUpper().intValue());
        parcel.writeInt(this.mColorBalanceRange.getLower().intValue());
        parcel.writeInt(this.mColorBalanceRange.getUpper().intValue());
        parcel.writeFloatArray(new float[]{this.mHueRange.getLower().floatValue(), this.mHueRange.getUpper().floatValue(), this.mSaturationRange.getLower().floatValue(), this.mSaturationRange.getUpper().floatValue(), this.mIntensityRange.getLower().floatValue(), this.mIntensityRange.getUpper().floatValue(), this.mContrastRange.getLower().floatValue(), this.mContrastRange.getUpper().floatValue(), this.mSaturationThresholdRange.getLower().floatValue(), this.mSaturationThresholdRange.getUpper().floatValue()});
        prepareParcel.complete();
    }

    public boolean hasFeature(int feature) {
        return ((feature >= 0 && feature <= 4) || (feature >= 10 && feature <= 17)) && (feature == 0 || this.mCapabilities.get(feature));
    }

    public boolean isAvailable() {
        return !this.mCapabilities.isEmpty();
    }

    public boolean hasModeSupport() {
        return isAvailable() && this.mCapabilities.intersects(this.mAllModes);
    }

    public int getDefaultDayTemperature() {
        return this.mDefaultDayTemperature;
    }

    public int getDefaultNightTemperature() {
        return this.mDefaultNightTemperature;
    }

    public int getDefaultMode() {
        return this.mDefaultMode;
    }

    public boolean getDefaultAutoContrast() {
        return this.mDefaultAutoContrast;
    }

    public boolean getDefaultAutoOutdoorMode() {
        return this.mDefaultAutoOutdoorMode;
    }

    public boolean getDefaultCABC() {
        return this.mDefaultCABC;
    }

    public boolean getDefaultColorEnhancement() {
        return this.mDefaultColorEnhancement;
    }

    public Range<Integer> getColorTemperatureRange() {
        return this.mColorTemperatureRange;
    }

    public Range<Integer> getColorBalanceRange() {
        return this.mColorBalanceRange;
    }

    public Range<Float> getHueRange() {
        return this.mHueRange;
    }

    public Range<Float> getSaturationRange() {
        return this.mSaturationRange;
    }

    public Range<Float> getIntensityRange() {
        return this.mIntensityRange;
    }

    public Range<Float> getContrastRange() {
        return this.mContrastRange;
    }

    public Range<Float> getSaturationThresholdRange() {
        return this.mSaturationThresholdRange;
    }

    public List<Range<Float>> getPictureAdjustmentRanges() {
        return Arrays.asList(this.mHueRange, this.mSaturationRange, this.mIntensityRange, this.mContrastRange, this.mSaturationThresholdRange);
    }
}
