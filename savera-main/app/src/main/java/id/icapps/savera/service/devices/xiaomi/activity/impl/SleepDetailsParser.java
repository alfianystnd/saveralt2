/*  Copyright (C) 2023-2024 Jose Rebelo

    This file is part of System Integration Department (Savera Mobile).

    Savera is free software: you can redistribute it and/or modify
    it under the terms of the GNU Affero General Public License as published
    by the Free Software Foundation, either version 3 of the License, or
    (at your option) any later version.

    Savera is distributed in the hope that it will be useful,
    but WITHOUT ANY WARRANTY; without even the implied warranty of
    MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
    GNU Affero General Public License for more details.

    You should have received a copy of the GNU Affero General Public License
    along with this program.  If not, see <https://www.gnu.org/licenses/>. */
package id.icapps.savera.service.devices.xiaomi.activity.impl;

import android.widget.Toast;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.BufferUnderflowException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.List;

import id.icapps.savera.GBApplication;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.devices.xiaomi.XiaomiSleepStageSampleProvider;
import id.icapps.savera.devices.xiaomi.XiaomiSleepTimeSampleProvider;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.Device;
import id.icapps.savera.entities.User;
import id.icapps.savera.entities.XiaomiSleepStageSample;
import id.icapps.savera.entities.XiaomiSleepTimeSample;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.service.devices.xiaomi.XiaomiSupport;
import id.icapps.savera.service.devices.xiaomi.activity.XiaomiActivityFileId;
import id.icapps.savera.service.devices.xiaomi.activity.XiaomiActivityParser;
import id.icapps.savera.util.GB;

public class SleepDetailsParser extends XiaomiActivityParser {
    private static final Logger LOG = LoggerFactory.getLogger(SleepDetailsParser.class);

    @Override
    public boolean parse(final XiaomiSupport support, final XiaomiActivityFileId fileId, final byte[] bytes) {
        // Seen as DetailType.DETAILS (v2) and DetailType.SUMMARY (v4, v5).
        final int version = fileId.getVersion();
        final int headerSize;
        switch (version) {
            case 1:
            case 2:
            case 3:
            case 4:
                headerSize = 1;
                break;
            case 5:
                headerSize = 2;
                break;
            default:
                LOG.warn("Unknown sleep details version {}", fileId.getVersion());
                return false;
        }

        // Header bit cursor for optional fields.
        int headerIdx = 0;

        final ByteBuffer buf = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN);
        buf.get(new byte[7]); // skip fileId bytes
        final byte fileIdPadding = buf.get();
        if (fileIdPadding != 0) {
            LOG.warn("Expected 0 padding after fileId, got {} - parsing might fail", fileIdPadding);
        }

        final byte[] header = new byte[headerSize];
        buf.get(header);

        final int isAwake = buf.get() & 0xff; // 0/1 - more correctly this would be !isSleepFinish
        headerIdx++;
        final int bedTime = buf.getInt();
        headerIdx++;
        final int wakeupTime = buf.getInt();
        headerIdx++;

        int sleepQuality = -1;
        if (version >= 4) {
            if (validData(header, headerIdx)) {
                sleepQuality = buf.get() & 0xff;
            }
            headerIdx++;
        }

        LOG.debug("Sleep sample: bedTime: {}, wakeupTime: {}, isAwake: {}", bedTime, wakeupTime, isAwake);

        final List<XiaomiSleepTimeSample> summaries = new ArrayList<>();

        XiaomiSleepTimeSample sample = new XiaomiSleepTimeSample();
        sample.setTimestamp(bedTime * 1000L);
        sample.setWakeupTime(wakeupTime * 1000L);
        sample.setIsAwake(isAwake == 1);

        if (version >= 5) {
            buf.get(new byte[9]); // unknown
            final int bedTime2 = buf.getInt();
            final int wakeupTime2 = buf.getInt();
            headerIdx += 5;
        }

        // Heart rate samples
        if (validData(header, headerIdx)) {
            LOG.debug("Heart rate samples from offset {}", Integer.toHexString(buf.position()));
            final int unit = buf.getShort(); // Time unit (sample rate)
            final int count = buf.getShort();

            if (count > 0) {
                if (version >= 2) {
                    final int firstRecordTime = buf.getInt();
                }

                // Skip count samples - each sample is a u8
                buf.position(buf.position() + count);
            }
        }
        headerIdx++;

