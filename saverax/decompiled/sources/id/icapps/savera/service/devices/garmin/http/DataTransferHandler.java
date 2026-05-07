package id.icapps.savera.service.devices.garmin.http;

import com.google.protobuf.ByteString;
import id.icapps.savera.proto.garmin.GdiDataTransferService;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.TreeMap;
import java.util.concurrent.Callable;
import java.util.concurrent.atomic.AtomicInteger;
import kotlinx.coroutines.internal.LockFreeTaskQueueCore;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import p010j$.util.Objects;

/* loaded from: classes4.dex */
public class DataTransferHandler {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) DataTransferHandler.class);
    private static final AtomicInteger idCounter = new AtomicInteger(new Random().nextInt(LockFreeTaskQueueCore.MAX_CAPACITY_MASK));
    private static final Map<Integer, Data> dataById = new HashMap();
    private static final Map<Integer, ChunkInfo> unprocessedChunksByRequestId = new HashMap();

    public GdiDataTransferService.DataTransferService handle(GdiDataTransferService.DataTransferService dataTransferService, int requestId) {
        if (dataTransferService.hasDataDownloadRequest()) {
            GdiDataTransferService.DataTransferService.DataDownloadResponse dataDownloadResponse = handleDataDownloadRequest(dataTransferService.getDataDownloadRequest(), requestId);
            if (dataDownloadResponse != null) {
                return GdiDataTransferService.DataTransferService.newBuilder().setDataDownloadResponse(dataDownloadResponse).build();
            }
            return null;
        }
        LOG.warn("Unsupported data transfer service request: {}", dataTransferService);
        return null;
    }

    public GdiDataTransferService.DataTransferService.DataDownloadResponse handleDataDownloadRequest(GdiDataTransferService.DataTransferService.DataDownloadRequest dataDownloadRequest, int requestId) {
        int dataId = dataDownloadRequest.getId();
        int offset = dataDownloadRequest.getOffset();
        LOG.debug("Received data download request (id: {}, offset: {})", Integer.valueOf(dataId), Integer.valueOf(offset));
        Data data = dataById.get(Integer.valueOf(dataId));
        if (data == null) {
            LOG.error("Device requested data with invalid id: {}", Integer.valueOf(dataId));
            return GdiDataTransferService.DataTransferService.DataDownloadResponse.newBuilder().setStatus(GdiDataTransferService.DataTransferService.Status.INVALID_ID).setId(dataId).setOffset(offset).build();
        }
        int maxChunkSize = dataDownloadRequest.hasMaxChunkSize() ? dataDownloadRequest.getMaxChunkSize() : Integer.MAX_VALUE;
        byte[] chunk = data.getDataChunk(offset, maxChunkSize);
        if (chunk == null) {
            LOG.error("Device requested data with invalid offset: {}", Integer.valueOf(offset));
            return GdiDataTransferService.DataTransferService.DataDownloadResponse.newBuilder().setStatus(GdiDataTransferService.DataTransferService.Status.INVALID_OFFSET).setId(dataId).setOffset(offset).build();
        }
        unprocessedChunksByRequestId.put(Integer.valueOf(requestId), new ChunkInfo(dataId, offset, chunk.length + offset));
        return GdiDataTransferService.DataTransferService.DataDownloadResponse.newBuilder().setStatus(GdiDataTransferService.DataTransferService.Status.SUCCESS).setId(dataId).setOffset(offset).setPayload(ByteString.copyFrom(chunk)).build();
    }

    public static int registerData(byte[] data) {
        int id2 = idCounter.getAndIncrement();
        LOG.info("New data will be sent to the device (id: {}, size: {})", Integer.valueOf(id2), Integer.valueOf(data.length));
        dataById.put(Integer.valueOf(id2), new Data(data));
        return id2;
    }

    public static void onDataChunkSuccessfullyReceived(int requestId) {
        ChunkInfo chunkInfo = unprocessedChunksByRequestId.get(Integer.valueOf(requestId));
        if (chunkInfo == null) {
            return;
        }
        unprocessedChunksByRequestId.remove(Integer.valueOf(requestId));
        Data data = dataById.get(Integer.valueOf(chunkInfo.dataId));
        if (data == null) {
            return;
        }
        data.onDataChunkSuccessfullyReceived(chunkInfo);
        if (!data.isDataSuccessfullySent()) {
            LOG.debug("Data chunk successfully sent to the device (dataId: {}, requestId: {}): {}-{}/{}", Integer.valueOf(chunkInfo.dataId), Integer.valueOf(requestId), Integer.valueOf(chunkInfo.start), Integer.valueOf(chunkInfo.end), Integer.valueOf(data.data.length));
            return;
        }
        LOG.info("Data successfully sent to the device (id: {}, size: {})", Integer.valueOf(chunkInfo.dataId), Integer.valueOf(data.data.length));
        for (Callable<Void> listener : data.onDataSuccessfullySentListeners) {
            try {
                listener.call();
            } catch (Exception e) {
                LOG.error("Data listener failed.", (Throwable) e);
            }
        }
        dataById.remove(Integer.valueOf(chunkInfo.dataId));
    }

    public static void addOnDataSuccessfullySentListener(int dataId, Callable<Void> listener) {
        ((Data) Objects.requireNonNull(dataById.get(Integer.valueOf(dataId)))).onDataSuccessfullySentListeners.add(listener);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes4.dex */
    public static class ChunkInfo {
        private final int dataId;
        private final int end;
        private final int start;

        private ChunkInfo(int dataId, int start, int end) {
            this.dataId = dataId;
            this.start = start;
            this.end = end;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes4.dex */
    public static class Data {
        private final TreeMap<Integer, ChunkInfo> chunksReceivedByDevice;
        private final byte[] data;
        private final List<Callable<Void>> onDataSuccessfullySentListeners;

        private Data(byte[] data) {
            this.data = data;
            this.chunksReceivedByDevice = new TreeMap<>();
            this.onDataSuccessfullySentListeners = new ArrayList();
        }

        /* JADX INFO: Access modifiers changed from: private */
        public byte[] getDataChunk(int offset, int maxChunkSize) {
            if (offset < 0 || offset >= this.data.length) {
                return null;
            }
            return Arrays.copyOfRange(this.data, offset, Math.min(offset + maxChunkSize, this.data.length));
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void onDataChunkSuccessfullyReceived(ChunkInfo newlyReceivedChunk) {
            ChunkInfo alreadyReceivedChunk = this.chunksReceivedByDevice.get(Integer.valueOf(newlyReceivedChunk.start));
            if (alreadyReceivedChunk == null || alreadyReceivedChunk.end < newlyReceivedChunk.end) {
                this.chunksReceivedByDevice.put(Integer.valueOf(newlyReceivedChunk.start), newlyReceivedChunk);
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public boolean isDataSuccessfullySent() {
            Integer previousChunkEnd = null;
            for (Map.Entry<Integer, ChunkInfo> chunkEntry : this.chunksReceivedByDevice.entrySet()) {
                if (previousChunkEnd == null && chunkEntry.getKey().intValue() != 0) {
                    return false;
                }
                if (previousChunkEnd != null && chunkEntry.getKey().intValue() > previousChunkEnd.intValue()) {
                    return false;
                }
                previousChunkEnd = Integer.valueOf(chunkEntry.getValue().end);
            }
            return previousChunkEnd != null && this.data.length == previousChunkEnd.intValue();
        }
    }
}
