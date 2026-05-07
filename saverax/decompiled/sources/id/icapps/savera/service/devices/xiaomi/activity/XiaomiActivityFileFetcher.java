package id.icapps.savera.service.devices.xiaomi.activity;

import android.content.Context;
import id.icapps.savera.C1661R;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.service.btle.BLETypeConversions;
import id.icapps.savera.service.devices.xiaomi.XiaomiPreferences;
import id.icapps.savera.service.devices.xiaomi.XiaomiSupport;
import id.icapps.savera.service.devices.xiaomi.services.XiaomiHealthService;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.CheckSums;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.util.Arrays;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Queue;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes8.dex */
public class XiaomiActivityFileFetcher {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) XiaomiActivityFileFetcher.class);
    private final XiaomiHealthService mHealthService;
    private final Queue<XiaomiActivityFileId> mFetchQueue = new PriorityQueue();
    private ByteArrayOutputStream mBuffer = new ByteArrayOutputStream();
    private boolean isFetching = false;

    public XiaomiActivityFileFetcher(XiaomiHealthService healthService) {
        this.mHealthService = healthService;
    }

    public void addChunk(byte[] chunk) {
        int total = BLETypeConversions.toUint16(chunk, 0);
        int num = BLETypeConversions.toUint16(chunk, 2);
        LOG.debug("Got activity chunk {}/{}", Integer.valueOf(num), Integer.valueOf(total));
        this.mBuffer.write(chunk, 4, chunk.length - 4);
        if (num == total) {
            byte[] data = this.mBuffer.toByteArray();
            this.mBuffer = new ByteArrayOutputStream();
            if (data.length >= 13) {
                int arrCrc32 = CheckSums.getCRC32(data, 0, data.length - 4);
                int expectedCrc32 = BLETypeConversions.toUint32(data, data.length - 4);
                if (arrCrc32 != expectedCrc32) {
                    LOG.warn("Invalid activity data checksum: got {}, expected {}", String.format("%08X", Integer.valueOf(arrCrc32)), String.format("%08X", Integer.valueOf(expectedCrc32)));
                    triggerNextFetch();
                    return;
                }
                if (data[7] != 0) {
                    LOG.warn("Unexpected activity payload byte {} at position 7 - parsing might fail", String.format("0x%02X", Byte.valueOf(data[7])));
                }
                byte[] fileIdBytes = Arrays.copyOfRange(data, 0, 7);
                XiaomiActivityFileId fileId = XiaomiActivityFileId.from(fileIdBytes);
                dumpBytesToExternalStorage(fileId, data);
                if (!XiaomiPreferences.keepActivityDataOnDevice(this.mHealthService.getSupport().getDevice())) {
                    LOG.debug("Acking recorded data {}", fileId);
                    this.mHealthService.ackRecordedData(fileId);
                }
                XiaomiActivityParser activityParser = XiaomiActivityParser.create(fileId);
                if (activityParser == null) {
                    LOG.warn("Failed to find parser for {}", fileId);
                    triggerNextFetch();
                    return;
                }
                try {
                    if (activityParser.parse(this.mHealthService.getSupport(), fileId, data)) {
                        LOG.info("Successfully parsed {}", fileId);
                    } else {
                        LOG.warn("Failed to parse {}", fileId);
                    }
                } catch (Exception ex) {
                    LOG.error("Exception while parsing {}", fileId, ex);
                }
                triggerNextFetch();
                return;
            }
            LOG.warn("Activity data length of {} is too short", Integer.valueOf(data.length));
            triggerNextFetch();
        }
    }

    public void fetch(List<XiaomiActivityFileId> fileIds) {
        this.mFetchQueue.addAll(fileIds);
        if (!this.isFetching) {
            this.isFetching = true;
            XiaomiSupport support = this.mHealthService.getSupport();
            Context context = support.getContext();
            C2505GB.updateTransferNotification(context.getString(C1661R.string.busy_task_fetch_activity_data), "", true, 0, context);
            support.getDevice().setBusyTask(context.getString(C1661R.string.busy_task_fetch_activity_data));
            support.getDevice().sendDeviceUpdateIntent(support.getContext());
            triggerNextFetch();
        }
    }

    private void triggerNextFetch() {
        XiaomiActivityFileId fileId = this.mFetchQueue.poll();
        if (fileId == null) {
            LOG.debug("Nothing more to fetch");
            this.isFetching = false;
            this.mHealthService.getSupport().getDevice().unsetBusyTask();
            C2505GB.signalActivityDataFinish(this.mHealthService.getSupport().getDevice());
            C2505GB.updateTransferNotification(null, "", false, 100, this.mHealthService.getSupport().getContext());
            this.mHealthService.getSupport().getDevice().sendDeviceUpdateIntent(this.mHealthService.getSupport().getContext());
            return;
        }
        LOG.debug("Triggering next fetch for: {}", fileId);
        this.mHealthService.requestRecordedData(fileId);
    }

    protected void dumpBytesToExternalStorage(XiaomiActivityFileId fileId, byte[] bytes) {
        try {
            GBDevice device = this.mHealthService.getSupport().getDevice();
            File exportDirectory = device.getDeviceCoordinator().getWritableExportDirectory(device);
            File targetDir = new File(exportDirectory, "rawFetchOperations");
            targetDir.mkdirs();
            File outputFile = new File(targetDir, fileId.getFilename());
            OutputStream outputStream = new FileOutputStream(outputFile);
            outputStream.write(bytes);
            outputStream.close();
        } catch (Exception e) {
            LOG.error("Failed to dump bytes to storage", (Throwable) e);
        }
    }
}
