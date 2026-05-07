package id.icapps.savera.service.devices.qhybrid.parser;

import id.icapps.savera.devices.pebble.PebbleColor;
import id.icapps.savera.devices.zetime.ZeTimeConstants;
import id.icapps.savera.service.devices.qhybrid.parser.ActivityEntry;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;

/* loaded from: classes13.dex */
public class ActivityFileParser {
    int heartRateQuality;
    ActivityEntry.WEARING_STATE wearingState = ActivityEntry.WEARING_STATE.WEARING;
    int currentTimestamp = 0;
    ActivityEntry currentSample = null;
    int currentId = 1;
    int spO2 = -1;

    public ArrayList<ActivityEntry> parseFile(byte[] file) {
        short timeOffsetMinutes;
        ByteBuffer buffer = ByteBuffer.wrap(file);
        buffer.order(ByteOrder.LITTLE_ENDIAN);
        int heartRate = 2;
        short version = buffer.getShort(2);
        if (version == 22) {
            this.currentTimestamp = buffer.getInt(8);
            short timeOffsetMinutes2 = buffer.getShort(12);
            buffer.getShort(16);
            buffer.position(52);
            ArrayList<ActivityEntry> samples = new ArrayList<>();
            finishCurrentPacket(samples);
            while (buffer.position() < buffer.capacity() - 4) {
                byte next = buffer.get();
                switch (next) {
                    case -62:
                        timeOffsetMinutes = timeOffsetMinutes2;
                        buffer.get(new byte[3]);
                        break;
                    case -53:
                    case -52:
                    case -49:
                        timeOffsetMinutes = timeOffsetMinutes2;
                        buffer.get();
                        break;
                    case -50:
                        parseWearByte(buffer.get());
                        byte f1 = buffer.get();
                        byte f2 = buffer.get();
                        if (f1 == -30 && f2 == 4) {
                            int timestamp = buffer.getInt();
                            buffer.getShort();
                            buffer.getShort();
                            this.currentTimestamp = timestamp;
                            timeOffsetMinutes = timeOffsetMinutes2;
                        } else if (f1 != -45) {
                            timeOffsetMinutes = timeOffsetMinutes2;
                            if (f1 == -49) {
                                timeOffsetMinutes2 = timeOffsetMinutes;
                                heartRate = 2;
                                break;
                            } else if (f1 == -33) {
                                timeOffsetMinutes2 = timeOffsetMinutes;
                                heartRate = 2;
                                break;
                            } else if (f1 == -42) {
                                buffer.get(new byte[4]);
                            } else if (f1 == -2 && f2 == -2) {
                                if (buffer.get(buffer.position()) == -2) {
                                    buffer.get();
                                }
                            } else if (elemValidFlags(buffer.get(buffer.position() + 2))) {
                                parseVariabilityBytes(f1, f2);
                                int heartRate2 = buffer.get() & 255;
                                int calories = buffer.get() & 255;
                                boolean isActive = (calories & 64) == 64;
                                this.currentSample.heartRate = heartRate2;
                                this.currentSample.calories = calories & 63;
                                this.currentSample.isActive = isActive;
                                finishCurrentPacket(samples);
                                timeOffsetMinutes2 = timeOffsetMinutes;
                                heartRate = 2;
                                break;
                            }
                        } else {
                            int i = f2 & 255;
                            byte[] infoB = new byte[heartRate];
                            buffer.get(infoB);
                            byte v1 = buffer.get();
                            byte v2 = buffer.get(buffer.position());
                            if (v1 == -33) {
                                int i2 = v2 & 255;
                                buffer.get();
                                timeOffsetMinutes = timeOffsetMinutes2;
                                short timeOffsetMinutes3 = infoB[0];
                                if (timeOffsetMinutes3 == 8) {
                                    buffer.get(new byte[11]);
                                } else if (!elemValidFlags(buffer.get(buffer.position() + 4))) {
                                    buffer.get(new byte[3]);
                                }
                            } else {
                                timeOffsetMinutes = timeOffsetMinutes2;
                                if (v1 == -30 && v2 == 4) {
                                    buffer.get(new byte[13]);
                                    if (!elemValidFlags(buffer.get(buffer.position()))) {
                                        buffer.get(new byte[3]);
                                    }
                                } else if (!elemValidFlags(buffer.get(buffer.position() + 4))) {
                                    buffer.get();
                                }
                            }
                        }
                        int heartRate3 = buffer.position();
                        if (heartRate3 <= buffer.capacity() - 4) {
                            parseVariabilityBytes(buffer.get(), buffer.get());
                            int heartRate4 = buffer.get() & 255;
                            int calories2 = buffer.get() & 255;
                            boolean isActive2 = (calories2 & 64) == 64;
                            this.currentSample.heartRate = heartRate4;
                            this.currentSample.calories = calories2 & 63;
                            this.currentSample.isActive = isActive2;
                            finishCurrentPacket(samples);
                            break;
                        } else {
                            timeOffsetMinutes2 = timeOffsetMinutes;
                            heartRate = 2;
                            break;
                        }
                        break;
                    case -42:
                        this.spO2 = buffer.get() & 255;
                        timeOffsetMinutes = timeOffsetMinutes2;
                        break;
                    case -35:
                        buffer.get(new byte[20]);
                        timeOffsetMinutes = timeOffsetMinutes2;
                        break;
                    case -32:
                        for (int i3 = 0; i3 < 14; i3++) {
                            buffer.get();
                            byte size = buffer.get();
                            buffer.get(new byte[size & 255]);
                        }
                        timeOffsetMinutes = timeOffsetMinutes2;
                        break;
                    case -30:
                        buffer.get(new byte[9]);
                        if (elemValidFlags(buffer.get(buffer.position()))) {
                            timeOffsetMinutes = timeOffsetMinutes2;
                            break;
                        } else {
                            buffer.get(new byte[6]);
                            timeOffsetMinutes = timeOffsetMinutes2;
                            break;
                        }
                    default:
                        timeOffsetMinutes = timeOffsetMinutes2;
                        break;
                }
                timeOffsetMinutes2 = timeOffsetMinutes;
                heartRate = 2;
            }
            return samples;
        }
        throw new RuntimeException("File version " + ((int) version) + ", 16 required");
    }

