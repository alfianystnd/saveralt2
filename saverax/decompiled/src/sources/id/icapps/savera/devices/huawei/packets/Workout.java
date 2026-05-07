package id.icapps.savera.devices.huawei.packets;

import ch.qos.logback.core.CoreConstants;
import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.HuaweiTLV;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/* loaded from: classes17.dex */
public class Workout {

    /* renamed from: id, reason: collision with root package name */
    public static final byte f170id = 23;

    /* loaded from: classes17.dex */
    public static class WorkoutCount {

        /* renamed from: id, reason: collision with root package name */
        public static final byte f172id = 7;

        /* loaded from: classes17.dex */
        public static class Request extends HuaweiPacket {
            public Request(HuaweiPacket.ParamsProvider paramsProvider, int start, int end) {
                super(paramsProvider);
                this.serviceId = (byte) 23;
                this.commandId = (byte) 7;
                this.tlv = new HuaweiTLV().put(129, new HuaweiTLV().put(3, start).put(4, end));
                this.complete = true;
            }
        }

        /* loaded from: classes17.dex */
        public static class Response extends HuaweiPacket {
            public short count;
            public List<WorkoutNumbers> workoutNumbers;

            /* loaded from: classes17.dex */
            public static class WorkoutNumbers {
                public short dataCount;
                public short paceCount;
                public byte[] rawData;
                public short workoutNumber;
            }

            public Response(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
            }

            @Override // id.icapps.savera.devices.huawei.HuaweiPacket
            public void parseTlv() throws HuaweiPacket.ParseException {
                HuaweiTLV container = this.tlv.getObject(129);
                this.count = container.getShort(2).shortValue();
                this.workoutNumbers = new ArrayList();
                if (this.count == 0) {
                    return;
                }
                List<HuaweiTLV> subContainers = container.getObjects(133);
                for (HuaweiTLV subContainerTlv : subContainers) {
                    WorkoutNumbers workoutNumber = new WorkoutNumbers();
                    workoutNumber.rawData = subContainerTlv.serialize();
                    workoutNumber.workoutNumber = subContainerTlv.getShort(6).shortValue();
                    workoutNumber.dataCount = subContainerTlv.getShort(7).shortValue();
                    workoutNumber.paceCount = subContainerTlv.getShort(8).shortValue();
                    this.workoutNumbers.add(workoutNumber);
                }
            }
        }
    }

    /* loaded from: classes17.dex */
    public static class WorkoutTotals {

        /* renamed from: id, reason: collision with root package name */
        public static final byte f175id = 8;

        /* loaded from: classes17.dex */
        public static class Request extends HuaweiPacket {
            public Request(HuaweiPacket.ParamsProvider paramsProvider, short number) {
                super(paramsProvider);
                this.serviceId = (byte) 23;
                this.commandId = (byte) 8;
                this.tlv = new HuaweiTLV().put(129, new HuaweiTLV().put(2, number));
                this.complete = true;
            }
        }

        /* loaded from: classes17.dex */
        public static class Response extends HuaweiPacket {
            public short avgStrokeRate;
            public short avgSwolf;
            public int calories;
            public int distance;
            public int duration;
            public Integer elevationGain;
            public Integer elevationLoss;
            public int endTime;
            public short laps;
            public Integer maxAltitude;
            public byte maxHeartRatePeak;
            public Integer minAltitude;
            public byte minHeartRatePeak;
            public short number;
            public short poolLength;
            public byte[] rawData;
            public byte[] recoveryHeartRates;
            public short recoveryTime;
            public int startTime;
            public byte status;
            public int stepCount;
            public short strokes;
            public int totalTime;
            public byte type;
            public int workoutAerobicEffect;
            public byte workoutAnaerobicEffect;
            public int workoutLoad;

