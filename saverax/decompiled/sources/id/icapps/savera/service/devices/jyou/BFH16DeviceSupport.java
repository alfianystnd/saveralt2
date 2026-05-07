package id.icapps.savera.service.devices.jyou;

import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import ch.qos.logback.core.net.SyslogConstants;
import com.bumptech.glide.load.Key;
import id.icapps.savera.deviceevents.GBDeviceEventBatteryInfo;
import id.icapps.savera.deviceevents.GBDeviceEventVersionInfo;
import id.icapps.savera.devices.jyou.BFH16Constants;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.Alarm;
import id.icapps.savera.model.CallSpec;
import id.icapps.savera.model.NotificationSpec;
import id.icapps.savera.service.btle.AbstractBTLEDeviceSupport;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.util.AlarmUtils;
import id.icapps.savera.util.C2505GB;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.UUID;
import no.nordicsemi.android.dfu.DfuBaseService;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes10.dex */
public class BFH16DeviceSupport extends AbstractBTLEDeviceSupport {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) BFH16DeviceSupport.class);
    private final GBDeviceEventBatteryInfo batteryCmd;
    public BluetoothGattCharacteristic ctrlCharacteristic;
    public BluetoothGattCharacteristic measureCharacteristic;
    private final GBDeviceEventVersionInfo versionCmd;

    public BFH16DeviceSupport() {
        super(LOG);
        this.ctrlCharacteristic = null;
        this.measureCharacteristic = null;
        this.versionCmd = new GBDeviceEventVersionInfo();
        this.batteryCmd = new GBDeviceEventBatteryInfo();
        addSupportedService(BFH16Constants.BFH16_SERVICE1);
        addSupportedService(BFH16Constants.BFH16_SERVICE2);
    }

    @Override // id.icapps.savera.service.DeviceSupport
    public boolean useAutoConnect() {
        return true;
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport
    protected TransactionBuilder initializeDevice(TransactionBuilder builder) {
        LOG.info("Initializing BFH16");
        this.gbDevice.setState(GBDevice.State.INITIALIZING);
        this.gbDevice.sendDeviceUpdateIntent(getContext());
        this.measureCharacteristic = getCharacteristic(BFH16Constants.BFH16_SERVICE1_NOTIFY);
        this.ctrlCharacteristic = getCharacteristic(BFH16Constants.BFH16_SERVICE1_WRITE);
        builder.setCallback(this);
        builder.notify(this.measureCharacteristic, true);
        syncSettings(builder);
        this.gbDevice.setState(GBDevice.State.INITIALIZED);
        this.gbDevice.sendDeviceUpdateIntent(getContext());
        LOG.info("Initialization BFH16 Done");
        return builder;
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.btle.GattCallback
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
            case -24:
                LOG.info("Current heart rate: " + ((int) data[1]));
                LOG.info("Current blood pressure: " + ((int) data[2]) + "/" + ((int) data[3]));
                LOG.info("Current satiation: " + ((int) data[4]));
                return true;
            case -13:
                LOG.info("Received photo trigger: " + ((int) data[8]));
                return true;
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
            case DfuBaseService.PROGRESS_ABORTED /* -7 */:
                int steps = ByteBuffer.wrap(data, 5, 4).getInt();
                LOG.info("Number of walked steps: " + steps);
                return true;
            default:
                LOG.info("Unhandled characteristic change: " + characteristicUUID + " code: " + String.format("0x%1x ...", Byte.valueOf(data[0])));
                LOG.info("Unhandled characteristic data: " + ((int) data[0]) + StringUtils.SPACE + ((int) data[1]) + StringUtils.SPACE + ((int) data[2]) + StringUtils.SPACE + ((int) data[3]) + StringUtils.SPACE + ((int) data[4]) + StringUtils.SPACE + ((int) data[5]) + StringUtils.SPACE + ((int) data[6]) + StringUtils.SPACE + ((int) data[7]) + StringUtils.SPACE + ((int) data[8]));
                return true;
        }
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
            builder.queue(getQueue());
            C2505GB.toast(getContext(), "Alarm settings applied - do note that the current device does not support day specification", 1, 1);
        } catch (IOException e) {
            LOG.warn(e.getMessage());
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetTime() {
        try {
            TransactionBuilder builder = performInitialized("SetTime");
            syncDateAndTime(builder);
            builder.queue(getQueue());
        } catch (IOException e) {
            LOG.warn(e.getMessage());
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onFindDevice(boolean start) {
        try {
            TransactionBuilder builder = performInitialized("FindDevice");
            builder.write(this.ctrlCharacteristic, commandWithChecksum((byte) 7, 0, start ? 1 : 0));
            builder.queue(getQueue());
        } catch (Exception e) {
            LOG.warn(e.getMessage());
        }
        C2505GB.toast(getContext(), "Your device will vibrate 3 times!", 1, 1);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onNotification(NotificationSpec notificationSpec) {
        byte icon;
        String notificationTitle = id.icapps.savera.util.StringUtils.getFirstOf(notificationSpec.sender, notificationSpec.title);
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
    public void onSetCallState(CallSpec callSpec) {
        switch (callSpec.command) {
            case 2:
                showNotification((byte) 0, callSpec.name, callSpec.number);
                return;
            default:
                return;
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
            builder.queue(getQueue());
        } catch (Exception e) {
            LOG.warn(e.getMessage());
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onHeartRateTest() {
        try {
            TransactionBuilder builder = performInitialized("HeartRateTest");
            builder.write(this.ctrlCharacteristic, commandWithChecksum((byte) 13, 0, 1));
            builder.queue(getQueue());
        } catch (Exception e) {
            LOG.warn(e.getMessage());
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onEnableRealtimeHeartRateMeasurement(boolean enable) {
        try {
            TransactionBuilder builder = performInitialized("RealTimeHeartMeasurement");
            builder.write(this.ctrlCharacteristic, commandWithChecksum((byte) 13, 0, enable ? 1 : 0));
            builder.queue(getQueue());
        } catch (Exception e) {
            LOG.warn(e.getMessage());
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetConstantVibration(int integer) {
        try {
            TransactionBuilder builder = performInitialized("Vibrate");
            builder.write(this.ctrlCharacteristic, commandWithChecksum((byte) 7, 0, 1));
            builder.queue(getQueue());
        } catch (Exception e) {
            LOG.warn(e.getMessage());
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onTestNewFunction() {
        showNotification((byte) -1, "", "");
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
            builder.queue(getQueue());
        } catch (IOException e) {
            LOG.warn(e.getMessage());
        }
    }

    private void syncSettings(TransactionBuilder builder) {
        syncDateAndTime(builder);
        builder.write(this.ctrlCharacteristic, commandWithChecksum((byte) 1, 0, SyslogConstants.LOG_LOCAL3));
        builder.write(this.ctrlCharacteristic, commandWithChecksum((byte) 3, 0, 10000));
        builder.write(this.ctrlCharacteristic, commandWithChecksum((byte) 58, 0, 0));
        builder.write(this.ctrlCharacteristic, commandWithChecksum((byte) 50, 0, 0));
        builder.write(this.ctrlCharacteristic, commandWithChecksum((byte) 38, 43200, 50400));
        builder.write(this.ctrlCharacteristic, commandWithChecksum((byte) 39, 75600, 28800));
        builder.write(this.ctrlCharacteristic, commandWithChecksum((byte) 36, 0, 0));
        builder.write(this.ctrlCharacteristic, commandWithChecksum((byte) 57, (22 << 24) | (0 << 16) | (8 << 8) | 0, ((0 ^ 1) << 2) | (1 << 1) | 1));
    }

    private void syncDateAndTime(TransactionBuilder builder) {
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

    private byte[] commandWithChecksum(byte cmd, int argSlot1, int argSlot2) {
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

    private byte[] commandWithChecksum(byte s0, byte s1, byte s2, byte s3, byte s4, byte s5, byte s6, byte s7, byte s8) {
        ByteBuffer buf = ByteBuffer.allocate(10);
        buf.put(s0);
        buf.put(s1);
        buf.put(s2);
        buf.put(s3);
        buf.put(s4);
        buf.put(s5);
        buf.put(s6);
        buf.put(s7);
        buf.put(s8);
        byte[] bytesToWrite = buf.array();
        byte checksum = 0;
        for (byte b : bytesToWrite) {
            checksum = (byte) (checksum + b);
        }
        LOG.debug("Checksum = " + ((int) checksum));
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
            LOG.warn(e.getMessage());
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
