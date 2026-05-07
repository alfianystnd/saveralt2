package id.icapps.savera.service.devices.garmin;

import ch.qos.logback.core.CoreConstants;
import id.icapps.savera.service.devices.garmin.FileType;
import id.icapps.savera.service.devices.garmin.deviceevents.FileDownloadedDeviceEvent;
import id.icapps.savera.service.devices.garmin.messages.CreateFileMessage;
import id.icapps.savera.service.devices.garmin.messages.DownloadRequestMessage;
import id.icapps.savera.service.devices.garmin.messages.FileTransferDataMessage;
import id.icapps.savera.service.devices.garmin.messages.GFDIMessage;
import id.icapps.savera.service.devices.garmin.messages.SystemEventMessage;
import id.icapps.savera.service.devices.garmin.messages.UploadRequestMessage;
import id.icapps.savera.service.devices.garmin.messages.status.CreateFileStatusMessage;
import id.icapps.savera.service.devices.garmin.messages.status.DownloadRequestStatusMessage;
import id.icapps.savera.service.devices.garmin.messages.status.FileTransferDataStatusMessage;
import id.icapps.savera.service.devices.garmin.messages.status.UploadRequestStatusMessage;
import id.icapps.savera.util.FileUtils;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes13.dex */
public class FileTransferHandler implements MessageHandler {
    private final GarminSupport deviceSupport;
    private final Download download = new Download();
    private final Upload upload = new Upload();
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) FileTransferHandler.class);
    private static final Set<FileType.FILETYPE> FILE_TYPES_TO_PROCESS = new HashSet<FileType.FILETYPE>() { // from class: id.icapps.savera.service.devices.garmin.FileTransferHandler.1
        {
            add(FileType.FILETYPE.DIRECTORY);
            add(FileType.FILETYPE.ACTIVITY);
            add(FileType.FILETYPE.MONITOR);
            add(FileType.FILETYPE.METRICS);
            add(FileType.FILETYPE.CHANGELOG);
            add(FileType.FILETYPE.HRV_STATUS);
            add(FileType.FILETYPE.SLEEP);
            add(FileType.FILETYPE.SKIN_TEMP);
        }
    };

    public FileTransferHandler(GarminSupport deviceSupport) {
        this.deviceSupport = deviceSupport;
    }

    public boolean isDownloading() {
        return this.download.getCurrentlyDownloading() != null;
    }

    public boolean isUploading() {
        return this.upload.getCurrentlyUploading() != null;
    }

    @Override // id.icapps.savera.service.devices.garmin.MessageHandler
    public GFDIMessage handle(GFDIMessage message) {
        if (message instanceof DownloadRequestStatusMessage) {
            this.download.processDownloadRequestStatusMessage((DownloadRequestStatusMessage) message);
            return null;
        }
        if (!(message instanceof FileTransferDataMessage)) {
            if (!(message instanceof CreateFileStatusMessage)) {
                if (!(message instanceof UploadRequestStatusMessage)) {
                    if (!(message instanceof FileTransferDataStatusMessage)) {
                        return null;
                    }
                    return this.upload.processUploadProgress((FileTransferDataStatusMessage) message);
                }
                return this.upload.setUploadRequestStatusMessage((UploadRequestStatusMessage) message);
            }
            return this.upload.setCreateFileStatusMessage((CreateFileStatusMessage) message);
        }
        this.download.processDownloadChunkedMessage((FileTransferDataMessage) message);
        return null;
    }

    public DownloadRequestMessage downloadDirectoryEntry(DirectoryEntry directoryEntry) {
        this.download.setCurrentlyDownloading(new FileFragment(directoryEntry));
        return new DownloadRequestMessage(directoryEntry.getFileIndex(), 0, DownloadRequestMessage.REQUEST_TYPE.NEW, 0, 0);
    }

    public DownloadRequestMessage initiateDownload() {
        this.download.setCurrentlyDownloading(new FileFragment(new DirectoryEntry(0, FileType.FILETYPE.DIRECTORY, 0, 0, 0, 0, null)));
        return new DownloadRequestMessage(0, 0, DownloadRequestMessage.REQUEST_TYPE.NEW, 0, 0);
    }

    public CreateFileMessage initiateUpload(byte[] fileAsByteArray, FileType.FILETYPE filetype) {
        this.upload.setCurrentlyUploading(new FileFragment(new DirectoryEntry(0, filetype, 0, 0, 0, fileAsByteArray.length, null), fileAsByteArray));
        return new CreateFileMessage(fileAsByteArray.length, filetype);
    }

    /* loaded from: classes13.dex */
    public class Download {
        private FileFragment currentlyDownloading;

        public Download() {
        }

        public FileFragment getCurrentlyDownloading() {
            return this.currentlyDownloading;
        }

        public void setCurrentlyDownloading(FileFragment currentlyDownloading) {
            this.currentlyDownloading = currentlyDownloading;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void processDownloadChunkedMessage(FileTransferDataMessage fileTransferDataMessage) {
            if (!FileTransferHandler.this.isDownloading()) {
                throw new IllegalStateException("Received file transfer of unknown file");
            }
            this.currentlyDownloading.append(fileTransferDataMessage);
            if (!this.currentlyDownloading.dataHolder.hasRemaining()) {
                processCompleteDownload();
            }
        }

        private void processCompleteDownload() {
            this.currentlyDownloading.dataHolder.flip();
            if (FileType.FILETYPE.DIRECTORY.equals(this.currentlyDownloading.directoryEntry.filetype)) {
                parseDirectoryEntries();
            } else {
                saveFileToExternalStorage();
            }
            this.currentlyDownloading = null;
        }

        public void processDownloadRequestStatusMessage(DownloadRequestStatusMessage downloadRequestStatusMessage) {
            if (this.currentlyDownloading == null) {
                throw new IllegalStateException("Received file transfer of unknown file");
            }
            if (!downloadRequestStatusMessage.canProceed()) {
                this.currentlyDownloading = null;
            } else {
                this.currentlyDownloading.setSize(downloadRequestStatusMessage);
            }
        }

        private void saveFileToExternalStorage() {
            try {
                File dir = FileTransferHandler.this.deviceSupport.getWritableExportDirectory();
                File outputFile = new File(dir, this.currentlyDownloading.getFileName());
                FileUtils.copyStreamToFile(new ByteArrayInputStream(this.currentlyDownloading.dataHolder.array()), outputFile);
                outputFile.setLastModified(this.currentlyDownloading.directoryEntry.fileDate.getTime());
                FileDownloadedDeviceEvent fileDownloadedDeviceEvent = new FileDownloadedDeviceEvent();
                fileDownloadedDeviceEvent.directoryEntry = this.currentlyDownloading.directoryEntry;
                fileDownloadedDeviceEvent.localPath = outputFile.getAbsolutePath();
                FileTransferHandler.this.deviceSupport.evaluateGBDeviceEvent(fileDownloadedDeviceEvent);
            } catch (IOException e) {
                FileTransferHandler.LOG.error("Failed to save file", (Throwable) e);
            }
        }

        private void parseDirectoryEntries() {
            FileTransferHandler.LOG.debug("Parsing directory entries for {}", this.currentlyDownloading.directoryEntry);
            if (this.currentlyDownloading.getDataSize() % 16 != 0) {
                throw new IllegalArgumentException("Invalid directory data length");
            }
            GarminByteBufferReader reader = new GarminByteBufferReader(this.currentlyDownloading.dataHolder.array());
            reader.setByteOrder(ByteOrder.LITTLE_ENDIAN);
            boolean fetchUnknownFiles = FileTransferHandler.this.deviceSupport.getDevicePrefs().getFetchUnknownFiles();
            while (reader.remaining() > 0) {
                int fileIndex = reader.readShort();
                int fileDataType = reader.readByte();
                int fileSubType = reader.readByte();
                FileType.FILETYPE filetype = FileType.FILETYPE.fromDataTypeSubType(fileDataType, fileSubType);
                int fileNumber = reader.readShort();
                int specificFlags = reader.readByte();
                int fileFlags = reader.readByte();
                int fileSize = reader.readInt();
                Date fileDate = new Date(GarminTimeUtils.garminTimestampToJavaMillis(reader.readInt()));
                DirectoryEntry directoryEntry = new DirectoryEntry(fileIndex, filetype, fileNumber, specificFlags, fileFlags, fileSize, fileDate);
                if (directoryEntry.filetype == null) {
                    FileTransferHandler.LOG.warn("Unsupported directory entry of type {}/{}", Integer.valueOf(fileDataType), Integer.valueOf(fileSubType));
                } else if (FileTransferHandler.FILE_TYPES_TO_PROCESS.contains(directoryEntry.filetype) || fetchUnknownFiles) {
                    FileTransferHandler.LOG.debug("Queueing {} for download", directoryEntry);
                    FileTransferHandler.this.deviceSupport.addFileToDownloadList(directoryEntry);
                }
            }
            this.currentlyDownloading = null;
        }
    }

    /* loaded from: classes13.dex */
    public static class Upload {
        private FileFragment currentlyUploading;

        /* JADX INFO: Access modifiers changed from: private */
        public UploadRequestMessage setCreateFileStatusMessage(CreateFileStatusMessage createFileStatusMessage) {
            if (createFileStatusMessage.canProceed()) {
                FileTransferHandler.LOG.info("SENDING UPLOAD FILE");
                return new UploadRequestMessage(createFileStatusMessage.getFileIndex(), this.currentlyUploading.getDataSize());
            }
            FileTransferHandler.LOG.warn("Cannot proceed with upload");
            this.currentlyUploading = null;
            return null;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public FileTransferDataMessage setUploadRequestStatusMessage(UploadRequestStatusMessage uploadRequestStatusMessage) {
            if (this.currentlyUploading == null) {
                throw new IllegalStateException("Received upload request status transfer of unknown file");
            }
            if (!uploadRequestStatusMessage.canProceed()) {
                FileTransferHandler.LOG.warn("Cannot proceed with upload");
                this.currentlyUploading = null;
                return null;
            }
            if (uploadRequestStatusMessage.getDataOffset() != this.currentlyUploading.dataHolder.position()) {
                throw new IllegalStateException("Received upload request with unaligned offset");
            }
            return this.currentlyUploading.take();
        }

        /* JADX INFO: Access modifiers changed from: private */
        public GFDIMessage processUploadProgress(FileTransferDataStatusMessage fileTransferDataStatusMessage) {
            if (this.currentlyUploading.getDataSize() <= fileTransferDataStatusMessage.getDataOffset()) {
                this.currentlyUploading = null;
                FileTransferHandler.LOG.info("SENDING SYNC COMPLETE!!!");
                return new SystemEventMessage(SystemEventMessage.GarminSystemEventType.SYNC_COMPLETE, 0);
            }
            if (fileTransferDataStatusMessage.canProceed()) {
                FileTransferHandler.LOG.info("SENDING NEXT CHUNK!!!");
                if (fileTransferDataStatusMessage.getDataOffset() != this.currentlyUploading.dataHolder.position()) {
                    throw new IllegalStateException("Received file transfer status with unaligned offset");
                }
                return this.currentlyUploading.take();
            }
            FileTransferHandler.LOG.warn("Cannot proceed with upload");
            this.currentlyUploading = null;
            return null;
        }

        public FileFragment getCurrentlyUploading() {
            return this.currentlyUploading;
        }

        public void setCurrentlyUploading(FileFragment currentlyUploading) {
            this.currentlyUploading = currentlyUploading;
        }
    }

    /* loaded from: classes13.dex */
    public static class FileFragment {
        private ByteBuffer dataHolder;
        private int dataSize;
        private final DirectoryEntry directoryEntry;
        private final int maxBlockSize = 500;
        private int runningCrc;

        FileFragment(DirectoryEntry directoryEntry) {
            this.directoryEntry = directoryEntry;
            setRunningCrc(0);
        }

        FileFragment(DirectoryEntry directoryEntry, byte[] contents) {
            this.directoryEntry = directoryEntry;
            setDataSize(contents.length);
            this.dataHolder = ByteBuffer.wrap(contents);
            this.dataHolder.flip();
            this.dataHolder.compact();
            setRunningCrc(0);
        }

        private int getMaxBlockSize() {
            return Math.min(500, GFDIMessage.getMaxPacketSize());
        }

        public String getFileName() {
            return this.directoryEntry.getFileName();
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setSize(DownloadRequestStatusMessage downloadRequestStatusMessage) {
            if (getDataSize() != 0) {
                throw new IllegalStateException("Data size already set");
            }
            setDataSize(downloadRequestStatusMessage.getMaxFileSize());
            this.dataHolder = ByteBuffer.allocate(getDataSize());
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void append(FileTransferDataMessage fileTransferDataMessage) {
            if (fileTransferDataMessage.getDataOffset() != this.dataHolder.position()) {
                throw new IllegalStateException("Received message that was already received");
            }
            int dataCrc = ChecksumCalculator.computeCrc(getRunningCrc(), fileTransferDataMessage.getMessage(), 0, fileTransferDataMessage.getMessage().length);
            if (fileTransferDataMessage.getCrc() != dataCrc) {
                throw new IllegalStateException("Received message with invalid CRC");
            }
            setRunningCrc(dataCrc);
            this.dataHolder.put(fileTransferDataMessage.getMessage());
        }

        /* JADX INFO: Access modifiers changed from: private */
        public FileTransferDataMessage take() {
            int currentOffset = this.dataHolder.position();
            byte[] chunk = new byte[Math.min(this.dataHolder.remaining(), getMaxBlockSize() - 13)];
            this.dataHolder.get(chunk);
            setRunningCrc(ChecksumCalculator.computeCrc(getRunningCrc(), chunk, 0, chunk.length));
            return new FileTransferDataMessage(chunk, currentOffset, getRunningCrc());
        }

        /* JADX INFO: Access modifiers changed from: private */
        public int getDataSize() {
            return this.dataSize;
        }

        private void setDataSize(int dataSize) {
            this.dataSize = dataSize;
        }

        private int getRunningCrc() {
            return this.runningCrc;
        }

        private void setRunningCrc(int runningCrc) {
            this.runningCrc = runningCrc;
        }
    }

    /* loaded from: classes13.dex */
    public static class DirectoryEntry {
        private static final SimpleDateFormat SDF = new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss", Locale.ROOT);
        private final Date fileDate;
        private final int fileFlags;
        private final int fileIndex;
        private final int fileNumber;
        private final int fileSize;
        private final FileType.FILETYPE filetype;
        private final int specificFlags;

        public DirectoryEntry(int fileIndex, FileType.FILETYPE filetype, int fileNumber, int specificFlags, int fileFlags, int fileSize, Date fileDate) {
            this.fileIndex = fileIndex;
            this.filetype = filetype;
            this.fileNumber = fileNumber;
            this.specificFlags = specificFlags;
            this.fileFlags = fileFlags;
            this.fileSize = fileSize;
            this.fileDate = fileDate;
        }

        public int getFileIndex() {
            return this.fileIndex;
        }

        public FileType.FILETYPE getFiletype() {
            return this.filetype;
        }

        public String getFileName() {
            StringBuilder sb = new StringBuilder(getFiletype().name());
            if (this.fileDate.getTime() != 631065600000L) {
                sb.append("_").append(SDF.format(this.fileDate));
            }
            sb.append("_").append(getFileIndex()).append(getFiletype().isFitFile() ? ".fit" : ".bin");
            return sb.toString();
        }

        public String getLegacyFileName() {
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss");
            String dateString = dateFormat.format(this.fileDate);
            return getFiletype().name() + "_" + getFileIndex() + "_" + dateString + (getFiletype().isFitFile() ? ".fit" : ".bin");
        }

        public String toString() {
            return "DirectoryEntry{fileIndex=" + this.fileIndex + ", fileType=" + this.filetype + ", fileNumber=" + this.fileNumber + ", specificFlags=" + this.specificFlags + ", fileFlags=" + this.fileFlags + ", fileSize=" + this.fileSize + ", fileDate=" + this.fileDate + CoreConstants.CURLY_RIGHT;
        }
    }
}