            public Response(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
                this.status = (byte) -1;
                this.calories = -1;
                this.distance = -1;
                this.stepCount = -1;
                this.totalTime = -1;
                this.duration = -1;
                this.type = (byte) -1;
                this.strokes = (short) -1;
                this.avgStrokeRate = (short) -1;
                this.poolLength = (short) -1;
                this.laps = (short) -1;
                this.avgSwolf = (short) -1;
                this.maxAltitude = null;
                this.minAltitude = null;
                this.elevationGain = null;
                this.elevationLoss = null;
                this.workoutLoad = 0;
                this.workoutAerobicEffect = 0;
                this.workoutAnaerobicEffect = (byte) -1;
                this.recoveryTime = (short) 0;
                this.minHeartRatePeak = (byte) 0;
                this.maxHeartRatePeak = (byte) 0;
                this.recoveryHeartRates = null;
            }

            @Override // id.icapps.savera.devices.huawei.HuaweiPacket
            public void parseTlv() throws HuaweiPacket.ParseException {
                HuaweiTLV container = this.tlv.getObject(129);
                this.rawData = container.serialize();
                this.number = container.getShort(2).shortValue();
                if (container.contains(3)) {
                    this.status = container.getByte(3).byteValue();
                }
                this.startTime = container.getInteger(4).intValue();
                this.endTime = container.getInteger(5).intValue();
                if (container.contains(6)) {
                    this.calories = container.getInteger(6).intValue();
                }
                if (container.contains(7)) {
                    this.distance = container.getInteger(7).intValue();
                }
                if (container.contains(8)) {
                    this.stepCount = container.getInteger(8).intValue();
                }
                if (container.contains(9)) {
                    this.totalTime = container.getInteger(9).intValue();
                }
                if (container.contains(11)) {
                    this.elevationGain = container.getInteger(11);
                }
                if (container.contains(12)) {
                    byte[] hrData = container.getBytes(12);
                    this.minHeartRatePeak = hrData[0];
                    this.maxHeartRatePeak = hrData[1];
                }
                if (container.contains(13)) {
                    this.workoutLoad = container.getInteger(13).intValue();
                }
                if (container.contains(14)) {
                    this.workoutAerobicEffect = container.getInteger(14).intValue();
                }
                if (container.contains(17)) {
                    this.recoveryTime = container.getShort(17).shortValue();
                }
                if (container.contains(18)) {
                    this.duration = container.getInteger(18).intValue();
                }
                if (container.contains(20)) {
                    this.type = container.getByte(20).byteValue();
                }
                if (container.contains(22)) {
                    this.strokes = container.getShort(22).shortValue();
                }
                if (container.contains(23)) {
                    this.avgStrokeRate = container.getShort(23).shortValue();
                }
                if (container.contains(24)) {
                    this.poolLength = container.getShort(24).shortValue();
                }
                if (container.contains(25)) {
                    this.laps = container.getShort(25).shortValue();
                }
                if (container.contains(26)) {
                    this.avgSwolf = container.getShort(26).shortValue();
                }
                if (container.contains(27)) {
                    this.elevationLoss = container.getInteger(27);
                }
                if (container.contains(28)) {
                    this.maxAltitude = container.getInteger(28);
                }
                if (container.contains(29)) {
                    this.minAltitude = container.getInteger(29);
                }
                if (container.contains(32)) {
                    this.workoutAnaerobicEffect = container.getByte(32).byteValue();
                }
                if (container.contains(102)) {
                    this.recoveryHeartRates = container.getBytes(102);
                }
            }
        }
    }

    /* loaded from: classes17.dex */
    public static class WorkoutData {

        /* renamed from: id, reason: collision with root package name */
        public static final int f173id = 10;

        /* loaded from: classes17.dex */
        public static class Request extends HuaweiPacket {
            public Request(HuaweiPacket.ParamsProvider paramsProvider, short workoutNumber, short dataNumber) {
                super(paramsProvider);
                this.serviceId = (byte) 23;
                this.commandId = (byte) 10;
                this.tlv = new HuaweiTLV().put(129, new HuaweiTLV().put(2, workoutNumber).put(3, dataNumber));
                this.complete = true;
            }
        }