        // SpO2 samples
        if (validData(header, headerIdx)) {
            LOG.debug("SpO2 samples from offset {}", Integer.toHexString(buf.position()));
            final int unit = buf.getShort(); // Time unit (sample rate)
            final int count = buf.getShort();

            if (count > 0) {
                if (version >= 2) {
                    final int firstRecordTime = buf.getInt();
                }

                // Skip count samples - each sample is a u8
                buf.position(buf.position() + count);
            }
        }
        headerIdx++;

        // Snore samples
        if (version >= 3) {
            if (validData(header, headerIdx)) {
                LOG.debug("Snore level samples from offset {}", Integer.toHexString(buf.position()));
                final int unit = buf.getShort(); // Time unit (sample rate)
                final int count = buf.getShort();

                if (count > 0) {
                    if (version >= 2) {
                        final int firstRecordTime = buf.getInt();
                    }

                    // Skip count samples - each sample is a float
                    buf.position(buf.position() + count * 4);
                }
            }
            headerIdx++;
        }

        final List<XiaomiSleepStageSample> stages = new ArrayList<>();
        LOG.debug("Sleep stage packets from offset {}", Integer.toHexString(buf.position()));

        // Do not crash if we face a buffer underflow, as parsing is not 100% fool-proof,
        // and we still want to persist whatever we got so far.
        boolean stagesParseFailed = false;
        try {
            while (buf.remaining() >= 17) {
                if (!readStagePacketHeader(buf)) {
                    break;
                }

                final int headerLen = buf.get() & 0xFF; // this seems to always be 17

                // This timestamp is sometimes in seconds and other times in nanoseconds.
                // Message types 16 and 17 are in seconds.
                final long ts = buf.getLong();
                final int parity = buf.get() & 0xFF; // sum of stage bit count should be uneven
                final int type = buf.get() & 0xFF;
                final int dataLen = ((buf.get() & 0xFF) << 8) | (buf.get() & 0xFF);

                // Known types:
                //  - acc_unk = 0,
                //  - ppg_unk = 1,
                //  - fall_asleep = 2,
                //  - wake_up = 3,
                //  - switch_ts_unk1 = 12,
                //  - switch_ts_unk2 = 13,
                //  - Summary = 16,
                //  - Stages = 17
                if (type == 0x2 || type == 0x3 || type == 0x9 || type == 0xc || type == 0xd || type == 0xe || type == 0xf) {
                    // The bytes reserved for the data length are believed to be flags.
                    continue;
                }

                final byte[] data = new byte[dataLen];
                buf.get(data);

                final ByteBuffer dataBuf = ByteBuffer.wrap(data).order(ByteOrder.BIG_ENDIAN);

                if (type == 16) {
                    final int data0 = dataBuf.get() & 0xFF;
                    final int sleepIndex = data0 >> 4;
                    final int wakeCount = data0 & 0x0F;

                    final int sleepDuration = dataBuf.getShort() & 0xFFFF;
                    final int wakeDuration = dataBuf.getShort() & 0xFFFF;
                    final int lightDuration = dataBuf.getShort() & 0xFFFF;
                    final int remDuration = dataBuf.getShort() & 0xFFFF;
                    final int deepDuration = dataBuf.getShort() & 0xFFFF;

                    final int data1 = dataBuf.get() & 0xFF;
                    final boolean hasRem = (data1 >> 4) == 1;
                    final boolean hasStage = (data1 >> 2) == 1;

                    // Could be an "awake" duration after sleep.
                    final int unkDurationMinutes = dataBuf.get() & 0xFF;

                    if (sample == null) {
                        sample = new XiaomiSleepTimeSample();
                    }

                    sample.setTimestamp(bedTime * 1000L);
                    sample.setWakeupTime(wakeupTime * 1000L);
                    sample.setTotalDuration(sleepDuration);
                    sample.setDeepSleepDuration(deepDuration);
                    sample.setLightSleepDuration(lightDuration);
                    sample.setRemSleepDuration(remDuration);
                    sample.setAwakeDuration(wakeDuration);

                    // We currently persist only last one for same timestamp.
                    summaries.add(sample);
                    sample = null;
                } else if (type == 17) { // Stages
                    long currentTime = ts * 1000;
                    for (int i = 0; i < dataLen / 2; i++) {
                        // when the phase change occurs
                        final int val = dataBuf.getShort() & 0xFFFF;

                        final int stage = val >> 12;
                        final int offsetMinutes = val & 0xFFF;

                        final XiaomiSleepStageSample stageSample = new XiaomiSleepStageSample();
                        stageSample.setTimestamp(currentTime);
                        stageSample.setStage(decodeStage(stage));
                        stages.add(stageSample);

                        currentTime += offsetMinutes * 60000;
                    }
                }
            }
        } catch (final BufferUnderflowException e) {
            LOG.warn("Buffer underflow while parsing sleep stages...", e);
            stagesParseFailed = true;
        }

