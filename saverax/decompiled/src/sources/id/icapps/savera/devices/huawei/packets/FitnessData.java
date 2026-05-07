package id.icapps.savera.devices.huawei.packets;

import ch.qos.logback.core.CoreConstants;
import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.HuaweiReportThreshold;
import id.icapps.savera.devices.huawei.HuaweiTLV;
import id.icapps.savera.service.devices.sony.headphones.protocol.Message;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/* loaded from: classes17.dex */
public class FitnessData {

    /* renamed from: id, reason: collision with root package name */
    public static final byte f117id = 7;

    /* loaded from: classes17.dex */
    public static class Type {
        public static final byte data = 1;
        public static final byte goal = 1;
        public static final byte motion = 0;
    }

    /* loaded from: classes17.dex */
    public static class MotionGoal {

        /* renamed from: id, reason: collision with root package name */
        public static final byte f124id = 1;

        /* loaded from: classes17.dex */
        public static class Request extends HuaweiPacket {
            public Request(HuaweiPacket.ParamsProvider paramsProvider, byte goalType, byte frameType, int stepGoal, int calorieGoal, short durationGoal) {
                super(paramsProvider);
                this.serviceId = (byte) 7;
                this.commandId = (byte) 1;
                byte frameType2 = frameType == 1 ? (byte) 1 : (byte) 0;
                HuaweiTLV subTlv = new HuaweiTLV().put(3, goalType).put(4, frameType2);
                if (stepGoal != -1) {
                    subTlv.put(5, stepGoal);
                }
                if (-1 != -1) {
                    subTlv.put(6, -1);
                } else if (frameType2 == 1) {
                    subTlv.put(6, stepGoal / 30);
                }
                if (-1 != -1) {
                    subTlv.put(7, -1);
                } else if (frameType2 == 1) {
                    subTlv.put(6, stepGoal);
                }
                if (-1 != -1) {
                    subTlv.put(8, (short) -1);
                }
                HuaweiTLV containerTlv = new HuaweiTLV().put(130, subTlv);
                this.tlv = new HuaweiTLV().put(129, containerTlv);
            }
        }
    }

    /* loaded from: classes17.dex */
    public static class UserInfo {

        /* renamed from: id, reason: collision with root package name */
        public static final byte f129id = 2;

        /* loaded from: classes17.dex */
        public static class Request extends HuaweiPacket {
            public Request(HuaweiPacket.ParamsProvider paramsProvider, int height, int weight, int age, int birthdayEncoded, byte gender) {
                super(paramsProvider);
                this.serviceId = (byte) 7;
                this.commandId = (byte) 2;
                byte bmi1 = (byte) Math.round(height * 0.42f);
                byte bmi2 = (byte) Math.round(height * 0.83f);
                this.tlv = new HuaweiTLV().put(1, (byte) height).put(2, (byte) weight).put(3, (byte) age).put(4, birthdayEncoded).put(5, gender).put(6, bmi1).put(7, bmi2);
            }
        }
    }

    /* loaded from: classes17.dex */
    public static class MessageCount {
        public static final byte sleepId = 12;
        public static final byte stepId = 10;

        /* loaded from: classes17.dex */
        public static class Request extends HuaweiPacket {
            public Request(HuaweiPacket.ParamsProvider paramsProvider, byte commandId, int start, int end) {
                super(paramsProvider);
                this.serviceId = (byte) 7;
                this.commandId = commandId;
                this.tlv = new HuaweiTLV().put(129).put(3, start).put(4, end);
                this.complete = true;
            }
        }

        /* loaded from: classes17.dex */
        public static class Response extends HuaweiPacket {
            public short count;

            public Response(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
            }

            @Override // id.icapps.savera.devices.huawei.HuaweiPacket
            public void parseTlv() throws HuaweiPacket.ParseException {
                this.count = this.tlv.getObject(129).getShort(2).shortValue();
                this.complete = true;
            }
        }
    }

    /* loaded from: classes17.dex */
    public static class MessageData {
        public static final byte sleepId = 13;
        public static final byte stepId = 11;

