package androidx.camera.core.impl.utils;

import android.os.Build;
import android.util.Pair;
import androidx.camera.core.ImageProxy;
import androidx.camera.core.Logger;
import androidx.camera.core.impl.CameraCaptureMetaData;
import androidx.core.util.Preconditions;
import java.nio.ByteOrder;
import java.util.Arrays;
import java.util.Collections;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import no.nordicsemi.android.dfu.DfuBaseService;

/* loaded from: classes.dex */
public class ExifData {
    private static final boolean DEBUG = false;
    static final int IFD_TYPE_EXIF = 1;
    static final int IFD_TYPE_GPS = 2;
    static final int IFD_TYPE_INTEROPERABILITY = 3;
    static final int IFD_TYPE_PRIMARY = 0;
    private static final int MM_IN_MICRONS = 1000;
    private static final String TAG = "ExifData";
    private final List<Map<String, ExifAttribute>> mAttributes;
    private final ByteOrder mByteOrder;
    static final String[] IFD_FORMAT_NAMES = {"", "BYTE", "STRING", "USHORT", "ULONG", "URATIONAL", "SBYTE", "UNDEFINED", "SSHORT", "SLONG", "SRATIONAL", "SINGLE", "DOUBLE", "IFD"};
    static final String TAG_SUB_IFD_POINTER = "SubIFDPointer";
    static final String TAG_EXIF_IFD_POINTER = "ExifIFDPointer";
    static final String TAG_GPS_INFO_IFD_POINTER = "GPSInfoIFDPointer";
    private static final ExifTag[] IFD_TIFF_TAGS = {new ExifTag("ImageWidth", 256, 3, 4), new ExifTag("ImageLength", 257, 3, 4), new ExifTag("Make", 271, 2), new ExifTag("Model", 272, 2), new ExifTag("Orientation", 274, 3), new ExifTag("XResolution", 282, 5), new ExifTag("YResolution", DfuBaseService.NOTIFICATION_ID, 5), new ExifTag("ResolutionUnit", 296, 3), new ExifTag("Software", 305, 2), new ExifTag("DateTime", 306, 2), new ExifTag("YCbCrPositioning", 531, 3), new ExifTag(TAG_SUB_IFD_POINTER, 330, 4), new ExifTag(TAG_EXIF_IFD_POINTER, 34665, 4), new ExifTag(TAG_GPS_INFO_IFD_POINTER, 34853, 4)};
    static final String TAG_INTEROPERABILITY_IFD_POINTER = "InteroperabilityIFDPointer";
    private static final ExifTag[] IFD_EXIF_TAGS = {new ExifTag("ExposureTime", 33434, 5), new ExifTag("FNumber", 33437, 5), new ExifTag("ExposureProgram", 34850, 3), new ExifTag("PhotographicSensitivity", 34855, 3), new ExifTag("SensitivityType", 34864, 3), new ExifTag("ExifVersion", 36864, 2), new ExifTag("DateTimeOriginal", 36867, 2), new ExifTag("DateTimeDigitized", 36868, 2), new ExifTag("ComponentsConfiguration", 37121, 7), new ExifTag("ShutterSpeedValue", 37377, 10), new ExifTag("ApertureValue", 37378, 5), new ExifTag("BrightnessValue", 37379, 10), new ExifTag("ExposureBiasValue", 37380, 10), new ExifTag("MaxApertureValue", 37381, 5), new ExifTag("MeteringMode", 37383, 3), new ExifTag("LightSource", 37384, 3), new ExifTag("Flash", 37385, 3), new ExifTag("FocalLength", 37386, 5), new ExifTag("SubSecTime", 37520, 2), new ExifTag("SubSecTimeOriginal", 37521, 2), new ExifTag("SubSecTimeDigitized", 37522, 2), new ExifTag("FlashpixVersion", 40960, 7), new ExifTag("ColorSpace", 40961, 3), new ExifTag("PixelXDimension", 40962, 3, 4), new ExifTag("PixelYDimension", 40963, 3, 4), new ExifTag(TAG_INTEROPERABILITY_IFD_POINTER, 40965, 4), new ExifTag("FocalPlaneResolutionUnit", 41488, 3), new ExifTag("SensingMethod", 41495, 3), new ExifTag("FileSource", 41728, 7), new ExifTag("SceneType", 41729, 7), new ExifTag("CustomRendered", 41985, 3), new ExifTag("ExposureMode", 41986, 3), new ExifTag("WhiteBalance", 41987, 3), new ExifTag("SceneCaptureType", 41990, 3), new ExifTag("Contrast", 41992, 3), new ExifTag("Saturation", 41993, 3), new ExifTag("Sharpness", 41994, 3)};
    private static final ExifTag[] IFD_GPS_TAGS = {new ExifTag("GPSVersionID", 0, 1), new ExifTag("GPSLatitudeRef", 1, 2), new ExifTag("GPSLatitude", 2, 5, 10), new ExifTag("GPSLongitudeRef", 3, 2), new ExifTag("GPSLongitude", 4, 5, 10), new ExifTag("GPSAltitudeRef", 5, 1), new ExifTag("GPSAltitude", 6, 5), new ExifTag("GPSTimeStamp", 7, 5), new ExifTag("GPSSpeedRef", 12, 2), new ExifTag("GPSTrackRef", 14, 2), new ExifTag("GPSImgDirectionRef", 16, 2), new ExifTag("GPSDestBearingRef", 23, 2), new ExifTag("GPSDestDistanceRef", 25, 2)};
    static final ExifTag[] EXIF_POINTER_TAGS = {new ExifTag(TAG_SUB_IFD_POINTER, 330, 4), new ExifTag(TAG_EXIF_IFD_POINTER, 34665, 4), new ExifTag(TAG_GPS_INFO_IFD_POINTER, 34853, 4), new ExifTag(TAG_INTEROPERABILITY_IFD_POINTER, 40965, 4)};
    private static final ExifTag[] IFD_INTEROPERABILITY_TAGS = {new ExifTag("InteroperabilityIndex", 1, 2)};
    static final ExifTag[][] EXIF_TAGS = {IFD_TIFF_TAGS, IFD_EXIF_TAGS, IFD_GPS_TAGS, IFD_INTEROPERABILITY_TAGS};
    static final HashSet<String> sTagSetForCompatibility = new HashSet<>(Arrays.asList("FNumber", "ExposureTime", "GPSTimeStamp"));

