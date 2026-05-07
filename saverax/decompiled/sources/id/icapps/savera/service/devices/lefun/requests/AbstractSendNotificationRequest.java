package id.icapps.savera.service.devices.lefun.requests;

import android.bluetooth.BluetoothGattCharacteristic;
import id.icapps.savera.devices.lefun.LefunConstants;
import id.icapps.savera.devices.lefun.commands.NotificationCommand;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.devices.lefun.LefunDeviceSupport;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes10.dex */
public abstract class AbstractSendNotificationRequest extends Request {
    protected abstract byte getExtendedNotificationType();

    protected abstract String getMessage();

    protected abstract byte getNotificationType();

    /* JADX INFO: Access modifiers changed from: protected */
    public AbstractSendNotificationRequest(LefunDeviceSupport support, TransactionBuilder builder) {
        super(support, builder);
    }

    @Override // id.icapps.savera.service.devices.lefun.requests.Request
    public byte[] createRequest() {
        return new byte[0];
    }

    @Override // id.icapps.savera.service.devices.lefun.requests.Request, id.icapps.savera.service.btle.AbstractBTLEOperation
    protected void doPerform() throws IOException {
        byte notificationType = getNotificationType();
        byte extendedNotificationType = getExtendedNotificationType();
        boolean reserveSpaceForExtended = notificationType == 4;
        byte[] encoded = getMessage().getBytes(StandardCharsets.UTF_8);
        ByteBuffer buffer = ByteBuffer.wrap(encoded);
        BluetoothGattCharacteristic characteristic = getSupport().getCharacteristic(LefunConstants.UUID_CHARACTERISTIC_LEFUN_WRITE);
        List<NotificationCommand> commandList = new ArrayList<>();
        int charsWritten = 0;
        for (int i = 0; i < 255; i++) {
            int maxPayloadLength = Math.min(Math.min(reserveSpaceForExtended ? 13 - 1 : 13, buffer.limit() - buffer.position()), 254 - charsWritten);
            if (maxPayloadLength == 0 && i != 0) {
                break;
            }
            byte[] payload = new byte[maxPayloadLength];
            buffer.get(payload);
            NotificationCommand cmd = new NotificationCommand();
            cmd.setServiceType(notificationType);
            cmd.setExtendedServiceType(extendedNotificationType);
            cmd.setCurrentPiece((byte) (i + 1));
            cmd.setPayload(payload);
            charsWritten += maxPayloadLength;
            commandList.add(cmd);
        }
        for (NotificationCommand cmd2 : commandList) {
            cmd2.setTotalPieces((byte) commandList.size());
            this.builder.write(characteristic, cmd2.serialize());
        }
        if (isSelfQueue()) {
            getSupport().performConnected(this.builder.getTransaction());
        }
    }

    @Override // id.icapps.savera.service.devices.lefun.requests.Request
    public int getCommandId() {
        return 23;
    }

    @Override // id.icapps.savera.service.devices.lefun.requests.Request
    public boolean expectsResponse() {
        return false;
    }
}
