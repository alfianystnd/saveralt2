package id.icapps.savera.service.devices.xiaomi;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothSocket;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import id.icapps.savera.deviceevents.GBDeviceEventUpdateDeviceInfo;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.proto.xiaomi.XiaomiProto;
import id.icapps.savera.service.btbr.AbstractBTBRDeviceSupport;
import id.icapps.savera.service.btbr.TransactionBuilder;
import id.icapps.savera.service.btbr.actions.PlainAction;
import id.icapps.savera.service.btbr.actions.SetDeviceStateAction;
import id.icapps.savera.service.btbr.actions.SetProgressAction;
import id.icapps.savera.service.devices.xiaomi.AbstractXiaomiSppProtocol;
import id.icapps.savera.service.devices.xiaomi.XiaomiChannelHandler;
import id.icapps.savera.service.devices.xiaomi.XiaomiCharacteristic;
import id.icapps.savera.service.devices.xiaomi.activity.XiaomiActivityFileFetcher;
import id.icapps.savera.util.C2505GB;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import no.nordicsemi.android.dfu.DfuServiceInitiator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import p010j$.util.Objects;

/* loaded from: classes12.dex */
public class XiaomiSppSupport extends XiaomiConnectionSupport {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) XiaomiSppSupport.class);
    private final XiaomiSupport mXiaomiSupport;
    AbstractBTBRDeviceSupport commsSupport = new AbstractBTBRDeviceSupport(LOG) { // from class: id.icapps.savera.service.devices.xiaomi.XiaomiSppSupport.1
        @Override // id.icapps.savera.service.DeviceSupport
        public boolean useAutoConnect() {
            return XiaomiSppSupport.this.mXiaomiSupport.useAutoConnect();
        }

        @Override // id.icapps.savera.service.btbr.SocketCallback
        public void onSocketRead(byte[] data) {
            XiaomiSppSupport.this.onSocketRead(data);
        }

        @Override // id.icapps.savera.service.btbr.AbstractBTBRDeviceSupport
        protected TransactionBuilder initializeDevice(TransactionBuilder builder) {
            String str;
            if (getDevice().getFirmwareVersion() == null) {
                GBDevice device = getDevice();
                if (XiaomiSppSupport.this.mXiaomiSupport.getCachedFirmwareVersion() != null) {
                    str = XiaomiSppSupport.this.mXiaomiSupport.getCachedFirmwareVersion();
                } else {
                    str = "N/A";
                }
                device.setFirmwareVersion(str);
            }
            builder.add(new SetDeviceStateAction(getDevice(), GBDevice.State.INITIALIZING, getContext()));
            builder.add(new SetDeviceStateAction(getDevice(), GBDevice.State.AUTHENTICATING, getContext()));
            builder.write(XiaomiSppPacketV1.newBuilder().channel(XiaomiChannelHandler.Channel.Version).needsResponse(true).opCode(0).dataType(0).frameSerial(0).build().encode(null, null));
            builder.add(new PlainAction() { // from class: id.icapps.savera.service.devices.xiaomi.XiaomiSppSupport.1.1
                @Override // id.icapps.savera.service.btbr.BtBRAction
                public boolean run(BluetoothSocket socket) {
                    XiaomiSppSupport.this.mVersionResponseTimeoutHandler.postDelayed(new VersionTimeoutRunnable(), DfuServiceInitiator.DEFAULT_SCAN_TIMEOUT);
                    return true;
                }
            });
            return builder;
        }

        @Override // id.icapps.savera.service.btbr.AbstractBTBRDeviceSupport
        protected UUID getSupportedService() {
            return XiaomiUuids.UUID_SERVICE_SERIAL_PORT_PROFILE;
        }

        @Override // id.icapps.savera.service.btbr.AbstractBTBRDeviceSupport, id.icapps.savera.service.DeviceSupport
        public void dispose() {
            XiaomiSppSupport.this.mXiaomiSupport.onDisconnect();
            super.dispose();
        }
    };
    ByteArrayOutputStream buffer = new ByteArrayOutputStream();
    private final Map<XiaomiChannelHandler.Channel, XiaomiChannelHandler> mChannelHandlers = new HashMap();
    private final Handler mVersionResponseTimeoutHandler = new Handler(Looper.getMainLooper());
    private AbstractXiaomiSppProtocol mProtocol = new XiaomiSppProtocolV1(this);

    public XiaomiSppSupport(XiaomiSupport xiaomiSupport) {
        this.mXiaomiSupport = xiaomiSupport;
        this.mChannelHandlers.put(XiaomiChannelHandler.Channel.Version, new XiaomiChannelHandler() { // from class: id.icapps.savera.service.devices.xiaomi.XiaomiSppSupport$$ExternalSyntheticLambda0
            @Override // id.icapps.savera.service.devices.xiaomi.XiaomiChannelHandler
            public final void handle(byte[] bArr) {
                XiaomiSppSupport.this.handleVersionPacket(bArr);
            }
        });
        Map<XiaomiChannelHandler.Channel, XiaomiChannelHandler> map = this.mChannelHandlers;
        XiaomiChannelHandler.Channel channel = XiaomiChannelHandler.Channel.ProtobufCommand;
        XiaomiSupport xiaomiSupport2 = this.mXiaomiSupport;
        Objects.requireNonNull(xiaomiSupport2);
        map.put(channel, new XiaomiBleSupport$1$$ExternalSyntheticLambda0(xiaomiSupport2));
        Map<XiaomiChannelHandler.Channel, XiaomiChannelHandler> map2 = this.mChannelHandlers;
        XiaomiChannelHandler.Channel channel2 = XiaomiChannelHandler.Channel.Activity;
        XiaomiActivityFileFetcher activityFetcher = this.mXiaomiSupport.getHealthService().getActivityFetcher();
        Objects.requireNonNull(activityFetcher);
        map2.put(channel2, new XiaomiBleSupport$1$$ExternalSyntheticLambda1(activityFetcher));
    }

    @Override // id.icapps.savera.service.devices.xiaomi.XiaomiConnectionSupport
    public void setContext(GBDevice device, BluetoothAdapter adapter, Context context) {
        this.commsSupport.setContext(device, adapter, context);
    }

    @Override // id.icapps.savera.service.devices.xiaomi.XiaomiConnectionSupport
    public boolean connect() {
        return this.commsSupport.connect();
    }

    @Override // id.icapps.savera.service.devices.xiaomi.XiaomiConnectionSupport
    public void dispose() {
        this.commsSupport.dispose();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public XiaomiAuthService getAuthService() {
        return this.mXiaomiSupport.getAuthService();
    }

    @Override // id.icapps.savera.service.devices.xiaomi.XiaomiConnectionSupport
    public void onUploadProgress(int textRsrc, int progressPercent, boolean ongoing) {
        try {
            TransactionBuilder builder = this.commsSupport.createTransactionBuilder("send data upload progress");
            builder.add(new SetProgressAction(this.commsSupport.getContext().getString(textRsrc), ongoing, progressPercent, this.commsSupport.getContext()));
            builder.queue(this.commsSupport.getQueue());
        } catch (Exception e) {
            LOG.error("Failed to update progress notification", (Throwable) e);
        }
    }

    @Override // id.icapps.savera.service.devices.xiaomi.XiaomiConnectionSupport
    public void runOnQueue(String taskName, final Runnable runnable) {
        if (this.commsSupport == null) {
            LOG.error("commsSupport is null, unable to queue task");
            return;
        }
        TransactionBuilder b = this.commsSupport.createTransactionBuilder("run task " + taskName + " on queue");
        b.add(new PlainAction() { // from class: id.icapps.savera.service.devices.xiaomi.XiaomiSppSupport.2
            @Override // id.icapps.savera.service.btbr.BtBRAction
            public boolean run(BluetoothSocket socket) {
                runnable.run();
                return true;
            }
        });
        b.queue(this.commsSupport.getQueue());
    }

    private void skipBuffer(int newStart) {
        byte[] bufferState = this.buffer.toByteArray();
        this.buffer.reset();
        if (newStart < 0) {
            newStart = bufferState.length;
        }
        if (newStart >= bufferState.length) {
            return;
        }
        this.buffer.write(bufferState, newStart, bufferState.length - newStart);
    }

    private void processBuffer() {
        int skipBytes;
        boolean shouldProcess = true;
        while (shouldProcess) {
            byte[] bufferState = this.buffer.toByteArray();
            AbstractXiaomiSppProtocol.ParseResult parseResult = this.mProtocol.processPacket(bufferState);
            LOG.debug("processBuffer(): protocol.processPacket() returned status {}", parseResult.status);
            switch (parseResult.status) {
                case Incomplete:
                    skipBytes = 0;
                    shouldProcess = false;
                    break;
                case Complete:
                    skipBytes = parseResult.packetSize;
                    break;
                case Invalid:
                    skipBytes = this.mProtocol.findNextPacketOffset(bufferState);
                    if (skipBytes < 0) {
                        skipBytes = bufferState.length;
                        break;
                    }
                    break;
                default:
                    throw new IllegalStateException(String.format("Unhandled parse state %s", parseResult.status));
            }
            if (skipBytes > 0) {
                LOG.debug("processBuffer(): skipping {} bytes for state {}", Integer.valueOf(skipBytes), parseResult.status);
                skipBuffer(skipBytes);
            }
        }
    }

    public void onSocketRead(byte[] data) {
        try {
            this.buffer.write(data);
        } catch (IOException ex) {
            LOG.error("Exception while writing buffer: ", (Throwable) ex);
        }
        processBuffer();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void onPacketReceived(XiaomiChannelHandler.Channel channel, byte[] payload) {
        XiaomiChannelHandler handler = this.mChannelHandlers.get(channel);
        if (handler != null) {
            handler.handle(payload);
        } else {
            LOG.warn("Unhandled SppPacket on channel {}", channel);
        }
    }

    @Override // id.icapps.savera.service.devices.xiaomi.XiaomiConnectionSupport
    public void sendCommand(String taskName, XiaomiProto.Command command) {
        try {
            TransactionBuilder builder = this.commsSupport.createTransactionBuilder("send " + taskName);
            sendCommand(builder, command);
            builder.queue(this.commsSupport.getQueue());
        } catch (Exception ex) {
            LOG.error("Caught unexpected exception while sending command, device may not have been informed!", (Throwable) ex);
        }
    }

    public void sendCommand(TransactionBuilder builder, XiaomiProto.Command command) {
        LOG.debug("sendCommand(): encoded command for task '{}': {}", builder.getTransaction().getTaskName(), C2505GB.hexdump(command.toByteArray()));
        if (command.getType() == 1) {
            builder.write(this.mProtocol.encodePacket(XiaomiChannelHandler.Channel.Authentication, command.toByteArray()));
        } else {
            builder.write(this.mProtocol.encodePacket(XiaomiChannelHandler.Channel.ProtobufCommand, command.toByteArray()));
        }
    }

    @Override // id.icapps.savera.service.devices.xiaomi.XiaomiConnectionSupport
    public void sendDataChunk(String taskName, byte[] chunk, XiaomiCharacteristic.SendCallback callback) {
        LOG.debug("sendDataChunk(): encoded data chunk for task '{}': {}", taskName, C2505GB.hexdump(chunk));
        this.commsSupport.createTransactionBuilder("send " + taskName).write(this.mProtocol.encodePacket(XiaomiChannelHandler.Channel.Data, chunk)).queue(this.commsSupport.getQueue());
        if (callback != null) {
            callback.onSend();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleVersionPacket(byte[] payloadBytes) {
        this.mVersionResponseTimeoutHandler.removeCallbacksAndMessages(null);
        if (payloadBytes != null && payloadBytes.length > 0) {
            LOG.debug("Received SPP protocol version: {}", C2505GB.hexdump(payloadBytes));
            GBDeviceEventUpdateDeviceInfo event = new GBDeviceEventUpdateDeviceInfo("SPP_PROTOCOL: ", C2505GB.hexdump(payloadBytes));
            this.mXiaomiSupport.evaluateGBDeviceEvent(event);
            if (payloadBytes[0] >= 2) {
                LOG.info("handleVersionPacket(): detected protocol version higher than 2, switching protocol");
                this.mProtocol = new XiaomiSppProtocolV2(this);
            }
        }
        if (this.mProtocol.initializeSession()) {
            this.mXiaomiSupport.getAuthService().startEncryptedHandshake();
        }
    }

    /* loaded from: classes12.dex */
    class VersionTimeoutRunnable implements Runnable {
        VersionTimeoutRunnable() {
        }

        @Override // java.lang.Runnable
        public void run() {
            XiaomiSppSupport.LOG.warn("SPP protocol version request timed out");
            XiaomiSppSupport.this.handleVersionPacket(new byte[0]);
        }
    }
}