    /* loaded from: classes.dex */
    public enum WhiteBalanceMode {
        AUTO,
        MANUAL
    }

    ExifData(ByteOrder order, List<Map<String, ExifAttribute>> attributes) {
        Preconditions.checkState(attributes.size() == EXIF_TAGS.length, "Malformed attributes list. Number of IFDs mismatch.");
        this.mByteOrder = order;
        this.mAttributes = attributes;
    }

    public static ExifData create(ImageProxy imageProxy, int rotationDegrees) {
        Builder builder = builderForDevice();
        if (imageProxy.getImageInfo() != null) {
            imageProxy.getImageInfo().populateExifData(builder);
        }
        builder.setOrientationDegrees(rotationDegrees);
        return builder.setImageWidth(imageProxy.getWidth()).setImageHeight(imageProxy.getHeight()).build();
    }

    public ByteOrder getByteOrder() {
        return this.mByteOrder;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public Map<String, ExifAttribute> getAttributes(int ifdIndex) {
        Preconditions.checkArgumentInRange(ifdIndex, 0, EXIF_TAGS.length, "Invalid IFD index: " + ifdIndex + ". Index should be between [0, EXIF_TAGS.length] ");
        return this.mAttributes.get(ifdIndex);
    }

    public String getAttribute(String tag) {
        ExifAttribute attribute = getExifAttribute(tag);
        if (attribute == null) {
            return null;
        }
        if (!sTagSetForCompatibility.contains(tag)) {
            return attribute.getStringValue(this.mByteOrder);
        }
        if (tag.equals("GPSTimeStamp")) {
            if (attribute.format != 5 && attribute.format != 10) {
                Logger.m117w(TAG, "GPS Timestamp format is not rational. format=" + attribute.format);
                return null;
            }
            LongRational[] array = (LongRational[]) attribute.getValue(this.mByteOrder);
            if (array == null || array.length != 3) {
                Logger.m117w(TAG, "Invalid GPS Timestamp array. array=" + Arrays.toString(array));
                return null;
            }
            return String.format(Locale.US, "%02d:%02d:%02d", Integer.valueOf((int) (((float) array[0].getNumerator()) / ((float) array[0].getDenominator()))), Integer.valueOf((int) (((float) array[1].getNumerator()) / ((float) array[1].getDenominator()))), Integer.valueOf((int) (((float) array[2].getNumerator()) / ((float) array[2].getDenominator()))));
        }
        try {
            return Double.toString(attribute.getDoubleValue(this.mByteOrder));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private ExifAttribute getExifAttribute(String tag) {
        if ("ISOSpeedRatings".equals(tag)) {
            tag = "PhotographicSensitivity";
        }
        for (int i = 0; i < EXIF_TAGS.length; i++) {
            ExifAttribute value = this.mAttributes.get(i).get(tag);
            if (value != null) {
                return value;
            }
        }
        return null;
    }

    public static Builder builderForDevice() {
        return new Builder(ByteOrder.BIG_ENDIAN).setAttribute("Orientation", String.valueOf(1)).setAttribute("XResolution", "72/1").setAttribute("YResolution", "72/1").setAttribute("ResolutionUnit", String.valueOf(2)).setAttribute("YCbCrPositioning", String.valueOf(1)).setAttribute("Make", Build.MANUFACTURER).setAttribute("Model", Build.MODEL);
    }

    /* loaded from: classes.dex */
    public static final class Builder {
        private static final int DATETIME_VALUE_STRING_LENGTH = 19;
        final List<Map<String, ExifAttribute>> mAttributes = Collections.list(new Enumeration<Map<String, ExifAttribute>>() { // from class: androidx.camera.core.impl.utils.ExifData.Builder.2
            int mIfdIndex = 0;

            @Override // java.util.Enumeration
            public boolean hasMoreElements() {
                return this.mIfdIndex < ExifData.EXIF_TAGS.length;
            }

            @Override // java.util.Enumeration
            public Map<String, ExifAttribute> nextElement() {
                this.mIfdIndex++;
                return new HashMap();
            }
        });
        private final ByteOrder mByteOrder;
        private static final Pattern GPS_TIMESTAMP_PATTERN = Pattern.compile("^(\\d{2}):(\\d{2}):(\\d{2})$");
        private static final Pattern DATETIME_PRIMARY_FORMAT_PATTERN = Pattern.compile("^(\\d{4}):(\\d{2}):(\\d{2})\\s(\\d{2}):(\\d{2}):(\\d{2})$");
        private static final Pattern DATETIME_SECONDARY_FORMAT_PATTERN = Pattern.compile("^(\\d{4})-(\\d{2})-(\\d{2})\\s(\\d{2}):(\\d{2}):(\\d{2})$");
        static final List<HashMap<String, ExifTag>> sExifTagMapsForWriting = Collections.list(new Enumeration<HashMap<String, ExifTag>>() { // from class: androidx.camera.core.impl.utils.ExifData.Builder.1
            int mIfdIndex = 0;

            @Override // java.util.Enumeration
            public boolean hasMoreElements() {
                return this.mIfdIndex < ExifData.EXIF_TAGS.length;
            }

            @Override // java.util.Enumeration
            public HashMap<String, ExifTag> nextElement() {
                HashMap<String, ExifTag> map = new HashMap<>();
                for (ExifTag tag : ExifData.EXIF_TAGS[this.mIfdIndex]) {
                    map.put(tag.name, tag);
                }
                this.mIfdIndex++;
                return map;
            }
        });

        Builder(ByteOrder byteOrder) {
            this.mByteOrder = byteOrder;
        }

        public Builder setImageWidth(int width) {
            return setAttribute("ImageWidth", String.valueOf(width));
        }

        public Builder setImageHeight(int height) {
            return setAttribute("ImageLength", String.valueOf(height));
        }

        public Builder setOrientationDegrees(int orientationDegrees) {
            int orientationEnum;
            switch (orientationDegrees) {
                case 0:
                    orientationEnum = 1;
                    break;
                case 90:
                    orientationEnum = 6;
                    break;
                case 180:
                    orientationEnum = 3;
                    break;
                case 270:
                    orientationEnum = 8;
                    break;
                default:
                    Logger.m117w(ExifData.TAG, "Unexpected orientation value: " + orientationDegrees + ". Must be one of 0, 90, 180, 270.");
                    orientationEnum = 0;
                    break;
            }
            return setAttribute("Orientation", String.valueOf(orientationEnum));
        }

        public Builder setFlashState(CameraCaptureMetaData.FlashState flashState) {
            short value;
            if (flashState == CameraCaptureMetaData.FlashState.UNKNOWN) {
                return this;
            }
            switch (flashState) {
                case READY:
                    value = 0;
                    break;
                case NONE:
                    value = 32;
                    break;
                case FIRED:
                    value = 1;
                    break;
                default:
                    Logger.m117w(ExifData.TAG, "Unknown flash state: " + flashState);
                    return this;
            }
            if ((value & 1) == 1) {
                setAttribute("LightSource", String.valueOf(4));
            }
            return setAttribute("Flash", String.valueOf((int) value));
        }

        public Builder setExposureTimeNanos(long exposureTimeNs) {
            return setAttribute("ExposureTime", String.valueOf(exposureTimeNs / TimeUnit.SECONDS.toNanos(1L)));
        }

        public Builder setLensFNumber(float fNumber) {
            return setAttribute("FNumber", String.valueOf(fNumber));
        }

        public Builder setIso(int iso) {
            return setAttribute("SensitivityType", String.valueOf(3)).setAttribute("PhotographicSensitivity", String.valueOf(Math.min(65535, iso)));
        }

        public Builder setFocalLength(float focalLength) {
            LongRational focalLengthRational = new LongRational(1000.0f * focalLength, 1000L);
            return setAttribute("FocalLength", focalLengthRational.toString());
        }

        public Builder setWhiteBalanceMode(WhiteBalanceMode whiteBalanceMode) {
            String wbString = null;
            switch (whiteBalanceMode) {
                case AUTO:
                    wbString = String.valueOf(0);
                    break;
                case MANUAL:
                    wbString = String.valueOf(1);
                    break;
            }
            return setAttribute("WhiteBalance", wbString);
        }

        public Builder setAttribute(String tag, String value) {
            setAttributeInternal(tag, value, this.mAttributes);
            return this;
        }

        public Builder removeAttribute(String tag) {
            setAttributeInternal(tag, null, this.mAttributes);
            return this;
        }

        private void setAttributeIfMissing(String tag, String value, List<Map<String, ExifAttribute>> attributes) {
            for (Map<String, ExifAttribute> attrs : attributes) {
                if (attrs.containsKey(tag)) {
                    return;
                }
            }
            setAttributeInternal(tag, value, attributes);
        }

        private void setAttributeInternal(String tag, String value, List<Map<String, ExifAttribute>> attributes) {
            String tag2;
            int dataFormat;
            String value2 = value;
            if (("DateTime".equals(tag) || "DateTimeOriginal".equals(tag) || "DateTimeDigitized".equals(tag)) && value2 != null) {
                boolean isPrimaryFormat = DATETIME_PRIMARY_FORMAT_PATTERN.matcher(value2).find();
                boolean isSecondaryFormat = DATETIME_SECONDARY_FORMAT_PATTERN.matcher(value2).find();
                if (value.length() != 19 || (!isPrimaryFormat && !isSecondaryFormat)) {
                    Logger.m117w(ExifData.TAG, "Invalid value for " + tag + " : " + value2);
                    return;
                } else if (isSecondaryFormat) {
                    value2 = value2.replaceAll("-", ":");
                }
            }
            if (!"ISOSpeedRatings".equals(tag)) {
                tag2 = tag;
            } else {
                tag2 = "PhotographicSensitivity";
            }
            int i = 2;
            int i2 = 1;
            if (value2 != null && ExifData.sTagSetForCompatibility.contains(tag2)) {
                if (tag2.equals("GPSTimeStamp")) {
                    Matcher m = GPS_TIMESTAMP_PATTERN.matcher(value2);
                    if (!m.find()) {
                        Logger.m117w(ExifData.TAG, "Invalid value for " + tag2 + " : " + value2);
                        return;
                    }
                    value2 = Integer.parseInt((String) Preconditions.checkNotNull(m.group(1))) + "/1," + Integer.parseInt((String) Preconditions.checkNotNull(m.group(2))) + "/1," + Integer.parseInt((String) Preconditions.checkNotNull(m.group(3))) + "/1";
                } else {
                    try {
                        double doubleValue = Double.parseDouble(value2);
                        value2 = new LongRational(doubleValue).toString();
                    } catch (NumberFormatException e) {
                        Logger.m118w(ExifData.TAG, "Invalid value for " + tag2 + " : " + value2, e);
                        return;
                    }
                }
            }
            int i3 = 0;
            while (i3 < ExifData.EXIF_TAGS.length) {
                ExifTag exifTag = sExifTagMapsForWriting.get(i3).get(tag2);
                if (exifTag != null) {
                    if (value2 == null) {
                        attributes.get(i3).remove(tag2);
                    } else {
                        Pair<Integer, Integer> guess = guessDataFormat(value2);
                        int i4 = -1;
                        if (exifTag.primaryFormat == ((Integer) guess.first).intValue() || exifTag.primaryFormat == ((Integer) guess.second).intValue()) {
                            dataFormat = exifTag.primaryFormat;
                        } else if (exifTag.secondaryFormat != -1 && (exifTag.secondaryFormat == ((Integer) guess.first).intValue() || exifTag.secondaryFormat == ((Integer) guess.second).intValue())) {
                            dataFormat = exifTag.secondaryFormat;
                        } else {
                            int dataFormat2 = exifTag.primaryFormat;
                            if (dataFormat2 == i2 || exifTag.primaryFormat == 7 || exifTag.primaryFormat == i) {
                                dataFormat = exifTag.primaryFormat;
                            }
                        }
                        char c = 0;
                        switch (dataFormat) {
                            case 1:
                                attributes.get(i3).put(tag2, ExifAttribute.createByte(value2));
                                break;
                            case 2:
                            case 7:
                                attributes.get(i3).put(tag2, ExifAttribute.createString(value2));
                                break;
                            case 3:
                                String[] values = value2.split(",", -1);
                                int[] intArray = new int[values.length];
                                for (int j = 0; j < values.length; j++) {
                                    intArray[j] = Integer.parseInt(values[j]);
                                }
                                attributes.get(i3).put(tag2, ExifAttribute.createUShort(intArray, this.mByteOrder));
                                break;
                            case 4:
                                String[] values2 = value2.split(",", -1);
                                long[] longArray = new long[values2.length];
                                for (int j2 = 0; j2 < values2.length; j2++) {
                                    longArray[j2] = Long.parseLong(values2[j2]);
                                }
                                attributes.get(i3).put(tag2, ExifAttribute.createULong(longArray, this.mByteOrder));
                                break;
                            case 5:
                                String[] values3 = value2.split(",", -1);
                                LongRational[] rationalArray = new LongRational[values3.length];
                                int j3 = 0;
                                while (j3 < values3.length) {
                                    String[] numbers = values3[j3].split("/", -1);
                                    rationalArray[j3] = new LongRational((long) Double.parseDouble(numbers[0]), (long) Double.parseDouble(numbers[1]));
                                    j3++;
                                    exifTag = exifTag;
                                    guess = guess;
                                }
                                attributes.get(i3).put(tag2, ExifAttribute.createURational(rationalArray, this.mByteOrder));
                                break;
                            case 9:
                                String[] values4 = value2.split(",", -1);
                                int[] intArray2 = new int[values4.length];
                                for (int j4 = 0; j4 < values4.length; j4++) {
                                    intArray2[j4] = Integer.parseInt(values4[j4]);
                                }
                                attributes.get(i3).put(tag2, ExifAttribute.createSLong(intArray2, this.mByteOrder));
                                break;
                            case 10:
                                String[] values5 = value2.split(",", -1);
                                LongRational[] rationalArray2 = new LongRational[values5.length];
                                int j5 = 0;
                                while (j5 < values5.length) {
                                    String[] numbers2 = values5[j5].split("/", i4);
                                    rationalArray2[j5] = new LongRational((long) Double.parseDouble(numbers2[c]), (long) Double.parseDouble(numbers2[i2]));
                                    j5++;
                                    dataFormat = dataFormat;
                                    i2 = 1;
                                    c = 0;
                                    i4 = -1;
                                }
                                attributes.get(i3).put(tag2, ExifAttribute.createSRational(rationalArray2, this.mByteOrder));
                                break;
                            case 12:
                                String[] values6 = value2.split(",", -1);
                                double[] doubleArray = new double[values6.length];
                                for (int j6 = 0; j6 < values6.length; j6++) {
                                    doubleArray[j6] = Double.parseDouble(values6[j6]);
                                }
                                attributes.get(i3).put(tag2, ExifAttribute.createDouble(doubleArray, this.mByteOrder));
                                break;
                        }
                    }
                }
                i3++;
                i = 2;
                i2 = 1;
            }
        }

        public ExifData build() {
            List<Map<String, ExifAttribute>> attributes = Collections.list(new Enumeration<Map<String, ExifAttribute>>() { // from class: androidx.camera.core.impl.utils.ExifData.Builder.3
                final Enumeration<Map<String, ExifAttribute>> mMapEnumeration;

                {
                    this.mMapEnumeration = Collections.enumeration(Builder.this.mAttributes);
                }

                @Override // java.util.Enumeration
                public boolean hasMoreElements() {
                    return this.mMapEnumeration.hasMoreElements();
                }

                @Override // java.util.Enumeration
                public Map<String, ExifAttribute> nextElement() {
                    return new HashMap(this.mMapEnumeration.nextElement());
                }
            });
            if (!attributes.get(1).isEmpty()) {
                setAttributeIfMissing("ExposureProgram", String.valueOf(0), attributes);
                setAttributeIfMissing("ExifVersion", "0230", attributes);
                setAttributeIfMissing("ComponentsConfiguration", "1,2,3,0", attributes);
                setAttributeIfMissing("MeteringMode", String.valueOf(0), attributes);
                setAttributeIfMissing("LightSource", String.valueOf(0), attributes);
                setAttributeIfMissing("FlashpixVersion", "0100", attributes);
                setAttributeIfMissing("FocalPlaneResolutionUnit", String.valueOf(2), attributes);
                setAttributeIfMissing("FileSource", String.valueOf(3), attributes);
                setAttributeIfMissing("SceneType", String.valueOf(1), attributes);
                setAttributeIfMissing("CustomRendered", String.valueOf(0), attributes);
                setAttributeIfMissing("SceneCaptureType", String.valueOf(0), attributes);
                setAttributeIfMissing("Contrast", String.valueOf(0), attributes);
                setAttributeIfMissing("Saturation", String.valueOf(0), attributes);
                setAttributeIfMissing("Sharpness", String.valueOf(0), attributes);
            }
            if (!attributes.get(2).isEmpty()) {
                setAttributeIfMissing("GPSVersionID", "2300", attributes);
                setAttributeIfMissing("GPSSpeedRef", "K", attributes);
                setAttributeIfMissing("GPSTrackRef", "T", attributes);
                setAttributeIfMissing("GPSImgDirectionRef", "T", attributes);
                setAttributeIfMissing("GPSDestBearingRef", "T", attributes);
                setAttributeIfMissing("GPSDestDistanceRef", "K", attributes);
            }
            return new ExifData(this.mByteOrder, attributes);
        }

        private static Pair<Integer, Integer> guessDataFormat(String entryValue) {
            if (entryValue.contains(",")) {
                String[] entryValues = entryValue.split(",", -1);
                Pair<Integer, Integer> dataFormat = guessDataFormat(entryValues[0]);
                if (((Integer) dataFormat.first).intValue() == 2) {
                    return dataFormat;
                }
                for (int i = 1; i < entryValues.length; i++) {
                    Pair<Integer, Integer> guessDataFormat = guessDataFormat(entryValues[i]);
                    int first = -1;
                    int second = -1;
                    if (((Integer) guessDataFormat.first).equals(dataFormat.first) || ((Integer) guessDataFormat.second).equals(dataFormat.first)) {
                        first = ((Integer) dataFormat.first).intValue();
                    }
                    if (((Integer) dataFormat.second).intValue() != -1 && (((Integer) guessDataFormat.first).equals(dataFormat.second) || ((Integer) guessDataFormat.second).equals(dataFormat.second))) {
                        second = ((Integer) dataFormat.second).intValue();
                    }
                    if (first == -1 && second == -1) {
                        return new Pair<>(2, -1);
                    }
                    if (first == -1) {
                        dataFormat = new Pair<>(Integer.valueOf(second), -1);
                    } else if (second == -1) {
                        dataFormat = new Pair<>(Integer.valueOf(first), -1);
                    }
                }
                return dataFormat;
            }
            if (entryValue.contains("/")) {
                String[] rationalNumber = entryValue.split("/", -1);
                if (rationalNumber.length == 2) {
                    try {
                        long numerator = (long) Double.parseDouble(rationalNumber[0]);
                        long denominator = (long) Double.parseDouble(rationalNumber[1]);
                        if (numerator >= 0 && denominator >= 0) {
                            if (numerator <= 2147483647L && denominator <= 2147483647L) {
                                return new Pair<>(10, 5);
                            }
                            return new Pair<>(5, -1);
                        }
                        return new Pair<>(10, -1);
                    } catch (NumberFormatException e) {
                    }
                }
                return new Pair<>(2, -1);
            }
            try {
                long longValue = Long.parseLong(entryValue);
                if (longValue >= 0 && longValue <= 65535) {
                    return new Pair<>(3, 4);
                }
                if (longValue < 0) {
                    return new Pair<>(9, -1);
                }
                return new Pair<>(4, -1);
            } catch (NumberFormatException e2) {
                try {
                    Double.parseDouble(entryValue);
                    return new Pair<>(12, -1);
                } catch (NumberFormatException e3) {
                    return new Pair<>(2, -1);
                }
            }
        }
    }
}
