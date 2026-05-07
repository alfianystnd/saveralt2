package id.icapps.savera.service.devices.xiaomi;

import android.bluetooth.BluetoothGattCharacteristic;
import id.icapps.savera.service.btle.BLETypeConversions;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.util.C2505GB;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.Queue;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes12.dex */
public class XiaomiCharacteristic {
    public static final byte[] PAYLOAD_ACK = {0, 0, 3, 0};
    private final XiaomiAuthService authService;
    private final BluetoothGattCharacteristic bluetoothGattCharacteristic;
    private final UUID characteristicUUID;
    private boolean isEncrypted;
    private final XiaomiBleSupport mSupport;
    private int maxWriteSizeForCurrentMessage;
    private final Logger LOG = LoggerFactory.getLogger((Class<?>) XiaomiCharacteristic.class);
    public boolean incrementNonce = true;
    private int encryptedIndex = 0;
    private int maxWriteSize = 244;
    private int numChunks = 0;
    private int currentChunk = 0;
    private final ByteArrayOutputStream chunkBuffer = new ByteArrayOutputStream();
    private final Queue<Payload> payloadQueue = new LinkedList();
    private boolean waitingAck = false;
    private boolean sendingChunked = false;
    private Payload currentPayload = null;
    private XiaomiChannelHandler channelHandler = null;

    /* loaded from: classes12.dex */
    public interface SendCallback {
        void onNack();

        void onSend();
    }

    public XiaomiCharacteristic(XiaomiBleSupport support, BluetoothGattCharacteristic bluetoothGattCharacteristic, XiaomiAuthService authService) {
        this.mSupport = support;
        this.bluetoothGattCharacteristic = bluetoothGattCharacteristic;
        this.authService = authService;
        this.isEncrypted = authService != null;
        this.characteristicUUID = bluetoothGattCharacteristic.getUuid();
    }

    public UUID getCharacteristicUUID() {
        return this.characteristicUUID;
    }

    public void setChannelHandler(XiaomiChannelHandler handler) {
        this.channelHandler = handler;
    }

    public void setEncrypted(boolean encrypted) {
        this.isEncrypted = encrypted;
    }

    public void setIncrementNonce(boolean incrementNonce) {
        this.incrementNonce = incrementNonce;
    }

    public void reset() {
        this.numChunks = 0;
        this.currentChunk = 0;
        this.encryptedIndex = 1;
        this.chunkBuffer.reset();
        this.payloadQueue.clear();
        this.waitingAck = false;
        this.sendingChunked = false;
        this.currentPayload = null;
    }

    public void write(String taskName, byte[] value, SendCallback callback) {
        write((TransactionBuilder) null, new Payload(taskName, value, callback));
    }

    public void write(String taskName, byte[] value) {
        write(taskName, value, (SendCallback) null);
    }

    public void write(TransactionBuilder builder, byte[] value, SendCallback callback) {
        write(builder, new Payload(builder.getTaskName(), value, callback));
    }

    public void write(TransactionBuilder builder, byte[] value) {
        write(builder, value, (SendCallback) null);
    }

    private void write(TransactionBuilder builder, Payload payload) {
        this.payloadQueue.add(payload);
        sendNext(builder);
    }

    private void sendChunk(TransactionBuilder builder, int index, int chunkPayloadSize) {
        byte[] payload = this.currentPayload.getBytesToSend();
        int startIndex = index * chunkPayloadSize;
        int endIndex = Math.min((index + 1) * chunkPayloadSize, payload.length);
        this.LOG.debug("Sending chunk {} from {} to {} for {}", Integer.valueOf(index), Integer.valueOf(startIndex), Integer.valueOf(endIndex), this.currentPayload.getTaskName());
        byte[] chunkToSend = new byte[(endIndex + 2) - startIndex];
        BLETypeConversions.writeUint16(chunkToSend, 0, index + 1);
        System.arraycopy(payload, startIndex, chunkToSend, 2, endIndex - startIndex);
        builder.write(this.bluetoothGattCharacteristic, chunkToSend);
    }

