package id.icapps.savera.service.devices.qhybrid.requests.fossil.configuration;

import id.icapps.savera.service.devices.qhybrid.adapter.fossil.FossilWatchAdapter;
import id.icapps.savera.service.devices.qhybrid.file.FileHandle;
import id.icapps.savera.service.devices.qhybrid.requests.fossil.file.FilePutRequest;
import id.icapps.savera.util.C2505GB;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.HashMap;

/* loaded from: classes4.dex */
public class ConfigurationPutRequest extends FilePutRequest {
    private static final HashMap<Short, Class<? extends ConfigItem>> itemsById = new HashMap<>();

    /* loaded from: classes4.dex */
    public static abstract class ConfigItem {
        public abstract byte[] getContent();

        public abstract short getId();

        public abstract int getItemSize();

        public abstract void parseData(byte[] bArr);
    }

    static {
        itemsById.put((short) 2, CurrentStepCountConfigItem.class);
        itemsById.put((short) 3, DailyStepGoalConfigItem.class);
        itemsById.put((short) 9, InactivityWarningItem.class);
        itemsById.put((short) 10, VibrationStrengthConfigItem.class);
        itemsById.put((short) 12, TimeConfigItem.class);
        itemsById.put((short) 13, BatteryConfigItem.class);
        itemsById.put((short) 14, HeartRateMeasurementModeItem.class);
        itemsById.put((short) 16, UnitsConfigItem.class);
        itemsById.put((short) 20, FitnessConfigItem.class);
    }

    public static ConfigItem[] parsePayload(byte[] data) {
        ByteBuffer buffer = ByteBuffer.wrap(data);
        buffer.order(ByteOrder.LITTLE_ENDIAN);
        ArrayList<ConfigItem> configItems = new ArrayList<>();
        while (buffer.hasRemaining()) {
            short id2 = buffer.getShort();
            int i = buffer.get();
            byte[] payload = new byte[i];
            for (int i2 = 0; i2 < i; i2++) {
                payload[i2] = buffer.get();
            }
            Class<? extends ConfigItem> configClass = itemsById.get(Short.valueOf(id2));
            if (configClass != null) {
                try {
                    ConfigItem item = configClass.newInstance();
                    item.parseData(payload);
                    configItems.add(item);
                } catch (IllegalAccessException | InstantiationException e) {
                    C2505GB.log("error", 3, e);
                }
            }
        }
        return (ConfigItem[]) configItems.toArray(new ConfigItem[0]);
    }

    public ConfigurationPutRequest(ConfigItem item, FossilWatchAdapter adapter) {
        super(FileHandle.CONFIGURATION, createFileContent(new ConfigItem[]{item}), adapter);
    }

    public ConfigurationPutRequest(ConfigItem[] items, FossilWatchAdapter adapter) {
        super(FileHandle.CONFIGURATION, createFileContent(items), adapter);
    }

    private static byte[] createFileContent(ConfigItem[] items) {
        int overallSize = 0;
        for (ConfigItem configItem : items) {
            overallSize += configItem.getItemSize() + 3;
        }
        ByteBuffer buffer = ByteBuffer.allocate(overallSize);
        buffer.order(ByteOrder.LITTLE_ENDIAN);
        for (ConfigItem item : items) {
            buffer.putShort(item.getId());
            buffer.put((byte) item.getItemSize());
            buffer.put(item.getContent());
        }
        return buffer.array();
    }

    /* loaded from: classes4.dex */
    public static class GenericConfigItem<T> extends ConfigItem {
        private final short configId;
        private T value;

        public GenericConfigItem(short configId, T value) {
            this.value = value;
            this.configId = configId;
        }

        public T getValue() {
            return this.value;
        }

