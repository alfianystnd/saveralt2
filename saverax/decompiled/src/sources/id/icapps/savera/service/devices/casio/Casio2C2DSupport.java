package id.icapps.savera.service.devices.casio;

import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import android.content.Intent;
import android.content.SharedPreferences;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import id.icapps.savera.GBApplication;
import id.icapps.savera.Logging;
import id.icapps.savera.R;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.devices.casio.CasioConstants;
import id.icapps.savera.model.ActivityUser;
import id.icapps.savera.model.Alarm;
import id.icapps.savera.model.DeviceService;
import id.icapps.savera.model.Reminder;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.btle.actions.FunctionAction;
import id.icapps.savera.service.devices.casio.Casio2C2DSupport;
import id.icapps.savera.util.AlarmUtils;
import id.icapps.savera.util.BcdUtil;
import id.icapps.savera.util.GB;
import id.icapps.savera.util.preferences.DevicePrefs;
import j$.time.LocalDate;
import j$.time.ZoneId;
import j$.time.ZonedDateTime;
import j$.util.DateRetargetClass;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.slf4j.Logger;

/* loaded from: classes14.dex */
public abstract class Casio2C2DSupport extends CasioSupport {
    public static final byte FEATURE_ADVERTISE_PARAMETER_MANAGER = 59;
    public static final byte FEATURE_ALERT_LEVEL = 10;
    public static final byte FEATURE_APP_INFORMATION = 34;
    public static final byte FEATURE_BLE_FEATURES = 16;
    public static final byte FEATURE_CONNECTION_PARAMETER_MANAGER = 58;
    public static final byte FEATURE_CURRENT_TIME = 9;
    public static final byte FEATURE_CURRENT_TIME_MANAGER = 57;
    public static final byte FEATURE_DST_SETTING = 30;
    public static final byte FEATURE_DST_WATCH_STATE = 29;
    public static final byte FEATURE_MODULE_ID = 38;
    public static final byte FEATURE_REMINDER_TIME = 49;
    public static final byte FEATURE_REMINDER_TITLE = 48;
    public static final byte FEATURE_SERVICE_DISCOVERY_MANAGER = 71;
    public static final byte FEATURE_SETTING_FOR_ALM = 21;
    public static final byte FEATURE_SETTING_FOR_ALM2 = 22;
    public static final byte FEATURE_SETTING_FOR_BASIC = 19;
    public static final byte FEATURE_SETTING_FOR_BLE = 17;
    public static final byte FEATURE_SETTING_FOR_TARGET_VALUE = 67;
    public static final byte FEATURE_SETTING_FOR_USER_PROFILE = 69;
    public static final byte FEATURE_VERSION_INFORMATION = 32;
    public static final byte FEATURE_WATCH_CONDITION = 40;
    public static final byte FEATURE_WATCH_NAME = 35;
    public static final byte FEATURE_WORLD_CITY = 31;
    private static Logger LOG;
    DeviceAlarms deviceAlarms;
    HashMap<String, DevicePreference> devicePreferenceByName;
    DeviceReminders deviceReminders;
    ArrayList<DeviceSetting> deviceSettings;
    FeatureCache featureCache;
    LinkedList<RequestWithHandler> requests;

    /* loaded from: classes14.dex */
    interface AutoGetter {
        String get(DevicePrefs devicePrefs);
    }

    /* loaded from: classes14.dex */
    public interface ReadValuesHandler {
        boolean apply(byte[][] bArr);
    }

    /* loaded from: classes14.dex */
    public interface ResponseHandler {
        void handle(byte[] bArr);
    }

    /* loaded from: classes14.dex */
    public interface ResponsesHandler {
        void handle(FeatureResponses featureResponses);
    }

    /* loaded from: classes14.dex */
    public interface UpdateValuesHandler {
        void apply(byte[][] bArr);
    }

    public abstract DevicePreference[] supportedDevicePreferences();