    private static boolean elemValidFlags(byte value) {
        byte[] bArr = {PebbleColor.MediumSpringGreen, PebbleColor.ScreaminGreen, PebbleColor.VividCerulean, PebbleColor.Green, PebbleColor.Cyan, -42, PebbleColor.Purple};
        for (int i = 0; i < 7; i++) {
            byte i2 = bArr[i];
            if (value == i2) {
                return true;
            }
        }
        return false;
    }

    private void parseVariabilityBytes(byte lower, byte higher) {
        if ((lower & 1) == 1) {
            this.currentSample.maxVariability = ((higher & 3) * 25) + 1;
            this.currentSample.stepCount = lower & 14;
            if ((lower & 128) == 128) {
                int factor = (lower >> 4) & 7;
                this.currentSample.variability = (factor * 64) + 512 + ((higher >> 2) & 63);
                return;
            } else {
                this.currentSample.variability = lower & ZeTimeConstants.CMD_REQUEST;
                this.currentSample.variability <<= 2;
                this.currentSample.variability |= (higher >> 2) & 63;
                return;
            }
        }
        this.currentSample.stepCount = lower & 254;
        this.currentSample.variability = higher * higher * 64;
        this.currentSample.maxVariability = 10000;
    }

    private void parseWearByte(byte wearArg) {
        byte wearBits = (byte) ((wearArg & 24) >> 3);
        if (wearBits == 0) {
            this.wearingState = ActivityEntry.WEARING_STATE.NOT_WEARING;
        } else if (wearBits == 1) {
            this.wearingState = ActivityEntry.WEARING_STATE.WEARING;
        } else {
            this.wearingState = ActivityEntry.WEARING_STATE.UNKNOWN;
        }
        byte heartRateQualityBits = (byte) ((wearArg & PebbleColor.DarkCandyAppleRed) >> 5);
        this.heartRateQuality = heartRateQualityBits;
    }

    private void finishCurrentPacket(ArrayList<ActivityEntry> samples) {
        if (this.currentSample != null) {
            this.currentSample.timestamp = this.currentTimestamp;
            this.currentSample.heartRateQuality = this.heartRateQuality;
            this.currentSample.wearingState = this.wearingState;
            this.currentTimestamp += 60;
            samples.add(this.currentSample);
            this.currentSample = null;
        }
        this.currentSample = new ActivityEntry();
        ActivityEntry activityEntry = this.currentSample;
        int i = this.currentId;
        this.currentId = i + 1;
        activityEntry.f209id = i;
    }
}