        /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
        @Override // id.icapps.savera.service.devices.qhybrid.requests.fossil.configuration.ConfigurationPutRequest.ConfigItem
        public int getItemSize() {
            char c;
            String name = this.value.getClass().getName();
            switch (name.hashCode()) {
                case -2056817302:
                    if (name.equals("java.lang.Integer")) {
                        c = 2;
                        break;
                    }
                    c = 65535;
                    break;
                case -515992664:
                    if (name.equals("java.lang.Short")) {
                        c = 1;
                        break;
                    }
                    c = 65535;
                    break;
                case 398507100:
                    if (name.equals("java.lang.Byte")) {
                        c = 0;
                        break;
                    }
                    c = 65535;
                    break;
                case 398795216:
                    if (name.equals("java.lang.Long")) {
                        c = 3;
                        break;
                    }
                    c = 65535;
                    break;
                default:
                    c = 65535;
                    break;
            }
            switch (c) {
                case 0:
                    return 1;
                case 1:
                    return 2;
                case 2:
                    return 4;
                case 3:
                    return 8;
                default:
                    throw new UnsupportedOperationException("config type " + this.value.getClass().getName() + " not supported");
            }
        }

        @Override // id.icapps.savera.service.devices.qhybrid.requests.fossil.configuration.ConfigurationPutRequest.ConfigItem
        public short getId() {
            return this.configId;
        }

        /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
        @Override // id.icapps.savera.service.devices.qhybrid.requests.fossil.configuration.ConfigurationPutRequest.ConfigItem
        public byte[] getContent() {
            char c;
            ByteBuffer allocate = ByteBuffer.allocate(getItemSize());
            allocate.order(ByteOrder.LITTLE_ENDIAN);
            String name = this.value.getClass().getName();
            switch (name.hashCode()) {
                case -2056817302:
                    if (name.equals("java.lang.Integer")) {
                        c = 1;
                        break;
                    }
                    c = 65535;
                    break;
                case -515992664:
                    if (name.equals("java.lang.Short")) {
                        c = 3;
                        break;
                    }
                    c = 65535;
                    break;
                case 398507100:
                    if (name.equals("java.lang.Byte")) {
                        c = 0;
                        break;
                    }
                    c = 65535;
                    break;
                case 398795216:
                    if (name.equals("java.lang.Long")) {
                        c = 2;
                        break;
                    }
                    c = 65535;
                    break;
                default:
                    c = 65535;
                    break;
            }
            switch (c) {
                case 0:
                    allocate.put(((Byte) this.value).byteValue());
                    break;
                case 1:
                    allocate.putInt(((Integer) this.value).intValue());
                    break;
                case 2:
                    allocate.putLong(((Long) this.value).longValue());
                    break;
                case 3:
                    allocate.putShort(((Short) this.value).shortValue());
                    break;
            }
            return allocate.array();
        }

        @Override // id.icapps.savera.service.devices.qhybrid.requests.fossil.configuration.ConfigurationPutRequest.ConfigItem
        public void parseData(byte[] bArr) {
            ByteBuffer wrap = ByteBuffer.wrap(bArr);
            wrap.order(ByteOrder.LITTLE_ENDIAN);
            switch (bArr.length) {
                case 1:
                    this.value = (T) Byte.valueOf(wrap.get());
                    return;
                case 2:
                    this.value = (T) Short.valueOf(wrap.getShort());
                    return;
                case 4:
                    this.value = (T) Integer.valueOf(wrap.getInt());
                    return;
                case 8:
                    this.value = (T) Long.valueOf(wrap.getLong());
                    return;
                default:
                    return;
            }
        }
    }

    /* loaded from: classes4.dex */
    public static class BatteryConfigItem extends ConfigItem {
        private int batteryPercentage;
        private int batteryVoltage;

        public int getBatteryPercentage() {
            return this.batteryPercentage;
        }

        public int getBatteryVoltage() {
            return this.batteryVoltage;
        }

        @Override // id.icapps.savera.service.devices.qhybrid.requests.fossil.configuration.ConfigurationPutRequest.ConfigItem
        public int getItemSize() {
            return 3;
        }

        @Override // id.icapps.savera.service.devices.qhybrid.requests.fossil.configuration.ConfigurationPutRequest.ConfigItem
        public short getId() {
            return (short) 13;
        }