        /* loaded from: classes17.dex */
        public static class Response extends HuaweiPacket {
            private final byte[] bitmapLengths;
            public List<Data> dataList;
            public short dataNumber;
            public Header header;
            public short innerBitmap;
            private final byte[] innerBitmapLengths;
            public byte[] rawData;
            public byte[] rawHeader;
            public short workoutNumber;

            /* loaded from: classes17.dex */
            public static class Header {
                public short bitmap;
                public short dataCount;
                public byte dataLength;
                public short dataNumber;
                public byte interval;
                public int timestamp;
                public short workoutNumber;

                public String toString() {
                    return "Header{workoutNumber=" + ((int) this.workoutNumber) + ", dataNumber=" + ((int) this.dataNumber) + ", timestamp=" + this.timestamp + ", interval=" + ((int) this.interval) + ", dataCount=" + ((int) this.dataCount) + ", dataLength=" + ((int) this.dataLength) + ", bitmap=" + ((int) this.bitmap) + CoreConstants.CURLY_RIGHT;
                }
            }

            /* loaded from: classes17.dex */
            public static class Data {
                public byte[] unknownData = null;
                public byte heartRate = -1;
                public short speed = -1;
                public byte stepRate = -1;
                public short cadence = -1;
                public short stepLength = -1;
                public short groundContactTime = -1;
                public byte impact = -1;
                public short swingAngle = -1;
                public byte foreFootLanding = -1;
                public byte midFootLanding = -1;
                public byte backFootLanding = -1;
                public byte eversionAngle = -1;
                public short swolf = -1;
                public short strokeRate = -1;
                public short calories = -1;
                public short cyclingPower = -1;
                public short frequency = -1;
                public Integer altitude = null;
                public int timestamp = -1;

                public String toString() {
                    return "Data{unknownData=" + Arrays.toString(this.unknownData) + ", heartRate=" + ((int) this.heartRate) + ", speed=" + ((int) this.speed) + ", stepRate=" + ((int) this.stepRate) + ", cadence=" + ((int) this.cadence) + ", stepLength=" + ((int) this.stepLength) + ", groundContactTime=" + ((int) this.groundContactTime) + ", impact=" + ((int) this.impact) + ", swingAngle=" + ((int) this.swingAngle) + ", foreFootLanding=" + ((int) this.foreFootLanding) + ", midFootLanding=" + ((int) this.midFootLanding) + ", backFootLanding=" + ((int) this.backFootLanding) + ", eversionAngle=" + ((int) this.eversionAngle) + ", swolf=" + ((int) this.swolf) + ", strokeRate=" + ((int) this.strokeRate) + ", calories=" + ((int) this.calories) + ", cyclingPower=" + ((int) this.cyclingPower) + ", frequency=" + ((int) this.frequency) + ", altitude=" + this.altitude + ", timestamp=" + this.timestamp + CoreConstants.CURLY_RIGHT;
                }
            }

            public Response(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
                this.bitmapLengths = new byte[]{1, 2, 1, 2, 2, 4, -1, 2, 2, 2};
                this.innerBitmapLengths = new byte[]{2, 2, 2, 1, 2, 1, 1, 1, 1, 2, 2, 1, 2, 2, 2, 2, 1, 1, 1, 2};
            }

            public Response(byte[] rawData) throws HuaweiPacket.ParseException {
                super(null);
                this.bitmapLengths = new byte[]{1, 2, 1, 2, 2, 4, -1, 2, 2, 2};
                this.innerBitmapLengths = new byte[]{2, 2, 2, 1, 2, 1, 1, 1, 1, 2, 2, 1, 2, 2, 2, 2, 1, 1, 1, 2};
                this.tlv = new HuaweiTLV().parse(rawData);
                parseTlv();
            }

