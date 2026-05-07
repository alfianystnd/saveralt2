package id.icapps.savera.service.devices.huawei;

import android.text.TextUtils;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import cyanogenmod.app.ProfileManager;
import id.icapps.savera.service.devices.huawei.requests.SendEphemerisDataRequestResponse;
import id.icapps.savera.service.devices.huawei.requests.SendEphemerisFileConsultResponse;
import id.icapps.savera.service.devices.huawei.requests.SendEphemerisFileListResponse;
import id.icapps.savera.service.devices.huawei.requests.SendEphemerisFileStatusRequest;
import id.icapps.savera.service.devices.huawei.requests.SendEphemerisFileUploadChunk;
import id.icapps.savera.service.devices.huawei.requests.SendEphemerisFileUploadDoneResponse;
import id.icapps.savera.service.devices.huawei.requests.SendEphemerisOperatorResponse;
import id.icapps.savera.service.devices.huawei.requests.SendEphemerisParameterConsultRequest;
import id.icapps.savera.service.devices.huawei.requests.SendEphemerisSingleFileInfoResponse;
import id.icapps.savera.util.CheckSums;
import id.icapps.savera.util.CryptoUtils;
import id.icapps.savera.util.StringUtils;
import id.icapps.savera.util.backup.AbstractZipBackupJob;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipException;
import java.util.zip.ZipFile;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes3.dex */
public class HuaweiEphemerisManager {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) HuaweiEphemerisManager.class);
    private JsonObject availableDataConfig = null;
    private RequestInfo currentRequest = null;
    private final HuaweiSupportProvider support;

    /* loaded from: classes3.dex */
    public static class UploadParameters {
        private final byte bitmapEnable;
        private final byte fileType;
        private final int maxDataSize;
        private final String protocolVersion;
        private final short timeOut;
        private final short transferSize;

        public UploadParameters(String protocolVersion, byte bitmapEnable, short transferSize, int maxDataSize, short timeOut, byte fileType) {
            this.protocolVersion = protocolVersion;
            this.bitmapEnable = bitmapEnable;
            this.transferSize = transferSize;
            this.maxDataSize = maxDataSize;
            this.timeOut = timeOut;
            this.fileType = fileType;
        }

        public String getProtocolVersion() {
            return this.protocolVersion;
        }

        public byte getBitmapEnable() {
            return this.bitmapEnable;
        }

        public short getTransferSize() {
            return this.transferSize;
        }

        public int getMaxDataSize() {
            return this.maxDataSize;
        }

        public short getTimeOut() {
            return this.timeOut;
        }

        public byte getFileType() {
            return this.fileType;
        }
    }

    /* loaded from: classes3.dex */
    public static class RequestInfo {
        private List<String> tagFiles;
        private String tagUUID;
        private int tagVersion;
        private byte[] currentFileData = null;
        private String currentFileName = null;
        UploadParameters uploadParameters = null;
        private List<String> processedFiles = new ArrayList();

        public RequestInfo(int tagVersion, String tagUUID, List<String> tagFiles) {
            this.tagVersion = -1;
            this.tagUUID = null;
            this.tagFiles = null;
            this.tagVersion = tagVersion;
            this.tagUUID = tagUUID;
            this.tagFiles = tagFiles;
        }

        public int getTagVersion() {
            return this.tagVersion;
        }

        public String getTagUUID() {
            return this.tagUUID;
        }

        public List<String> getTagFiles() {
            return this.tagFiles;
        }

        public byte[] getCurrentFileData() {
            return this.currentFileData;
        }

        public String getCurrentFileName() {
            return this.currentFileName;
        }

        public UploadParameters getUploadParameters() {
            return this.uploadParameters;
        }

        public void setCurrentFileData(byte[] currentFileData) {
            this.currentFileData = currentFileData;
        }

        public void setCurrentFileName(String currentFileName) {
            this.currentFileName = currentFileName;
        }

        public void setUploadParameters(UploadParameters uploadParameters) {
            this.uploadParameters = uploadParameters;
        }

        public void addProcessedFile(String name) {
            this.processedFiles.add(name);
        }

        public boolean isAllProcessed() {
            HuaweiEphemerisManager.LOG.info("Ephemeris tagFiles: {}", this.tagFiles.toString());
            HuaweiEphemerisManager.LOG.info("Ephemeris processed: {}", this.processedFiles.toString());
            return this.processedFiles.size() == this.tagFiles.size() && new HashSet(this.processedFiles).containsAll(this.tagFiles);
        }
    }

    public HuaweiEphemerisManager(HuaweiSupportProvider support) {
        this.support = support;
    }

    private byte[] getZIPFileContent(File file, String name) {
        byte[] ret = null;
        try {
            ZipFile zipFile = new ZipFile(file);
            Enumeration<? extends ZipEntry> entries = zipFile.entries();
            while (entries.hasMoreElements()) {
                ZipEntry entry = entries.nextElement();
                if (entry.getName().equals(name)) {
                    InputStream inputStream = zipFile.getInputStream(entry);
                    ret = new byte[inputStream.available()];
                    inputStream.read(ret);
                    inputStream.close();
                }
            }
            zipFile.close();
        } catch (ZipException e) {
            LOG.error("zip exception", (Throwable) e);
        } catch (IOException e2) {
            LOG.error("zip IO exception", (Throwable) e2);
        }
        return ret;
    }

    private boolean checkZIPFileExists(File file, String name) {
        try {
            ZipFile zipFile = new ZipFile(file);
            Enumeration<? extends ZipEntry> entries = zipFile.entries();
            while (entries.hasMoreElements()) {
                ZipEntry entry = entries.nextElement();
                if (!entry.isDirectory() && entry.getName().equals(name)) {
                    return true;
                }
            }
            zipFile.close();
            return false;
        } catch (ZipException e) {
            LOG.error("zip exception", (Throwable) e);
            return false;
        } catch (IOException e2) {
            LOG.error("zip IO exception", (Throwable) e2);
            return false;
        }
    }

    public void handleOperatorRequest(byte operationInfo, int operationTime) {
        if (operationInfo == 1) {
            this.currentRequest = null;
            try {
                File filesDir = this.support.getContext().getExternalFilesDir(null);
                File file = new File(filesDir, "ephemeris.zip");
                if (!file.exists()) {
                    throw new Exception("Ephemeris file does not exists");
                }
                byte[] time = getZIPFileContent(file, "time");
                byte[] config = getZIPFileContent(file, "ephemeris_config.json");
                if (time == null || config == null) {
                    throw new Exception("Ephemeris no time or config in file");
                }
                long fileTime = Long.parseLong(new String(time));
                if (fileTime < System.currentTimeMillis() - 7200000) {
                    throw new Exception("Ephemeris file old");
                }
                this.availableDataConfig = JsonParser.parseString(new String(config)).getAsJsonObject();
                LOG.info("Ephemeris Time: {} ConfigData: {}", Long.valueOf(fileTime), this.availableDataConfig.toString());
                try {
                    SendEphemerisOperatorResponse sendEphemerisOperatorResponse = new SendEphemerisOperatorResponse(this.support, 100000);
                    sendEphemerisOperatorResponse.doPerform();
                    if (100000 == 100000) {
                        SendEphemerisParameterConsultRequest sendEphemerisParameterConsultRequest = new SendEphemerisParameterConsultRequest(this.support);
                        sendEphemerisParameterConsultRequest.doPerform();
                    }
                } catch (IOException e) {
                    LOG.error("Error send Ephemeris data");
                }
            } catch (Exception e2) {
                LOG.error("Ephemeris exception file or config processing", (Throwable) e2);
                this.availableDataConfig = null;
            }
        }
    }

    public void handleParameterConsultResponse(int consultDeviceTime, byte downloadVersion, String downloadTag) {
        File file;
        LOG.info("consultDeviceTime: {}, downloadVersion: {}, downloadTag: {}", Integer.valueOf(consultDeviceTime), Byte.valueOf(downloadVersion), downloadTag);
        byte status = 3;
        try {
            File filesDir = this.support.getContext().getExternalFilesDir(null);
            file = new File(filesDir, "ephemeris.zip");
        } catch (Exception e) {
            LOG.error("Ephemeris exception file or config processing", (Throwable) e);
            this.availableDataConfig = null;
            status = 5;
        }
        if (!file.exists()) {
            throw new Exception("Ephemeris file does not exists");
        }
        if (this.availableDataConfig == null) {
            throw new Exception("Ephemeris no config data");
        }
        JsonObject conf = this.availableDataConfig.getAsJsonObject(downloadTag);
        int version = conf.get("ver").getAsInt();
        if (version != downloadVersion) {
            throw new Exception("Ephemeris version mismatch");
        }
        String uuid = conf.get(ProfileManager.EXTRA_PROFILE_UUID).getAsString();
        if (uuid.isEmpty()) {
            throw new Exception("Ephemeris uuid is empty");
        }
        JsonArray filesJs = conf.get(AbstractZipBackupJob.EXTERNAL_FILES_FOLDER).getAsJsonArray();
        List<String> files = new ArrayList<>();
        for (int i = 0; i < filesJs.size(); i++) {
            files.add(filesJs.get(i).getAsString());
        }
        if (files.isEmpty()) {
            throw new Exception("Ephemeris file list is empty");
        }
        for (String fl : files) {
            if (!checkZIPFileExists(file, uuid + File.separator + fl)) {
                throw new Exception("Ephemeris file does not exist in ZIP");
            }
        }
        this.currentRequest = new RequestInfo(downloadVersion, uuid, files);
        try {
            SendEphemerisFileStatusRequest sendEphemerisFileStatusRequest = new SendEphemerisFileStatusRequest(this.support, status);
            sendEphemerisFileStatusRequest.doPerform();
        } catch (IOException e2) {
            LOG.error("Error to send SendEphemerisFileStatusRequest");
        }
    }

    public void handleFileSendRequest(byte fileType, String productId) {
        if (this.currentRequest == null) {
            return;
        }
        String fileList = "";
        int responseCode = 0;
        if (fileType == 0) {
            LOG.error("Currently not supported. File type: 0");
        } else if (fileType == 1) {
            if (this.currentRequest.getTagVersion() != 0) {
                if (this.currentRequest.getTagVersion() == 1 || this.currentRequest.getTagVersion() == 2 || this.currentRequest.getTagVersion() == 3) {
                    for (int i = 0; i < this.currentRequest.getTagFiles().size(); i++) {
                        fileList = fileList + this.currentRequest.getTagFiles().get(i);
                        if (i == this.currentRequest.getTagFiles().size() - 1) {
                            break;
                        }
                        fileList = fileList + ";";
                    }
                } else {
                    LOG.error("Unknown version");
                }
            } else {
                LOG.error("Currently not supported. File type 1. Tag version 0");
            }
        } else {
            LOG.error("Unknown file id");
        }
        if (TextUtils.isEmpty(fileList)) {
            responseCode = 100001;
            cleanupUpload(true);
        }
        try {
            SendEphemerisFileListResponse sendEphemerisFileListResponse = new SendEphemerisFileListResponse(this.support, responseCode, fileList);
            sendEphemerisFileListResponse.doPerform();
        } catch (IOException e) {
            LOG.error("Error to send SendEphemerisFileListResponse");
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public void handleFileConsultIncomingRequest(int responseCode, String protocolVersion, byte bitmapEnable, short transferSize, int maxDataSize, short timeOut, byte fileType) {
        if (this.currentRequest == null) {
            return;
        }
        if (responseCode != 0) {
            LOG.error("Error on handleFileConsultIncomingRequest: {}", Integer.valueOf(responseCode));
            cleanupUpload(true);
            return;
        }
        if (transferSize == 0) {
            LOG.error("transfer size is 0");
            cleanupUpload(true);
            return;
        }
        this.currentRequest.setUploadParameters(new UploadParameters(protocolVersion, bitmapEnable, transferSize, maxDataSize, timeOut, fileType));
        if ((!TextUtils.isEmpty(protocolVersion) && fileType == 0) || fileType == 1) {
            try {
                SendEphemerisFileConsultResponse sendEphemerisFileConsultResponse = new SendEphemerisFileConsultResponse(this.support, 100000);
                sendEphemerisFileConsultResponse.doPerform();
                return;
            } catch (IOException e) {
                LOG.error("Error to send SendEphemerisFileConsultResponse");
                return;
            }
        }
        cleanupUpload(true);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public void handleSingleFileIncomingRequest(String filename) {
        File file;
        if (this.currentRequest == null || this.currentRequest.getUploadParameters() == null) {
            cleanupUpload(true);
            return;
        }
        if (TextUtils.isEmpty(filename) || !this.currentRequest.getTagFiles().contains(filename)) {
            cleanupUpload(true);
            try {
                SendEphemerisSingleFileInfoResponse sendEphemerisSingleFileInfoResponse = new SendEphemerisSingleFileInfoResponse(this.support, 100001, 0, (short) 0);
                sendEphemerisSingleFileInfoResponse.doPerform();
                return;
            } catch (IOException e) {
                LOG.error("Error to send sendEphemerisSingleFileInfoResponse");
                return;
            }
        }
        this.currentRequest.addProcessedFile(filename);
        int responseCode = 0;
        try {
            File filesDir = this.support.getContext().getExternalFilesDir(null);
            file = new File(filesDir, "ephemeris.zip");
        } catch (Exception e2) {
            LOG.error("Ephemeris exception handleSingleFileIncomingRequest processing", (Throwable) e2);
            cleanupUpload(true);
            responseCode = 100001;
        }
        if (!file.exists()) {
            throw new Exception("Ephemeris handleSingleFileIncomingRequest file does not exists");
        }
        byte[] currentFileData = getZIPFileContent(file, this.currentRequest.getTagUUID() + File.separator + filename);
        if (currentFileData == null || currentFileData.length == 0) {
            throw new Exception("Ephemeris handleSingleFileIncomingRequest file is empty");
        }
        this.currentRequest.setCurrentFileData(currentFileData);
        this.currentRequest.setCurrentFileName(filename);
        short crc = 0;
        if (this.currentRequest.getUploadParameters().getFileType() == 0) {
            responseCode = 100001;
        } else if (this.currentRequest.getUploadParameters().getFileType() == 1) {
            crc = (short) CheckSums.getCRC16(this.currentRequest.getCurrentFileData(), 0);
        }
        int size = 0;
        if (this.currentRequest.getCurrentFileData() == null || crc == 0) {
            responseCode = 100001;
        } else {
            size = this.currentRequest.getCurrentFileData().length;
        }
        try {
            SendEphemerisSingleFileInfoResponse sendEphemerisSingleFileInfoResponse2 = new SendEphemerisSingleFileInfoResponse(this.support, responseCode, size, crc);
            sendEphemerisSingleFileInfoResponse2.doPerform();
        } catch (IOException e3) {
            LOG.error("Error to send SendEphemerisSingleFileInfoResponse");
        }
    }

    public static String getHexDigest(String str) {
        if (TextUtils.isEmpty(str)) {
            return "";
        }
        if (str.contains(":")) {
            str = str.replace(":", "");
        }
        try {
            byte[] data = CryptoUtils.digest(str.getBytes(StandardCharsets.UTF_8));
            return StringUtils.bytesToHex(data);
        } catch (NoSuchAlgorithmException e) {
            LOG.error("EncryptUtil getEncryption :{} ", e.getMessage());
            return "";
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public void handleDataRequestIncomingRequest(int responseCode, String fileName, int offset, int len, byte bitmap) {
        if (this.currentRequest == null || this.currentRequest.getUploadParameters() == null) {
            cleanupUpload(true);
            return;
        }
        if (offset == -1 || fileName == null || fileName.isEmpty()) {
            cleanupUpload(true);
            return;
        }
        if (!this.currentRequest.getCurrentFileName().equals(fileName)) {
            cleanupUpload(true);
            return;
        }
        int localResponseCode = 100000;
        String localFilename = "";
        if (this.currentRequest.getUploadParameters().getFileType() == 0) {
            localResponseCode = 100001;
        } else if (this.currentRequest.getUploadParameters().getFileType() == 1) {
            localFilename = getHexDigest(this.support.deviceMac) + fileName;
        } else {
            LOG.error("Unsupported type: {}", Byte.valueOf(this.currentRequest.getUploadParameters().getFileType()));
            localResponseCode = 100001;
        }
        try {
            SendEphemerisDataRequestResponse sendEphemerisDataRequestResponse = new SendEphemerisDataRequestResponse(this.support, localResponseCode, localFilename, offset);
            sendEphemerisDataRequestResponse.doPerform();
        } catch (IOException e) {
            LOG.error("Error to send SendEphemerisDataRequestResponse");
        }
        if (localResponseCode == 100000) {
            int dataSize = Math.min(this.currentRequest.getCurrentFileData().length - offset, this.currentRequest.getUploadParameters().getMaxDataSize());
            int packetsCount = (int) Math.ceil(dataSize / this.currentRequest.getUploadParameters().getTransferSize());
            byte[] chunk = new byte[dataSize];
            System.arraycopy(this.currentRequest.getCurrentFileData(), offset, chunk, 0, dataSize);
            try {
                SendEphemerisFileUploadChunk sendEphemerisFileUploadChunk = new SendEphemerisFileUploadChunk(this.support, chunk, this.currentRequest.getUploadParameters().getTransferSize(), packetsCount);
                sendEphemerisFileUploadChunk.doPerform();
            } catch (IOException e2) {
                LOG.error("Error to send SendEphemerisFileUploadChunk");
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public void handleFileUploadResponse(int responseCode) {
        LOG.info("handleFileUploadResponse {}", Integer.valueOf(responseCode));
        if (responseCode != 100000) {
            cleanupUpload(true);
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public void handleFileDoneRequest(byte uploadResult) {
        LOG.info("handleFileDoneRequest");
        cleanupUpload(false);
        try {
            SendEphemerisFileUploadDoneResponse sendEphemerisFileUploadDoneResponse = new SendEphemerisFileUploadDoneResponse(this.support, 100000);
            sendEphemerisFileUploadDoneResponse.doPerform();
        } catch (IOException e) {
            LOG.error("Error to send SendEphemerisFileUploadDoneResponse");
        }
    }

    void cleanupUpload(boolean force) {
        if (this.currentRequest != null) {
            this.currentRequest.setCurrentFileName(null);
            this.currentRequest.setCurrentFileData(null);
            this.currentRequest.setUploadParameters(null);
            boolean isAllProcessed = this.currentRequest.isAllProcessed();
            LOG.info("Ephemeris is Done: {}", Boolean.valueOf(isAllProcessed));
            if (isAllProcessed || force) {
                this.currentRequest = null;
                LOG.info("Ephemeris All files uploaded. {} Cleanup...", force ? "Force" : "");
            }
        }
    }
}