        @Override // id.icapps.savera.service.devices.qhybrid.requests.fossil.configuration.ConfigurationPutRequest.ConfigItem
        public byte[] getContent() {
            return new byte[0];
        }

        @Override // id.icapps.savera.service.devices.qhybrid.requests.fossil.configuration.ConfigurationPutRequest.ConfigItem
        public void parseData(byte[] data) {
            ByteBuffer buffer = ByteBuffer.wrap(data);
            buffer.order(ByteOrder.LITTLE_ENDIAN);
            this.batteryVoltage = buffer.getShort();
            this.batteryPercentage = buffer.get();
        }
    }

    /* loaded from: classes4.dex */
    public static class HeartRateMeasurementModeItem extends GenericConfigItem<Byte> {
        public HeartRateMeasurementModeItem() {
            this((byte) -1);
        }

        public HeartRateMeasurementModeItem(byte value) {
            super((short) 14, Byte.valueOf(value));
        }
    }

    /* loaded from: classes4.dex */
    public static class DailyStepGoalConfigItem extends GenericConfigItem<Integer> {
        public DailyStepGoalConfigItem() {
            this(-1);
        }

        public DailyStepGoalConfigItem(int value) {
            super((short) 3, Integer.valueOf(value));
        }
    }

    /* loaded from: classes4.dex */
    public static class TimezoneOffsetConfigItem extends GenericConfigItem<Short> {
        public TimezoneOffsetConfigItem(Short value) {
            super((short) 17, value);
        }
    }

    /* loaded from: classes4.dex */
    public static class VibrationStrengthConfigItem extends GenericConfigItem<Byte> {
        public VibrationStrengthConfigItem() {
            this((byte) -1);
        }

        public VibrationStrengthConfigItem(Byte value) {
            super((short) 10, value);
        }
    }

    /* loaded from: classes4.dex */
    public static class CurrentStepCountConfigItem extends GenericConfigItem<Integer> {
        public CurrentStepCountConfigItem() {
            this(-1);
        }

        public CurrentStepCountConfigItem(Integer value) {
            super((short) 2, value);
        }
    }

    /* loaded from: classes4.dex */
    public static class UnitsConfigItem extends GenericConfigItem<Integer> {
        public UnitsConfigItem() {
            this(-1);
        }

        public UnitsConfigItem(Integer value) {
            super((short) 16, value);
        }
    }

    /* loaded from: classes4.dex */
    public static class TimeConfigItem extends ConfigItem {
        private int epochSeconds;
        private short millis;
        private short offsetMinutes;

        public TimeConfigItem() {
            this(-1, (short) -1, (short) -1);
        }

        public TimeConfigItem(int epochSeconds, short millis, short offsetMinutes) {
            this.epochSeconds = epochSeconds;
            this.millis = millis;
            this.offsetMinutes = offsetMinutes;
        }

        @Override // id.icapps.savera.service.devices.qhybrid.requests.fossil.configuration.ConfigurationPutRequest.ConfigItem
        public int getItemSize() {
            return 8;
        }

        @Override // id.icapps.savera.service.devices.qhybrid.requests.fossil.configuration.ConfigurationPutRequest.ConfigItem
        public short getId() {
            return (short) 12;
        }

        @Override // id.icapps.savera.service.devices.qhybrid.requests.fossil.configuration.ConfigurationPutRequest.ConfigItem
        public byte[] getContent() {
            ByteBuffer buffer = ByteBuffer.allocate(getItemSize());
            buffer.order(ByteOrder.LITTLE_ENDIAN);
            buffer.putInt(this.epochSeconds);
            buffer.putShort(this.millis);
            buffer.putShort(this.offsetMinutes);
            return buffer.array();
        }

        @Override // id.icapps.savera.service.devices.qhybrid.requests.fossil.configuration.ConfigurationPutRequest.ConfigItem
        public void parseData(byte[] data) {
            if (data.length != 8) {
                throw new RuntimeException("wrong data");
            }
            ByteBuffer buffer = ByteBuffer.wrap(data);
            buffer.order(ByteOrder.LITTLE_ENDIAN);
            this.epochSeconds = buffer.getInt();
            this.millis = buffer.getShort();
            this.offsetMinutes = buffer.getShort();
        }
    }