    public Casio2C2DSupport(Logger logger) {
        super(logger);
        this.requests = new LinkedList<>();
        this.featureCache = new FeatureCache();
        this.deviceSettings = new ArrayList<>();
        this.deviceAlarms = new DeviceAlarms();
        this.deviceReminders = new DeviceReminders();
        this.devicePreferenceByName = new HashMap<>();
        this.deviceSettings.add(this.deviceAlarms);
        this.deviceSettings.add(this.deviceReminders);
        for (DevicePreference pref : supportedDevicePreferences()) {
            this.deviceSettings.add(pref);
            this.devicePreferenceByName.put(pref.getName(), pref);
        }
        LOG = logger;
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.DeviceSupport
    public boolean connect() {
        this.requests.clear();
        return super.connect();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport
    public TransactionBuilder initializeDevice(TransactionBuilder builder) {
        initializeDeviceSettings(builder);
        return builder;
    }

    public void writeAllFeatures(TransactionBuilder builder, byte[] arr) {
        if (!this.requests.isEmpty()) {
            LOG.warn("writing while waiting for a response may lead to incorrect received responses");
        }
        builder.write(getCharacteristic(CasioConstants.CASIO_ALL_FEATURES_CHARACTERISTIC_UUID), arr);
    }

    public void writeAllFeaturesRequest(TransactionBuilder builder, byte[] arr) {
        builder.write(getCharacteristic(CasioConstants.CASIO_READ_REQUEST_FOR_ALL_FEATURES_CHARACTERISTIC_UUID), arr);
    }

    /* loaded from: classes14.dex */
    public class FeatureResponses extends HashMap<FeatureRequest, byte[]> {
        public FeatureResponses() {
        }

        public byte[][] get(FeatureRequest[] requests) {
            byte[][] result = new byte[requests.length];
            for (int i = 0; i < requests.length; i++) {
                byte[] response = get(requests[i]);
                if (response == null) {
                    return null;
                }
                result[i] = response;
            }
            return result;
        }
    }

    /* loaded from: classes14.dex */
    public static class FeatureRequest {
        byte[] data;

        public FeatureRequest(byte arg0) {
            this.data = new byte[]{arg0};
        }

        public FeatureRequest(byte arg0, byte arg1) {
            this.data = new byte[]{arg0, arg1};
        }

        public static FeatureRequest parse(String str) {
            byte[] data = RequestWithData.parseData(str);
            if (data == null) {
                return null;
            }
            if (data.length == 1) {
                return new FeatureRequest(data[0]);
            }
            if (data.length != 2) {
                return null;
            }
            return new FeatureRequest(data[0], data[1]);
        }

        public byte[] getData() {
            return (byte[]) this.data.clone();
        }

        public int hashCode() {
            return Arrays.hashCode(this.data);
        }

        public boolean equals(Object o) {
            if (o == this) {
                return true;
            }
            if (!(o instanceof FeatureRequest)) {
                return false;
            }
            FeatureRequest fr = (FeatureRequest) o;
            return Arrays.equals(this.data, fr.data);
        }

        public boolean matches(byte[] response) {
            if (response.length > 2 && response[0] == 255 && response[1] == 129) {
                if (this.data.length < response.length - 2) {
                    return false;
                }
                for (int i = 2; i < response.length; i++) {
                    if (response[i] != this.data[i - 2]) {
                        return false;
                    }
                }
                return true;
            }
            if (response.length < this.data.length) {
                return false;
            }
            for (int i2 = 0; i2 < this.data.length; i2++) {
                if (response[i2] != this.data[i2]) {
                    return false;
                }
            }
            return true;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes14.dex */
    public static class RequestWithData {
        public byte[] data;
        public FeatureRequest request;

        public RequestWithData(FeatureRequest request, byte[] data) {
            this.request = request;
            this.data = data;
        }

        public static RequestWithData parse(String str) {
            String[] kv = str.split(";");
            if (kv.length != 2) {
                return null;
            }
            FeatureRequest request = FeatureRequest.parse(kv[0]);
            byte[] data = parseData(kv[1]);
            if (request == null || data == null) {
                return null;
            }
            return new RequestWithData(request, data);
        }

        public static byte[] parseData(String str) {
            if (!str.matches("\\A\\[[0-9]+(, [0-9]+)*\\]\\z")) {
                return null;
            }
            String[] strings = str.replace("[", "").replace("]", "").split(", ");
            byte[] result = new byte[strings.length];
            for (int i = 0; i < result.length; i++) {
                result[i] = (byte) Integer.parseInt(strings[i]);
            }
            return result;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes14.dex */
    public static class RequestWithHandler {
        public ResponseHandler handler;
        public FeatureRequest request;

        public RequestWithHandler(FeatureRequest request, ResponseHandler handler) {
            this.request = request;
            this.handler = handler;
        }
    }

    public void requestFeature(TransactionBuilder builder, final FeatureRequest request, final ResponseHandler handler) {
        builder.notify(getCharacteristic(CasioConstants.CASIO_ALL_FEATURES_CHARACTERISTIC_UUID), true);
        writeAllFeaturesRequest(builder, request.getData());
        builder.run(new FunctionAction.Function() { // from class: id.icapps.savera.service.devices.casio.Casio2C2DSupport$$ExternalSyntheticLambda1
            @Override // id.icapps.savera.service.btle.actions.FunctionAction.Function
            public final void apply(BluetoothGatt bluetoothGatt) {
                Casio2C2DSupport.this.m681xa6abcb89(request, handler, bluetoothGatt);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$requestFeature$0$id-icapps-savera-service-devices-casio-Casio2C2DSupport, reason: not valid java name */
    public /* synthetic */ void m681xa6abcb89(FeatureRequest request, ResponseHandler handler, BluetoothGatt gatt) {
        this.requests.add(new RequestWithHandler(request, handler));
    }

    public void requestFeatures(TransactionBuilder builder, Set<FeatureRequest> requests, final ResponsesHandler handler) {
        final FeatureResponses responses = new FeatureResponses();
        final HashSet<FeatureRequest> missing = new HashSet<>();
        Iterator<FeatureRequest> it = requests.iterator();
        while (it.hasNext()) {
            missing.add(it.next());
        }
        for (final FeatureRequest request : requests) {
            requestFeature(builder, request, new ResponseHandler() { // from class: id.icapps.savera.service.devices.casio.Casio2C2DSupport$$ExternalSyntheticLambda0
                @Override // id.icapps.savera.service.devices.casio.Casio2C2DSupport.ResponseHandler
                public final void handle(byte[] bArr) {
                    Casio2C2DSupport.lambda$requestFeatures$1(Casio2C2DSupport.FeatureResponses.this, request, missing, handler, bArr);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ void lambda$requestFeatures$1(FeatureResponses responses, FeatureRequest request, HashSet missing, ResponsesHandler handler, byte[] data) {
        responses.put(request, data);
        missing.remove(request);
        if (missing.isEmpty()) {
            handler.handle(responses);
        }
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.btle.GattCallback
    public boolean onCharacteristicChanged(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic) {
        UUID characteristicUUID = characteristic.getUuid();
        if (characteristicUUID.equals(CasioConstants.CASIO_ALL_FEATURES_CHARACTERISTIC_UUID)) {
            byte[] response = characteristic.getValue();
            Iterator<RequestWithHandler> it = this.requests.iterator();
            while (it.hasNext()) {
                RequestWithHandler rh = it.next();
                if (rh.request.matches(response)) {
                    it.remove();
                    rh.handler.handle(response);
                    return true;
                }
            }
            LOG.warn("unhandled response: " + Logging.formatBytes(response));
        }
        return super.onCharacteristicChanged(gatt, characteristic);
    }

    public void writeCurrentTime(TransactionBuilder builder, ZonedDateTime time) {
        byte[] arr = new byte[11];
        arr[0] = 9;
        byte[] tmp = prepareCurrentTime(time);
        System.arraycopy(tmp, 0, arr, 1, 10);
        writeAllFeatures(builder, arr);
    }

    /* loaded from: classes14.dex */
    public class FeatureCache {
        Map<FeatureRequest, byte[]> values = null;

        public FeatureCache() {
        }

        void load() {
            this.values = new HashMap();
            Set<String> serialized = GBApplication.getDeviceSpecificSharedPrefs(Casio2C2DSupport.this.gbDevice.getAddress()).getStringSet("casio_features_current_values", new HashSet());
            if (serialized == null) {
                return;
            }
            for (String str : serialized) {
                if (str != null) {
                    RequestWithData entry = RequestWithData.parse(str);
                    if (entry == null) {
                        Casio2C2DSupport.LOG.warn("invalid casio_features_current_values entry: " + str);
                    } else {
                        this.values.put(entry.request, entry.data);
                    }
                }
            }
        }

        public void save(SharedPreferences.Editor editor) {
            if (this.values == null) {
                return;
            }
            Set<String> serialized = new HashSet<>();
            for (Map.Entry<FeatureRequest, byte[]> entry : this.values.entrySet()) {
                serialized.add(Arrays.toString(entry.getKey().getData()) + ";" + Arrays.toString(entry.getValue()));
            }
            editor.putStringSet("casio_features_current_values", serialized);
        }

        public byte[] get(FeatureRequest request) {
            if (this.values == null) {
                load();
            }
            return this.values.get(request);
        }

        public byte[][] get(FeatureRequest[] requests) {
            byte[][] result = new byte[requests.length];
            for (int i = 0; i < requests.length; i++) {
                byte[] response = get(requests[i]);
                if (response == null) {
                    return null;
                }
                result[i] = response;
            }
            return result;
        }

        public void add(Map<FeatureRequest, byte[]> entries, SharedPreferences.Editor editor) {
            if (this.values == null) {
                load();
            }
            for (Map.Entry<FeatureRequest, byte[]> entry : entries.entrySet()) {
                this.values.put(entry.getKey(), entry.getValue());
            }
            save(editor);
        }
    }

    /* loaded from: classes14.dex */
    public abstract class DeviceSetting {
        public abstract FeatureRequest[] getFeatureRequests();

        public abstract boolean mergeValues(byte[][] bArr, byte[][] bArr2, SharedPreferences.Editor editor);

        public DeviceSetting() {
        }

        public final boolean mergeValues(byte[][] data, byte[][] previous, UpdateValuesHandler updateValues, ReadValuesHandler readValues) {
            boolean needsUpdating = false;
            if (previous != null) {
                byte[][] copies = new byte[previous.length];
                for (int i = 0; i < previous.length; i++) {
                    copies[i] = (byte[]) previous[i].clone();
                }
                updateValues.apply(copies);
                int i2 = 0;
                while (true) {
                    if (i2 >= previous.length) {
                        break;
                    }
                    if (Arrays.equals(previous[i2], copies[i2])) {
                        i2++;
                    } else {
                        needsUpdating = true;
                        break;
                    }
                }
            }
            if (!needsUpdating) {
                needsUpdating = readValues.apply(data);
            }
            if (needsUpdating) {
                updateValues.apply(data);
                return true;
            }
            return false;
        }
    }

    void initializeDeviceSettings(TransactionBuilder builder) {
        Set<FeatureRequest> deviceSettingFeatures = new LinkedHashSet<>();
        Iterator<DeviceSetting> it = this.deviceSettings.iterator();
        while (it.hasNext()) {
            DeviceSetting ds = it.next();
            deviceSettingFeatures.addAll(Arrays.asList(ds.getFeatureRequests()));
        }
        requestFeatures(builder, deviceSettingFeatures, new ResponsesHandler() { // from class: id.icapps.savera.service.devices.casio.Casio2C2DSupport$$ExternalSyntheticLambda2
            @Override // id.icapps.savera.service.devices.casio.Casio2C2DSupport.ResponsesHandler
            public final void handle(Casio2C2DSupport.FeatureResponses featureResponses) {
                Casio2C2DSupport.this.m680xc71969ad(featureResponses);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$initializeDeviceSettings$2$id-icapps-savera-service-devices-casio-Casio2C2DSupport, reason: not valid java name */
    public /* synthetic */ void m680xc71969ad(FeatureResponses responses) {
        LinkedHashSet<FeatureRequest> override = new LinkedHashSet<>();
        SharedPreferences.Editor editor = GBApplication.getDeviceSpecificSharedPrefs(this.gbDevice.getAddress()).edit();
        Iterator<DeviceSetting> it = this.deviceSettings.iterator();
        while (it.hasNext()) {
            DeviceSetting ds = it.next();
            FeatureRequest[] requests = ds.getFeatureRequests();
            byte[][] data = responses.get(requests);
            if (data != null) {
                byte[][] previous = this.featureCache.get(requests);
                if (ds.mergeValues(data, previous, editor)) {
                    override.addAll(Arrays.asList(requests));
                }
            }
        }
        this.featureCache.add(responses, editor);
        editor.apply();
        if (!override.isEmpty()) {
            ArrayList<byte[]> updatedSettings = new ArrayList<>();
            Iterator<FeatureRequest> it2 = override.iterator();
            while (it2.hasNext()) {
                FeatureRequest fr = it2.next();
                updatedSettings.add(responses.get(fr));
            }
            sendSettingsToDevice((byte[][]) updatedSettings.toArray(new byte[0]));
        }
    }

    void sendSettingsToDevice(byte[][] settings) {
        TransactionBuilder builder = createTransactionBuilder("DeviceSetting.write");
        for (byte[] data : settings) {
            writeAllFeatures(builder, data);
        }
        builder.run(new FunctionAction.Function() { // from class: id.icapps.savera.service.devices.casio.Casio2C2DSupport$$ExternalSyntheticLambda3
            @Override // id.icapps.savera.service.btle.actions.FunctionAction.Function
            public final void apply(BluetoothGatt bluetoothGatt) {
                Casio2C2DSupport.this.m682xc739d8c1(bluetoothGatt);
            }
        });
        builder.queue(getQueue());
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$sendSettingsToDevice$3$id-icapps-savera-service-devices-casio-Casio2C2DSupport, reason: not valid java name */
    public /* synthetic */ void m682xc739d8c1(BluetoothGatt gatt) {
        GB.toast(getContext(), getContext().getString(R.string.user_feedback_set_settings_ok), 0, 1);
    }

    /* loaded from: classes14.dex */
    public abstract class DeviceItems<Item> extends DeviceSetting {
        /* renamed from: updateValues */
        public abstract void m687x88cd3849(byte[][] bArr, List<? extends Item> list);

        public DeviceItems() {
            super();
        }

        public void onSet(ArrayList<? extends Item> items) {
            byte[][] currentValues;
            if (!Casio2C2DSupport.this.isInitialized() || (currentValues = Casio2C2DSupport.this.featureCache.get(getFeatureRequests())) == null) {
                return;
            }
            m687x88cd3849(currentValues, items);
            SharedPreferences.Editor editor = GBApplication.getDeviceSpecificSharedPrefs(Casio2C2DSupport.this.gbDevice.getAddress()).edit();
            Casio2C2DSupport.this.featureCache.save(editor);
            editor.apply();
            Casio2C2DSupport.this.sendSettingsToDevice(currentValues);
        }
    }

    /* loaded from: classes14.dex */
    public class DeviceAlarms extends DeviceItems<Alarm> {
        public DeviceAlarms() {
            super();
        }

        @Override // id.icapps.savera.service.devices.casio.Casio2C2DSupport.DeviceSetting
        public FeatureRequest[] getFeatureRequests() {
            int maxAlarms = Casio2C2DSupport.this.gbDevice.getDeviceCoordinator().getAlarmSlotCount(Casio2C2DSupport.this.gbDevice);
            if (maxAlarms == 0) {
                return new FeatureRequest[0];
            }
            if (maxAlarms == 1) {
                return new FeatureRequest[]{new FeatureRequest((byte) 21)};
            }
            return new FeatureRequest[]{new FeatureRequest((byte) 21), new FeatureRequest((byte) 22)};
        }

        @Override // id.icapps.savera.service.devices.casio.Casio2C2DSupport.DeviceItems
        /* renamed from: updateValues */
        public void m687x88cd3849(byte[][] data, List<? extends Alarm> alarms) {
            for (Alarm alarm : alarms) {
                m683x5889633a(data, alarm);
            }
        }

        /* renamed from: updateValues, reason: merged with bridge method [inline-methods] */
        public void m683x5889633a(byte[][] data, Alarm alarm) {
            int pos = alarm.getPosition();
            int alm = pos == 0 ? 0 : 1;
            int index = pos != 0 ? 1 + ((pos - 1) * 4) : 1;
            if (data.length <= alm || index + 4 > data[alm].length) {
                Casio2C2DSupport.LOG.error("alarm data too small");
            }
            updateValue(data[alm], index, alarm);
        }

        public void updateValue(byte[] data, int index, Alarm alarm) {
            if (alarm.getEnabled()) {
                data[index] = (byte) (data[index] | 64);
            } else {
                data[index] = (byte) (data[index] & (-65));
            }
            data[index + 2] = (byte) alarm.getHour();
            data[index + 3] = (byte) alarm.getMinute();
        }

        @Override // id.icapps.savera.service.devices.casio.Casio2C2DSupport.DeviceSetting
        public final boolean mergeValues(byte[][] data, byte[][] previous, SharedPreferences.Editor editor) {
            id.icapps.savera.entities.Alarm alarm;
            boolean changed = false;
            LinkedHashSet<Integer> foundAlarms = new LinkedHashSet<>();
            for (final id.icapps.savera.entities.Alarm alarm2 : DBHelper.getAlarms(Casio2C2DSupport.this.gbDevice)) {
                foundAlarms.add(Integer.valueOf(alarm2.getPosition()));
                if (mergeValues(data, previous, new UpdateValuesHandler() { // from class: id.icapps.savera.service.devices.casio.Casio2C2DSupport$DeviceAlarms$$ExternalSyntheticLambda0
                    @Override // id.icapps.savera.service.devices.casio.Casio2C2DSupport.UpdateValuesHandler
                    public final void apply(byte[][] bArr) {
                        Casio2C2DSupport.DeviceAlarms.this.m683x5889633a(alarm2, bArr);
                    }
                }, new ReadValuesHandler() { // from class: id.icapps.savera.service.devices.casio.Casio2C2DSupport$DeviceAlarms$$ExternalSyntheticLambda1
                    @Override // id.icapps.savera.service.devices.casio.Casio2C2DSupport.ReadValuesHandler
                    public final boolean apply(byte[][] bArr) {
                        return Casio2C2DSupport.DeviceAlarms.this.m684x9169c3d9(alarm2, bArr);
                    }
                })) {
                    changed = true;
                }
            }
            int maxAlarms = Casio2C2DSupport.this.gbDevice.getDeviceCoordinator().getAlarmSlotCount(Casio2C2DSupport.this.gbDevice);
            for (int i = 0; i < maxAlarms; i++) {
                if (!foundAlarms.contains(Integer.valueOf(i)) && (alarm = AlarmUtils.createDefaultAlarm(Casio2C2DSupport.this.gbDevice, i)) != null) {
                    readValues(data, alarm, true);
                }
            }
            return changed;
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        /* renamed from: lambda$mergeValues$1$id-icapps-savera-service-devices-casio-Casio2C2DSupport$DeviceAlarms, reason: not valid java name */
        public /* synthetic */ boolean m684x9169c3d9(id.icapps.savera.entities.Alarm alarm, byte[][] rData) {
            return readValues(rData, alarm, false);
        }

        public boolean readValues(byte[][] data, id.icapps.savera.entities.Alarm alarm, boolean forceStore) {
            int pos = alarm.getPosition();
            int alm = pos == 0 ? 0 : 1;
            int index = pos != 0 ? 1 + ((pos - 1) * 4) : 1;
            if (data.length <= alm || index + 4 > data[alm].length) {
                Casio2C2DSupport.LOG.error("alarm data too small");
            }
            return readValues(data[alm], index, alarm, forceStore);
        }

        public boolean readValues(byte[] data, int index, id.icapps.savera.entities.Alarm alarm, boolean forceStore) {
            boolean enabled = (data[index] & 64) == 64;
            byte hour = data[index + 2];
            byte minute = data[index + 3];
            if (forceStore || alarm.getEnabled() != enabled || alarm.getHour() != hour || alarm.getMinute() != minute) {
                alarm.setEnabled(enabled);
                alarm.setHour(hour);
                alarm.setMinute(minute);
                alarm.setRepetition(127);
                DBHelper.store(alarm);
                Intent intent = new Intent(DeviceService.ACTION_SAVE_ALARMS);
                LocalBroadcastManager.getInstance(Casio2C2DSupport.this.getContext()).sendBroadcast(intent);
            }
            return false;
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetAlarms(ArrayList<? extends Alarm> alarms) {
        this.deviceAlarms.onSet(alarms);
    }

    /* loaded from: classes14.dex */
    public class DeviceReminders extends DeviceItems<Reminder> {
        public DeviceReminders() {
            super();
        }

        @Override // id.icapps.savera.service.devices.casio.Casio2C2DSupport.DeviceSetting
        public FeatureRequest[] getFeatureRequests() {
            int maxReminders = Casio2C2DSupport.this.gbDevice.getDeviceCoordinator().getReminderSlotCount(Casio2C2DSupport.this.gbDevice);
            FeatureRequest[] requests = new FeatureRequest[maxReminders * 2];
            for (int i = 0; i < maxReminders; i++) {
                requests[i * 2] = new FeatureRequest((byte) 48, (byte) (i + 1));
                requests[(i * 2) + 1] = new FeatureRequest((byte) 49, (byte) (i + 1));
            }
            return requests;
        }

        @Override // id.icapps.savera.service.devices.casio.Casio2C2DSupport.DeviceItems
        /* renamed from: updateValues, reason: merged with bridge method [inline-methods] */
        public void m687x88cd3849(byte[][] data, List<? extends Reminder> reminders) {
            int maxReminders = Casio2C2DSupport.this.gbDevice.getDeviceCoordinator().getReminderSlotCount(Casio2C2DSupport.this.gbDevice);
            for (int i = 0; i < maxReminders; i++) {
                if (i < reminders.size()) {
                    updateValues(data, i, reminders.get(i));
                } else {
                    Arrays.fill(data[i * 2], 2, 20, (byte) 0);
                    Arrays.fill(data[(i * 2) + 1], 2, 10, (byte) 0);
                }
            }
        }

        public void updateValues(byte[][] data, int pos, Reminder reminder) {
            byte mode;
            byte[] message = reminder.getMessage().getBytes(StandardCharsets.US_ASCII);
            System.arraycopy(message, 0, data[pos * 2], 2, Math.min(message.length, 18));
            Arrays.fill(data[pos * 2], message.length + 2, 20, (byte) 0);
            LocalDate start = LocalDate.ofInstant(DateRetargetClass.toInstant(reminder.getDate()), ZoneId.of("UTC"));
            if (start.getYear() < 2000) {
                if (reminder.getRepetition() == 2) {
                    LocalDate first = LocalDate.of(ActivityUser.defaultUserCaloriesBurntGoal, 1, 1);
                    start = first.plusDays((start.getDayOfWeek().getValue() - first.getDayOfWeek().getValue()) % 7);
                } else {
                    start = start.withYear(ActivityUser.defaultUserCaloriesBurntGoal);
                }
            } else if (start.getYear() > 2099) {
                if (reminder.getRepetition() == 2) {
                    LocalDate last = LocalDate.of(2099, 31, 12);
                    start = last.minusDays((last.getDayOfWeek().getValue() - start.getDayOfWeek().getValue()) % 7);
                } else {
                    int dayOfMonth = start.getDayOfMonth();
                    start = start.withYear(2099);
                    if (start.getDayOfMonth() != dayOfMonth) {
                        start = start.withYear(2096);
                    }
                }
            }
            LocalDate end = start;
            byte weekdays = 0;
            switch (reminder.getRepetition()) {
                case 1:
                    mode = 11;
                    end = LocalDate.of(2099, 12, 31);
                    break;
                case 2:
                    mode = 5;
                    weekdays = (byte) (1 << (start.getDayOfWeek().getValue() % 7));
                    break;
                case 3:
                    mode = 17;
                    break;
                case 4:
                    mode = 9;
                    break;
                default:
                    mode = 1;
                    break;
            }
            data[(pos * 2) + 1][2] = mode;
            data[(pos * 2) + 1][3] = BcdUtil.toBcd8(start.getYear() - ActivityUser.defaultUserCaloriesBurntGoal);
            data[(pos * 2) + 1][4] = BcdUtil.toBcd8(start.getMonthValue());
            data[(pos * 2) + 1][5] = BcdUtil.toBcd8(start.getDayOfMonth());
            data[(pos * 2) + 1][6] = BcdUtil.toBcd8(end.getYear() - ActivityUser.defaultUserCaloriesBurntGoal);
            data[(pos * 2) + 1][7] = BcdUtil.toBcd8(end.getMonthValue());
            data[(pos * 2) + 1][8] = BcdUtil.toBcd8(end.getDayOfMonth());
            data[(pos * 2) + 1][9] = weekdays;
        }

        @Override // id.icapps.savera.service.devices.casio.Casio2C2DSupport.DeviceSetting
        public final boolean mergeValues(byte[][] data, byte[][] previous, SharedPreferences.Editor editor) {
            final List<? extends Reminder> reminders = DBHelper.getReminders(Casio2C2DSupport.this.gbDevice);
            return mergeValues(data, previous, new UpdateValuesHandler() { // from class: id.icapps.savera.service.devices.casio.Casio2C2DSupport$DeviceReminders$$ExternalSyntheticLambda0
                @Override // id.icapps.savera.service.devices.casio.Casio2C2DSupport.UpdateValuesHandler
                public final void apply(byte[][] bArr) {
                    Casio2C2DSupport.DeviceReminders.this.m687x88cd3849(reminders, bArr);
                }
            }, new ReadValuesHandler() { // from class: id.icapps.savera.service.devices.casio.Casio2C2DSupport$DeviceReminders$$ExternalSyntheticLambda1
                @Override // id.icapps.savera.service.devices.casio.Casio2C2DSupport.ReadValuesHandler
                public final boolean apply(byte[][] bArr) {
                    return Casio2C2DSupport.DeviceReminders.lambda$mergeValues$1(bArr);
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        public static /* synthetic */ boolean lambda$mergeValues$1(byte[][] rData) {
            return false;
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetReminders(ArrayList<? extends Reminder> reminders) {
        this.deviceReminders.onSet(reminders);
    }

    /* loaded from: classes14.dex */
    public abstract class DevicePreference extends DeviceSetting {
        byte feature;
        String name;

        public abstract boolean readValue(byte[] bArr, SharedPreferences.Editor editor);

        public abstract void updateValue(byte[] bArr);

        public DevicePreference() {
            super();
        }

        public final FeatureRequest getFeatureRequest() {
            return new FeatureRequest(this.feature);
        }

        @Override // id.icapps.savera.service.devices.casio.Casio2C2DSupport.DeviceSetting
        public final FeatureRequest[] getFeatureRequests() {
            return new FeatureRequest[]{getFeatureRequest()};
        }

        public final String getName() {
            return this.name;
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        /* renamed from: lambda$mergeValues$0$id-icapps-savera-service-devices-casio-Casio2C2DSupport$DevicePreference, reason: not valid java name */
        public /* synthetic */ void m685x436e13d3(byte[][] uData) {
            updateValue(uData[0]);
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        /* renamed from: lambda$mergeValues$1$id-icapps-savera-service-devices-casio-Casio2C2DSupport$DevicePreference, reason: not valid java name */
        public /* synthetic */ boolean m686x5ddf0cf2(SharedPreferences.Editor editor, byte[][] rData) {
            return readValue(rData[0], editor);
        }

        @Override // id.icapps.savera.service.devices.casio.Casio2C2DSupport.DeviceSetting
        public final boolean mergeValues(byte[][] data, byte[][] previous, final SharedPreferences.Editor editor) {
            return mergeValues(data, previous, new UpdateValuesHandler() { // from class: id.icapps.savera.service.devices.casio.Casio2C2DSupport$DevicePreference$$ExternalSyntheticLambda0
                @Override // id.icapps.savera.service.devices.casio.Casio2C2DSupport.UpdateValuesHandler
                public final void apply(byte[][] bArr) {
                    Casio2C2DSupport.DevicePreference.this.m685x436e13d3(bArr);
                }
            }, new ReadValuesHandler() { // from class: id.icapps.savera.service.devices.casio.Casio2C2DSupport$DevicePreference$$ExternalSyntheticLambda1
                @Override // id.icapps.savera.service.devices.casio.Casio2C2DSupport.ReadValuesHandler
                public final boolean apply(byte[][] bArr) {
                    return Casio2C2DSupport.DevicePreference.this.m686x5ddf0cf2(editor, bArr);
                }
            });
        }
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSendConfiguration(String config) {
        DevicePreference pref = this.devicePreferenceByName.get(config);
        if (pref == null) {
            LOG.warn("received configuration change for unsupported setting " + config);
            return;
        }
        if (!isInitialized()) {
            return;
        }
        byte[] currentValue = this.featureCache.get(pref.getFeatureRequest());
        if (currentValue == null) {
            LOG.error("unknown current watch value for config " + config);
            return;
        }
        pref.updateValue(currentValue);
        SharedPreferences.Editor editor = GBApplication.getDeviceSpecificSharedPrefs(this.gbDevice.getAddress()).edit();
        this.featureCache.save(editor);
        editor.apply();
        sendSettingsToDevice(new byte[][]{currentValue});
    }

    /* loaded from: classes14.dex */
    public class UnsignedByteDevicePreference extends DevicePreference {
        int index;

        public UnsignedByteDevicePreference() {
            super();
        }

        @Override // id.icapps.savera.service.devices.casio.Casio2C2DSupport.DevicePreference
        public void updateValue(byte[] data) {
            data[this.index] = (byte) getDevicePrefsValue();
        }

        @Override // id.icapps.savera.service.devices.casio.Casio2C2DSupport.DevicePreference
        public boolean readValue(byte[] data, SharedPreferences.Editor editor) {
            return setDevicePrefsValue(editor, data[this.index] & 255);
        }

        public int getDevicePrefsValue() {
            return Casio2C2DSupport.this.getDevicePrefs().getInt(this.name, -1);
        }

        public boolean setDevicePrefsValue(SharedPreferences.Editor editor, int value) {
            if (value != getDevicePrefsValue()) {
                editor.putString(this.name, Integer.toString(value));
                return false;
            }
            return false;
        }
    }

    /* loaded from: classes14.dex */
    public class BoolDevicePreference extends DevicePreference {
        int index;
        byte mask;

        public BoolDevicePreference() {
            super();
        }

        @Override // id.icapps.savera.service.devices.casio.Casio2C2DSupport.DevicePreference
        public void updateValue(byte[] data) {
            if (getDevicePrefsValue()) {
                int i = this.index;
                data[i] = (byte) (data[i] & (~this.mask));
            } else {
                int i2 = this.index;
                data[i2] = (byte) (data[i2] | this.mask);
            }
        }

        @Override // id.icapps.savera.service.devices.casio.Casio2C2DSupport.DevicePreference
        public boolean readValue(byte[] data, SharedPreferences.Editor editor) {
            if ((data[this.index] & this.mask) == 0) {
                return setDevicePrefsValue(editor, true);
            }
            return setDevicePrefsValue(editor, false);
        }

        public boolean getDevicePrefsValue() {
            return Casio2C2DSupport.this.getDevicePrefs().getBoolean(this.name, false);
        }

        public boolean setDevicePrefsValue(SharedPreferences.Editor editor, boolean value) {
            if (value != getDevicePrefsValue()) {
                editor.putBoolean(this.name, value);
                return false;
            }
            return false;
        }
    }

    /* loaded from: classes14.dex */
    public class InvertedBoolDevicePreference extends BoolDevicePreference {
        public InvertedBoolDevicePreference() {
            super();
        }

        @Override // id.icapps.savera.service.devices.casio.Casio2C2DSupport.BoolDevicePreference, id.icapps.savera.service.devices.casio.Casio2C2DSupport.DevicePreference
        public void updateValue(byte[] data) {
            if (getDevicePrefsValue()) {
                int i = this.index;
                data[i] = (byte) (data[i] | this.mask);
            } else {
                int i2 = this.index;
                data[i2] = (byte) (data[i2] & (~this.mask));
            }
        }

        @Override // id.icapps.savera.service.devices.casio.Casio2C2DSupport.BoolDevicePreference, id.icapps.savera.service.devices.casio.Casio2C2DSupport.DevicePreference
        public boolean readValue(byte[] data, SharedPreferences.Editor editor) {
            if ((data[this.index] & this.mask) == 0) {
                return setDevicePrefsValue(editor, false);
            }
            return setDevicePrefsValue(editor, true);
        }
    }

    /* loaded from: classes14.dex */
    public class AutoBoolDevicePreference extends BoolDevicePreference {
        String autoValue;
        String falseValue;
        AutoGetter getter;
        String trueValue;

        public AutoBoolDevicePreference() {
            super();
        }

        @Override // id.icapps.savera.service.devices.casio.Casio2C2DSupport.BoolDevicePreference
        public boolean getDevicePrefsValue() {
            return this.getter.get(Casio2C2DSupport.this.getDevicePrefs()).equals(this.trueValue);
        }

        @Override // id.icapps.savera.service.devices.casio.Casio2C2DSupport.BoolDevicePreference
        public boolean setDevicePrefsValue(SharedPreferences.Editor editor, boolean value) {
            String strValue = value ? this.trueValue : this.falseValue;
            if (!this.getter.get(Casio2C2DSupport.this.getDevicePrefs()).equals(strValue)) {
                if (Casio2C2DSupport.this.getDevicePrefs().getString(this.name, this.autoValue).equals(this.autoValue)) {
                    return true;
                }
                editor.putString(this.name, strValue);
                return false;
            }
            return false;
        }
    }

    /* loaded from: classes14.dex */
    public class TimeSyncPreference extends BoolDevicePreference {
        public TimeSyncPreference() {
            super();
            this.name = DeviceSettingsPreferenceConst.PREF_TIME_SYNC;
            this.feature = (byte) 17;
            this.index = 12;
            this.mask = Byte.MIN_VALUE;
        }
    }

    /* loaded from: classes14.dex */
    public class ConnectionDurationPreference extends UnsignedByteDevicePreference {
        public ConnectionDurationPreference() {
            super();
            this.name = DeviceSettingsPreferenceConst.PREF_CONNECTION_DURATION;
            this.feature = (byte) 17;
            this.index = 14;
        }

        @Override // id.icapps.savera.service.devices.casio.Casio2C2DSupport.UnsignedByteDevicePreference
        public int getDevicePrefsValue() {
            return Casio2C2DSupport.this.getDevicePrefs().getInt(this.name, -1);
        }

        @Override // id.icapps.savera.service.devices.casio.Casio2C2DSupport.UnsignedByteDevicePreference
        public boolean setDevicePrefsValue(SharedPreferences.Editor editor, int value) {
            if (value != getDevicePrefsValue()) {
                editor.putString(this.name, Integer.toString(value));
                return false;
            }
            return false;
        }
    }

    /* loaded from: classes14.dex */
    public class TimeFormatPreference extends AutoBoolDevicePreference {
        public TimeFormatPreference() {
            super();
            this.name = DeviceSettingsPreferenceConst.PREF_TIMEFORMAT;
            this.feature = (byte) 19;
            this.index = 1;
            this.mask = (byte) 1;
            this.getter = new AutoGetter() { // from class: id.icapps.savera.service.devices.casio.Casio2C2DSupport$TimeFormatPreference$$ExternalSyntheticLambda0
                @Override // id.icapps.savera.service.devices.casio.Casio2C2DSupport.AutoGetter
                public final String get(DevicePrefs devicePrefs) {
                    String timeFormat;
                    timeFormat = devicePrefs.getTimeFormat();
                    return timeFormat;
                }
            };
            this.autoValue = "auto";
            this.trueValue = DeviceSettingsPreferenceConst.PREF_TIMEFORMAT_12H;
            this.falseValue = DeviceSettingsPreferenceConst.PREF_TIMEFORMAT_24H;
        }
    }

    /* loaded from: classes14.dex */
    public class OperatingSoundPreference extends BoolDevicePreference {
        public OperatingSoundPreference() {
            super();
            this.name = DeviceSettingsPreferenceConst.PREF_OPERATING_SOUNDS;
            this.feature = (byte) 19;
            this.index = 1;
            this.mask = (byte) 2;
        }
    }

    /* loaded from: classes14.dex */
    public class AutoLightPreference extends BoolDevicePreference {
        public AutoLightPreference() {
            super();
            this.name = DeviceSettingsPreferenceConst.PREF_AUTOLIGHT;
            this.feature = (byte) 19;
            this.index = 1;
            this.mask = (byte) 4;
        }
    }

    /* loaded from: classes14.dex */
    public class PowerSavingPreference extends BoolDevicePreference {
        public PowerSavingPreference() {
            super();
            this.name = DeviceSettingsPreferenceConst.PREF_POWER_SAVING;
            this.feature = (byte) 19;
            this.index = 1;
            this.mask = (byte) 16;
        }
    }

    /* loaded from: classes14.dex */
    public class LongerLightDurationPreference extends InvertedBoolDevicePreference {
        public LongerLightDurationPreference() {
            super();
            this.name = DeviceSettingsPreferenceConst.PREF_LIGHT_DURATION_LONGER;
            this.feature = (byte) 19;
            this.index = 2;
            this.mask = (byte) 1;
        }
    }

    /* loaded from: classes14.dex */
    public class DayMonthOrderPreference extends AutoBoolDevicePreference {
        public DayMonthOrderPreference() {
            super();
            this.name = DeviceSettingsPreferenceConst.PREF_DATEFORMAT;
            this.feature = (byte) 19;
            this.index = 4;
            this.mask = (byte) 1;
            this.getter = new AutoGetter() { // from class: id.icapps.savera.service.devices.casio.Casio2C2DSupport$DayMonthOrderPreference$$ExternalSyntheticLambda0
                @Override // id.icapps.savera.service.devices.casio.Casio2C2DSupport.AutoGetter
                public final String get(DevicePrefs devicePrefs) {
                    String dateFormatDayMonthOrder;
                    dateFormatDayMonthOrder = devicePrefs.getDateFormatDayMonthOrder();
                    return dateFormatDayMonthOrder;
                }
            };
            this.autoValue = "auto";
            this.trueValue = DeviceSettingsPreferenceConst.PREF_DATEFORMAT_MONTH_DAY;
            this.falseValue = DeviceSettingsPreferenceConst.PREF_DATEFORMAT_DAY_MONTH;
        }
    }

    /* loaded from: classes14.dex */
    public class LanguagePreference extends UnsignedByteDevicePreference {
        String[] languages;

        public LanguagePreference() {
            super();
            this.name = DeviceSettingsPreferenceConst.PREF_LANGUAGE;
            this.feature = (byte) 19;
            this.index = 5;
            this.languages = new String[]{"en_US", "es_ES", "fr_FR", " de_DE", "it_IT", "ru_RU"};
        }

        @Override // id.icapps.savera.service.devices.casio.Casio2C2DSupport.UnsignedByteDevicePreference
        public int getDevicePrefsValue() {
            String value = Casio2C2DSupport.this.getDevicePrefs().getString(this.name, "auto");
            if (value.equals("auto")) {
                String lang = Locale.getDefault().getLanguage() + "_";
                for (int i = 0; i < this.languages.length; i++) {
                    if (this.languages[i].startsWith(lang)) {
                        int number = i;
                        return number;
                    }
                }
                return 0;
            }
            for (int i2 = 0; i2 < this.languages.length; i2++) {
                if (value.equals(this.languages[i2])) {
                    int number2 = i2;
                    return number2;
                }
            }
            return 0;
        }

        @Override // id.icapps.savera.service.devices.casio.Casio2C2DSupport.UnsignedByteDevicePreference
        public boolean setDevicePrefsValue(SharedPreferences.Editor editor, int value) {
            if (getDevicePrefsValue() != value) {
                if (Casio2C2DSupport.this.getDevicePrefs().getString(this.name, "auto").equals("auto")) {
                    return true;
                }
                if (value < this.languages.length) {
                    editor.putString(this.name, this.languages[value]);
                    return false;
                }
                editor.putString(this.name, "unknown");
                return false;
            }
            return false;
        }
    }

    /* loaded from: classes14.dex */
    public class HourlyChimePreference extends InvertedBoolDevicePreference {
        public HourlyChimePreference() {
            super();
            this.name = DeviceSettingsPreferenceConst.PREF_HOURLY_CHIME_ENABLE;
            this.feature = (byte) 21;
            this.index = 1;
            this.mask = Byte.MIN_VALUE;
        }
    }
}