        /* loaded from: classes17.dex */
        public static class Request extends HuaweiPacket {
            public Request(HuaweiPacket.ParamsProvider paramsProvider, byte commandId, short count) {
                super(paramsProvider);
                this.serviceId = (byte) 7;
                this.commandId = commandId;
                this.tlv = new HuaweiTLV().put(129, new HuaweiTLV().put(2, count));
                this.complete = true;
            }
        }

        /* loaded from: classes17.dex */
        public static class SleepResponse extends HuaweiPacket {
            public List<SubContainer> containers;
            public short number;

            /* loaded from: classes17.dex */
            public static class SubContainer {
                public byte[] timestamp;
                public byte type;

                public String toString() {
                    return "SubContainer{type=" + ((int) this.type) + ", timestamp=" + Arrays.toString(this.timestamp) + CoreConstants.CURLY_RIGHT;
                }
            }

            public SleepResponse(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
                this.serviceId = (byte) 7;
                this.commandId = (byte) 13;
            }

            @Override // id.icapps.savera.devices.huawei.HuaweiPacket
            public void parseTlv() throws HuaweiPacket.ParseException {
                HuaweiTLV container = this.tlv.getObject(129);
                List<HuaweiTLV> subContainers = container.getObjects(131);
                this.number = container.getShort(2).shortValue();
                this.containers = new ArrayList();
                for (HuaweiTLV subContainerTlv : subContainers) {
                    SubContainer subContainer = new SubContainer();
                    subContainer.type = subContainerTlv.getByte(4).byteValue();
                    subContainer.timestamp = subContainerTlv.getBytes(5);
                    this.containers.add(subContainer);
                }
            }
        }

        /* loaded from: classes17.dex */
        public static class StepResponse extends HuaweiPacket {
            private static final List<Byte> singleByteTagListBitmap1 = new ArrayList();
            public List<SubContainer> containers;
            public short number;
            public int timestamp;

            /* loaded from: classes17.dex */
            public static class SubContainer {
                public byte[] data;
                public int timestamp;
                public byte timestampOffset;
                public List<TV> parsedData = null;
                public String parsedDataError = "";
                public int steps = -1;
                public int calories = -1;
                public int distance = -1;
                public int heartrate = -1;
                public int spo = -1;
                public List<TV> unknownTVs = null;

                /* loaded from: classes17.dex */
                public static class TV {
                    public final byte bitmap;
                    public final byte tag;
                    public final short value;

                    public TV(byte bitmap, byte tag, short value) {
                        this.bitmap = bitmap;
                        this.tag = tag;
                        this.value = value;
                    }

                    public String toString() {
                        return "TV{bitmap=" + ((int) this.bitmap) + ", tag=" + ((int) this.tag) + ", value=" + ((int) this.value) + CoreConstants.CURLY_RIGHT;
                    }
                }

                public String toString() {
                    return "SubContainer{timestampOffset=" + ((int) this.timestampOffset) + ", data=" + Arrays.toString(this.data) + ", timestamp=" + this.timestamp + ", parsedData=" + this.parsedData + ", parsedDataError='" + this.parsedDataError + CoreConstants.SINGLE_QUOTE_CHAR + ", steps=" + this.steps + ", calories=" + this.calories + ", distance=" + this.distance + ", spo=" + this.spo + ", unknownTVs=" + this.unknownTVs + CoreConstants.CURLY_RIGHT;
                }
            }

            static {
                singleByteTagListBitmap1.add((byte) 32);
                singleByteTagListBitmap1.add((byte) 64);
            }

            public StepResponse(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
                this.serviceId = (byte) 7;
                this.commandId = (byte) 11;
            }

            @Override // id.icapps.savera.devices.huawei.HuaweiPacket
            public void parseTlv() throws HuaweiPacket.ParseException {
                HuaweiTLV container = this.tlv.getObject(129);
                List<HuaweiTLV> subContainers = container.getObjects(132);
                this.number = container.getShort(2).shortValue();
                this.timestamp = container.getInteger(3).intValue();
                this.containers = new ArrayList();
                for (HuaweiTLV subContainerTlv : subContainers) {
                    SubContainer subContainer = new SubContainer();
                    subContainer.timestampOffset = subContainerTlv.getByte(5).byteValue();
                    subContainer.timestamp = this.timestamp + (subContainer.timestampOffset * Message.MESSAGE_TRAILER);
                    subContainer.data = subContainerTlv.getBytes(6);
                    parseData(subContainer, subContainer.data);
                    this.containers.add(subContainer);
                }
            }