    /* loaded from: classes4.dex */
    public static class FitnessConfigItem extends ConfigItem {
        boolean askBiking;
        boolean askRowing;
        boolean askRunning;
        boolean askWalking;
        int minutesBiking;
        int minutesRowing;
        int minutesRunning;
        int minutesWalking;
        boolean recognizeBiking;
        boolean recognizeRowing;
        boolean recognizeRunning;
        boolean recognizeWalking;

        public FitnessConfigItem(boolean recognizeRunning, boolean askRunning, int minutesRunning, boolean recognizeBiking, boolean askBiking, int minutesBiking, boolean recognizeWalking, boolean askWalking, int minutesWalking, boolean recognizeRowing, boolean askRowing, int minutesRowing) {
            this.recognizeRunning = false;
            this.askRunning = false;
            this.minutesRunning = 3;
            this.recognizeBiking = false;
            this.askBiking = false;
            this.minutesBiking = 5;
            this.recognizeWalking = false;
            this.askWalking = false;
            this.minutesWalking = 10;
            this.recognizeRowing = false;
            this.askRowing = false;
            this.minutesRowing = 3;
            this.recognizeRunning = recognizeRunning;
            this.askRunning = askRunning;
            this.minutesRunning = minutesRunning;
            this.recognizeBiking = recognizeBiking;
            this.askBiking = askBiking;
            this.minutesBiking = minutesBiking;
            this.recognizeWalking = recognizeWalking;
            this.askWalking = askWalking;
            this.minutesWalking = minutesWalking;
            this.recognizeRowing = recognizeRowing;
            this.askRowing = askRowing;
            this.minutesRowing = minutesRowing;
        }

        public FitnessConfigItem() {
            this.recognizeRunning = false;
            this.askRunning = false;
            this.minutesRunning = 3;
            this.recognizeBiking = false;
            this.askBiking = false;
            this.minutesBiking = 5;
            this.recognizeWalking = false;
            this.askWalking = false;
            this.minutesWalking = 10;
            this.recognizeRowing = false;
            this.askRowing = false;
            this.minutesRowing = 3;
        }

        @Override // id.icapps.savera.service.devices.qhybrid.requests.fossil.configuration.ConfigurationPutRequest.ConfigItem
        public int getItemSize() {
            return 30;
        }

        @Override // id.icapps.savera.service.devices.qhybrid.requests.fossil.configuration.ConfigurationPutRequest.ConfigItem
        public short getId() {
            return (short) 20;
        }

        @Override // id.icapps.savera.service.devices.qhybrid.requests.fossil.configuration.ConfigurationPutRequest.ConfigItem
        public byte[] getContent() {
            byte[] data = {1, 0, 3, 1, 1, 5, 2, 0, 5, 1, 1, 1, 8, 0, 10, 1, 1, 5, 9, 0, 3, 1, 1, 1};
            if (this.recognizeRunning) {
                data[1] = (byte) (data[1] | 1);
                if (this.askRunning) {
                    data[1] = (byte) (data[1] | 2);
                }
                data[2] = (byte) (this.minutesRunning & 255);
            }
            if (this.recognizeBiking) {
                data[7] = (byte) (data[7] | 1);
                if (this.askBiking) {
                    data[7] = (byte) (data[7] | 2);
                }
                data[8] = (byte) (this.minutesBiking & 255);
            }
            if (this.recognizeWalking) {
                data[13] = (byte) (data[13] | 1);
                if (this.askWalking) {
                    data[13] = (byte) (data[13] | 2);
                }
                data[14] = (byte) (this.minutesWalking & 255);
            }
            if (this.recognizeRowing) {
                data[19] = (byte) (1 | data[19]);
                if (this.askRowing) {
                    data[19] = (byte) (data[19] | 2);
                }
                data[20] = (byte) (this.minutesRowing & 255);
            }
            return data;
        }

