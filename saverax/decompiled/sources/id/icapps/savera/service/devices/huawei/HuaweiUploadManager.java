package id.icapps.savera.service.devices.huawei;

import id.icapps.savera.C1661R;
import id.icapps.savera.devices.huawei.packets.FileUpload;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.util.C2505GB;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes3.dex */
public class HuaweiUploadManager {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) HuaweiUploadManager.class);
    FileUploadInfo fileUploadInfo = null;
    private final HuaweiSupportProvider support;

    /* loaded from: classes3.dex */
    public interface FileUploadCallback {
        void onError(int i);

        void onUploadComplete();

        void onUploadProgress(int i);

        void onUploadStart();
    }

    /* loaded from: classes3.dex */
    public static class FileUploadInfo {
        private byte[] fileBin;
        private byte[] fileSHA256;
        private byte fileType = 1;
        private int fileSize = 0;
        private byte fileId = 0;
        private String fileName = "";
        private String srcPackage = null;
        private String dstPackage = null;
        private String srcFingerprint = null;
        private String dstFingerprint = null;
        private boolean isEncrypted = false;
        private int currentUploadPosition = 0;
        private int uploadChunkSize = 0;
        private FileUploadCallback fileUploadCallback = null;
        private FileUpload.FileUploadParams fileUploadParams = null;

        public FileUploadCallback getFileUploadCallback() {
            return this.fileUploadCallback;
        }

        public void setFileUploadCallback(FileUploadCallback fileUploadCallback) {
            this.fileUploadCallback = fileUploadCallback;
        }

        public void setFileUploadParams(FileUpload.FileUploadParams params) {
            this.fileUploadParams = params;
        }

        public short getUnitSize() {
            return this.fileUploadParams.unit_size;
        }

        public void setBytes(byte[] uploadArray) {
            this.fileSize = uploadArray.length;
            this.fileBin = uploadArray;
            try {
                MessageDigest m = MessageDigest.getInstance("SHA256");
                m.update(this.fileBin, 0, this.fileBin.length);
                this.fileSHA256 = m.digest();
                this.currentUploadPosition = 0;
                this.uploadChunkSize = 0;
                HuaweiUploadManager.LOG.info("File ready for upload, SHA256: " + C2505GB.hexdump(this.fileSHA256) + " fileName: " + this.fileName + " filetype: ", Byte.valueOf(this.fileType));
            } catch (NoSuchAlgorithmException e) {
                HuaweiUploadManager.LOG.error("Digest algorithm not found.", (Throwable) e);
            }
        }

        public int getFileSize() {
            return this.fileSize;
        }

        public String getFileName() {
            return this.fileName;
        }

        public void setFileName(String fileName) {
            this.fileName = fileName;
        }

        public byte getFileType() {
            return this.fileType;
        }

        public void setFileType(byte fileType) {
            this.fileType = fileType;
        }

        public byte getFileId() {
            return this.fileId;
        }

        public void setFileId(byte fileId) {
            this.fileId = fileId;
        }

        public String getSrcPackage() {
            return this.srcPackage;
        }

        public void setSrcPackage(String srcPackage) {
            this.srcPackage = srcPackage;
        }

        public String getDstPackage() {
            return this.dstPackage;
        }

        public void setDstPackage(String dstPackage) {
            this.dstPackage = dstPackage;
        }

        public String getSrcFingerprint() {
            return this.srcFingerprint;
        }

        public void setSrcFingerprint(String srcFingerprint) {
            this.srcFingerprint = srcFingerprint;
        }

        public String getDstFingerprint() {
            return this.dstFingerprint;
        }

        public void setDstFingerprint(String dstFingerprint) {
            this.dstFingerprint = dstFingerprint;
        }

        public boolean isEncrypted() {
            return this.isEncrypted;
        }

        public void setEncrypted(boolean encrypted) {
            this.isEncrypted = encrypted;
        }

        public byte[] getFileSHA256() {
            return this.fileSHA256;
        }

        public void setUploadChunkSize(int chunkSize) {
            this.uploadChunkSize = chunkSize;
        }

        public void setCurrentUploadPosition(int pos) {
            this.currentUploadPosition = pos;
        }

        public int getCurrentUploadPosition() {
            return this.currentUploadPosition;
        }

        public byte[] getCurrentChunk() {
            byte[] ret = new byte[this.uploadChunkSize];
            System.arraycopy(this.fileBin, this.currentUploadPosition, ret, 0, this.uploadChunkSize);
            return ret;
        }
    }

    public HuaweiUploadManager(HuaweiSupportProvider support) {
        this.support = support;
    }

    public FileUploadInfo getFileUploadInfo() {
        return this.fileUploadInfo;
    }

    public void setFileUploadInfo(FileUploadInfo fileUploadInfo) {
        this.fileUploadInfo = fileUploadInfo;
    }

    public void setDeviceBusy() {
        GBDevice device = this.support.getDevice();
        if (this.fileUploadInfo != null && this.fileUploadInfo.fileType == 1) {
            device.setBusyTask(this.support.getContext().getString(C1661R.string.uploading_watchface));
        } else {
            device.setBusyTask(this.support.getContext().getString(C1661R.string.updating_firmware));
        }
        device.sendDeviceUpdateIntent(this.support.getContext());
    }

    public void unsetDeviceBusy() {
        GBDevice device = this.support.getDevice();
        if (device != null && device.isConnected()) {
            if (device.isBusy()) {
                device.unsetBusyTask();
                device.sendDeviceUpdateIntent(this.support.getContext());
            }
            device.sendDeviceUpdateIntent(this.support.getContext());
        }
    }
}