            private static void parseData(SubContainer returnValue, byte[] data) {
                short value;
                int i;
                if (data.length <= 0) {
                    returnValue.parsedData = null;
                    returnValue.parsedDataError = "Data is missing feature bitmap.";
                    return;
                }
                int i2 = 0 + 1;
                byte featureBitmap1 = data[0];
                byte featureBitmap2 = 0;
                if ((featureBitmap1 & 128) != 0) {
                    if (data.length <= i2) {
                        returnValue.parsedData = null;
                        returnValue.parsedDataError = "Data is missing second feature bitmap.";
                        return;
                    } else {
                        featureBitmap2 = data[i2];
                        i2++;
                    }
                }
                returnValue.parsedData = new ArrayList();
                returnValue.unknownTVs = new ArrayList();
                for (byte bitToCheck = 1; bitToCheck > 0; bitToCheck = (byte) (bitToCheck << 1)) {
                    if ((featureBitmap1 & bitToCheck) != 0) {
                        if (singleByteTagListBitmap1.contains(Byte.valueOf(bitToCheck))) {
                            if (data.length - 1 < i2) {
                                returnValue.parsedData = null;
                                returnValue.parsedDataError = "Data is too short for selected features.";
                                return;
                            } else {
                                i = i2 + 1;
                                value = (short) data[i2];
                            }
                        } else if (data.length - 2 < i2) {
                            returnValue.parsedData = null;
                            returnValue.parsedDataError = "Data is too short for selected features.";
                            return;
                        } else {
                            int i3 = i2 + 1;
                            value = (short) (((data[i2] & 255) << 8) | (data[i3] & 255));
                            i = i3 + 1;
                        }
                        SubContainer.TV tv = new SubContainer.TV((byte) 1, bitToCheck, value);
                        returnValue.parsedData.add(tv);
                        if (bitToCheck == 2) {
                            returnValue.steps = value;
                        } else if (bitToCheck == 4) {
                            returnValue.calories = value;
                        } else if (bitToCheck == 8) {
                            returnValue.distance = value;
                        } else if (bitToCheck == 64) {
                            returnValue.heartrate = value;
                        } else {
                            returnValue.unknownTVs.add(tv);
                        }
                        i2 = i;
                    }
                }
                if (featureBitmap2 != 0) {
                    for (short bitToCheck2 = 1; bitToCheck2 < 256; bitToCheck2 = (short) (bitToCheck2 << 1)) {
                        if ((featureBitmap2 & bitToCheck2) != 0) {
                            if (data.length - 1 < i2) {
                                returnValue.parsedData = null;
                                returnValue.parsedDataError = "Data is too short for selected features.";
                                return;
                            }
                            int i4 = i2 + 1;
                            byte value2 = data[i2];
                            SubContainer.TV tv2 = new SubContainer.TV((byte) 2, (byte) bitToCheck2, value2);
                            returnValue.parsedData.add(tv2);
                            if (bitToCheck2 == 1) {
                                returnValue.spo = value2;
                            } else {
                                returnValue.unknownTVs.add(tv2);
                            }
                            i2 = i4;
                        }
                    }
                }
            }
        }
    }

    /* loaded from: classes17.dex */
    public static class FitnessTotals {

        /* renamed from: id, reason: collision with root package name */
        public static final byte f122id = 3;

        /* loaded from: classes17.dex */
        public static class Request extends HuaweiPacket {
            public Request(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
                this.serviceId = (byte) 7;
                this.commandId = (byte) 3;
                this.tlv = new HuaweiTLV().put(1);
                this.complete = true;
            }
        }

        /* loaded from: classes17.dex */
        public static class Response extends HuaweiPacket {
            public int totalCalories;
            public int totalDistance;
            public int totalSteps;

            public Response(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
                this.totalSteps = 0;
                this.totalCalories = 0;
                this.totalDistance = 0;
                this.serviceId = (byte) 7;
                this.commandId = (byte) 3;
            }

