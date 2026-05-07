package no.nordicsemi.android.dfu;

import android.os.SystemClock;

/* loaded from: classes19.dex */
class DfuProgressInfo {
    private int bytesReceived;
    private int bytesSent;
    private int currentPart;
    private int imageSizeInBytes;
    private int initialBytesSent;
    private int lastBytesSent;
    private long lastProgressTime;
    private final ProgressListener mListener;
    private int maxObjectSizeInBytes;
    private int progress;
    private long timeStart;
    private int totalParts;

    /* JADX INFO: Access modifiers changed from: package-private */
    /* loaded from: classes19.dex */
    public interface ProgressListener {
        void updateProgressNotification();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public DfuProgressInfo(ProgressListener listener) {
        this.mListener = listener;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public void init(int imageSizeInBytes, int currentPart, int totalParts) {
        this.imageSizeInBytes = imageSizeInBytes;
        this.maxObjectSizeInBytes = Integer.MAX_VALUE;
        this.currentPart = currentPart;
        this.totalParts = totalParts;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public DfuProgressInfo setTotalPart(int totalParts) {
        this.totalParts = totalParts;
        return this;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public void setProgress(int progress) {
        this.progress = progress;
        this.mListener.updateProgressNotification();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public void setBytesSent(int bytesSent) {
        if (this.timeStart == 0) {
            this.timeStart = SystemClock.elapsedRealtime();
            this.initialBytesSent = bytesSent;
        }
        this.bytesSent = bytesSent;
        this.progress = (int) ((bytesSent * 100.0f) / this.imageSizeInBytes);
        this.mListener.updateProgressNotification();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public void addBytesSent(int increment) {
        setBytesSent(this.bytesSent + increment);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public void setBytesReceived(int bytesReceived) {
        this.bytesReceived = bytesReceived;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public void setMaxObjectSizeInBytes(int bytes) {
        this.maxObjectSizeInBytes = bytes;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public boolean isComplete() {
        return this.bytesSent == this.imageSizeInBytes;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public boolean isObjectComplete() {
        return this.bytesSent % this.maxObjectSizeInBytes == 0;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public int getAvailableObjectSizeIsBytes() {
        int remainingBytes = this.imageSizeInBytes - this.bytesSent;
        int remainingChunk = this.maxObjectSizeInBytes - (this.bytesSent % this.maxObjectSizeInBytes);
        return Math.min(remainingBytes, remainingChunk);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public int getProgress() {
        return this.progress;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public int getBytesSent() {
        return this.bytesSent;
    }

    int getBytesReceived() {
        return this.bytesReceived;
    }

    int getImageSizeInBytes() {
        return this.imageSizeInBytes;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public float getSpeed() {
        long now = SystemClock.elapsedRealtime();
        float speed = now - this.timeStart != 0 ? (this.bytesSent - this.lastBytesSent) / ((float) (now - this.lastProgressTime)) : 0.0f;
        this.lastProgressTime = now;
        this.lastBytesSent = this.bytesSent;
        return speed;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public float getAverageSpeed() {
        long now = SystemClock.elapsedRealtime();
        if (now - this.timeStart != 0) {
            return (this.bytesSent - this.initialBytesSent) / ((float) (now - this.timeStart));
        }
        return 0.0f;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public int getCurrentPart() {
        return this.currentPart;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public int getTotalParts() {
        return this.totalParts;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public boolean isLastPart() {
        return this.currentPart == this.totalParts;
    }
}
