package id.icapps.savera.service.devices.huawei;

import android.os.Handler;
import android.os.Looper;
import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.packets.FileDownloadService0A;
import id.icapps.savera.devices.huawei.packets.FileDownloadService2C;
import id.icapps.savera.service.devices.huawei.requests.GetFileBlockRequest;
import id.icapps.savera.service.devices.huawei.requests.GetFileDownloadCompleteRequest;
import id.icapps.savera.service.devices.huawei.requests.GetFileDownloadInitRequest;
import id.icapps.savera.service.devices.huawei.requests.GetFileInfoRequest;
import id.icapps.savera.service.devices.huawei.requests.GetFileParametersRequest;
import id.icapps.savera.service.devices.huawei.requests.Request;
import id.icapps.savera.util.C2505GB;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Locale;
import java.util.function.Predicate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import p010j$.util.DesugarArrays;
import p010j$.util.function.Predicate$CC;

/* loaded from: classes3.dex */
public class HuaweiFileDownloadManager {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) HuaweiFileDownloadManager.class);
    private FileRequest currentFileRequest;
    private FileDataReceiver fileDataReceiver;
    private final HuaweiSupportProvider supportProvider;
    private boolean needSync = false;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private boolean isBusy = false;
    private final ArrayList<FileRequest> fileRequests = new ArrayList<>();
    private final Runnable timeout = new Runnable() { // from class: id.icapps.savera.service.devices.huawei.HuaweiFileDownloadManager$$ExternalSyntheticLambda1
        @Override // java.lang.Runnable
        public final void run() {
            HuaweiFileDownloadManager.this.m622x9dea83a1();
        }
    };

    /* loaded from: classes3.dex */
    public enum FileType {
        DEBUG,
        SLEEP_STATE,
        SLEEP_DATA,
        GPS,
        UNKNOWN
    }

    /* loaded from: classes3.dex */
    public static class HuaweiFileDownloadException extends Exception {
        public final FileRequest fileRequest;

        HuaweiFileDownloadException(FileRequest fileRequest, String message) {
            super(message);
            this.fileRequest = fileRequest;
        }

        HuaweiFileDownloadException(FileRequest fileRequest, String message, Exception e) {
            super(message, e);
            this.fileRequest = fileRequest;
        }
    }

    /* loaded from: classes3.dex */
    public static class HuaweiFileDownloadSendException extends HuaweiFileDownloadException {
        HuaweiFileDownloadSendException(FileRequest fileRequest, Request request, Exception e) {
            super(fileRequest, "Error sending request " + request.getName(), e);
        }
    }

    /* loaded from: classes3.dex */
    public static class HuaweiFileDownloadRequestException extends HuaweiFileDownloadException {
        HuaweiFileDownloadRequestException(FileRequest fileRequest, Class<?> requestClass, Exception e) {
            super(fileRequest, "Error in request of class " + requestClass, e);
        }
    }

    /* loaded from: classes3.dex */
    public static class HuaweiFileDownloadTimeoutException extends HuaweiFileDownloadException {
        HuaweiFileDownloadTimeoutException(FileRequest fileRequest) {
            super(fileRequest, "Timeout was hit!");
        }
    }

    /* loaded from: classes3.dex */
    public static class HuaweiFileDownloadFileMismatchException extends HuaweiFileDownloadException {
        HuaweiFileDownloadFileMismatchException(FileRequest fileRequest, String filename) {
            super(fileRequest, "Data for wrong file received. Expected name " + fileRequest.filename + ", got name " + filename);
        }

        HuaweiFileDownloadFileMismatchException(FileRequest fileRequest, FileType fileType) {
            super(fileRequest, "Data for wrong file received. Expected type " + fileRequest.fileType + ", got type " + fileType);
        }

        HuaweiFileDownloadFileMismatchException(FileRequest fileRequest, String[] filenames) {
            super(fileRequest, "File " + fileRequest.filename + " cannot be downloaded using this method. Only the following files are supported: " + Arrays.toString(filenames));
        }

        HuaweiFileDownloadFileMismatchException(FileRequest fileRequest, int number, boolean newSync) {
            super(fileRequest, "Data for wrong file received. Expected " + (newSync ? "id " + ((int) fileRequest.fileId) + ", got id " + number : "packet number " + (fileRequest.lastPacketNumber + 1) + ", got " + number));
        }
    }

    /* loaded from: classes3.dex */
    public static class FileDownloadCallback {
        public void downloadComplete(FileRequest fileRequest) {
        }

        public void downloadException(HuaweiFileDownloadException e) {
            if (e.fileRequest != null) {
                HuaweiFileDownloadManager.LOG.error("Error downloading file: {}{}", e.fileRequest.getFilename(), e.fileRequest.isNewSync() ? " (newsync)" : "", e);
            } else {
                HuaweiFileDownloadManager.LOG.error("Error in file download", (Throwable) e);
            }
        }
    }

    /* loaded from: classes3.dex */
    public static class FileRequest {
        private ByteBuffer buffer;
        private int currentBlockSize;
        private Long databaseId;
        private int endTime;
        FileDownloadCallback fileDownloadCallback;
        private byte fileId;
        private int fileSize;
        private final FileType fileType;
        private final String filename;
        private String[] filenames;
        private byte lastPacketNumber;
        private int maxBlockSize;
        private final boolean newSync;
        private boolean noEncrypt;
        private int startOfBlockOffset;
        private int startTime;
        private int timeout;
        private short workoutId;

        private FileRequest(String filename, FileType fileType, boolean newSync, int startTime, int endTime, FileDownloadCallback fileDownloadCallback) {
            this.fileDownloadCallback = null;
            this.startTime = 0;
            this.endTime = 0;
            this.filename = filename;
            this.fileType = fileType;
            this.newSync = newSync;
            this.fileDownloadCallback = fileDownloadCallback;
            this.startTime = startTime;
            this.endTime = endTime;
        }

        public static FileRequest sleepStateFileRequest(boolean supportsTruSleepNewSync, int startTime, int endTime, FileDownloadCallback fileDownloadCallback) {
            return new FileRequest("sleep_state.bin", FileType.SLEEP_STATE, supportsTruSleepNewSync, startTime, endTime, fileDownloadCallback);
        }

        public static FileRequest sleepDataFileRequest(boolean supportsTruSleepNewSync, int startTime, int endTime, FileDownloadCallback fileDownloadCallback) {
            return new FileRequest("sleep_data.bin", FileType.SLEEP_DATA, supportsTruSleepNewSync, startTime, endTime, fileDownloadCallback);
        }

        private FileRequest(String filename, FileType fileType, boolean newSync, FileDownloadCallback fileDownloadCallback) {
            this.fileDownloadCallback = null;
            this.startTime = 0;
            this.endTime = 0;
            this.filename = filename;
            this.fileType = fileType;
            this.newSync = newSync;
            this.fileDownloadCallback = fileDownloadCallback;
        }

        public static FileRequest debugFileRequest(String filename, FileDownloadCallback fileDownloadCallback) {
            return new FileRequest(filename, FileType.DEBUG, false, fileDownloadCallback);
        }

        private FileRequest(String filename, FileType fileType, boolean newSync, short workoutId, Long databaseId, FileDownloadCallback fileDownloadCallback) {
            this.fileDownloadCallback = null;
            this.startTime = 0;
            this.endTime = 0;
            this.filename = filename;
            this.fileType = fileType;
            this.newSync = newSync;
            this.fileDownloadCallback = fileDownloadCallback;
            this.workoutId = workoutId;
            this.databaseId = databaseId;
        }

        public static FileRequest workoutGpsFileRequest(boolean newSync, short workoutId, Long databaseId, FileDownloadCallback fileDownloadCallback) {
            if (newSync) {
                return new FileRequest(String.format(Locale.getDefault(), "%d_gps.bin", Short.valueOf(workoutId)), FileType.GPS, true, workoutId, databaseId, fileDownloadCallback);
            }
            return new FileRequest((String) null, FileType.GPS, false, workoutId, databaseId, fileDownloadCallback);
        }

        public byte getFileId() {
            return this.fileId;
        }

        public String getFilename() {
            return this.filename;
        }

        public FileType getFileType() {
            return this.fileType;
        }

        public byte[] getData() {
            if (this.buffer == null) {
                return new byte[0];
            }
            return this.buffer.array();
        }

        public int getCurrentOffset() {
            return this.buffer.position();
        }

        public boolean isNewSync() {
            return this.newSync;
        }

        public int getStartTime() {
            return this.startTime;
        }

        public int getEndTime() {
            return this.endTime;
        }

        public short getWorkoutId() {
            return this.workoutId;
        }

        public Long getDatabaseId() {
            return this.databaseId;
        }

        public int getCurrentBlockSize() {
            return this.currentBlockSize;
        }

        public boolean isNoEncrypt() {
            return this.noEncrypt;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes3.dex */
    public static class FileDataReceiver extends Request {
        public byte[] data;
        public boolean newSync;
        public byte number;

        public FileDataReceiver(HuaweiSupportProvider supportProvider) {
            super(supportProvider);
        }

        @Override // id.icapps.savera.service.devices.huawei.requests.Request
        public boolean handleResponse(HuaweiPacket response) {
            if ((response.serviceId == 10 && response.commandId == 5) || (response.serviceId == 44 && response.commandId == 5)) {
                this.receivedPacket = response;
                return true;
            }
            return false;
        }

        @Override // id.icapps.savera.service.devices.huawei.requests.Request
        public boolean autoRemoveFromResponseHandler() {
            return false;
        }

        @Override // id.icapps.savera.service.devices.huawei.requests.Request
        protected void processResponse() throws Request.ResponseParseException {
            if (this.receivedPacket instanceof FileDownloadService0A.BlockResponse) {
                this.newSync = false;
                this.number = ((FileDownloadService0A.BlockResponse) this.receivedPacket).number;
                this.data = ((FileDownloadService0A.BlockResponse) this.receivedPacket).data;
            } else {
                if (this.receivedPacket instanceof FileDownloadService2C.BlockResponse) {
                    this.newSync = true;
                    this.number = ((FileDownloadService2C.BlockResponse) this.receivedPacket).fileId;
                    this.data = ((FileDownloadService2C.BlockResponse) this.receivedPacket).data;
                    return;
                }
                throw new Request.ResponseTypeMismatchException(this.receivedPacket, FileDownloadService0A.BlockResponse.class, FileDownloadService2C.BlockResponse.class);
            }
        }
    }

    public HuaweiFileDownloadManager(HuaweiSupportProvider supportProvider) {
        this.supportProvider = supportProvider;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$new$0$id-icapps-savera-service-devices-huawei-HuaweiFileDownloadManager */
    public /* synthetic */ void m622x9dea83a1() {
        this.currentFileRequest.fileDownloadCallback.downloadException(new HuaweiFileDownloadTimeoutException(this.currentFileRequest));
        reset();
    }

    public void addToQueue(FileRequest fileRequest, boolean needSync) {
        synchronized (this.supportProvider) {
            this.fileRequests.add(fileRequest);
            if (needSync) {
                this.needSync = true;
            }
        }
        startDownload();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean arrayContains(String[] haystack, final String needle) {
        return DesugarArrays.stream(haystack).anyMatch(new Predicate() { // from class: id.icapps.savera.service.devices.huawei.HuaweiFileDownloadManager$$ExternalSyntheticLambda0
            @Override // java.util.function.Predicate
            public /* synthetic */ Predicate and(Predicate predicate) {
                return Predicate$CC.$default$and(this, predicate);
            }

            @Override // java.util.function.Predicate
            public /* synthetic */ Predicate negate() {
                return Predicate$CC.$default$negate(this);
            }

            @Override // java.util.function.Predicate
            /* renamed from: or */
            public /* synthetic */ Predicate mo298or(Predicate predicate) {
                return Predicate$CC.$default$or(this, predicate);
            }

            @Override // java.util.function.Predicate
            public final boolean test(Object obj) {
                boolean equals;
                equals = ((String) obj).equals(needle);
                return equals;
            }
        });
    }

    private void initFileDataReceiver() {
        if (this.fileDataReceiver == null) {
            this.fileDataReceiver = new FileDataReceiver(this.supportProvider);
            this.fileDataReceiver.setFinalizeReq(new Request.RequestCallback() { // from class: id.icapps.savera.service.devices.huawei.HuaweiFileDownloadManager.1
                @Override // id.icapps.savera.service.devices.huawei.requests.Request.RequestCallback
                public void call() {
                    HuaweiFileDownloadManager.this.handler.removeCallbacks(HuaweiFileDownloadManager.this.timeout);
                    HuaweiFileDownloadManager.this.handler.postDelayed(HuaweiFileDownloadManager.this.timeout, HuaweiFileDownloadManager.this.currentFileRequest.timeout * 1000);
                    HuaweiFileDownloadManager.this.handleFileData(HuaweiFileDownloadManager.this.fileDataReceiver.newSync, HuaweiFileDownloadManager.this.fileDataReceiver.number, HuaweiFileDownloadManager.this.fileDataReceiver.data);
                }

                @Override // id.icapps.savera.service.devices.huawei.requests.Request.RequestCallback
                public void handleException(Request.ResponseParseException e) {
                    HuaweiFileDownloadManager.this.currentFileRequest.fileDownloadCallback.downloadException(new HuaweiFileDownloadRequestException(null, getClass(), e));
                }
            });
        }
    }

    public void startDownload() {
        initFileDataReceiver();
        synchronized (this.supportProvider) {
            if (this.isBusy) {
                LOG.debug("A new download is started while a previous is in progress.");
                return;
            }
            if (this.fileRequests.isEmpty()) {
                this.supportProvider.downloadQueueEmpty(this.needSync);
                this.needSync = false;
                return;
            }
            this.isBusy = true;
            this.currentFileRequest = this.fileRequests.remove(0);
            GetFileDownloadInitRequest getFileDownloadInitRequest = new GetFileDownloadInitRequest(this.supportProvider, this.currentFileRequest);
            getFileDownloadInitRequest.setFinalizeReq(new Request.RequestCallback() { // from class: id.icapps.savera.service.devices.huawei.HuaweiFileDownloadManager.2
                @Override // id.icapps.savera.service.devices.huawei.requests.Request.RequestCallback
                public void call(Request request) {
                    GetFileDownloadInitRequest r = (GetFileDownloadInitRequest) request;
                    if (r.newSync) {
                        if (HuaweiFileDownloadManager.this.currentFileRequest.filename.equals(r.filename)) {
                            if (HuaweiFileDownloadManager.this.currentFileRequest.fileType == r.fileType) {
                                HuaweiFileDownloadManager.this.currentFileRequest.fileId = r.fileId;
                                HuaweiFileDownloadManager.this.currentFileRequest.fileSize = r.fileSize;
                                if (r.fileSize == 0) {
                                    HuaweiFileDownloadManager.this.fileComplete();
                                    return;
                                } else {
                                    HuaweiFileDownloadManager.this.getFileInfo();
                                    return;
                                }
                            }
                            HuaweiFileDownloadManager.this.currentFileRequest.fileDownloadCallback.downloadException(new HuaweiFileDownloadFileMismatchException(HuaweiFileDownloadManager.this.currentFileRequest, r.fileType));
                            HuaweiFileDownloadManager.this.reset();
                            return;
                        }
                        HuaweiFileDownloadManager.this.currentFileRequest.fileDownloadCallback.downloadException(new HuaweiFileDownloadFileMismatchException(HuaweiFileDownloadManager.this.currentFileRequest, r.filename));
                        HuaweiFileDownloadManager.this.reset();
                        return;
                    }
                    if (HuaweiFileDownloadManager.this.currentFileRequest.fileType != FileType.GPS) {
                        if (!HuaweiFileDownloadManager.this.arrayContains(r.filenames, HuaweiFileDownloadManager.this.currentFileRequest.filename)) {
                            HuaweiFileDownloadManager.this.currentFileRequest.fileDownloadCallback.downloadException(new HuaweiFileDownloadFileMismatchException(HuaweiFileDownloadManager.this.currentFileRequest, r.filenames));
                            HuaweiFileDownloadManager.this.reset();
                            return;
                        }
                    } else {
                        if (r.filenames.length == 0) {
                            HuaweiFileDownloadManager.this.reset();
                            return;
                        }
                        for (String filename : r.filenames) {
                            if (filename.contains("_gps.bin")) {
                                FileRequest fileRequest = new FileRequest(filename, FileType.GPS, HuaweiFileDownloadManager.this.currentFileRequest.newSync, HuaweiFileDownloadManager.this.currentFileRequest.workoutId, HuaweiFileDownloadManager.this.currentFileRequest.databaseId, HuaweiFileDownloadManager.this.currentFileRequest.fileDownloadCallback);
                                synchronized (HuaweiFileDownloadManager.this.supportProvider) {
                                    HuaweiFileDownloadManager.this.fileRequests.add(0, fileRequest);
                                }
                            }
                        }
                        HuaweiFileDownloadManager.this.currentFileRequest = (FileRequest) HuaweiFileDownloadManager.this.fileRequests.remove(0);
                    }
                    HuaweiFileDownloadManager.this.currentFileRequest.filenames = r.filenames;
                    HuaweiFileDownloadManager.this.getDownloadParameters();
                }

                @Override // id.icapps.savera.service.devices.huawei.requests.Request.RequestCallback
                public void handleException(Request.ResponseParseException e) {
                    HuaweiFileDownloadManager.this.currentFileRequest.fileDownloadCallback.downloadException(new HuaweiFileDownloadRequestException(HuaweiFileDownloadManager.this.currentFileRequest, getClass(), e));
                }
            });
            try {
                getFileDownloadInitRequest.doPerform();
            } catch (IOException e) {
                this.currentFileRequest.fileDownloadCallback.downloadException(new HuaweiFileDownloadSendException(this.currentFileRequest, getFileDownloadInitRequest, e));
                reset();
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void getDownloadParameters() {
        final GetFileParametersRequest getFileParametersRequest = new GetFileParametersRequest(this.supportProvider, this.currentFileRequest.fileType == FileType.SLEEP_STATE || this.currentFileRequest.fileType == FileType.SLEEP_DATA);
        getFileParametersRequest.setFinalizeReq(new Request.RequestCallback() { // from class: id.icapps.savera.service.devices.huawei.HuaweiFileDownloadManager.3
            @Override // id.icapps.savera.service.devices.huawei.requests.Request.RequestCallback
            public void call() {
                HuaweiFileDownloadManager.this.currentFileRequest.maxBlockSize = getFileParametersRequest.getMaxBlockSize();
                HuaweiFileDownloadManager.this.currentFileRequest.timeout = getFileParametersRequest.getTimeout();
                HuaweiFileDownloadManager.this.getFileInfo();
            }

            @Override // id.icapps.savera.service.devices.huawei.requests.Request.RequestCallback
            public void handleException(Request.ResponseParseException e) {
                HuaweiFileDownloadManager.this.currentFileRequest.fileDownloadCallback.downloadException(new HuaweiFileDownloadRequestException(null, getClass(), e));
                HuaweiFileDownloadManager.this.reset();
            }
        });
        try {
            getFileParametersRequest.doPerform();
        } catch (IOException e) {
            this.currentFileRequest.fileDownloadCallback.downloadException(new HuaweiFileDownloadSendException(this.currentFileRequest, getFileParametersRequest, e));
            reset();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void getFileInfo() {
        GetFileInfoRequest getFileInfoRequest = new GetFileInfoRequest(this.supportProvider, this.currentFileRequest);
        getFileInfoRequest.setFinalizeReq(new Request.RequestCallback() { // from class: id.icapps.savera.service.devices.huawei.HuaweiFileDownloadManager.4
            @Override // id.icapps.savera.service.devices.huawei.requests.Request.RequestCallback
            public void call(Request request) {
                GetFileInfoRequest r = (GetFileInfoRequest) request;
                if (!r.newSync) {
                    HuaweiFileDownloadManager.this.currentFileRequest.fileSize = r.fileLength;
                    if (HuaweiFileDownloadManager.this.currentFileRequest.fileSize == 0) {
                        HuaweiFileDownloadManager.this.fileComplete();
                        return;
                    }
                } else {
                    if (HuaweiFileDownloadManager.this.currentFileRequest.fileId != r.fileId) {
                        HuaweiFileDownloadManager.this.currentFileRequest.fileDownloadCallback.downloadException(new HuaweiFileDownloadFileMismatchException(HuaweiFileDownloadManager.this.currentFileRequest, r.fileId, true));
                        HuaweiFileDownloadManager.this.reset();
                        return;
                    }
                    HuaweiFileDownloadManager.this.currentFileRequest.timeout = r.timeout;
                    HuaweiFileDownloadManager.this.currentFileRequest.maxBlockSize = r.maxBlockSize;
                    HuaweiFileDownloadManager.this.currentFileRequest.noEncrypt = r.noEncrypt;
                }
                HuaweiFileDownloadManager.this.downloadNextFileBlock();
            }

            @Override // id.icapps.savera.service.devices.huawei.requests.Request.RequestCallback
            public void handleException(Request.ResponseParseException e) {
                HuaweiFileDownloadManager.this.currentFileRequest.fileDownloadCallback.downloadException(new HuaweiFileDownloadRequestException(null, getClass(), e));
                HuaweiFileDownloadManager.this.reset();
            }
        });
        try {
            getFileInfoRequest.doPerform();
        } catch (IOException e) {
            this.currentFileRequest.fileDownloadCallback.downloadException(new HuaweiFileDownloadSendException(this.currentFileRequest, getFileInfoRequest, e));
            reset();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void downloadNextFileBlock() {
        if (this.currentFileRequest.buffer == null) {
            this.currentFileRequest.buffer = ByteBuffer.allocate(this.currentFileRequest.fileSize);
        }
        this.currentFileRequest.lastPacketNumber = (byte) -1;
        this.currentFileRequest.startOfBlockOffset = this.currentFileRequest.buffer.position();
        this.currentFileRequest.currentBlockSize = Math.min(this.currentFileRequest.fileSize - this.currentFileRequest.buffer.position(), this.currentFileRequest.maxBlockSize);
        this.supportProvider.addInProgressRequest(this.fileDataReceiver);
        this.handler.removeCallbacks(this.timeout);
        this.handler.postDelayed(this.timeout, this.currentFileRequest.timeout * 1000);
        GetFileBlockRequest getFileBlockRequest = new GetFileBlockRequest(this.supportProvider, this.currentFileRequest);
        getFileBlockRequest.setFinalizeReq(new Request.RequestCallback() { // from class: id.icapps.savera.service.devices.huawei.HuaweiFileDownloadManager.5
            @Override // id.icapps.savera.service.devices.huawei.requests.Request.RequestCallback
            public void call() {
                HuaweiFileDownloadManager.this.handler.removeCallbacks(HuaweiFileDownloadManager.this.timeout);
                HuaweiFileDownloadManager.this.handler.postDelayed(HuaweiFileDownloadManager.this.timeout, HuaweiFileDownloadManager.this.currentFileRequest.timeout * 1000);
            }
        });
        try {
            getFileBlockRequest.doPerform();
        } catch (IOException e) {
            this.currentFileRequest.fileDownloadCallback.downloadException(new HuaweiFileDownloadSendException(this.currentFileRequest, getFileBlockRequest, e));
            reset();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleFileData(boolean newSync, byte number, byte[] data) {
        if (!newSync || this.currentFileRequest.fileId == number) {
            if (!newSync) {
                if (this.currentFileRequest.lastPacketNumber == number - 1) {
                    this.currentFileRequest.lastPacketNumber = number;
                } else {
                    this.currentFileRequest.fileDownloadCallback.downloadException(new HuaweiFileDownloadFileMismatchException(this.currentFileRequest, number, false));
                    reset();
                    return;
                }
            }
            this.currentFileRequest.buffer.put(data);
            if (this.currentFileRequest.buffer.position() >= this.currentFileRequest.fileSize) {
                LOG.info("Download complete for file {}", this.currentFileRequest.filename);
                if (this.currentFileRequest.buffer.position() != this.currentFileRequest.fileSize) {
                    C2505GB.toast("Downloaded file is larger than expected", 0, 3);
                    LOG.error("Downloaded file is larger than expected: {}", this.currentFileRequest.filename);
                }
                fileComplete();
                return;
            }
            if (this.currentFileRequest.buffer.position() - this.currentFileRequest.startOfBlockOffset >= this.currentFileRequest.maxBlockSize) {
                downloadNextFileBlock();
                return;
            }
            return;
        }
        this.currentFileRequest.fileDownloadCallback.downloadException(new HuaweiFileDownloadFileMismatchException(this.currentFileRequest, number, true));
        reset();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void fileComplete() {
        this.handler.removeCallbacks(this.timeout);
        GetFileDownloadCompleteRequest getFileDownloadCompleteRequest = new GetFileDownloadCompleteRequest(this.supportProvider, this.currentFileRequest);
        try {
            getFileDownloadCompleteRequest.doPerform();
        } catch (IOException e) {
            this.currentFileRequest.fileDownloadCallback.downloadException(new HuaweiFileDownloadSendException(this.currentFileRequest, getFileDownloadCompleteRequest, e));
            reset();
        }
        this.currentFileRequest.fileDownloadCallback.downloadComplete(this.currentFileRequest);
        if (!this.currentFileRequest.newSync && !this.fileRequests.isEmpty() && !this.fileRequests.get(0).newSync && arrayContains(this.currentFileRequest.filenames, this.fileRequests.get(0).filename)) {
            FileRequest nextRequest = this.fileRequests.remove(0);
            nextRequest.filenames = this.currentFileRequest.filenames;
            nextRequest.maxBlockSize = this.currentFileRequest.maxBlockSize;
            nextRequest.timeout = this.currentFileRequest.timeout;
            this.currentFileRequest = nextRequest;
            getFileInfo();
            return;
        }
        reset();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void reset() {
        this.supportProvider.removeInProgressRequests(this.fileDataReceiver);
        this.currentFileRequest = null;
        synchronized (this.supportProvider) {
            this.isBusy = false;
        }
        startDownload();
    }

    public void dispose() {
        this.handler.removeCallbacks(this.timeout);
    }
}