            @Override // id.icapps.savera.devices.huawei.HuaweiPacket
            public void parseTlv() throws HuaweiPacket.ParseException {
                HuaweiTLV container = this.tlv.getObject(129);
                List<HuaweiTLV> containers = container.getObjects(131);
                for (HuaweiTLV tlv : containers) {
                    if (tlv.contains(5)) {
                        this.totalSteps += tlv.getInteger(5).intValue();
                    }
                    if (tlv.contains(6)) {
                        this.totalCalories += tlv.getShort(6).shortValue();
                    }
                    if (tlv.contains(7)) {
                        this.totalDistance += tlv.getInteger(7).intValue();
                    }
                }
                this.complete = true;
            }
        }
    }

    /* loaded from: classes17.dex */
    public static class ActivityReminder {

        /* renamed from: id, reason: collision with root package name */
        public static final byte f118id = 7;

        /* loaded from: classes17.dex */
        public static class Request extends HuaweiPacket {
            public Request(HuaweiPacket.ParamsProvider paramsProvider, boolean longSitSwitch, byte longSitInterval, byte[] longSitStart, byte[] longSitEnd, byte cycle) {
                super(paramsProvider);
                this.serviceId = (byte) 7;
                this.commandId = (byte) 7;
                this.tlv = new HuaweiTLV().put(129, new HuaweiTLV().put(2, longSitSwitch).put(3, longSitInterval).put(4, longSitStart).put(5, longSitEnd).put(6, cycle));
                this.complete = true;
            }
        }
    }

    /* loaded from: classes17.dex */
    public static class DeviceReportThreshold {

        /* renamed from: id, reason: collision with root package name */
        public static final byte f119id = 14;

        /* loaded from: classes17.dex */
        public static class Request extends HuaweiPacket {
            public Request(HuaweiPacket.ParamsProvider paramsProvider, List<HuaweiReportThreshold> thresholds) {
                super(paramsProvider);
                this.serviceId = (byte) 7;
                this.commandId = (byte) 14;
                this.tlv = new HuaweiTLV();
                for (HuaweiReportThreshold th : thresholds) {
                    this.tlv.put(2, th.getBytes());
                }
                this.complete = true;
            }
        }
    }

    /* loaded from: classes17.dex */
    public static class TruSleep {

        /* renamed from: id, reason: collision with root package name */
        public static final byte f128id = 22;

        /* loaded from: classes17.dex */
        public static class Request extends HuaweiPacket {
            public Request(HuaweiPacket.ParamsProvider paramsProvider, boolean truSleepSwitch) {
                super(paramsProvider);
                this.serviceId = (byte) 7;
                this.commandId = (byte) 22;
                this.tlv = new HuaweiTLV().put(1, truSleepSwitch);
                this.complete = true;
            }
        }
    }

    /* loaded from: classes17.dex */
    public static class EnableAutomaticHeartrate {

        /* renamed from: id, reason: collision with root package name */
        public static final byte f120id = 23;

        /* loaded from: classes17.dex */
        public static class Request extends HuaweiPacket {
            public Request(HuaweiPacket.ParamsProvider paramsProvider, boolean enableAutomaticHeartrate) {
                super(paramsProvider);
                this.serviceId = (byte) 7;
                this.commandId = (byte) 23;
                this.tlv = new HuaweiTLV().put(1, enableAutomaticHeartrate);
                this.isEncrypted = true;
                this.complete = true;
            }
        }
    }

    /* loaded from: classes17.dex */
    public static class NotifyRestHeartRate {

        /* renamed from: id, reason: collision with root package name */
        public static final byte f125id = 35;

        /* loaded from: classes17.dex */
        public static class Request extends HuaweiPacket {
            public Request(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
                this.serviceId = (byte) 7;
                this.commandId = (byte) 35;
                this.tlv = new HuaweiTLV().put(1, 1);
                this.complete = true;
            }
        }
    }

    /* loaded from: classes17.dex */
    public static class EnableAutomaticSpo {

        /* renamed from: id, reason: collision with root package name */
        public static final byte f121id = 36;

