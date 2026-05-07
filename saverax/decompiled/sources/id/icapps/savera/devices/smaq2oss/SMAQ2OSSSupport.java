package id.icapps.savera.devices.smaq2oss;

import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import id.icapps.savera.deviceevents.GBDeviceEventCallControl;
import id.icapps.savera.deviceevents.GBDeviceEventMusicControl;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.CallSpec;
import id.icapps.savera.model.CannedMessagesSpec;
import id.icapps.savera.model.MusicSpec;
import id.icapps.savera.model.NotificationSpec;
import id.icapps.savera.model.WeatherSpec;
import id.icapps.savera.proto.SMAQ2OSSProtos;
import id.icapps.savera.service.btle.AbstractBTLEDeviceSupport;
import id.icapps.savera.service.btle.GattService;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.btle.actions.SetDeviceStateAction;
import id.icapps.savera.util.StringUtils;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.Iterator;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes8.dex */
public class SMAQ2OSSSupport extends AbstractBTLEDeviceSupport {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) SMAQ2OSSSupport.class);
    public BluetoothGattCharacteristic normalWriteCharacteristic;

    public SMAQ2OSSSupport() {
        super(LOG);
        this.normalWriteCharacteristic = null;
        addSupportedService(GattService.UUID_SERVICE_GENERIC_ACCESS);
        addSupportedService(GattService.UUID_SERVICE_GENERIC_ATTRIBUTE);
        addSupportedService(SMAQ2OSSConstants.UUID_SERVICE_SMAQ2OSS);
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport
    protected TransactionBuilder initializeDevice(TransactionBuilder builder) {
        this.normalWriteCharacteristic = getCharacteristic(SMAQ2OSSConstants.UUID_CHARACTERISTIC_WRITE_NORMAL);
        this.normalWriteCharacteristic.setWriteType(2);
        builder.add(new SetDeviceStateAction(getDevice(), GBDevice.State.INITIALIZING, getContext()));
        setTime(builder).setInitialized(builder);
        getDevice().setFirmwareVersion("N/A");
        getDevice().setFirmwareVersion2("N/A");
        builder.notify(getCharacteristic(SMAQ2OSSConstants.UUID_CHARACTERISTIC_NOTIFY_NORMAL), true);
        return builder;
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.btle.GattCallback
    public boolean onCharacteristicChanged(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic) {
        super.onCharacteristicChanged(gatt, characteristic);
        UUID characteristicUUID = characteristic.getUuid();
        if (SMAQ2OSSConstants.UUID_CHARACTERISTIC_NOTIFY_NORMAL.equals(characteristicUUID)) {
            handleDeviceEvent(characteristic.getValue());
            return true;
        }
        return true;
    }

    private void handleDeviceEvent(byte[] value) {
        if (value == null || value.length == 0) {
            return;
        }
        switch (value[0]) {
            case 3:
                LOG.info("got music control");
                handleMusicEvent(value[1]);
                return;
            case 7:
                LOG.info("got call control");
                handleCallCommand(value[1]);
                return;
            default:
                return;
        }
    }

    private void handleMusicEvent(byte value) {
        GBDeviceEventMusicControl deviceEventMusicControl = new GBDeviceEventMusicControl();
        switch (value) {
            case 0:
                deviceEventMusicControl.event = GBDeviceEventMusicControl.Event.PLAYPAUSE;
                break;
            case 1:
                deviceEventMusicControl.event = GBDeviceEventMusicControl.Event.NEXT;
                break;
            case 2:
                deviceEventMusicControl.event = GBDeviceEventMusicControl.Event.PREVIOUS;
                break;
            case 3:
                deviceEventMusicControl.event = GBDeviceEventMusicControl.Event.VOLUMEUP;
                break;
            case 4:
                deviceEventMusicControl.event = GBDeviceEventMusicControl.Event.VOLUMEDOWN;
                break;
        }
        evaluateGBDeviceEvent(deviceEventMusicControl);
    }

    private void handleCallCommand(byte command) {
        GBDeviceEventCallControl callCmd = new GBDeviceEventCallControl();
        switch (command) {
            case 1:
                callCmd.event = GBDeviceEventCallControl.Event.ACCEPT;
                evaluateGBDeviceEvent(callCmd);
                return;
            case 4:
                callCmd.event = GBDeviceEventCallControl.Event.REJECT;
                evaluateGBDeviceEvent(callCmd);
                return;
            default:
                return;
        }
    }

    @Override // id.icapps.savera.service.DeviceSupport
    public boolean useAutoConnect() {
        return true;
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onNotification(NotificationSpec notificationSpec) {
        SMAQ2OSSProtos.MessageNotification.Builder notification = SMAQ2OSSProtos.MessageNotification.newBuilder();
        notification.setTimestamp(getTimestamp());
        String sender = StringUtils.getFirstOf(StringUtils.getFirstOf(notificationSpec.sender, notificationSpec.phoneNumber), notificationSpec.title);
        notification.setSender(truncateUTF8(sender, 32));
        notification.setBody(truncateUTF8(notificationSpec.body, 200));
        try {
            TransactionBuilder builder = performInitialized("Sending notification");
            builder.write(this.normalWriteCharacteristic, createMessage((byte) 8, notification.build().toByteArray()));
            builder.queue(getQueue());
        } catch (Exception ex) {
            LOG.error("Error sending notification", (Throwable) ex);
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetTime() {
        try {
            TransactionBuilder builder = performInitialized("time");
            setTime(builder);
            performConnected(builder.getTransaction());
        } catch (IOException e) {
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetCallState(CallSpec callSpec) {
        SMAQ2OSSProtos.CallNotification.Builder callnotif = SMAQ2OSSProtos.CallNotification.newBuilder();
        callnotif.setName(truncateUTF8(callSpec.name, 32));
        callnotif.setNumber(truncateUTF8(callSpec.number, 16));
        callnotif.setCommand(callSpec.command);
        try {
            TransactionBuilder builder = performInitialized("Sending call state");
            builder.write(this.normalWriteCharacteristic, createMessage((byte) 6, callnotif.build().toByteArray()));
            builder.queue(getQueue());
        } catch (Exception ex) {
            LOG.error("Error sending call state", (Throwable) ex);
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetCannedMessages(CannedMessagesSpec cannedMessagesSpec) {
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetMusicInfo(MusicSpec musicSpec) {
        SMAQ2OSSProtos.MusicInfo.Builder musicInfo = SMAQ2OSSProtos.MusicInfo.newBuilder();
        musicInfo.setArtist(truncateUTF8(musicSpec.artist, 32));
        musicInfo.setAlbum(truncateUTF8(musicSpec.album, 32));
        musicInfo.setTrack(truncateUTF8(musicSpec.track, 64));
        try {
            TransactionBuilder builder = performInitialized("Sending music info");
            LOG.info(musicInfo.getArtist());
            LOG.info(musicInfo.getAlbum());
            LOG.info(musicInfo.getTrack());
            builder.write(this.normalWriteCharacteristic, createMessage((byte) 5, musicInfo.build().toByteArray()));
            builder.queue(getQueue());
        } catch (Exception ex) {
            LOG.error("Error sending music info", (Throwable) ex);
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onReset(int flags) {
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSendWeather(ArrayList<WeatherSpec> weatherSpecs) {
        WeatherSpec weatherSpec = weatherSpecs.get(0);
        try {
            TransactionBuilder builder = performInitialized("Sending current weather");
            SMAQ2OSSProtos.SetWeather.Builder setWeather = SMAQ2OSSProtos.SetWeather.newBuilder();
            setWeather.setTimestamp(weatherSpec.timestamp);
            setWeather.setCondition(weatherSpec.currentConditionCode);
            setWeather.setTemperature(weatherSpec.currentTemp - 273);
            setWeather.setTemperatureMin(weatherSpec.todayMinTemp - 273);
            setWeather.setTemperatureMax(weatherSpec.todayMaxTemp - 273);
            setWeather.setHumidity(weatherSpec.currentHumidity);
            Iterator<WeatherSpec.Daily> it = weatherSpec.forecasts.iterator();
            while (it.hasNext()) {
                WeatherSpec.Daily f = it.next();
                SMAQ2OSSProtos.Forecast.Builder fproto = SMAQ2OSSProtos.Forecast.newBuilder();
                fproto.setCondition(f.conditionCode);
                fproto.setTemperatureMin(f.minTemp - 273);
                fproto.setTemperatureMax(f.maxTemp - 273);
                setWeather.addForecasts(fproto);
            }
            builder.write(this.normalWriteCharacteristic, createMessage((byte) 4, setWeather.build().toByteArray()));
            builder.queue(getQueue());
        } catch (Exception ex) {
            LOG.error("Error sending current weather", (Throwable) ex);
        }
    }

    private void setInitialized(TransactionBuilder builder) {
        builder.add(new SetDeviceStateAction(getDevice(), GBDevice.State.INITIALIZED, getContext()));
    }

    byte[] createMessage(byte msgid, byte[] data) {
        ByteBuffer buf = ByteBuffer.allocate(data.length + 1);
        buf.put(msgid);
        buf.put(data);
        return buf.array();
    }

    String truncateUTF8(String str, int len) {
        if (str == null) {
            return new String();
        }
        int currLen = str.getBytes(StandardCharsets.UTF_8).length;
        while (currLen > len - 1) {
            str = str.substring(0, str.length() - 1);
            currLen = str.getBytes(StandardCharsets.UTF_8).length;
        }
        return str;
    }

    private int getTimestamp() {
        Calendar c = GregorianCalendar.getInstance();
        long offset = c.get(15) + c.get(16);
        long ts = (c.getTimeInMillis() + offset) / 1000;
        return (int) ts;
    }

    SMAQ2OSSSupport setTime(TransactionBuilder builder) {
        SMAQ2OSSProtos.SetTime.Builder settime = SMAQ2OSSProtos.SetTime.newBuilder();
        settime.setTimestamp(getTimestamp());
        builder.write(this.normalWriteCharacteristic, createMessage((byte) 1, settime.build().toByteArray()));
        return this;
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