            @Override // id.icapps.savera.devices.huawei.HuaweiPacket
            public void parseTlv() throws HuaweiPacket.ParseException {
                HuaweiTLV container = this.tlv.getObject(129);
                this.workoutNumber = container.getShort(2).shortValue();
                this.dataNumber = container.getShort(3).shortValue();
                this.rawHeader = container.getBytes(4);
                this.rawData = container.getBytes(5);
                if (container.contains(9)) {
                    this.innerBitmap = container.getShort(9).shortValue();
                } else {
                    this.innerBitmap = (short) 511;
                }
                int innerDataLength = 0;
                for (byte i = 0; i < this.innerBitmapLengths.length; i = (byte) (i + 1)) {
                    if ((this.innerBitmap & (1 << i)) != 0) {
                        innerDataLength += this.innerBitmapLengths[i];
                    }
                }
                if (this.rawHeader.length != 14) {
                    throw new HuaweiPacket.LengthMismatchException("Workout data header length mismatch.");
                }
                this.header = new Header();
                ByteBuffer buf = ByteBuffer.wrap(this.rawHeader);
                this.header.workoutNumber = buf.getShort();
                this.header.dataNumber = buf.getShort();
                this.header.timestamp = buf.getInt();
                this.header.interval = buf.get();
                this.header.dataCount = buf.getShort();
                this.header.dataLength = buf.get();
                this.header.bitmap = buf.getShort();
                if (this.header.dataCount * this.header.dataLength != this.rawData.length) {
                    throw new HuaweiPacket.LengthMismatchException("Workout data length mismatch with header.");
                }
                int dataLength = 0;
                for (byte i2 = 0; i2 < this.bitmapLengths.length; i2 = (byte) (i2 + 1)) {
                    if ((this.header.bitmap & (1 << i2)) != 0) {
                        if (i2 == 6) {
                            dataLength += innerDataLength;
                        } else {
                            dataLength += this.bitmapLengths[i2];
                        }
                    }
                }
                if (dataLength * this.header.dataCount != this.rawData.length) {
                    throw new HuaweiPacket.LengthMismatchException("Workout data length mismatch with bitmap.");
                }
                this.dataList = new ArrayList();
                ByteBuffer buf2 = ByteBuffer.wrap(this.rawData);
                for (short i3 = 0; i3 < this.header.dataCount; i3 = (short) (i3 + 1)) {
                    Data data = new Data();
                    data.timestamp = this.header.timestamp + (this.header.interval * i3);
                    byte j = 0;
                    while (j < this.bitmapLengths.length) {
                        if ((this.header.bitmap & (1 << j)) != 0) {
                            switch (j) {
                                case 0:
                                    data.heartRate = buf2.get();
                                    break;
                                case 1:
                                    data.speed = buf2.getShort();
                                    break;
                                case 2:
                                    data.stepRate = buf2.get();
                                    break;
                                case 3:
                                    data.swolf = buf2.getShort();
                                    break;
                                case 4:
                                    data.strokeRate = buf2.getShort();
                                    break;
                                case 5:
                                    data.altitude = Integer.valueOf(buf2.getInt());
                                    break;
                                case 6:
                                    byte k = 0;
                                    while (k < this.innerBitmapLengths.length) {
                                        if ((this.innerBitmap & (1 << k)) != 0) {
                                            switch (k) {
                                                case 0:
                                                    data.cadence = buf2.getShort();
                                                    break;
                                                case 1:
                                                    data.stepLength = buf2.getShort();
                                                    break;
                                                case 2:
                                                    data.groundContactTime = buf2.getShort();
                                                    break;
                                                case 3:
                                                    data.impact = buf2.get();
                                                    break;
                                                case 4:
                                                    data.swingAngle = buf2.getShort();
                                                    break;
                                                case 5:
                                                    data.foreFootLanding = buf2.get();
                                                    break;
                                                case 6:
                                                    data.midFootLanding = buf2.get();
                                                    break;
                                                case 7:
                                                    data.backFootLanding = buf2.get();
                                                    break;
                                                case 8:
                                                    data.eversionAngle = buf2.get();
                                                    break;
                                                default:
                                                    data.unknownData = this.tlv.serialize();
                                                    for (int l = 0; l < this.innerBitmapLengths[k]; l++) {
                                                        buf2.get();
                                                    }
                                                    break;
                                            }
                                        }
                                        int l2 = k + 1;
                                        k = (byte) l2;
                                    }
                                    break;
                                case 7:
                                    data.calories = buf2.getShort();
                                    break;
                                case 8:
                                    data.frequency = buf2.getShort();
                                    break;
                                case 9:
                                    data.cyclingPower = buf2.getShort();
                                    break;
                                default:
                                    data.unknownData = this.tlv.serialize();
                                    for (int k2 = 0; k2 < this.bitmapLengths[j]; k2++) {
                                        buf2.get();
                                    }
                                    break;
                            }
                        }
                        int k3 = j + 1;
                        j = (byte) k3;
                    }
                    this.dataList.add(data);
                }
            }
        }
    }

