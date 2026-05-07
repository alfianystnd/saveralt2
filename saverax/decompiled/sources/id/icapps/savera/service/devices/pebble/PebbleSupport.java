package id.icapps.savera.service.devices.pebble;

import android.content.IntentFilter;
import android.net.Uri;
import android.util.Pair;
import androidx.core.content.ContextCompat;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.SettingsActivity;
import id.icapps.savera.externalevents.AlarmReceiver;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.CalendarEventSpec;
import id.icapps.savera.model.CallSpec;
import id.icapps.savera.model.MusicSpec;
import id.icapps.savera.model.MusicStateSpec;
import id.icapps.savera.model.NotificationSpec;
import id.icapps.savera.model.WeatherSpec;
import id.icapps.savera.service.serial.AbstractSerialDeviceSupport;
import id.icapps.savera.service.serial.GBDeviceIoThread;
import id.icapps.savera.service.serial.GBDeviceProtocol;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.UUID;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes8.dex */
public class PebbleSupport extends AbstractSerialDeviceSupport {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) PebbleSupport.class);
    private AlarmReceiver mAlarmReceiver = null;

    @Override // id.icapps.savera.service.serial.AbstractSerialDeviceSupport, id.icapps.savera.service.DeviceSupport
    public void dispose() {
        super.dispose();
        unregisterSunriseSunsetAlarmReceiver();
    }

    private void registerSunriseSunsetAlarmReceiver() {
        if (!getDevicePrefs().getBoolean("send_sunrise_sunset", false)) {
            LOG.info("won't register sunrise and sunset receiver (disabled in preferences)");
            return;
        }
        unregisterSunriseSunsetAlarmReceiver();
        LOG.info("registering sunrise and sunset receiver");
        this.mAlarmReceiver = new AlarmReceiver();
        ContextCompat.registerReceiver(GBApplication.getContext(), this.mAlarmReceiver, new IntentFilter("DAILY_ALARM"), 2);
    }

    private void unregisterSunriseSunsetAlarmReceiver() {
        if (this.mAlarmReceiver != null) {
            GBApplication.getContext().unregisterReceiver(this.mAlarmReceiver);
            this.mAlarmReceiver = null;
        }
    }

    @Override // id.icapps.savera.service.DeviceSupport
    public boolean connect() {
        getDeviceIOThread().start();
        registerSunriseSunsetAlarmReceiver();
        return true;
    }

    @Override // id.icapps.savera.service.serial.AbstractSerialDeviceSupport
    protected GBDeviceProtocol createDeviceProtocol() {
        return new PebbleProtocol(getDevice());
    }

    @Override // id.icapps.savera.service.serial.AbstractSerialDeviceSupport
    protected GBDeviceIoThread createDeviceIOThread() {
        return new PebbleIoThread(this, getDevice(), getDeviceProtocol(), getBluetoothAdapter(), getContext());
    }

    @Override // id.icapps.savera.service.DeviceSupport
    public boolean useAutoConnect() {
        return true;
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onInstallApp(Uri uri) {
        PebbleProtocol pebbleProtocol = (PebbleProtocol) getDeviceProtocol();
        PebbleIoThread pebbleIoThread = getDeviceIOThread();
        if (uri.equals(Uri.parse("fake://health"))) {
            getDeviceIOThread().write(pebbleProtocol.encodeActivateHealth(true));
            String units = GBApplication.getPrefs().getString(SettingsActivity.PREF_MEASUREMENT_SYSTEM, getContext().getString(C1661R.string.p_unit_metric));
            if (units.equals(getContext().getString(C1661R.string.p_unit_metric))) {
                pebbleIoThread.write(pebbleProtocol.encodeSetSaneDistanceUnit(true));
                return;
            } else {
                pebbleIoThread.write(pebbleProtocol.encodeSetSaneDistanceUnit(false));
                return;
            }
        }
        if (uri.equals(Uri.parse("fake://hrm"))) {
            getDeviceIOThread().write(pebbleProtocol.encodeActivateHRM(true));
        } else if (uri.equals(Uri.parse("fake://weather"))) {
            getDeviceIOThread().write(pebbleProtocol.encodeActivateWeather(true));
        } else {
            pebbleIoThread.installApp(uri, 0);
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onAppConfiguration(UUID uuid, String config, Integer id2) {
        try {
            ArrayList<Pair<Integer, Object>> pairs = new ArrayList<>();
            JSONObject json = new JSONObject(config);
            Iterator<String> keysIterator = json.keys();
            while (keysIterator.hasNext()) {
                String keyStr = keysIterator.next();
                Object object = json.get(keyStr);
                if (object instanceof JSONArray) {
                    JSONArray jsonArray = (JSONArray) object;
                    byte[] byteArray = new byte[jsonArray.length()];
                    for (int i = 0; i < jsonArray.length(); i++) {
                        byteArray[i] = ((Integer) jsonArray.get(i)).byteValue();
                    }
                    object = byteArray;
                } else if (object instanceof Boolean) {
                    object = Short.valueOf((short) (((Boolean) object).booleanValue() ? 1 : 0));
                } else if (object instanceof Double) {
                    object = Integer.valueOf(((Double) object).intValue());
                }
                pairs.add(new Pair<>(Integer.valueOf(Integer.parseInt(keyStr)), object));
            }
            getDeviceIOThread().write(((PebbleProtocol) getDeviceProtocol()).encodeApplicationMessagePush((short) 48, uuid, pairs, id2));
        } catch (JSONException e) {
            LOG.error("Error while parsing JSON", (Throwable) e);
        }
    }

    @Override // id.icapps.savera.service.serial.AbstractSerialDeviceSupport
    public synchronized PebbleIoThread getDeviceIOThread() {
        return (PebbleIoThread) super.getDeviceIOThread();
    }

    private boolean reconnect() {
        if (!isConnected() && useAutoConnect() && getDevice().getState() == GBDevice.State.WAITING_FOR_RECONNECT) {
            this.gbDeviceIOThread.quit();
            this.gbDeviceIOThread.interrupt();
            this.gbDeviceIOThread = null;
            if (!connect()) {
                return false;
            }
            try {
                Thread.sleep(4000L);
                return true;
            } catch (InterruptedException e) {
                return true;
            }
        }
        return true;
    }

    @Override // id.icapps.savera.service.serial.AbstractSerialDeviceSupport, id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onNotification(NotificationSpec notificationSpec) {
        String currentPrivacyMode = GBApplication.getDevicePrefs(this.gbDevice).getString("pebble_pref_privacy_mode", getContext().getString(C1661R.string.p_pebble_privacy_mode_off));
        if (getContext().getString(C1661R.string.p_pebble_privacy_mode_complete).equals(currentPrivacyMode)) {
            notificationSpec.body = null;
            notificationSpec.sender = null;
            notificationSpec.subject = null;
            notificationSpec.title = null;
            notificationSpec.phoneNumber = null;
        } else if (getContext().getString(C1661R.string.p_pebble_privacy_mode_content).equals(currentPrivacyMode)) {
            if (notificationSpec.sender != null) {
                notificationSpec.sender = "\n\n\n\n\n" + notificationSpec.sender;
            } else if (notificationSpec.title != null) {
                notificationSpec.title = "\n\n\n\n\n" + notificationSpec.title;
            } else if (notificationSpec.subject != null) {
                notificationSpec.subject = "\n\n\n\n\n" + notificationSpec.subject;
            }
        }
        if (reconnect()) {
            super.onNotification(notificationSpec);
        }
    }

    @Override // id.icapps.savera.service.serial.AbstractSerialDeviceSupport, id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetCallState(CallSpec callSpec) {
        if (reconnect()) {
            if (callSpec.command != 3 || GBApplication.getDevicePrefs(this.gbDevice).getBoolean("pebble_enable_outgoing_call", true)) {
                super.onSetCallState(callSpec);
            }
        }
    }

    @Override // id.icapps.savera.service.serial.AbstractSerialDeviceSupport, id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetMusicState(MusicStateSpec musicStateSpec) {
        if (reconnect()) {
            super.onSetMusicState(musicStateSpec);
        }
    }

    @Override // id.icapps.savera.service.serial.AbstractSerialDeviceSupport, id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetMusicInfo(MusicSpec musicSpec) {
        if (reconnect()) {
            super.onSetMusicInfo(musicSpec);
        }
    }

    @Override // id.icapps.savera.service.serial.AbstractSerialDeviceSupport, id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onAddCalendarEvent(CalendarEventSpec calendarEventSpec) {
        if (reconnect()) {
            super.onAddCalendarEvent(calendarEventSpec);
        }
    }

    @Override // id.icapps.savera.service.serial.AbstractSerialDeviceSupport, id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onDeleteCalendarEvent(byte type, long id2) {
        if (reconnect()) {
            super.onDeleteCalendarEvent(type, id2);
        }
    }

    @Override // id.icapps.savera.service.serial.AbstractSerialDeviceSupport, id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSendConfiguration(String config) {
        if (reconnect()) {
            super.onSendConfiguration(config);
        }
    }

    @Override // id.icapps.savera.service.serial.AbstractSerialDeviceSupport, id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onTestNewFunction() {
        if (reconnect()) {
            super.onTestNewFunction();
        }
    }

    @Override // id.icapps.savera.service.serial.AbstractSerialDeviceSupport, id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSendWeather(ArrayList<WeatherSpec> weatherSpecs) {
        if (reconnect()) {
            super.onSendWeather(weatherSpecs);
        }
    }
}
