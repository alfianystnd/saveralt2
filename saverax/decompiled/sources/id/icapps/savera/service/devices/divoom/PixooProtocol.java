package id.icapps.savera.service.devices.divoom;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.provider.MediaStore;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import id.icapps.savera.BuildConfig;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.SettingsActivity;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.deviceevents.GBDeviceEvent;
import id.icapps.savera.deviceevents.GBDeviceEventVersionInfo;
import id.icapps.savera.devices.hplus.HPlusConstants;
import id.icapps.savera.devices.liveview.LiveviewConstants;
import id.icapps.savera.devices.makibeshr3.MakibesHR3Constants;
import id.icapps.savera.devices.pebble.PebbleColor;
import id.icapps.savera.devices.zetime.ZeTimeConstants;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.Alarm;
import id.icapps.savera.model.DeviceService;
import id.icapps.savera.model.NotificationSpec;
import id.icapps.savera.model.WeatherSpec;
import id.icapps.savera.service.btle.BLETypeConversions;
import id.icapps.savera.service.devices.casio.Casio2C2DSupport;
import id.icapps.savera.service.serial.GBDeviceProtocol;
import id.icapps.savera.util.BitmapUtil;
import id.icapps.savera.util.NotificationUtils;
import id.icapps.savera.util.StringUtils;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import lineageos.weather.util.WeatherUtils;
import org.apache.commons.lang3.ArrayUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes14.dex */
public class PixooProtocol extends GBDeviceProtocol {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) PixooProtocol.class);
    private boolean isFirstExchange;

    /* JADX INFO: Access modifiers changed from: protected */
    public PixooProtocol(GBDevice device) {
        super(device);
        this.isFirstExchange = true;
    }

    @Override // id.icapps.savera.service.serial.GBDeviceProtocol
    public GBDeviceEvent[] decodeResponse(byte[] responseData) {
        List<GBDeviceEvent> devEvts = new ArrayList<>();
        if (this.isFirstExchange) {
            this.isFirstExchange = false;
            devEvts.add(new GBDeviceEventVersionInfo());
        }
        ByteBuffer incoming = ByteBuffer.wrap(responseData);
        incoming.order(ByteOrder.LITTLE_ENDIAN);
        if (incoming.get() != 1) {
            LOG.warn("first byte not 0x01");
            return (GBDeviceEvent[]) devEvts.toArray(new GBDeviceEvent[0]);
        }
        int i = incoming.getShort() & 65535;
        byte status = incoming.get();
        if (status != 4) {
            LOG.warn("status byte not 0x04");
            return (GBDeviceEvent[]) devEvts.toArray(new GBDeviceEvent[0]);
        }
        byte endpoint = incoming.get();
        LOG.info("endpoint " + ((int) endpoint));
        if (endpoint == 66) {
            decodeAlarms(incoming);
        }
        return (GBDeviceEvent[]) devEvts.toArray(new GBDeviceEvent[0]);
    }

    private void decodeAlarms(ByteBuffer incoming) {
        byte unknown = incoming.get();
        if (unknown != 85) {
            LOG.warn("unexpected byte when decoding Alarms " + ((int) unknown));
            return;
        }
        Map<Integer, Alarm> payloadAlarms = new HashMap<>();
        while (true) {
            boolean z = false;
            if (incoming.remaining() <= 10) {
                break;
            }
            int position = incoming.get();
            boolean enabled = incoming.get() == 1;
            int hour = incoming.get();
            int minute = incoming.get();
            int repeatMask = incoming.get();
            incoming.getInt();
            byte unknown3 = incoming.get();
            id.icapps.savera.entities.Alarm alarm = new id.icapps.savera.entities.Alarm();
            alarm.setEnabled(enabled);
            alarm.setPosition(position);
            alarm.setHour(hour);
            alarm.setMinute(minute);
            alarm.setRepetition(repeatMask);
            if (unknown3 == 50 && !enabled) {
                z = true;
            }
            alarm.setUnused(z);
            payloadAlarms.put(Integer.valueOf(position), alarm);
        }
        List<id.icapps.savera.entities.Alarm> dbAlarms = DBHelper.getAlarms(getDevice());
        int numUpdatedAlarms = 0;
        for (id.icapps.savera.entities.Alarm alarm2 : dbAlarms) {
            int pos = alarm2.getPosition();
            Alarm updatedAlarm = payloadAlarms.get(Integer.valueOf(pos));
            boolean alarmNeedsUpdate = (updatedAlarm != null && alarm2.getUnused() == updatedAlarm.getUnused() && alarm2.getEnabled() == updatedAlarm.getEnabled() && alarm2.getSmartWakeup() == updatedAlarm.getSmartWakeup() && alarm2.getHour() == updatedAlarm.getHour() && alarm2.getMinute() == updatedAlarm.getMinute() && alarm2.getRepetition() == updatedAlarm.getRepetition()) ? false : true;
            if (alarmNeedsUpdate) {
                numUpdatedAlarms++;
                LOG.info("Updating alarm index={}, unused={}", Integer.valueOf(pos), Boolean.valueOf(updatedAlarm == null));
                alarm2.setUnused(updatedAlarm == null);
                if (updatedAlarm != null) {
                    alarm2.setEnabled(updatedAlarm.getEnabled());
                    alarm2.setUnused(updatedAlarm.getUnused());
                    alarm2.setSmartWakeup(updatedAlarm.getSmartWakeup());
                    alarm2.setHour(updatedAlarm.getHour());
                    alarm2.setMinute(updatedAlarm.getMinute());
                    alarm2.setRepetition(updatedAlarm.getRepetition());
                }
                DBHelper.store(alarm2);
            }
        }
        if (numUpdatedAlarms > 0) {
            Intent intent = new Intent(DeviceService.ACTION_SAVE_ALARMS);
            LocalBroadcastManager.getInstance(GBApplication.getContext()).sendBroadcast(intent);
        }
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    @Override // id.icapps.savera.service.serial.GBDeviceProtocol
    public byte[] encodeSendConfiguration(String str) {
        char c;
        SharedPreferences deviceSpecificSharedPrefs = GBApplication.getDeviceSpecificSharedPrefs(getDevice().getAddress());
        switch (str.hashCode()) {
            case -1666625704:
                if (str.equals(DeviceSettingsPreferenceConst.PREF_CLAP_HANDS_TO_WAKEUP_DEVICE)) {
                    c = 3;
                    break;
                }
                c = 65535;
                break;
            case -1243484176:
                if (str.equals(DeviceSettingsPreferenceConst.PREF_POWER_SAVING)) {
                    c = 4;
                    break;
                }
                c = 65535;
                break;
            case 1332624644:
                if (str.equals(DeviceSettingsPreferenceConst.PREF_TIMEFORMAT)) {
                    c = 2;
                    break;
                }
                c = 65535;
                break;
            case 1462664888:
                if (str.equals(DeviceSettingsPreferenceConst.PREF_DEVICE_NAME)) {
                    c = 0;
                    break;
                }
                c = 65535;
                break;
            case 1735689732:
                if (str.equals(DeviceSettingsPreferenceConst.PREF_SCREEN_BRIGHTNESS)) {
                    c = 1;
                    break;
                }
                c = 65535;
                break;
            default:
                c = 65535;
                break;
        }
        switch (c) {
            case 0:
                byte[] truncateToBytes = StringUtils.truncateToBytes(deviceSpecificSharedPrefs.getString(DeviceSettingsPreferenceConst.PREF_DEVICE_NAME, ""), 26);
                return encodeProtocol(ByteBuffer.allocate(truncateToBytes.length + 2).order(ByteOrder.LITTLE_ENDIAN).put(MakibesHR3Constants.CMD_SET_SEDENTARY_REMINDER).put((byte) truncateToBytes.length).put(truncateToBytes).array());
            case 1:
                byte b = (byte) deviceSpecificSharedPrefs.getInt(DeviceSettingsPreferenceConst.PREF_SCREEN_BRIGHTNESS, 50);
                LOG.debug("setting brightness to " + ((int) b));
                return encodeProtocol(new byte[]{MakibesHR3Constants.CMD_SET_PERSONAL_INFORMATION, b});
            case 2:
                return encodeProtocol(new byte[]{HPlusConstants.CMD_SET_GENDER, DeviceSettingsPreferenceConst.PREF_TIMEFORMAT_24H.equals(getDevicePrefs().getTimeFormat()) ? (byte) 1 : (byte) 0});
            case 3:
                return encodeProtocol(new byte[]{-89, deviceSpecificSharedPrefs.getBoolean(DeviceSettingsPreferenceConst.PREF_CLAP_HANDS_TO_WAKEUP_DEVICE, false) ? (byte) 1 : (byte) 0});
            case 4:
                return encodeProtocol(new byte[]{-78, deviceSpecificSharedPrefs.getBoolean(DeviceSettingsPreferenceConst.PREF_POWER_SAVING, false) ? (byte) 1 : (byte) 0});
            default:
                return super.encodeSendConfiguration(str);
        }
    }

    @Override // id.icapps.savera.service.serial.GBDeviceProtocol
    public byte[] encodeSetCallState(String number, String name, int command) {
        if (command == 3) {
            return null;
        }
        return encodeProtocol(new byte[]{80, (byte) (command == 2 ? 5 : 6)});
    }

    @Override // id.icapps.savera.service.serial.GBDeviceProtocol
    public byte[] encodeNotification(NotificationSpec notificationSpec) {
        byte iconID;
        if (!getDevicePrefs().getBoolean(DeviceSettingsPreferenceConst.PREF_SEND_APP_NOTIFICATIONS, true)) {
            LOG.debug("App notifications disabled - ignoring");
            return null;
        }
        switch (notificationSpec.type) {
            case KAKAO_TALK:
                iconID = 0;
                break;
            case INSTAGRAM:
                iconID = 1;
                break;
            case SNAPCHAT:
                iconID = 2;
                break;
            case FACEBOOK:
                iconID = 3;
                break;
            case TWITTER:
                iconID = 4;
                break;
            case WHATSAPP:
            case GENERIC_SMS:
                iconID = 8;
                break;
            case SKYPE:
                iconID = 9;
                break;
            case LINE:
                iconID = 10;
                break;
            case WECHAT:
                iconID = 11;
                break;
            case VIBER:
                iconID = 12;
                break;
            case GENERIC_ALARM_CLOCK:
                iconID = 17;
                break;
            default:
                iconID = 32;
                break;
        }
        return encodeProtocol(new byte[]{80, iconID});
    }

    @Override // id.icapps.savera.service.serial.GBDeviceProtocol
    public byte[] encodeSetTime() {
        Calendar now = BLETypeConversions.createCalendar();
        return encodeProtocol(new byte[]{24, (byte) (now.get(1) % 100), (byte) (now.get(1) / 100), (byte) (now.get(2) + 1), (byte) now.get(5), (byte) now.get(11), (byte) now.get(12), (byte) now.get(13)});
    }

    @Override // id.icapps.savera.service.serial.GBDeviceProtocol
    public byte[] encodeSetAlarms(ArrayList<? extends Alarm> alarms) {
        byte[] complete_command = new byte[0];
        Iterator<? extends Alarm> it = alarms.iterator();
        while (it.hasNext()) {
            Alarm alarm = it.next();
            byte[] cmd = {67, (byte) alarm.getPosition(), (byte) ((!alarm.getEnabled() || alarm.getUnused()) ? 0 : 1), (byte) alarm.getHour(), (byte) alarm.getMinute(), (byte) alarm.getRepetition(), 0, 0, 0, 0, (byte) (alarm.getUnused() ? 50 : 0)};
            complete_command = ArrayUtils.addAll(complete_command, encodeProtocol(cmd));
        }
        return complete_command;
    }

    @Override // id.icapps.savera.service.serial.GBDeviceProtocol
    public byte[] encodeSendWeather(WeatherSpec weatherSpec) {
        byte pixooWeatherCode = 0;
        if (weatherSpec.currentConditionCode >= 200 && weatherSpec.currentConditionCode <= 299) {
            pixooWeatherCode = 5;
        } else if (weatherSpec.currentConditionCode >= 300 && weatherSpec.currentConditionCode < 600) {
            pixooWeatherCode = 6;
        } else if (weatherSpec.currentConditionCode >= 600 && weatherSpec.currentConditionCode < 700) {
            pixooWeatherCode = 8;
        } else if (weatherSpec.currentConditionCode >= 700 && weatherSpec.currentConditionCode < 800) {
            pixooWeatherCode = 9;
        } else if (weatherSpec.currentConditionCode == 800) {
            pixooWeatherCode = 1;
        } else if (weatherSpec.currentConditionCode >= 801 && weatherSpec.currentConditionCode <= 804) {
            pixooWeatherCode = 3;
        }
        byte temp = (byte) (weatherSpec.currentTemp - 273);
        String units = GBApplication.getPrefs().getString(SettingsActivity.PREF_MEASUREMENT_SYSTEM, GBApplication.getContext().getString(C1661R.string.p_unit_metric));
        if (units.equals(GBApplication.getContext().getString(C1661R.string.p_unit_imperial))) {
            temp = (byte) WeatherUtils.celsiusToFahrenheit(temp);
        }
        return encodeProtocol(new byte[]{HPlusConstants.CMD_SET_WEATHER_STATE, temp, pixooWeatherCode});
    }

    private byte[] encodeDrawIcon(String packageName) {
        Drawable icon = NotificationUtils.getAppIcon(GBApplication.getContext(), packageName);
        if (icon == null) {
            LOG.warn("could not get icon for package: " + packageName);
            return null;
        }
        Bitmap bmp = BitmapUtil.toBitmap(icon);
        return encodeShowFrame(bmp);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public byte[] encodeShowFrame(Uri uri) {
        try {
            Bitmap bitmap = MediaStore.Images.Media.getBitmap(GBApplication.getContext().getContentResolver(), uri);
            return encodeShowFrame(bitmap);
        } catch (IOException e) {
            LOG.error("could not decode Image", (Throwable) e);
            return null;
        }
    }

    private byte[] encodeShowFrame(Bitmap bitmap) {
        Bitmap bmpResized = Bitmap.createBitmap(16, 16, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bmpResized);
        Rect rect = new Rect(0, 0, 16, 16);
        canvas.drawBitmap(bitmap, (Rect) null, rect, (Paint) null);
        HashSet<Integer> palette = new HashSet<>();
        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
                int pixel = bmpResized.getPixel(x, y);
                palette.add(Integer.valueOf(pixel));
            }
        }
        HashMap<Integer, Integer> paletteLookup = new HashMap<>();
        int index = 0;
        Iterator<Integer> it = palette.iterator();
        while (it.hasNext()) {
            paletteLookup.put(Integer.valueOf(it.next().intValue()), Integer.valueOf(index));
            index++;
        }
        int paletteMaxIndex = palette.size() - 1;
        int bpp = 1;
        while (true) {
            int i = paletteMaxIndex >> 1;
            paletteMaxIndex = i;
            if (i == 0) {
                break;
            }
            bpp++;
        }
        LOG.info("got palette of {} colors, will need {}bpp", Integer.valueOf(palette.size()), Integer.valueOf(bpp));
        byte[] header = {68, 0, 10, 10, 4, -86, ZeTimeConstants.CMD_DELETE_STEP_COUNT, 0, PebbleColor.Orange, 1, 0, (byte) palette.size()};
        int pixels_size = ((bpp * 16) * 16) / 8;
        byte[] pixels = new byte[pixels_size];
        ByteBuffer buf = ByteBuffer.allocate((palette.size() * 3) + header.length + pixels_size);
        buf.put(header);
        Iterator<Integer> it2 = palette.iterator();
        while (it2.hasNext()) {
            int color = it2.next().intValue();
            buf.put((byte) ((color >> 16) & 255));
            buf.put((byte) ((color >> 8) & 255));
            buf.put((byte) (color & 255));
        }
        int bitposition = 0;
        int y2 = 0;
        while (true) {
            if (y2 < 16) {
                Canvas canvas2 = canvas;
                int x2 = 0;
                for (int i2 = 16; x2 < i2; i2 = 16) {
                    int pixel2 = bmpResized.getPixel(x2, y2);
                    int index2 = paletteLookup.get(Integer.valueOf(pixel2)).intValue();
                    int pos = bitposition / 8;
                    Bitmap bmpResized2 = bmpResized;
                    int shift = bitposition % 8;
                    Rect rect2 = rect;
                    pixels[pos] = (byte) (pixels[pos] | ((byte) (index2 << shift)));
                    byte[] header2 = header;
                    if (shift + bpp > 8) {
                        int pos2 = pos + 1;
                        pixels[pos2] = (byte) (pixels[pos2] | ((byte) (index2 >> ((-shift) + 8))));
                    }
                    bitposition += bpp;
                    x2++;
                    bmpResized = bmpResized2;
                    header = header2;
                    rect = rect2;
                }
                y2++;
                canvas = canvas2;
            } else {
                buf.put(pixels);
                return encodeProtocol(buf.array());
            }
        }
    }

    private byte[] encodeClockModeCommand(int i, boolean z, boolean z2, boolean z3, boolean z4, int i2, int i3, int i4) {
        return encodeProtocol(new byte[]{Casio2C2DSupport.FEATURE_SETTING_FOR_USER_PROFILE, 0, 1, (byte) i, z ? (byte) 1 : (byte) 0, z2 ? (byte) 1 : (byte) 0, z3 ? (byte) 1 : (byte) 0, z4 ? (byte) 1 : (byte) 0, (byte) Math.min(i2, 127), (byte) Math.min(i3, 127), (byte) Math.min(i4, 127)});
    }

    private byte[] encodeAudioVisualisationModeCommand(int visualisationMode) {
        return encodeProtocol(new byte[]{Casio2C2DSupport.FEATURE_SETTING_FOR_USER_PROFILE, 4, (byte) visualisationMode});
    }

    private byte[] encodeEffectModeCommand(int effectMode) {
        return encodeProtocol(new byte[]{Casio2C2DSupport.FEATURE_SETTING_FOR_USER_PROFILE, 3, (byte) effectMode});
    }

    public byte[] encodeReqestAlarms() {
        return encodeProtocol(new byte[]{LiveviewConstants.MSG_GETSCREENMODE});
    }

    @Override // id.icapps.savera.service.serial.GBDeviceProtocol
    public byte[] encodeTestNewFunction() {
        return encodeDrawIcon(BuildConfig.APPLICATION_ID);
    }

    byte[] encodeProtocol(byte[] payload) {
        ByteBuffer msgBuf = ByteBuffer.allocate(payload.length + 6);
        msgBuf.order(ByteOrder.LITTLE_ENDIAN);
        msgBuf.put((byte) 1);
        msgBuf.putShort((short) (payload.length + 2));
        msgBuf.put(payload);
        short crc = (short) (((payload.length + 2) & 255) + ((payload.length + 2) >> 8));
        for (byte b : payload) {
            crc = (short) ((b & 255) + crc);
        }
        msgBuf.putShort(crc);
        msgBuf.put((byte) 2);
        return msgBuf.array();
    }
}