    public void onCharacteristicChanged(byte[] bArr) {
        byte[] bArr2;
        ByteBuffer order = ByteBuffer.wrap(bArr).order(ByteOrder.LITTLE_ENDIAN);
        short s = order.getShort();
        if (s != 0) {
            byte[] bArr3 = new byte[order.limit() - order.position()];
            order.get(bArr3);
            try {
                this.chunkBuffer.write(bArr3);
                this.currentChunk++;
                this.LOG.debug("Got chunk {} of {}", Integer.valueOf(this.currentChunk), Integer.valueOf(this.numChunks));
                if (s == this.numChunks) {
                    sendChunkEndAck();
                    if (this.channelHandler == null) {
                        this.LOG.warn("Channel handler for char {} is null!", this.characteristicUUID);
                    } else if (this.isEncrypted) {
                        this.channelHandler.handle(this.authService.decrypt(this.chunkBuffer.toByteArray()));
                    } else {
                        this.channelHandler.handle(this.chunkBuffer.toByteArray());
                    }
                    this.currentChunk = 0;
                    this.chunkBuffer.reset();
                    return;
                }
                return;
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
        byte b = order.get();
        switch (b) {
            case 0:
                byte b2 = order.get();
                byte b3 = this.isEncrypted ? (byte) 1 : (byte) 0;
                if (b2 != b3) {
                    this.LOG.warn("Chunked start request: expected {}, got {}", Byte.valueOf(b3), Byte.valueOf(b2));
                    return;
                }
                this.numChunks = order.getShort();
                this.currentChunk = 0;
                this.chunkBuffer.reset();
                this.LOG.debug("Got chunked start request for {} chunks", Integer.valueOf(this.numChunks));
                sendChunkStartAck();
                return;
            case 1:
                byte b4 = order.get();
                byte[] bArr4 = new byte[order.remaining()];
                if (order.hasRemaining()) {
                    order.get(bArr4);
                    this.LOG.debug("Operation CHUNK_ACK of type {} has additional payload: {}", Byte.valueOf(b4), C2505GB.hexdump(bArr4));
                }
                switch (b4) {
                    case 0:
                        this.LOG.debug("Got chunked ack end");
                        if (this.currentPayload != null && this.currentPayload.getCallback() != null) {
                            this.currentPayload.getCallback().onSend();
                        }
                        this.currentPayload = null;
                        this.sendingChunked = false;
                        sendNext(null);
                        return;
                    case 1:
                        this.LOG.debug("Got chunked ack start");
                        TransactionBuilder createTransactionBuilder = this.mSupport.createTransactionBuilder("send chunks for " + this.currentPayload.getTaskName());
                        byte[] bytesToSend = this.currentPayload.getBytesToSend();
                        int i = this.maxWriteSizeForCurrentMessage - 2;
                        for (int i2 = 0; i2 * i < bytesToSend.length; i2++) {
                            sendChunk(createTransactionBuilder, i2, i);
                        }
                        createTransactionBuilder.queue(this.mSupport.getQueue());
                        return;
                    case 2:
                        this.LOG.warn("Got chunked nack for {}", this.currentPayload.getTaskName());
                        if (this.currentPayload != null && this.currentPayload.getCallback() != null) {
                            this.currentPayload.getCallback().onNack();
                        }
                        this.currentPayload = null;
                        this.sendingChunked = false;
                        sendNext(null);
                        return;
                    case 5:
                        short[] sArr = new short[bArr4.length / 2];
                        if (bArr4.length > 0) {
                            ByteBuffer order2 = ByteBuffer.wrap(bArr4).order(ByteOrder.LITTLE_ENDIAN);
                            for (int i3 = 0; i3 < bArr4.length / 2; i3++) {
                                sArr[i3] = order2.getShort();
                            }
                            this.LOG.info("Got chunk request, requested chunks: {}", Arrays.toString(sArr));
                            TransactionBuilder createTransactionBuilder2 = this.mSupport.createTransactionBuilder("resend chunks for " + this.currentPayload.getTaskName());
                            for (short s2 : sArr) {
                                sendChunk(createTransactionBuilder2, s2 - 1, this.maxWriteSizeForCurrentMessage - 2);
                            }
                            break;
                        } else {
                            this.LOG.warn("Got chunk request, no chunk indices requested");
                            if (this.maxWriteSize != this.maxWriteSizeForCurrentMessage) {
                                this.LOG.info("MTU changed while sending message, prepending message to queue and resending");
                                ((LinkedList) this.payloadQueue).addFirst(this.currentPayload);
                                this.currentPayload = null;
                                this.sendingChunked = false;
                                sendNext(null);
                                return;
                            }
                        }
                        break;
                }
                this.LOG.warn("Unknown chunked ack subtype {} for {}", Byte.valueOf(b4), this.currentPayload.getTaskName());
                return;
            case 2:
                sendAck();
                if (order.get() == 1) {
                    byte[] bArr5 = new byte[order.limit() - order.position()];
                    order.get(bArr5);
                    bArr2 = this.authService.decrypt(bArr5);
                } else {
                    bArr2 = new byte[order.limit() - order.position()];
                    order.get(bArr2);
                }
                if (this.channelHandler == null) {
                    this.LOG.warn("Channel handler for char {} is null!", this.characteristicUUID);
                    return;
                } else {
                    this.channelHandler.handle(bArr2);
                    return;
                }
            case 3:
                byte b5 = order.get();
                if (b5 == 0) {
                    this.LOG.debug("Got ack for {}", this.currentPayload.getTaskName());
                    if (this.currentPayload != null && this.currentPayload.getCallback() != null) {
                        this.currentPayload.getCallback().onSend();
                    }
                } else {
                    this.LOG.warn("Got single cmd NACK ({}) for {}", Byte.valueOf(b5), this.currentPayload.getTaskName());
                    if (this.currentPayload != null && this.currentPayload.getCallback() != null) {
                        this.currentPayload.getCallback().onNack();
                    }
                }
                this.currentPayload = null;
                this.waitingAck = false;
                sendNext(null);
                return;
            default:
                this.LOG.warn("Unhandled command type {}", Byte.valueOf(b));
                return;
        }
    }

    private void sendNext(TransactionBuilder b) {
        if (this.waitingAck || this.sendingChunked) {
            this.LOG.debug("Already sending something");
            return;
        }
        this.currentPayload = this.payloadQueue.poll();
        if (this.currentPayload == null) {
            this.LOG.debug("Nothing to send");
            return;
        }
        this.LOG.debug("Will send {}", C2505GB.hexdump(this.currentPayload.getBytesToSend()));
        boolean encrypt = this.isEncrypted && this.authService.isEncryptionInitialized();
        if (encrypt) {
            this.currentPayload.setBytesToSend(this.authService.encrypt(this.currentPayload.getBytesToSend(), this.incrementNonce ? this.encryptedIndex : 0));
        }
        this.maxWriteSizeForCurrentMessage = this.maxWriteSize;
        if (shouldWriteChunked(this.currentPayload.getBytesToSend())) {
            if (encrypt && this.incrementNonce) {
                Payload payload = this.currentPayload;
                ByteBuffer order = ByteBuffer.allocate(this.currentPayload.getBytesToSend().length + 2).order(ByteOrder.LITTLE_ENDIAN);
                int i = this.encryptedIndex;
                this.encryptedIndex = i + 1;
                payload.setBytesToSend(order.putShort((short) i).put(this.currentPayload.getBytesToSend()).array());
            }
            this.LOG.debug("Sending {} - chunked", this.currentPayload.getTaskName());
            this.sendingChunked = true;
            ByteBuffer buf = ByteBuffer.allocate(6).order(ByteOrder.LITTLE_ENDIAN);
            buf.putShort((short) 0);
            buf.put((byte) 0);
            buf.put((byte) (encrypt ? 1 : 0));
            buf.putShort((short) Math.ceil(this.currentPayload.getBytesToSend().length / (this.maxWriteSizeForCurrentMessage - 2)));
            TransactionBuilder builder = b == null ? this.mSupport.createTransactionBuilder("send chunked start for " + this.currentPayload.getTaskName()) : b;
            builder.write(this.bluetoothGattCharacteristic, buf.array());
            if (b == null) {
                builder.queue(this.mSupport.getQueue());
                return;
            }
            return;
        }
        this.LOG.debug("Sending {} - single", this.currentPayload.getTaskName());
        int commandLength = (encrypt ? 6 : 4) + this.currentPayload.getBytesToSend().length;
        ByteBuffer buf2 = ByteBuffer.allocate(commandLength).order(ByteOrder.LITTLE_ENDIAN);
        buf2.putShort((short) 0);
        buf2.put((byte) 2);
        buf2.put((byte) (encrypt ? 1 : 2));
        if (encrypt) {
            if (this.incrementNonce) {
                int i2 = this.encryptedIndex;
                this.encryptedIndex = i2 + 1;
                buf2.putShort((short) i2);
            } else {
                buf2.putShort((short) 0);
            }
        }
        buf2.put(this.currentPayload.getBytesToSend());
        this.waitingAck = true;
        TransactionBuilder builder2 = b == null ? this.mSupport.createTransactionBuilder("send single command for " + this.currentPayload.getTaskName()) : b;
        builder2.write(this.bluetoothGattCharacteristic, buf2.array());
        if (b == null) {
            builder2.queue(this.mSupport.getQueue());
        }
    }

    private boolean shouldWriteChunked(byte[] payload) {
        return !this.isEncrypted || payload.length + 6 > this.maxWriteSizeForCurrentMessage;
    }

    private void sendAck() {
        TransactionBuilder builder = this.mSupport.createTransactionBuilder("send ack");
        builder.write(this.bluetoothGattCharacteristic, PAYLOAD_ACK);
        builder.queue(this.mSupport.getQueue());
    }

    private void sendChunkStartAck() {
        TransactionBuilder builder = this.mSupport.createTransactionBuilder("send chunked start ack");
        builder.write(this.bluetoothGattCharacteristic, new byte[]{0, 0, 1, 1});
        builder.queue(this.mSupport.getQueue());
    }

    private void sendChunkEndAck() {
        TransactionBuilder builder = this.mSupport.createTransactionBuilder("send chunked end ack");
        builder.write(this.bluetoothGattCharacteristic, new byte[]{0, 0, 1, 0});
        builder.queue(this.mSupport.getQueue());
    }

    public void setMtu(int newMtu) {
        this.maxWriteSize = newMtu - 3;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes12.dex */
    public static class Payload {
        private final byte[] bytes;
        private byte[] bytesToSend;
        private final SendCallback callback;
        private final String taskName;

        public Payload(String taskName, byte[] bytes, SendCallback callback) {
            this.taskName = taskName;
            this.bytes = bytes;
            this.callback = callback;
        }

        public Payload(String taskName, byte[] bytes) {
            this(taskName, bytes, null);
        }

        public String getTaskName() {
            return this.taskName;
        }

        public void setBytesToSend(byte[] bytesToSend) {
            this.bytesToSend = bytesToSend;
        }

        public byte[] getBytesToSend() {
            return this.bytesToSend != null ? this.bytesToSend : this.bytes;
        }

        public SendCallback getCallback() {
            return this.callback;
        }
    }
}
