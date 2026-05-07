package id.icapps.savera.service.devices.huawei.requests;

import android.bluetooth.BluetoothGattCharacteristic;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import id.icapps.savera.devices.huawei.HuaweiConstants;
import id.icapps.savera.devices.huawei.HuaweiCrypto;
import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.service.btbr.Transaction;
import id.icapps.savera.service.btbr.TransactionBuilder;
import id.icapps.savera.service.devices.huawei.HuaweiSupportProvider;
import id.icapps.savera.service.devices.miband.operations.OperationStatus;
import id.icapps.savera.util.GB;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes10.dex */
public class Request {
    static final /* synthetic */ boolean $assertionsDisabled = false;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) Request.class);
    private TransactionBuilder builderBr;
    private id.icapps.savera.service.btle.TransactionBuilder builderLe;
    protected byte commandId;
    private final Handler handler;
    protected boolean isSelfQueue;
    protected HuaweiPacket.ParamsProvider paramsProvider;
    protected byte serviceId;
    protected HuaweiSupportProvider supportProvider;
    private final Runnable timeoutRunner;
    protected OperationStatus operationStatus = OperationStatus.INITIAL;
    protected HuaweiPacket receivedPacket = null;
    protected Request nextRequest = null;
    protected RequestCallback finalizeReq = null;
    protected boolean stopChain = false;
    protected HuaweiCrypto huaweiCrypto = null;
    protected boolean addToResponse = true;
    private Integer timeout = null;

    /* loaded from: classes10.dex */
    public static class RequestCreationException extends Exception {
        public RequestCreationException(String message) {
            super(message);
        }

        public RequestCreationException(HuaweiPacket.CryptoException e) {
            super(e);
        }

        public RequestCreationException(String message, Exception e) {
            super(message, e);
        }
    }

    /* loaded from: classes10.dex */
    public static class ResponseParseException extends Exception {
        public ResponseParseException(String message) {
            super(message);
        }

        public ResponseParseException(Exception e) {
            super(e);
        }

        public ResponseParseException(String message, Exception e) {
            super(message, e);
        }
    }

    /* loaded from: classes10.dex */
    public static class ResponseTypeMismatchException extends ResponseParseException {
        public ResponseTypeMismatchException(HuaweiPacket a, Class<?> b) {
            super("Response type mismatch, packet is of type " + a.getClass() + " but expected " + b);
        }

        public ResponseTypeMismatchException(HuaweiPacket a, Class<?> b, Class<?> c) {
            super("Response type mismatch, packet is of type " + a.getClass() + " but expected " + b + " or " + c);
        }
    }

    /* loaded from: classes10.dex */
    public static class WorkoutParseException extends ResponseParseException {
        public WorkoutParseException(String message) {
            super(message);
        }
    }

    /* loaded from: classes10.dex */
    public static class RequestCallback {
        protected HuaweiSupportProvider support;

        public RequestCallback() {
            this.support = null;
        }

        public RequestCallback(HuaweiSupportProvider supportProvider) {
            this.support = null;
            this.support = supportProvider;
        }

        public void call() {
        }

        public void call(Request request) {
            call();
        }

        public void handleException(ResponseParseException e) {
            Request.LOG.error("Callback request exception", (Throwable) e);
        }

        public void timeout(Request request) {
            request.handleNext();
        }
    }

    private Runnable getTimeoutRunnable() {
        return new Runnable() { // from class: id.icapps.savera.service.devices.huawei.requests.Request$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                Request.this.m701x1cc926e5();
            }
        };
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$getTimeoutRunnable$0$id-icapps-savera-service-devices-huawei-requests-Request, reason: not valid java name */
    public /* synthetic */ void m701x1cc926e5() {
        LOG.debug("Timeout on Service {} command {}", Integer.toHexString(this.serviceId & 255), Integer.toHexString(this.commandId & 255));
        if (this.finalizeReq != null) {
            this.finalizeReq.timeout(this);
        } else {
            handleNext();
        }
    }

    public Request(HuaweiSupportProvider supportProvider, TransactionBuilder builder) {
        this.isSelfQueue = false;
        this.supportProvider = supportProvider;
        this.paramsProvider = supportProvider.getParamsProvider();
        if (supportProvider.isBLE()) {
            throw new AssertionError();
        }
        this.builderBr = builder;
        this.isSelfQueue = true;
        this.handler = new Handler(Looper.getMainLooper());
        this.timeoutRunner = getTimeoutRunnable();
    }

    public Request(HuaweiSupportProvider supportProvider, id.icapps.savera.service.btle.TransactionBuilder builder) {
        this.isSelfQueue = false;
        this.supportProvider = supportProvider;
        this.paramsProvider = supportProvider.getParamsProvider();
        if (!supportProvider.isBLE()) {
            throw new AssertionError();
        }
        this.builderLe = builder;
        this.isSelfQueue = true;
        this.handler = new Handler(Looper.getMainLooper());
        this.timeoutRunner = getTimeoutRunnable();
    }

    public Request(HuaweiSupportProvider supportProvider) {
        this.isSelfQueue = false;
        this.supportProvider = supportProvider;
        this.paramsProvider = supportProvider.getParamsProvider();
        if (!supportProvider.isBLE()) {
            this.builderBr = supportProvider.createBrTransactionBuilder(getName());
        } else {
            this.builderLe = supportProvider.createLeTransactionBuilder(getName());
        }
        this.isSelfQueue = true;
        this.handler = new Handler(Looper.getMainLooper());
        this.timeoutRunner = getTimeoutRunnable();
    }

    protected boolean requestSupported() {
        return true;
    }

    public void doPerform() throws IOException {
        if (!requestSupported()) {
            handleNext();
            return;
        }
        if (this.addToResponse) {
            this.supportProvider.addInProgressRequest(this);
        }
        try {
            for (byte[] request : createRequest()) {
                int mtu = this.paramsProvider.getMtu();
                if (request.length >= mtu) {
                    ByteBuffer buffer = ByteBuffer.wrap(request);
                    while (buffer.hasRemaining()) {
                        int delta = Math.min(mtu, buffer.remaining());
                        byte[] data = new byte[delta];
                        buffer.get(data, 0, delta);
                        builderWrite(data);
                    }
                } else {
                    builderWrite(request);
                }
            }
            builderWait(this.paramsProvider.getInterval());
            if (this.isSelfQueue) {
                performConnected();
            }
        } catch (RequestCreationException e) {
            throw new IOException("Request could not be created", e);
        }
    }

    protected List<byte[]> createRequest() throws RequestCreationException {
        return null;
    }

    protected void processResponse() throws ResponseParseException {
    }

    public void handleResponse() {
        this.handler.removeCallbacks(this.timeoutRunner);
        try {
            this.receivedPacket.parseTlv();
            try {
                processResponse();
                handleNext();
            } catch (ResponseParseException e) {
                if (this.finalizeReq != null) {
                    this.finalizeReq.handleException(e);
                }
            }
        } catch (HuaweiPacket.ParseException e2) {
            LOG.error("Parse TLV exception", (Throwable) e2);
            if (this.finalizeReq != null) {
                this.finalizeReq.handleException(new ResponseParseException("Parse TLV exception", e2));
            }
        }
    }

    public void handleNext() {
        if (this.nextRequest != null && !this.stopChain) {
            try {
                this.nextRequest.doPerform();
            } catch (IOException e) {
                GB.toast(this.supportProvider.getContext(), "nextRequest failed", 0, 3, e);
                LOG.error("Next request failed", (Throwable) e);
                if (this.finalizeReq != null) {
                    this.finalizeReq.handleException(new ResponseParseException("Next request failed", e));
                    return;
                }
                return;
            }
        }
        if (this.nextRequest == null || this.stopChain) {
            this.operationStatus = OperationStatus.FINISHED;
            if (this.finalizeReq != null) {
                this.finalizeReq.call(this);
            }
        }
        this.nextRequest = null;
    }

    public void setSelfQueue() {
        this.isSelfQueue = true;
    }

    public Request nextRequest(Request req) {
        if (req != null) {
            this.nextRequest = req;
            this.nextRequest.setSelfQueue();
        }
        return this;
    }

    public void stopChain(Request req) {
        req.stopChain();
        Request next = req.nextRequest;
        if (next != null) {
            next.stopChain(next);
            this.supportProvider.removeInProgressRequests(next);
        }
    }

    public void stopChain() {
        this.stopChain = true;
    }

    public boolean handleResponse(HuaweiPacket response) {
        if (response.serviceId == this.serviceId && response.commandId == this.commandId) {
            this.receivedPacket = response;
            return true;
        }
        return false;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public Context getContext() {
        return this.supportProvider.getContext();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public GBDevice getDevice() {
        return this.supportProvider.getDevice();
    }

    public String getName() {
        Class<?> thisClass = getClass();
        while (thisClass.isAnonymousClass()) {
            thisClass = thisClass.getSuperclass();
        }
        return thisClass.getSimpleName();
    }

    public void setFinalizeReq(RequestCallback finalizeReq) {
        this.finalizeReq = finalizeReq;
    }

    private void builderWrite(byte[] data) {
        if (!this.supportProvider.isBLE()) {
            this.builderBr.write(data);
        } else {
            BluetoothGattCharacteristic characteristic = this.supportProvider.getLeCharacteristic(HuaweiConstants.UUID_CHARACTERISTIC_HUAWEI_WRITE);
            this.builderLe.write(characteristic, data);
        }
    }

    private void builderWait(int millis) {
        if (!this.supportProvider.isBLE()) {
            this.builderBr.wait(millis);
        } else {
            this.builderLe.wait(millis);
        }
    }

    private void performConnected() throws IOException {
        LOG.debug("Perform connected");
        if (this.timeout != null) {
            this.handler.postDelayed(this.timeoutRunner, this.timeout.intValue());
        }
        if (!this.supportProvider.isBLE()) {
            Transaction transaction = this.builderBr.getTransaction();
            this.supportProvider.performConnected(transaction);
        } else {
            id.icapps.savera.service.btle.Transaction transaction2 = this.builderLe.getTransaction();
            this.supportProvider.performConnected(transaction2);
        }
    }

    public boolean autoRemoveFromResponseHandler() {
        return true;
    }

    public void setupTimeoutUntilNext(int timeout) {
        this.timeout = Integer.valueOf(timeout);
    }

    protected void finalize() throws Throwable {
        this.handler.removeCallbacks(this.timeoutRunner);
        super.finalize();
    }
}