        /* loaded from: classes17.dex */
        public static class Request extends HuaweiPacket {
            public Request(HuaweiPacket.ParamsProvider paramsProvider, boolean enableAutomaticSpo) {
                super(paramsProvider);
                this.serviceId = (byte) 7;
                this.commandId = (byte) 36;
                this.tlv = new HuaweiTLV().put(1, enableAutomaticSpo);
                this.isEncrypted = true;
                this.complete = true;
            }
        }
    }

    /* loaded from: classes17.dex */
    public static class RunPaceConfig {

        /* renamed from: id, reason: collision with root package name */
        public static final byte f126id = 40;

        /* loaded from: classes17.dex */
        public static class Request extends HuaweiPacket {
            public Request(HuaweiPacket.ParamsProvider paramsProvider, int easyPaceZoneMinValue, int marathonPaceZoneMinValue, int lactatePaceZoneMinValue, int anaerobicPaceZoneMinValue, int maxOxygenPaceZoneMinValue, int maxOxygenPaceZoneMaxValue) {
                super(paramsProvider);
                this.serviceId = (byte) 7;
                this.commandId = (byte) 40;
                this.tlv = new HuaweiTLV().put(1, (short) easyPaceZoneMinValue).put(2, (short) marathonPaceZoneMinValue).put(3, (short) lactatePaceZoneMinValue).put(4, (short) anaerobicPaceZoneMinValue).put(5, (short) maxOxygenPaceZoneMinValue).put(6, (short) maxOxygenPaceZoneMaxValue);
                this.complete = true;
            }
        }

        /* loaded from: classes17.dex */
        public static class Response extends HuaweiPacket {
            public boolean isOk;

            public Response(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
                this.serviceId = (byte) 7;
                this.commandId = (byte) 40;
            }

            @Override // id.icapps.savera.devices.huawei.HuaweiPacket
            public void parseTlv() throws HuaweiPacket.ParseException {
                this.isOk = this.tlv.getInteger(127).intValue() == 100000;
            }
        }
    }

    /* loaded from: classes17.dex */
    public static class MediumToStrengthThreshold {

        /* renamed from: id, reason: collision with root package name */
        public static final byte f123id = 41;

        /* loaded from: classes17.dex */
        public static class Request extends HuaweiPacket {
            public Request(HuaweiPacket.ParamsProvider paramsProvider, byte walkRun, byte climb, byte heartRate, byte cycleSpeed, byte sample, byte countLength, int walkRunSpeed, int walkRunWithHeartRate) {
                super(paramsProvider);
                this.serviceId = (byte) 7;
                this.commandId = (byte) 41;
                walkRun = (walkRun < 0 || walkRun > 200) ? (byte) 110 : walkRun;
                climb = (climb < 0 || climb > 200) ? Message.MESSAGE_TRAILER : climb;
                heartRate = (heartRate < 0 || heartRate > 100) ? (byte) 64 : heartRate;
                cycleSpeed = (cycleSpeed < 0 || cycleSpeed > 255) ? (byte) 80 : cycleSpeed;
                sample = (sample < 1 || sample > 10) ? (byte) 3 : sample;
                countLength = (countLength < 1 || countLength > 10) ? (byte) 5 : countLength;
                this.tlv = new HuaweiTLV().put(1, walkRun).put(2, climb).put(3, heartRate).put(4, cycleSpeed).put(5, sample).put(6, countLength < sample ? sample : countLength);
                if (walkRunSpeed != -1) {
                    this.tlv.put(7, (byte) walkRunSpeed);
                }
                if (walkRunWithHeartRate != -1) {
                    this.tlv.put(8, (byte) walkRunWithHeartRate);
                }
                this.complete = true;
            }
        }
    }

    /* loaded from: classes17.dex */
    public static class SkinTemperatureMeasurement {

        /* renamed from: id, reason: collision with root package name */
        public static final byte f127id = 42;

        /* loaded from: classes17.dex */
        public static class Request extends HuaweiPacket {
            public Request(HuaweiPacket.ParamsProvider paramsProvider, boolean temperatureSwitch) {
                super(paramsProvider);
                this.serviceId = (byte) 7;
                this.commandId = (byte) 42;
                this.tlv = new HuaweiTLV().put(1, (byte) 1).put(2, temperatureSwitch);
                this.complete = true;
            }
        }
    }
}
