package id.icapps.savera.service.serial;

import android.location.Location;
import id.icapps.savera.deviceevents.GBDeviceEvent;
import id.icapps.savera.deviceevents.GBDeviceEventSendBytes;
import id.icapps.savera.model.Alarm;
import id.icapps.savera.model.CalendarEventSpec;
import id.icapps.savera.model.CallSpec;
import id.icapps.savera.model.CannedMessagesSpec;
import id.icapps.savera.model.MusicSpec;
import id.icapps.savera.model.MusicStateSpec;
import id.icapps.savera.model.NotificationSpec;
import id.icapps.savera.model.Reminder;
import id.icapps.savera.model.WeatherSpec;
import id.icapps.savera.model.WorldClock;
import id.icapps.savera.service.AbstractDeviceSupport;
import java.util.ArrayList;
import java.util.UUID;

/* loaded from: classes16.dex */
public abstract class AbstractSerialDeviceSupport extends AbstractDeviceSupport {
    protected GBDeviceIoThread gbDeviceIOThread;
    private GBDeviceProtocol gbDeviceProtocol;

    protected abstract GBDeviceIoThread createDeviceIOThread();

    protected abstract GBDeviceProtocol createDeviceProtocol();

    @Override // id.icapps.savera.service.DeviceSupport
    public void dispose() {
        if (this.gbDeviceIOThread != null) {
            this.gbDeviceIOThread.quit();
            this.gbDeviceIOThread.interrupt();
            this.gbDeviceIOThread = null;
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public synchronized GBDeviceProtocol getDeviceProtocol() {
        if (this.gbDeviceProtocol == null) {
            this.gbDeviceProtocol = createDeviceProtocol();
        }
        return this.gbDeviceProtocol;
    }

    public synchronized GBDeviceIoThread getDeviceIOThread() {
        if (this.gbDeviceIOThread == null) {
            this.gbDeviceIOThread = createDeviceIOThread();
        }
        return this.gbDeviceIOThread;
    }

    private void sendToDevice(byte[] bytes) {
        if (bytes != null && this.gbDeviceIOThread != null) {
            this.gbDeviceIOThread.write(bytes);
        }
    }

    private void handleGBDeviceEvent(GBDeviceEventSendBytes sendBytes) {
        sendToDevice(sendBytes.encodedBytes);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport
    public void evaluateGBDeviceEvent(GBDeviceEvent deviceEvent) {
        if (deviceEvent instanceof GBDeviceEventSendBytes) {
            handleGBDeviceEvent((GBDeviceEventSendBytes) deviceEvent);
        } else {
            super.evaluateGBDeviceEvent(deviceEvent);
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onNotification(NotificationSpec notificationSpec) {
        byte[] bytes = this.gbDeviceProtocol.encodeNotification(notificationSpec);
        sendToDevice(bytes);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onDeleteNotification(int id2) {
        byte[] bytes = this.gbDeviceProtocol.encodeDeleteNotification(id2);
        sendToDevice(bytes);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetTime() {
        byte[] bytes = this.gbDeviceProtocol.encodeSetTime();
        sendToDevice(bytes);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetCallState(CallSpec callSpec) {
        byte[] bytes = this.gbDeviceProtocol.encodeSetCallState(callSpec.number, callSpec.name, callSpec.command);
        sendToDevice(bytes);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetCannedMessages(CannedMessagesSpec cannedMessagesSpec) {
        byte[] bytes = this.gbDeviceProtocol.encodeSetCannedMessages(cannedMessagesSpec);
        sendToDevice(bytes);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetMusicState(MusicStateSpec stateSpec) {
        byte[] bytes = this.gbDeviceProtocol.encodeSetMusicState(stateSpec.state, stateSpec.position, stateSpec.playRate, stateSpec.shuffle, stateSpec.repeat);
        sendToDevice(bytes);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetMusicInfo(MusicSpec musicSpec) {
        byte[] bytes = this.gbDeviceProtocol.encodeSetMusicInfo(musicSpec.artist, musicSpec.album, musicSpec.track, musicSpec.duration, musicSpec.trackCount, musicSpec.trackNr);
        sendToDevice(bytes);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetPhoneVolume(float volume) {
        byte[] bytes = this.gbDeviceProtocol.encodeVolume(volume);
        sendToDevice(bytes);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onAppInfoReq() {
        byte[] bytes = this.gbDeviceProtocol.encodeAppInfoReq();
        sendToDevice(bytes);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onAppStart(UUID uuid, boolean start) {
        byte[] bytes = this.gbDeviceProtocol.encodeAppStart(uuid, start);
        sendToDevice(bytes);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onAppDelete(UUID uuid) {
        byte[] bytes = this.gbDeviceProtocol.encodeAppDelete(uuid);
        sendToDevice(bytes);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onAppReorder(UUID[] uuids) {
        byte[] bytes = this.gbDeviceProtocol.encodeAppReorder(uuids);
        sendToDevice(bytes);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onFetchRecordedData(int dataTypes) {
        byte[] bytes = this.gbDeviceProtocol.encodeSynchronizeActivityData();
        sendToDevice(bytes);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onReset(int flags) {
        byte[] bytes = this.gbDeviceProtocol.encodeReset(flags);
        sendToDevice(bytes);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onFindDevice(boolean start) {
        byte[] bytes = this.gbDeviceProtocol.encodeFindDevice(start);
        sendToDevice(bytes);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onFindPhone(boolean start) {
        byte[] bytes = this.gbDeviceProtocol.encodeFindPhone(start);
        sendToDevice(bytes);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onScreenshotReq() {
        byte[] bytes = this.gbDeviceProtocol.encodeScreenshotReq();
        sendToDevice(bytes);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onEnableRealtimeSteps(boolean enable) {
        byte[] bytes = this.gbDeviceProtocol.encodeEnableRealtimeSteps(enable);
        sendToDevice(bytes);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onEnableHeartRateSleepSupport(boolean enable) {
        byte[] bytes = this.gbDeviceProtocol.encodeEnableHeartRateSleepSupport(enable);
        sendToDevice(bytes);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onEnableRealtimeHeartRateMeasurement(boolean enable) {
        byte[] bytes = this.gbDeviceProtocol.encodeEnableRealtimeHeartRateMeasurement(enable);
        sendToDevice(bytes);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onAddCalendarEvent(CalendarEventSpec calendarEventSpec) {
        byte[] bytes = this.gbDeviceProtocol.encodeAddCalendarEvent(calendarEventSpec);
        sendToDevice(bytes);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onDeleteCalendarEvent(byte type, long id2) {
        byte[] bytes = this.gbDeviceProtocol.encodeDeleteCalendarEvent(type, id2);
        sendToDevice(bytes);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSendConfiguration(String config) {
        byte[] bytes = this.gbDeviceProtocol.encodeSendConfiguration(config);
        sendToDevice(bytes);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onTestNewFunction() {
        byte[] bytes = this.gbDeviceProtocol.encodeTestNewFunction();
        sendToDevice(bytes);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSendWeather(ArrayList<WeatherSpec> weatherSpecs) {
        WeatherSpec weatherSpec = weatherSpecs.get(0);
        byte[] bytes = this.gbDeviceProtocol.encodeSendWeather(weatherSpec);
        sendToDevice(bytes);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetFmFrequency(float frequency) {
        byte[] bytes = this.gbDeviceProtocol.encodeFmFrequency(frequency);
        sendToDevice(bytes);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetLedColor(int color) {
        byte[] bytes = this.gbDeviceProtocol.encodeLedColor(color);
        sendToDevice(bytes);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onPowerOff() {
        byte[] bytes = this.gbDeviceProtocol.encodePowerOff();
        sendToDevice(bytes);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetAlarms(ArrayList<? extends Alarm> alarms) {
        byte[] bytes = this.gbDeviceProtocol.encodeSetAlarms(alarms);
        sendToDevice(bytes);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetReminders(ArrayList<? extends Reminder> reminders) {
        byte[] bytes = this.gbDeviceProtocol.encodeReminders(reminders);
        sendToDevice(bytes);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetWorldClocks(ArrayList<? extends WorldClock> clocks) {
        byte[] bytes = this.gbDeviceProtocol.encodeWorldClocks(clocks);
        sendToDevice(bytes);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetGpsLocation(Location location) {
        byte[] bytes = this.gbDeviceProtocol.encodeGpsLocation(location);
        sendToDevice(bytes);
    }
}
