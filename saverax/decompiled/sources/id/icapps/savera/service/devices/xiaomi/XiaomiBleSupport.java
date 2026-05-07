package id.icapps.savera.service.devices.xiaomi;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import android.content.Context;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.proto.xiaomi.XiaomiProto;
import id.icapps.savera.service.btle.AbstractBTLEDeviceSupport;
import id.icapps.savera.service.btle.BtLEQueue;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.btle.actions.PlainAction;
import id.icapps.savera.service.btle.actions.SetProgressAction;
import id.icapps.savera.service.devices.xiaomi.XiaomiCharacteristic;
import id.icapps.savera.util.C2505GB;
import java.util.Set;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes12.dex */
public class XiaomiBleSupport extends XiaomiConnectionSupport {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) XiaomiBleSupport.class);
    private XiaomiCharacteristic characteristicActivityData;
    private XiaomiCharacteristic characteristicCommandRead;
    private XiaomiCharacteristic characteristicCommandWrite;
    private XiaomiCharacteristic characteristicDataUpload;
    final AbstractBTLEDeviceSupport commsSupport = new AbstractBTLEDeviceSupport(LOG) { // from class: id.icapps.savera.service.devices.xiaomi.XiaomiBleSupport.1
        @Override // id.icapps.savera.service.DeviceSupport
        public boolean useAutoConnect() {
            return XiaomiBleSupport.this.mXiaomiSupport.useAutoConnect();
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport
        public Set<UUID> getSupportedServices() {
            return XiaomiUuids.BLE_UUIDS.keySet();
        }

        @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.service.DeviceSupport
        public boolean getAutoReconnect() {
            return XiaomiBleSupport.this.mXiaomiSupport.getAutoReconnect();
        }

        /* JADX WARN: Code restructure failed: missing block: B:25:0x005a, code lost:
        
            if (r5 == null) goto L24;
         */
        @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport
        /*
            Code decompiled incorrectly, please refer to instructions dump.
            To view partially-correct add '--show-bad-code' argument
        */
        protected id.icapps.savera.service.btle.TransactionBuilder initializeDevice(id.icapps.savera.service.btle.TransactionBuilder r13) {
            /*
                Method dump skipped, instructions count: 558
                To view this dump add '--comments-level debug' option
            */
            throw new UnsupportedOperationException("Method not decompiled: id.icapps.savera.service.devices.xiaomi.XiaomiBleSupport.C24791.initializeDevice(id.icapps.savera.service.btle.TransactionBuilder):id.icapps.savera.service.btle.TransactionBuilder");
        }

        @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.btle.GattCallback
        public boolean onCharacteristicChanged(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic) {
            if (super.onCharacteristicChanged(gatt, characteristic)) {
                return true;
            }
            UUID characteristicUUID = characteristic.getUuid();
            byte[] value = characteristic.getValue();
            if (XiaomiBleSupport.this.characteristicCommandRead.getCharacteristicUUID().equals(characteristicUUID)) {
                XiaomiBleSupport.this.characteristicCommandRead.onCharacteristicChanged(value);
                return true;
            }
            if (XiaomiBleSupport.this.characteristicCommandWrite.getCharacteristicUUID().equals(characteristicUUID)) {
                XiaomiBleSupport.this.characteristicCommandWrite.onCharacteristicChanged(value);
                return true;
            }
            if (XiaomiBleSupport.this.characteristicActivityData.getCharacteristicUUID().equals(characteristicUUID)) {
                XiaomiBleSupport.this.characteristicActivityData.onCharacteristicChanged(value);
                return true;
            }
            if (XiaomiBleSupport.this.characteristicDataUpload.getCharacteristicUUID().equals(characteristicUUID)) {
                XiaomiBleSupport.this.characteristicDataUpload.onCharacteristicChanged(value);
                return true;
            }
            XiaomiBleSupport.LOG.warn("Unhandled characteristic changed: {} {}", characteristicUUID, C2505GB.hexdump(value));
            return false;
        }

        @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.btle.GattCallback
        public void onMtuChanged(BluetoothGatt gatt, int mtu, int status) {
            super.onMtuChanged(gatt, mtu, status);
            if (XiaomiBleSupport.this.characteristicCommandRead != null) {
                XiaomiBleSupport.this.characteristicCommandRead.setMtu(mtu);
            }
            if (XiaomiBleSupport.this.characteristicCommandWrite != null) {
                XiaomiBleSupport.this.characteristicCommandWrite.setMtu(mtu);
            }
            if (XiaomiBleSupport.this.characteristicDataUpload != null) {
                XiaomiBleSupport.this.characteristicDataUpload.setMtu(mtu);
            }
            if (XiaomiBleSupport.this.characteristicActivityData != null) {
                XiaomiBleSupport.this.characteristicActivityData.setMtu(mtu);
            }
        }

        @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport
        public void disconnect() {
            XiaomiBleSupport.this.mXiaomiSupport.onDisconnect();
            super.disconnect();
        }
    };
    private final XiaomiSupport mXiaomiSupport;

    public XiaomiBleSupport(XiaomiSupport xiaomiSupport) {
        this.mXiaomiSupport = xiaomiSupport;
    }

    @Override // id.icapps.savera.service.devices.xiaomi.XiaomiConnectionSupport
    public void onAuthSuccess() {
        this.characteristicCommandRead.reset();
        this.characteristicCommandWrite.reset();
        this.characteristicActivityData.reset();
        this.characteristicDataUpload.reset();
    }

    @Override // id.icapps.savera.service.devices.xiaomi.XiaomiConnectionSupport
    public void setContext(GBDevice device, BluetoothAdapter adapter, Context context) {
        this.commsSupport.setContext(device, adapter, context);
    }

    @Override // id.icapps.savera.service.devices.xiaomi.XiaomiConnectionSupport
    public void sendCommand(String taskName, XiaomiProto.Command command) {
        if (this.characteristicCommandWrite == null) {
            LOG.warn("characteristicCommandWrite is null!");
        } else {
            this.characteristicCommandWrite.write(taskName, command.toByteArray());
        }
    }

    @Override // id.icapps.savera.service.devices.xiaomi.XiaomiConnectionSupport
    public void sendDataChunk(String taskName, byte[] chunk, XiaomiCharacteristic.SendCallback callback) {
        if (this.characteristicDataUpload == null) {
            LOG.warn("characteristicDataUpload is null!");
        } else {
            this.characteristicDataUpload.write(taskName, chunk, callback);
        }
    }

    @Override // id.icapps.savera.service.devices.xiaomi.XiaomiConnectionSupport
    public void setAutoReconnect(boolean enabled) {
        this.commsSupport.setAutoReconnect(enabled);
    }

    public void sendCommand(TransactionBuilder builder, XiaomiProto.Command command) {
        if (this.characteristicCommandWrite == null) {
            LOG.warn("characteristicCommandWrite is null!");
        } else {
            this.characteristicCommandWrite.write(builder, command.toByteArray());
        }
    }

    public TransactionBuilder createTransactionBuilder(String taskName) {
        return this.commsSupport.createTransactionBuilder(taskName);
    }

    public BtLEQueue getQueue() {
        return this.commsSupport.getQueue();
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
    public boolean connect() {
        return this.commsSupport.connect();
    }

    @Override // id.icapps.savera.service.devices.xiaomi.XiaomiConnectionSupport
    public void runOnQueue(String taskName, final Runnable runnable) {
        TransactionBuilder b = this.commsSupport.createTransactionBuilder("run task " + taskName + " on queue");
        b.add(new PlainAction() { // from class: id.icapps.savera.service.devices.xiaomi.XiaomiBleSupport.2
            @Override // id.icapps.savera.service.btle.BtLEAction
            public boolean run(BluetoothGatt gatt) {
                runnable.run();
                return true;
            }
        });
        b.queue(this.commsSupport.getQueue());
    }

    @Override // id.icapps.savera.service.devices.xiaomi.XiaomiConnectionSupport
    public void dispose() {
        this.commsSupport.dispose();
    }
}