        @Override // id.icapps.savera.service.devices.qhybrid.requests.fossil.configuration.ConfigurationPutRequest.ConfigItem
        public void parseData(byte[] data) {
            this.recognizeRunning = (data[1] & 1) == 1;
            this.askRunning = (data[1] & 2) == 2;
            this.minutesRunning = data[2] & 255;
            this.recognizeBiking = (data[7] & 1) == 1;
            this.askBiking = (data[7] & 2) == 2;
            this.minutesBiking = data[8] & 255;
            this.recognizeWalking = (data[13] & 1) == 1;
            this.askWalking = (data[13] & 2) == 2;
            this.minutesWalking = data[14] & 255;
            this.recognizeRowing = (data[19] & 1) == 1;
            this.askRowing = (data[19] & 2) == 2;
            this.minutesRowing = data[20] & 255;
        }

        public String toString() {
            return "recognizeRunning: " + this.recognizeRunning + "   askRunning: " + this.askRunning + "  minutesRunning: " + this.minutesRunning + "\nrecognizeBiking: " + this.recognizeBiking + "   askBiking: " + this.askBiking + "  minutesBiking: " + this.minutesBiking + "\nrecognizeWalking: " + this.recognizeWalking + "   askWalking: " + this.askWalking + "  minutesWalking: " + this.minutesWalking + "\nrecognizeRowing: " + this.recognizeRowing + "   askRowing: " + this.askRowing + "  minutesRowing: " + this.minutesRowing;
        }
    }

    /* loaded from: classes4.dex */
    public static class InactivityWarningItem extends ConfigItem {
        boolean enabled;
        private int fromTimeHour;
        private int fromTimeMinute;
        private int inactiveMinutes;
        private int untilTimeHour;
        private int untilTimeMinute;

        public InactivityWarningItem() {
            this(0, 0, 0, 0, 0, false);
        }

        public InactivityWarningItem(int fromTimeHour, int fromTimeMinute, int untilTimeHour, int untilTimeMinute, int inactiveMinutes, boolean enabled) {
            this.fromTimeHour = fromTimeHour;
            this.fromTimeMinute = fromTimeMinute;
            this.untilTimeHour = untilTimeHour;
            this.untilTimeMinute = untilTimeMinute;
            this.inactiveMinutes = inactiveMinutes;
            this.enabled = enabled;
        }

        @Override // id.icapps.savera.service.devices.qhybrid.requests.fossil.configuration.ConfigurationPutRequest.ConfigItem
        public int getItemSize() {
            return 6;
        }

        @Override // id.icapps.savera.service.devices.qhybrid.requests.fossil.configuration.ConfigurationPutRequest.ConfigItem
        public short getId() {
            return (short) 9;
        }

        @Override // id.icapps.savera.service.devices.qhybrid.requests.fossil.configuration.ConfigurationPutRequest.ConfigItem
        public byte[] getContent() {
            ByteBuffer allocate = ByteBuffer.allocate(getItemSize());
            allocate.order(ByteOrder.LITTLE_ENDIAN);
            allocate.put((byte) this.fromTimeHour);
            allocate.put((byte) this.fromTimeMinute);
            allocate.put((byte) this.untilTimeHour);
            allocate.put((byte) this.untilTimeMinute);
            allocate.put((byte) this.inactiveMinutes);
            allocate.put(this.enabled ? (byte) 1 : (byte) 0);
            return allocate.array();
        }

        @Override // id.icapps.savera.service.devices.qhybrid.requests.fossil.configuration.ConfigurationPutRequest.ConfigItem
        public void parseData(byte[] data) {
            if (data.length != getItemSize()) {
                throw new RuntimeException("wrong data");
            }
            ByteBuffer buffer = ByteBuffer.wrap(data);
            buffer.order(ByteOrder.LITTLE_ENDIAN);
            this.fromTimeHour = buffer.get();
            this.fromTimeMinute = buffer.get();
            this.untilTimeHour = buffer.get();
            this.untilTimeMinute = buffer.get();
            this.inactiveMinutes = buffer.get();
            this.enabled = buffer.get() == 1;
        }
    }
}
