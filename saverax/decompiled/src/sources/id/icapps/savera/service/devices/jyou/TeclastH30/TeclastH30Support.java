package id.icapps.savera.service.devices.jyou.TeclastH30;

import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import ch.qos.logback.core.net.SyslogConstants;
import id.icapps.savera.devices.jyou.JYouConstants;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.devices.jyou.JYouSupport;
import java.nio.ByteBuffer;
import java.util.UUID;
import no.nordicsemi.android.dfu.DfuBaseService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes4.dex */
public class TeclastH30Support extends JYouSupport {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) TeclastH30Support.class);

    public TeclastH30Support() {
        super(LOG);
        addSupportedService(JYouConstants.UUID_SERVICE_JYOU);
    }

    @Override // id.icapps.savera.service.devices.jyou.JYouSupport, id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.btle.GattCallback
    public boolean onCharacteristicChanged(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic) {
        if (super.onCharacteristicChanged(gatt, characteristic)) {
            return true;
        }
        UUID characteristicUUID = characteristic.getUuid();
        byte[] data = characteristic.getValue();
        if (data.length == 0) {
            return true;
        }
        switch (data[0]) {
            case -10:
                int fwVerNum = data[4] & 255;
                this.versionCmd.fwVersion = (fwVerNum / 100) + "." + ((fwVerNum % 100) / 10) + "." + ((fwVerNum % 100) % 10);
                handleGBDeviceEvent(this.versionCmd);
                LOG.info("Firmware version is: " + this.versionCmd.fwVersion);
                return true;
            case -9:
                this.batteryCmd.level = data[8];
                handleGBDeviceEvent(this.batteryCmd);
                LOG.info("Battery level is: " + this.batteryCmd.level);
                return true;
            case -8:
            case DfuBaseService.PROGRESS_COMPLETED /* -6 */:
            case DfuBaseService.PROGRESS_DISCONNECTING /* -5 */:
            default:
                LOG.info("Unhandled characteristic change: " + characteristicUUID + " code: " + String.format("0x%1x ...", Byte.valueOf(data[0])));
                return true;
            case DfuBaseService.PROGRESS_ABORTED /* -7 */:
                int steps = ByteBuffer.wrap(data, 5, 4).getInt();
                LOG.info("Number of walked steps: " + steps);
                return true;
            case -4:
                LOG.info("Current heart rate: " + ((int) data[8]));
                return true;
        }
    }

    @Override // id.icapps.savera.service.devices.jyou.JYouSupport
    protected void syncSettings(TransactionBuilder builder) {
        syncDateAndTime(builder);
        builder.write(this.ctrlCharacteristic, commandWithChecksum((byte) 1, 0, SyslogConstants.LOG_LOCAL3));
        builder.write(this.ctrlCharacteristic, commandWithChecksum((byte) 3, 0, 10000));
        builder.write(this.ctrlCharacteristic, commandWithChecksum((byte) 29, 0, 0));
        builder.write(this.ctrlCharacteristic, commandWithChecksum((byte) 50, 0, 0));
        builder.write(this.ctrlCharacteristic, commandWithChecksum((byte) 38, 43200, 50400));
        builder.write(this.ctrlCharacteristic, commandWithChecksum((byte) 39, 75600, 28800));
        builder.write(this.ctrlCharacteristic, commandWithChecksum((byte) 36, 0, 0));
        builder.write(this.ctrlCharacteristic, commandWithChecksum((byte) 57, (22 << 24) | (0 << 16) | (8 << 8) | 0, ((0 ^ 1) << 2) | (1 << 1) | 1));
    }
}