        if (summaries.isEmpty()) {
            // Ensure at least the base sleep interval is persisted.
            summaries.add(sample);
        }

        // Save all sleep summary samples.
        try (DBHandler handler = GBApplication.acquireDB()) {
            final DaoSession session = handler.getDaoSession();
            final GBDevice gbDevice = support.getDevice();

            final XiaomiSleepTimeSampleProvider sampleProvider = new XiaomiSleepTimeSampleProvider(gbDevice, session);

            for (final XiaomiSleepTimeSample summary : summaries) {
                summary.setDevice(DBHelper.getDevice(gbDevice, session));
                summary.setUser(DBHelper.getUser(session));

                // If a later sample for same bedtime exists, skip older one.
                final List<XiaomiSleepTimeSample> existingSamples = sampleProvider.getAllSamples(summary.getTimestamp(), summary.getTimestamp());
                if (!existingSamples.isEmpty()) {
                    final XiaomiSleepTimeSample existingSample = existingSamples.get(0);
                    if (existingSample.getWakeupTime() > summary.getWakeupTime()) {
                        LOG.warn("Ignoring sleep sample - existing sample is more recent ({})", existingSample.getWakeupTime());
                        continue;
                    }
                }

                sampleProvider.addSample(summary);
            }
        } catch (final Exception e) {
            GB.toast(support.getContext(), "Error saving sleep sample", Toast.LENGTH_LONG, GB.ERROR);
            LOG.error("Error saving sleep sample", e);
            return false;
        }

        if (!stagesParseFailed && !stages.isEmpty()) {
            LOG.debug("Persisting {} sleep stage samples", stages.size());

            // Save the sleep stage samples.
            try (DBHandler handler = GBApplication.acquireDB()) {
                final DaoSession session = handler.getDaoSession();
                final GBDevice gbDevice = support.getDevice();
                final Device device = DBHelper.getDevice(gbDevice, session);
                final User user = DBHelper.getUser(session);

                final XiaomiSleepStageSampleProvider sampleProvider = new XiaomiSleepStageSampleProvider(gbDevice, session);

                for (final XiaomiSleepStageSample stageSample : stages) {
                    stageSample.setDevice(device);
                    stageSample.setUser(user);
                }

                sampleProvider.addSamples(stages);
            } catch (final Exception e) {
                GB.toast(support.getContext(), "Error saving sleep stage samples", Toast.LENGTH_LONG, GB.ERROR);
                LOG.error("Error saving sleep stage samples", e);
                return false;
            }
        }

        return !stagesParseFailed;
    }

    private static boolean readStagePacketHeader(final ByteBuffer buffer) {
        while (buffer.remaining() >= 17) {
            if (buffer.getInt() != 0xfffcfafb) {
                // rollback to second byte of header
                buffer.position(buffer.position() - 3);
                continue;
            }

            return true;
        }
        return false;
    }

    private static boolean validData(final byte[] header, final int index) {
        final int headerByte = index / 8;
        final int headerBit = index % 8;

        if (headerByte >= header.length) {
            return false;
        }

        return (header[headerByte] & (1 << (7 - headerBit))) != 0;
    }

    private static int decodeStage(final int rawStage) {
        switch (rawStage) {
            case 0:
                return 5; // AWAKE
            case 1:
                return 3; // LIGHT_SLEEP
            case 2:
                return 2; // DEEP_SLEEP
            case 3:
                return 4; // REM_SLEEP
            case 4:
                return 0; // NOT_SLEEP
            default:
                return 1; // N/A
        }
    }
}

