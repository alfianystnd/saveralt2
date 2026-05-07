package id.icapps.savera.service.devices.id115;

import id.icapps.savera.devices.id115.ID115Constants;
import id.icapps.savera.model.CallSpec;
import id.icapps.savera.model.NotificationSpec;
import id.icapps.savera.model.NotificationType;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.util.C2505GB;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes5.dex */
public class SendNotificationOperation extends AbstractID115Operation {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) SendNotificationOperation.class);
    byte[] currentNotificationBuffer;
    int currentNotificationIndex;
    int currentNotificationSize;
    byte currentNotificationType;

    /* JADX INFO: Access modifiers changed from: package-private */
    public SendNotificationOperation(ID115Support support, NotificationSpec notificationSpec) {
        super(support);
        String phone = notificationSpec.phoneNumber != null ? notificationSpec.phoneNumber : "";
        String title = "";
        if (notificationSpec.sender != null) {
            title = notificationSpec.sender;
        } else if (notificationSpec.title != null) {
            title = notificationSpec.title;
        } else if (notificationSpec.subject != null) {
            title = notificationSpec.subject;
        }
        String text = notificationSpec.body != null ? notificationSpec.body : "";
        this.currentNotificationBuffer = encodeMessageNotification(notificationSpec.type, title, phone, text);
        this.currentNotificationSize = (this.currentNotificationBuffer.length + 15) / 16;
        this.currentNotificationType = (byte) 3;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public SendNotificationOperation(ID115Support support, CallSpec callSpec) {
        super(support);
        String number = callSpec.number != null ? callSpec.number : "";
        String name = callSpec.name != null ? callSpec.name : "";
        this.currentNotificationBuffer = encodeCallNotification(name, number);
        this.currentNotificationSize = (this.currentNotificationBuffer.length + 15) / 16;
        this.currentNotificationType = (byte) 1;
    }

    @Override // id.icapps.savera.service.devices.id115.AbstractID115Operation
    boolean isHealthOperation() {
        return false;
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEOperation
    protected void doPerform() throws IOException {
        sendNotificationChunk(1);
    }

    void sendNotificationChunk(int chunkIndex) throws IOException {
        this.currentNotificationIndex = chunkIndex;
        int offset = (chunkIndex - 1) * 16;
        int tailSize = this.currentNotificationBuffer.length - offset;
        int chunkSize = tailSize > 16 ? 16 : tailSize;
        byte[] raw = new byte[16];
        System.arraycopy(this.currentNotificationBuffer, offset, raw, 0, chunkSize);
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        outputStream.write(5);
        outputStream.write(this.currentNotificationType);
        outputStream.write((byte) this.currentNotificationSize);
        outputStream.write((byte) this.currentNotificationIndex);
        outputStream.write(raw);
        byte[] cmd = outputStream.toByteArray();
        TransactionBuilder builder = performInitialized("send notification chunk");
        builder.write(this.controlCharacteristic, cmd);
        builder.queue(getQueue());
    }

    @Override // id.icapps.savera.service.devices.id115.AbstractID115Operation
    void handleResponse(byte[] data) {
        if (!isOperationRunning()) {
            LOG.error("ignoring notification because operation is not running. Data length: " + data.length);
            getSupport().logMessageContent(data);
            return;
        }
        if (data.length < 2) {
            LOG.warn("short GATT response");
            return;
        }
        if (data[0] == 5) {
            if (data.length < 4) {
                LOG.warn("short GATT response for NOTIFY");
                return;
            }
            if (data[1] == this.currentNotificationType && data[3] == this.currentNotificationIndex) {
                if (this.currentNotificationIndex != this.currentNotificationSize) {
                    try {
                        sendNotificationChunk(this.currentNotificationIndex + 1);
                        return;
                    } catch (IOException ex) {
                        C2505GB.toast(getContext(), "Error sending ID115 notification, you may need to connect and disconnect", 1, 3, ex);
                        return;
                    }
                }
                LOG.info("Notification transfer has finished.");
                operationFinished();
            }
        }
    }

    byte[] encodeCallNotification(String name, String phone) {
        if (name.length() > 20) {
            name = name.substring(0, 20);
        }
        if (phone.length() > 20) {
            phone = phone.substring(0, 20);
        }
        byte[] name_bytes = name.getBytes(StandardCharsets.UTF_8);
        byte[] phone_bytes = phone.getBytes(StandardCharsets.UTF_8);
        try {
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            outputStream.write((byte) phone_bytes.length);
            outputStream.write((byte) name_bytes.length);
            outputStream.write(phone_bytes);
            outputStream.write(name_bytes);
            return outputStream.toByteArray();
        } catch (IOException e) {
            return null;
        }
    }

    byte[] encodeMessageNotification(NotificationType type, String title, String phone, String text) {
        if (title.length() > 20) {
            title = title.substring(0, 20);
        }
        if (phone.length() > 20) {
            phone = phone.substring(0, 20);
        }
        if (text.length() > 20) {
            text = text.substring(0, 20);
        }
        byte[] title_bytes = title.getBytes(StandardCharsets.UTF_8);
        byte[] phone_bytes = phone.getBytes(StandardCharsets.UTF_8);
        byte[] text_bytes = text.getBytes(StandardCharsets.UTF_8);
        byte nativeType = ID115Constants.getNotificationType(type);
        try {
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            outputStream.write(nativeType);
            outputStream.write((byte) text_bytes.length);
            outputStream.write((byte) phone_bytes.length);
            outputStream.write((byte) title_bytes.length);
            outputStream.write(phone_bytes);
            outputStream.write(title_bytes);
            outputStream.write(text_bytes);
            return outputStream.toByteArray();
        } catch (IOException e) {
            return null;
        }
    }
}
