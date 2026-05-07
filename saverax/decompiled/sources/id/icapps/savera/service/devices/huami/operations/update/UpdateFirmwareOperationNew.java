package id.icapps.savera.service.devices.huami.operations.update;

import android.net.Uri;
import id.icapps.savera.C1661R;
import id.icapps.savera.devices.huami.HuamiService;
import id.icapps.savera.service.btle.BLETypeConversions;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.btle.actions.SetDeviceBusyAction;
import id.icapps.savera.service.devices.huami.AbstractHuamiFirmwareInfo;
import id.icapps.savera.service.devices.huami.HuamiFirmwareInfo;
import id.icapps.savera.service.devices.huami.HuamiFirmwareType;
import id.icapps.savera.service.devices.huami.HuamiSupport;
import id.icapps.savera.util.ArrayUtils;
import java.io.IOException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes4.dex */
public class UpdateFirmwareOperationNew extends UpdateFirmwareOperation {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) UpdateFirmwareOperationNew.class);

    public UpdateFirmwareOperationNew(Uri uri, HuamiSupport support) {
        super(uri, support);
    }

    @Override // id.icapps.savera.service.devices.huami.operations.update.UpdateFirmwareOperation
    public boolean sendFwInfo() {
        try {
            TransactionBuilder builder = performInitialized("send firmware info");
            builder.add(new SetDeviceBusyAction(getDevice(), getContext().getString(C1661R.string.updating_firmware), getContext()));
            int fwSize = getFirmwareInfo().getSize();
            byte[] sizeBytes = BLETypeConversions.fromUint32(fwSize);
            byte[] bytes = new byte[10];
            int i = 0 + 1;
            bytes[0] = 1;
            int i2 = i + 1;
            bytes[i] = getFirmwareInfo().getFirmwareType().getValue();
            int i3 = i2 + 1;
            bytes[i2] = sizeBytes[0];
            int i4 = i3 + 1;
            bytes[i3] = sizeBytes[1];
            int i5 = i4 + 1;
            bytes[i4] = sizeBytes[2];
            int i6 = i5 + 1;
            bytes[i5] = sizeBytes[3];
            int crc32 = this.firmwareInfo.getCrc32();
            byte[] crcBytes = BLETypeConversions.fromUint32(crc32);
            int i7 = i6 + 1;
            bytes[i6] = crcBytes[0];
            int i8 = i7 + 1;
            bytes[i7] = crcBytes[1];
            bytes[i8] = crcBytes[2];
            bytes[i8 + 1] = crcBytes[3];
            if (getFirmwareInfo().getFirmwareType() == HuamiFirmwareType.WATCHFACE) {
                byte[] fwBytes = this.firmwareInfo.getBytes();
                if (ArrayUtils.startsWith(fwBytes, HuamiFirmwareInfo.UIHH_HEADER)) {
                    builder.write(getCharacteristic(HuamiService.UUID_CHARACTERISTIC_3_CONFIGURATION), new byte[]{57, 0, 0, -1, -1, -1, fwBytes[18], fwBytes[19], fwBytes[20], fwBytes[21]});
                }
            }
            builder.write(this.fwCControlChar, bytes);
            builder.queue(getQueue());
            return true;
        } catch (IOException e) {
            LOG.error("Error sending firmware info: " + e.getLocalizedMessage(), (Throwable) e);
            return false;
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.service.devices.huami.operations.update.UpdateFirmwareOperation
    public void sendChecksum(AbstractHuamiFirmwareInfo firmwareInfo) throws IOException {
        TransactionBuilder builder = performInitialized("send firmware upload finished");
        builder.write(this.fwCControlChar, new byte[]{4});
        builder.queue(getQueue());
    }

    @Override // id.icapps.savera.service.devices.huami.operations.update.UpdateFirmwareOperation
    protected byte[] getFirmwareStartCommand() {
        return new byte[]{3, 1};
    }
}
