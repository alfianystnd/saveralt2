package id.icapps.savera.service.devices.jyou;

import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import com.bumptech.glide.load.Key;
import id.icapps.savera.GBApplication;
import id.icapps.savera.deviceevents.GBDeviceEventBatteryInfo;
import id.icapps.savera.deviceevents.GBDeviceEventVersionInfo;
import id.icapps.savera.devices.jyou.JYouConstants;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.Alarm;
import id.icapps.savera.model.CallSpec;
import id.icapps.savera.model.NotificationSpec;
import id.icapps.savera.service.btle.AbstractBTLEDeviceSupport;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.util.AlarmUtils;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.StringUtils;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Calendar;
import org.slf4j.Logger;

/* loaded from: classes10.dex */
public class JYouSupport extends AbstractBTLEDeviceSupport {
    protected final GBDeviceEventBatteryInfo batteryCmd;
    protected BluetoothGattCharacteristic ctrlCharacteristic;
    private Logger logger;
    protected final GBDeviceEventVersionInfo versionCmd;

    public JYouSupport(Logger logger) {
        super(logger);
        this.ctrlCharacteristic = null;
        this.versionCmd = new GBDeviceEventVersionInfo();
        this.batteryCmd = new GBDeviceEventBatteryInfo();
        this.logger = logger;
        if (logger == null) {
            throw new IllegalArgumentException("logger must not be null");
        }
        addSupportedService(JYouConstants.UUID_SERVICE_JYOU);
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport
    protected TransactionBuilder initializeDevice(TransactionBuilder builder) {
        this.logger.info("Initializing");
        this.gbDevice.setState(GBDevice.State.INITIALIZING);
        this.gbDevice.sendDeviceUpdateIntent(getContext());
        BluetoothGattCharacteristic measureCharacteristic = getCharacteristic(JYouConstants.UUID_CHARACTERISTIC_MEASURE);
        this.ctrlCharacteristic = getCharacteristic(JYouConstants.UUID_CHARACTERISTIC_CONTROL);
        builder.setCallback(this);
        builder.notify(measureCharacteristic, true);
        syncSettings(builder);
        this.gbDevice.setState(GBDevice.State.INITIALIZED);
        this.gbDevice.sendDeviceUpdateIntent(getContext());
        this.logger.info("Initialization Done");
        return builder;
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.btle.GattCallback
    public boolean onCharacteristicChanged(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic) {
        return super.onCharacteristicChanged(gatt, characteristic);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void syncDateAndTime(TransactionBuilder builder) {
        Calendar cal = Calendar.getInstance();
        String strYear = String.valueOf(cal.get(1));
        byte year1 = (byte) Integer.parseInt(strYear.substring(0, 2));
        byte year2 = (byte) Integer.parseInt(strYear.substring(2, 4));
        byte month = (byte) cal.get(2);
        byte day = (byte) cal.get(5);
        byte hour = (byte) cal.get(11);
        byte minute = (byte) cal.get(12);
        byte second = (byte) cal.get(13);
        byte weekDay = (byte) cal.get(7);
        builder.write(this.ctrlCharacteristic, commandWithChecksum((byte) 8, (year1 << 24) | (year2 << 16) | (month << 8) | day, (hour << 24) | (minute << 16) | (second << 8) | weekDay));
    }

    protected void syncSettings(TransactionBuilder builder) {
    }

    private void showNotification(byte icon, String title, String message) {
        try {
            TransactionBuilder builder = performInitialized("ShowNotification");
            byte[] titleBytes = stringToUTF8Bytes(title, 16);
            byte[] messageBytes = stringToUTF8Bytes(message, 80);
            for (int i = 1; i <= 7; i++) {
                byte[] currentPacket = new byte[20];
                currentPacket[0] = 44;
                currentPacket[1] = 7;
                currentPacket[2] = (byte) i;
                switch (i) {
                    case 1:
                        currentPacket[4] = icon;
                        break;
                    case 2:
                        if (titleBytes != null) {
                            System.arraycopy(titleBytes, 0, currentPacket, 3, 6);
                            System.arraycopy(titleBytes, 6, currentPacket, 10, 10);
                            break;
                        } else {
                            break;
                        }
                    default:
                        if (messageBytes != null) {
                            System.arraycopy(messageBytes, (i - 3) * 16, currentPacket, 3, 6);
                            System.arraycopy(messageBytes, ((i - 3) * 16) + 6, currentPacket, 10, 10);
                            break;
                        } else {
                            break;
                        }
                }
                builder.write(this.ctrlCharacteristic, currentPacket);
            }
            performConnected(builder.getTransaction());
        } catch (IOException e) {
            this.logger.warn(e.getMessage());
        }
    }

    @Override // id.icapps.savera.service.DeviceSupport
    public boolean useAutoConnect() {
        return true;
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onNotification(NotificationSpec notificationSpec) {
        byte icon;
        String notificationTitle = StringUtils.getFirstOf(notificationSpec.sender, notificationSpec.title);
        switch (notificationSpec.type) {
            case GENERIC_SMS:
                icon = 1;
                break;
            case FACEBOOK:
            case FACEBOOK_MESSENGER:
                icon = 4;
                break;
            case TWITTER:
                icon = 6;
                break;
            case WHATSAPP:
                icon = 7;
                break;
            default:
                icon = 8;
                break;
        }
        showNotification(icon, notificationTitle, notificationSpec.body);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetAlarms(ArrayList<? extends Alarm> alarms) {
        byte cmd;
        try {
            TransactionBuilder builder = performInitialized("SetAlarms");
            for (int i = 0; i < alarms.size(); i++) {
                switch (i) {
                    case 0:
                        cmd = 9;
                        break;
                    case 1:
                        cmd = 34;
                        break;
                    case 2:
                        cmd = 35;
                        break;
                    default:
                        return;
                }
                Calendar cal = AlarmUtils.toCalendar(alarms.get(i));
                BluetoothGattCharacteristic bluetoothGattCharacteristic = this.ctrlCharacteristic;
                int i2 = -1;
                int i3 = alarms.get(i).getEnabled() ? cal.get(11) : -1;
                if (alarms.get(i).getEnabled()) {
                    i2 = cal.get(12);
                }
                builder.write(bluetoothGattCharacteristic, commandWithChecksum(cmd, i3, i2));
            }
            performConnected(builder.getTransaction());
            C2505GB.toast(getContext(), "Alarm settings applied - do note that the current device does not support day specification", 1, 1);
        } catch (IOException e) {
            this.logger.warn(e.getMessage());
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetTime() {
        try {
            TransactionBuilder builder = performInitialized("SetTime");
            syncDateAndTime(builder);
            performConnected(builder.getTransaction());
        } catch (IOException e) {
            this.logger.warn(e.getMessage());
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetCallState(CallSpec callSpec) {
        if (callSpec.command == 2) {
            showNotification((byte) 0, callSpec.name, callSpec.number);
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onEnableRealtimeSteps(boolean enable) {
        onEnableRealtimeHeartRateMeasurement(enable);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onReset(int flags) {
        try {
            TransactionBuilder builder = performInitialized("Reboot");
            builder.write(this.ctrlCharacteristic, commandWithChecksum((byte) 14, 0, 0));
            performConnected(builder.getTransaction());
        } catch (Exception e) {
            this.logger.warn(e.getMessage());
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onHeartRateTest() {
        try {
            TransactionBuilder builder = performInitialized("HeartRateTest");
            builder.write(this.ctrlCharacteristic, commandWithChecksum((byte) 13, 0, 1));
            performConnected(builder.getTransaction());
        } catch (Exception e) {
            this.logger.warn(e.getMessage());
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onEnableRealtimeHeartRateMeasurement(boolean enable) {
        try {
            TransactionBuilder builder = performInitialized("RealTimeHeartMeasurement");
            builder.write(this.ctrlCharacteristic, commandWithChecksum((byte) 56, 0, enable ? 1 : 0));
            builder.queue(getQueue());
        } catch (Exception e) {
            this.logger.warn(e.getMessage());
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onFindDevice(boolean start) {
        if (start) {
            showNotification((byte) 3, GBApplication.DATABASE_NAME, "Bzzt! Bzzt!");
            C2505GB.toast(getContext(), "As your device doesn't have sound, it will only vibrate 3 times consecutively", 1, 1);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public byte[] commandWithChecksum(byte cmd, int argSlot1, int argSlot2) {
        ByteBuffer buf = ByteBuffer.allocate(10);
        buf.put(cmd);
        buf.putInt(argSlot1);
        buf.putInt(argSlot2);
        byte[] bytesToWrite = buf.array();
        byte checksum = 0;
        for (byte b : bytesToWrite) {
            checksum = (byte) (checksum + b);
        }
        bytesToWrite[9] = checksum;
        return bytesToWrite;
    }

    private byte[] stringToUTF8Bytes(String src, int byteCount) {
        if (src == null) {
            return null;
        }
        try {
            for (int i = src.length(); i > 0; i--) {
                String sub = src.substring(0, i);
                byte[] subUTF8 = sub.getBytes(Key.STRING_CHARSET_NAME);
                if (subUTF8.length == byteCount) {
                    return subUTF8;
                }
                if (subUTF8.length < byteCount) {
                    byte[] largerSubUTF8 = new byte[byteCount];
                    System.arraycopy(subUTF8, 0, largerSubUTF8, 0, subUTF8.length);
                    return largerSubUTF8;
                }
            }
        } catch (UnsupportedEncodingException e) {
            this.logger.warn(e.getMessage());
        }
        return null;
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport
    public boolean getImplicitCallbackModify() {
        return true;
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport
    public boolean getSendWriteRequestResponse() {
        return false;
    }
}