    /* loaded from: classes17.dex */
    public static class WorkoutPace {

        /* renamed from: id, reason: collision with root package name */
        public static final int f174id = 12;

        /* loaded from: classes17.dex */
        public static class Request extends HuaweiPacket {
            public Request(HuaweiPacket.ParamsProvider paramsProvider, short workoutNumber, short paceNumber) {
                super(paramsProvider);
                this.serviceId = (byte) 23;
                this.commandId = (byte) 12;
                this.tlv = new HuaweiTLV().put(129, new HuaweiTLV().put(2, workoutNumber).put(8, paceNumber));
                this.complete = true;
            }
        }

        /* loaded from: classes17.dex */
        public static class Response extends HuaweiPacket {
            public List<Block> blocks;
            public short paceNumber;
            public short workoutNumber;

            /* loaded from: classes17.dex */
            public static class Block {
                public short distance = -1;
                public byte type = -1;
                public int pace = -1;
                public short pointIndex = 0;
                public short correction = 0;
                public boolean hasCorrection = false;

                public String toString() {
                    return "Block{distance=" + ((int) this.distance) + ", type=" + ((int) this.type) + ", pace=" + this.pace + ", pointIndex=" + ((int) this.pointIndex) + ", correction=" + ((int) this.correction) + ", hasCorrection=" + this.hasCorrection + CoreConstants.CURLY_RIGHT;
                }
            }

            public Response(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
            }

            @Override // id.icapps.savera.devices.huawei.HuaweiPacket
            public void parseTlv() throws HuaweiPacket.ParseException {
                HuaweiTLV container = this.tlv.getObject(129);
                this.workoutNumber = container.getShort(2).shortValue();
                this.paceNumber = container.getShort(8).shortValue();
                this.blocks = new ArrayList();
                for (HuaweiTLV blockTlv : container.getObjects(131)) {
                    Block block = new Block();
                    block.distance = blockTlv.getShort(4).shortValue();
                    block.type = blockTlv.getByte(5).byteValue();
                    block.pace = blockTlv.getInteger(6).intValue();
                    if (blockTlv.contains(7)) {
                        block.pointIndex = blockTlv.getShort(7).shortValue();
                    }
                    if (blockTlv.contains(9)) {
                        block.hasCorrection = true;
                        block.correction = blockTlv.getShort(9).shortValue();
                    }
                    this.blocks.add(block);
                }
            }
        }
    }

    /* loaded from: classes17.dex */
    public static class NotifyHeartRate {

        /* renamed from: id, reason: collision with root package name */
        public static final int f171id = 23;

        /* loaded from: classes17.dex */
        public static class Request extends HuaweiPacket {
            public Request(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
                this.serviceId = (byte) 23;
                this.commandId = (byte) 23;
                this.tlv = new HuaweiTLV().put(1, 3);
                this.complete = true;
            }
        }
    }
}
