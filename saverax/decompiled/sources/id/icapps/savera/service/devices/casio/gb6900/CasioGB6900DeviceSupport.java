package id.icapps.savera.service.devices.casio.gb6900;

import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import android.bluetooth.BluetoothGattDescriptor;
import android.bluetooth.BluetoothGattService;
import android.content.SharedPreferences;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.deviceevents.GBDeviceEventCallControl;
import id.icapps.savera.deviceevents.GBDeviceEventFindPhone;
import id.icapps.savera.deviceevents.GBDeviceEventMusicControl;
import id.icapps.savera.devices.casio.CasioConstants;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.Alarm;
import id.icapps.savera.model.CallSpec;
import id.icapps.savera.model.MusicSpec;
import id.icapps.savera.model.MusicStateSpec;
import id.icapps.savera.model.NotificationSpec;
import id.icapps.savera.service.btle.GattService;
import id.icapps.savera.service.btle.ServerTransactionBuilder;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.devices.casio.CasioSupport;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.StringUtils;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Iterator;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import p010j$.time.ZonedDateTime;

/* loaded from: classes13.dex */
public class CasioGB6900DeviceSupport extends CasioSupport {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) CasioGB6900DeviceSupport.class);
    private static final int mCasioSleepTime = 50;
    private BluetoothGatt mBtGatt;
    private MusicSpec mBufferMusicSpec;
    private MusicStateSpec mBufferMusicStateSpec;
    private final ArrayList<BluetoothGattCharacteristic> mCasioCharacteristics;
    private CasioGB6900HandlerThread mHandlerThread;
    private CasioConstants.Model mModel;

    public CasioGB6900DeviceSupport() {
        super(LOG);
        this.mCasioCharacteristics = new ArrayList<>();
        this.mHandlerThread = null;
        this.mBufferMusicSpec = null;
        this.mBufferMusicStateSpec = null;
        this.mBtGatt = null;
        this.mModel = CasioConstants.Model.MODEL_CASIO_GENERIC;
        addSupportedService(GattService.UUID_SERVICE_IMMEDIATE_ALERT);
        addSupportedService(CasioConstants.CASIO_VIRTUAL_SERVER_SERVICE);
        addSupportedService(CasioConstants.ALERT_SERVICE_UUID);
        addSupportedService(CasioConstants.CASIO_IMMEDIATE_ALERT_SERVICE_UUID);
        addSupportedService(CasioConstants.CURRENT_TIME_SERVICE_UUID);
        addSupportedService(CasioConstants.WATCH_CTRL_SERVICE_UUID);
        addSupportedService(CasioConstants.CASIO_PHONE_ALERT_STATUS_SERVICE);
        addSupportedService(CasioConstants.MORE_ALERT_SERVICE_UUID);
        addSupportedService(CasioConstants.TX_POWER_SERVICE_UUID);
        addSupportedService(CasioConstants.LINK_LOSS_SERVICE);
        addSupportedService(CasioConstants.IMMEDIATE_ALERT_SERVICE_UUID);
        BluetoothGattService casioGATTService = new BluetoothGattService(CasioConstants.WATCH_CTRL_SERVICE_UUID, 0);
        BluetoothGattCharacteristic bluetoothGATTCharacteristic = new BluetoothGattCharacteristic(CasioConstants.KEY_CONTAINER_CHARACTERISTIC_UUID, 4, 16);
        bluetoothGATTCharacteristic.setValue(new byte[0]);
        BluetoothGattCharacteristic bluetoothGATTCharacteristic2 = new BluetoothGattCharacteristic(CasioConstants.NAME_OF_APP_CHARACTERISTIC_UUID, 2, 3);
        bluetoothGATTCharacteristic2.setValue(CasioConstants.MUSIC_MESSAGE.getBytes());
        BluetoothGattDescriptor bluetoothGattDescriptor = new BluetoothGattDescriptor(CasioConstants.CCC_DESCRIPTOR_UUID, 17);
        bluetoothGattDescriptor.setValue(BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE);
        bluetoothGATTCharacteristic2.addDescriptor(bluetoothGattDescriptor);
        casioGATTService.addCharacteristic(bluetoothGATTCharacteristic);
        casioGATTService.addCharacteristic(bluetoothGATTCharacteristic2);
        addSupportedServerService(casioGATTService);
    }

    @Override // id.icapps.savera.service.DeviceSupport
    public boolean useAutoConnect() {
        return true;
    }

    @Override // id.icapps.savera.service.devices.casio.CasioSupport, id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.service.DeviceSupport
    public boolean connectFirstTime() {
        C2505GB.toast(getContext(), "After first connect, disable and enable bluetooth on your Casio watch to really connect", 0, 1);
        this.mFirstConnect = true;
        return super.connect();
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.DeviceSupport
    public void dispose() {
        LOG.info("Dispose");
        close();
        super.dispose();
    }

    private void close() {
        if (this.mHandlerThread != null) {
            this.mHandlerThread.quit();
            this.mHandlerThread.interrupt();
            this.mHandlerThread = null;
        }
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.btle.GattCallback
    public void onServicesDiscovered(BluetoothGatt gatt) {
        this.mBtGatt = gatt;
        super.onServicesDiscovered(gatt);
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport
    protected TransactionBuilder initializeDevice(TransactionBuilder builder) {
        LOG.info("Initializing");
        if (this.mFirstConnect) {
            setInitialized();
            getDevice().setFirmwareVersion("N/A");
            getDevice().setFirmwareVersion2("N/A");
            builder.bond();
            return builder;
        }
        String name = this.gbDevice.getName();
        if (name.contains("5600B")) {
            this.mModel = CasioConstants.Model.MODEL_CASIO_5600B;
        } else if (name.contains("6900B")) {
            this.mModel = CasioConstants.Model.MODEL_CASIO_6900B;
        } else if (name.contains("STB-1000")) {
            this.mModel = CasioConstants.Model.MODEL_CASIO_STB1000;
        } else {
            this.mModel = CasioConstants.Model.MODEL_CASIO_GENERIC;
        }
        if (this.mModel != CasioConstants.Model.MODEL_CASIO_STB1000) {
            try {
                new InitOperation(this, builder).perform();
            } catch (IOException e) {
                C2505GB.toast(getContext(), "Initializing Casio watch failed", 0, 3, e);
            }
        }
        getDevice().setFirmwareVersion("N/A");
        getDevice().setFirmwareVersion2("N/A");
        builder.setCallback(this);
        configureWatch(builder);
        addCharacteristics();
        enableNotifications(builder, true);
        LOG.info("Initialization Done");
        return builder;
    }

    CasioConstants.Model getModel() {
        return this.mModel;
    }

    private void configureWatch(TransactionBuilder builder) {
        if (this.mBtGatt == null) {
            return;
        }
        SharedPreferences sharedPreferences = GBApplication.getDeviceSpecificSharedPrefs(getDevice().getAddress());
        boolean enable = sharedPreferences.getBoolean(DeviceSettingsPreferenceConst.PREF_DISCONNECTNOTIF_NOSHED, false);
        byte[] value = new byte[1];
        if (enable) {
            value[0] = 1;
        } else {
            value[0] = 0;
        }
        BluetoothGattService llService = this.mBtGatt.getService(CasioConstants.LINK_LOSS_SERVICE);
        BluetoothGattCharacteristic charact = llService.getCharacteristic(CasioConstants.ALERT_LEVEL_CHARACTERISTIC_UUID);
        builder.write(charact, value);
        builder.wait(50);
    }

    private void addCharacteristics() {
        this.mCasioCharacteristics.clear();
        this.mCasioCharacteristics.add(getCharacteristic(CasioConstants.CASIO_A_NOT_COM_SET_NOT));
        this.mCasioCharacteristics.add(getCharacteristic(CasioConstants.CASIO_A_NOT_W_REQ_NOT));
        this.mCasioCharacteristics.add(getCharacteristic(CasioConstants.ALERT_LEVEL_CHARACTERISTIC_UUID));
        this.mCasioCharacteristics.add(getCharacteristic(CasioConstants.RINGER_CONTROL_POINT));
    }

    public boolean enableNotifications(TransactionBuilder builder, boolean enable) {
        Iterator<BluetoothGattCharacteristic> it = this.mCasioCharacteristics.iterator();
        while (it.hasNext()) {
            BluetoothGattCharacteristic charact = it.next();
            builder.notify(charact, enable);
            builder.wait(50);
        }
        return true;
    }

    public void readTxPowerLevel() {
        try {
            TransactionBuilder builder = performInitialized("readTxPowerLevel");
            builder.read(getCharacteristic(CasioConstants.TX_POWER_LEVEL_CHARACTERISTIC_UUID));
            builder.queue(getQueue());
        } catch (IOException e) {
            LOG.warn("readTxPowerLevel failed: " + e.getMessage());
        }
    }

    private void writeCasioCurrentTime(TransactionBuilder builder) {
        byte[] arr = prepareCurrentTime(ZonedDateTime.now());
        BluetoothGattCharacteristic charact = getCharacteristic(CasioConstants.CURRENT_TIME_CHARACTERISTIC_UUID);
        if (charact != null) {
            charact.setWriteType(2);
            builder.write(charact, arr);
        } else {
            LOG.warn("Characteristic not found: CURRENT_TIME_CHARACTERISTIC_UUID");
        }
    }

    private void writeCasioLocalTimeInformation(TransactionBuilder builder) {
        Calendar cal = Calendar.getInstance();
        int zoneOffset = (int) TimeUnit.MILLISECONDS.toMinutes(cal.get(15));
        int dstOffset = (int) TimeUnit.MILLISECONDS.toMinutes(cal.get(16));
        byte byte0 = (byte) (zoneOffset / 15);
        byte byte1 = (byte) (dstOffset / 15);
        BluetoothGattCharacteristic charact = getCharacteristic(CasioConstants.LOCAL_TIME_CHARACTERISTIC_UUID);
        if (charact != null) {
            builder.write(charact, new byte[]{byte0, byte1});
        } else {
            LOG.warn("Characteristic not found: LOCAL_TIME_CHARACTERISTIC_UUID");
        }
    }

    private void writeCasioVirtualServerFeature(TransactionBuilder builder) {
        byte byte0 = (byte) (0 | 1);
        byte byte02 = (byte) (((byte) (((byte) (byte0 | 2)) | 4)) | 8);
        BluetoothGattCharacteristic charact = getCharacteristic(CasioConstants.CASIO_VIRTUAL_SERVER_FEATURES);
        if (charact != null) {
            builder.write(charact, new byte[]{byte02, 0});
        } else {
            LOG.warn("Characteristic not found: CASIO_VIRTUAL_SERVER_FEATURES");
        }
    }

    private boolean handleInitResponse(byte data) {
        switch (data) {
            case 1:
                LOG.info("Initialization done, setting state to INITIALIZED");
                if (this.mHandlerThread != null && this.mHandlerThread.isAlive()) {
                    this.mHandlerThread.quit();
                    this.mHandlerThread.interrupt();
                }
                this.mHandlerThread = new CasioGB6900HandlerThread(getDevice(), getContext(), this);
                this.mHandlerThread.start();
                this.gbDevice.setState(GBDevice.State.INITIALIZED);
                this.gbDevice.sendDeviceUpdateIntent(getContext());
                return true;
            default:
                LOG.warn("handleInitResponse: Error initializing device, received unexpected value: " + ((int) data));
                this.gbDevice.setState(GBDevice.State.NOT_CONNECTED);
                this.gbDevice.sendDeviceUpdateIntent(getContext());
                return true;
        }
    }

    private boolean handleTimeRequests(byte data) {
        switch (data) {
            case 1:
                try {
                    TransactionBuilder builder = createTransactionBuilder("writeCasioCurrentTime");
                    writeCasioCurrentTime(builder);
                    performConnected(builder.getTransaction());
                    return true;
                } catch (IOException e) {
                    LOG.warn("handleTimeRequests::writeCasioCurrentTime failed: " + e.getMessage());
                    return false;
                }
            case 2:
                try {
                    TransactionBuilder builder2 = createTransactionBuilder("writeCasioLocalTimeInformation");
                    writeCasioLocalTimeInformation(builder2);
                    performConnected(builder2.getTransaction());
                    return true;
                } catch (IOException e2) {
                    LOG.warn("handleTimeRequests::writeCasioLocalTimeInformation failed: " + e2.getMessage());
                    return false;
                }
            default:
                return false;
        }
    }

    private boolean handleServerFeatureRequests(byte data) {
        try {
            TransactionBuilder builder = createTransactionBuilder("writeCasioVirtualServerFeature");
            writeCasioVirtualServerFeature(builder);
            performConnected(builder.getTransaction());
            return true;
        } catch (IOException e) {
            LOG.warn("handleServerFeatureRequests failed: " + e.getMessage());
            return true;
        }
    }

    private boolean handleCasioCom(byte[] data, boolean handleTime) {
        if (data.length < 3) {
            LOG.warn("handleCasioCom failed: Received unexpected request (too short)");
            return false;
        }
        switch (data[0]) {
            case 0:
                boolean handled = handleInitResponse(data[2]);
                return handled;
            case 2:
                if (handleTime) {
                    boolean handled2 = handleTimeRequests(data[2]);
                    return handled2;
                }
                return true;
            case 7:
                boolean handled3 = handleServerFeatureRequests(data[2]);
                return handled3;
            default:
                return false;
        }
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.btle.GattCallback
    public boolean onCharacteristicRead(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic, int status) {
        UUID characteristicUUID = characteristic.getUuid();
        byte[] data = characteristic.getValue();
        if (data.length == 0) {
            return true;
        }
        if (characteristicUUID.equals(CasioConstants.TX_POWER_LEVEL_CHARACTERISTIC_UUID)) {
            StringBuilder str = new StringBuilder("onCharacteristicRead: Received power level: ");
            for (byte b : data) {
                str.append(String.format("0x%1x ", Byte.valueOf(b)));
            }
            LOG.info(str.toString());
            return true;
        }
        return super.onCharacteristicRead(gatt, characteristic, status);
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.btle.GattCallback
    public boolean onCharacteristicChanged(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic) {
        boolean handled = false;
        UUID characteristicUUID = characteristic.getUuid();
        byte[] data = characteristic.getValue();
        if (data.length == 0) {
            return true;
        }
        if (characteristicUUID.equals(CasioConstants.CASIO_A_NOT_W_REQ_NOT)) {
            handled = handleCasioCom(data, true);
        }
        if (characteristicUUID.equals(CasioConstants.CASIO_A_NOT_COM_SET_NOT)) {
            handled = handleCasioCom(data, false);
        }
        if (characteristicUUID.equals(CasioConstants.ALERT_LEVEL_CHARACTERISTIC_UUID)) {
            GBDeviceEventFindPhone findPhoneEvent = new GBDeviceEventFindPhone();
            if (data[0] == 2) {
                findPhoneEvent.event = GBDeviceEventFindPhone.Event.START;
            } else {
                findPhoneEvent.event = GBDeviceEventFindPhone.Event.STOP;
            }
            evaluateGBDeviceEvent(findPhoneEvent);
            handled = true;
        }
        if (characteristicUUID.equals(CasioConstants.RINGER_CONTROL_POINT)) {
            if (data[0] == 2) {
                GBDeviceEventCallControl callControlEvent = new GBDeviceEventCallControl();
                callControlEvent.event = GBDeviceEventCallControl.Event.IGNORE;
                evaluateGBDeviceEvent(callControlEvent);
            }
            handled = true;
        }
        if (handled) {
            return true;
        }
        LOG.info("Unhandled characteristic change: " + characteristicUUID + " code: " + String.format("0x%1x ...", Byte.valueOf(data[0])));
        return super.onCharacteristicChanged(gatt, characteristic);
    }

    private void showNotification(byte icon, String title, String message) {
        if (!isConnected()) {
            return;
        }
        try {
            TransactionBuilder builder = performInitialized("showNotification");
            byte[] titleBytes = title.getBytes(StandardCharsets.US_ASCII);
            int i = 18;
            if (titleBytes.length <= 18) {
                i = titleBytes.length;
            }
            int len = i;
            byte[] msg = new byte[len + 2];
            msg[0] = icon;
            msg[1] = 1;
            System.arraycopy(titleBytes, 0, msg, 2, len);
            builder.write(getCharacteristic(CasioConstants.ALERT_CHARACTERISTIC_UUID), msg);
            LOG.info("Showing notification, title: " + title + " message (not sent): " + message);
            builder.queue(getQueue());
        } catch (IOException e) {
            LOG.warn("showNotification failed: " + e.getMessage());
        }
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onNotification(NotificationSpec notificationSpec) {
        char c;
        byte icon;
        String notificationTitle = StringUtils.getFirstOf(notificationSpec.sender, notificationSpec.title);
        String genericType = notificationSpec.type.getGenericType();
        switch (genericType.hashCode()) {
            case 432585524:
                if (genericType.equals("generic_email")) {
                    c = 2;
                    break;
                }
                c = 65535;
                break;
            case 1099903729:
                if (genericType.equals("generic_sms")) {
                    c = 0;
                    break;
                }
                c = 65535;
                break;
            case 1314079910:
                if (genericType.equals("generic_calendar")) {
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
                icon = 5;
                break;
            case 1:
                icon = 7;
                break;
            case 2:
                icon = 1;
                break;
            default:
                icon = 13;
                break;
        }
        showNotification(icon, notificationTitle, notificationSpec.body);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetAlarms(ArrayList<? extends Alarm> alarms) {
        if (!isConnected()) {
            return;
        }
        try {
            new SetAlarmOperation(this, alarms).perform();
        } catch (IOException e) {
            LOG.error("Setting alarm failed: " + e.getMessage());
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetTime() {
        if (!isConnected()) {
            return;
        }
        try {
            TransactionBuilder builder = performInitialized("SetTime");
            writeCasioLocalTimeInformation(builder);
            writeCasioCurrentTime(builder);
            builder.queue(getQueue());
        } catch (IOException e) {
            LOG.warn("onSetTime failed: " + e.getMessage());
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetCallState(CallSpec callSpec) {
        switch (callSpec.command) {
            case 2:
                showNotification((byte) 3, callSpec.name, callSpec.number);
                return;
            default:
                LOG.info("not sending CallSpec since only CALL_INCOMING is handled");
                return;
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetMusicState(MusicStateSpec stateSpec) {
        if (stateSpec != this.mBufferMusicStateSpec) {
            this.mBufferMusicStateSpec = stateSpec;
            sendMusicInfo();
        }
    }

    private void sendMusicInfo() {
        if (!isConnected()) {
            return;
        }
        try {
            TransactionBuilder builder = performInitialized("sendMusicInfo");
            String info = "";
            if (this.mBufferMusicSpec.track != null && this.mBufferMusicSpec.track.length() > 0) {
                info = "" + this.mBufferMusicSpec.track;
            }
            if (this.mBufferMusicSpec.album != null && this.mBufferMusicSpec.album.length() > 0) {
                info = info + this.mBufferMusicSpec.album;
            }
            if (this.mBufferMusicSpec.artist != null && this.mBufferMusicSpec.artist.length() > 0) {
                info = info + this.mBufferMusicSpec.artist;
            }
            byte[] bInfo = info.getBytes(StandardCharsets.US_ASCII);
            int i = 17;
            if (bInfo.length <= 17) {
                i = bInfo.length;
            }
            int len = i;
            byte[] arr = new byte[len + 3];
            arr[0] = 0;
            arr[1] = 10;
            arr[2] = 1;
            System.arraycopy(bInfo, 0, arr, 3, len);
            builder.write(getCharacteristic(CasioConstants.MORE_ALERT_FOR_LONG_UUID), arr);
            builder.queue(getQueue());
        } catch (IOException e) {
            LOG.warn("sendMusicInfo failed: " + e.getMessage());
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetMusicInfo(MusicSpec musicSpec) {
        if (musicSpec != this.mBufferMusicSpec) {
            this.mBufferMusicSpec = musicSpec;
            sendMusicInfo();
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onFindDevice(boolean start) {
        if (isConnected() && this.mBtGatt != null && start) {
            try {
                TransactionBuilder builder = performInitialized("findDevice");
                byte[] value = {2};
                BluetoothGattService service = this.mBtGatt.getService(CasioConstants.IMMEDIATE_ALERT_SERVICE_UUID);
                BluetoothGattCharacteristic charact = service.getCharacteristic(CasioConstants.ALERT_LEVEL_CHARACTERISTIC_UUID);
                builder.write(charact, value);
                LOG.info("onFindDevice sent");
                builder.queue(getQueue());
            } catch (IOException e) {
                LOG.warn("showNotification failed: " + e.getMessage());
            }
        }
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.btle.GattServerCallback
    public boolean onCharacteristicReadRequest(BluetoothDevice device, int requestId, int offset, BluetoothGattCharacteristic characteristic) {
        if (!characteristic.getUuid().equals(CasioConstants.NAME_OF_APP_CHARACTERISTIC_UUID)) {
            LOG.warn("unexpected read request");
            return false;
        }
        LOG.info("will send response to read request from device: " + device.getAddress());
        try {
            ServerTransactionBuilder builder = performServer("sendNameOfApp");
            builder.writeServerResponse(device, requestId, 0, offset, CasioConstants.MUSIC_MESSAGE.getBytes());
            builder.queue(getQueue());
            return true;
        } catch (IOException e) {
            LOG.warn("sendMusicInfo failed: " + e.getMessage());
            return true;
        }
    }

    private GBDeviceEventMusicControl.Event parse5Button(int button) {
        switch (button) {
            case 1:
                GBDeviceEventMusicControl.Event event = GBDeviceEventMusicControl.Event.VOLUMEDOWN;
                return event;
            case 2:
                GBDeviceEventMusicControl.Event event2 = GBDeviceEventMusicControl.Event.PREVIOUS;
                return event2;
            case 3:
                GBDeviceEventMusicControl.Event event3 = GBDeviceEventMusicControl.Event.VOLUMEUP;
                return event3;
            case 4:
                GBDeviceEventMusicControl.Event event4 = GBDeviceEventMusicControl.Event.NEXT;
                return event4;
            case 5:
                GBDeviceEventMusicControl.Event event5 = GBDeviceEventMusicControl.Event.PLAYPAUSE;
                return event5;
            default:
                LOG.warn("Unhandled button received: " + button);
                GBDeviceEventMusicControl.Event event6 = GBDeviceEventMusicControl.Event.UNKNOWN;
                return event6;
        }
    }

    private GBDeviceEventMusicControl.Event parse3Button(int button) {
        switch (button) {
            case 1:
                GBDeviceEventMusicControl.Event event = GBDeviceEventMusicControl.Event.PLAYPAUSE;
                return event;
            case 2:
                GBDeviceEventMusicControl.Event event2 = GBDeviceEventMusicControl.Event.PREVIOUS;
                return event2;
            case 3:
                GBDeviceEventMusicControl.Event event3 = GBDeviceEventMusicControl.Event.NEXT;
                return event3;
            default:
                LOG.warn("Unhandled button received: " + button);
                GBDeviceEventMusicControl.Event event4 = GBDeviceEventMusicControl.Event.UNKNOWN;
                return event4;
        }
    }

    private GBDeviceEventMusicControl.Event parse2Button(int button) {
        switch (button) {
            case 1:
                GBDeviceEventMusicControl.Event event = GBDeviceEventMusicControl.Event.NEXT;
                return event;
            case 2:
                GBDeviceEventMusicControl.Event event2 = GBDeviceEventMusicControl.Event.PLAYPAUSE;
                return event2;
            default:
                LOG.warn("Unhandled button received: " + button);
                GBDeviceEventMusicControl.Event event3 = GBDeviceEventMusicControl.Event.UNKNOWN;
                return event3;
        }
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.btle.GattServerCallback
    public boolean onCharacteristicWriteRequest(BluetoothDevice device, int requestId, BluetoothGattCharacteristic characteristic, boolean preparedWrite, boolean responseNeeded, int offset, byte[] value) {
        GBDeviceEventMusicControl musicCmd = new GBDeviceEventMusicControl();
        if (!characteristic.getUuid().equals(CasioConstants.KEY_CONTAINER_CHARACTERISTIC_UUID)) {
            LOG.warn("unexpected write request");
            return false;
        }
        if ((value[0] & 3) == 0) {
            int button = value[1] & 15;
            LOG.info("Button pressed: " + button);
            switch (getModel()) {
                case MODEL_CASIO_5600B:
                    musicCmd.event = parse2Button(button);
                    break;
                case MODEL_CASIO_6900B:
                case MODEL_CASIO_GENERIC:
                    musicCmd.event = parse3Button(button);
                    break;
                case MODEL_CASIO_STB1000:
                    musicCmd.event = parse5Button(button);
                    break;
                default:
                    LOG.warn("Unhandled device");
                    return false;
            }
            evaluateGBDeviceEvent(musicCmd);
        } else {
            LOG.info("received from device: " + value.toString());
        }
        return true;
    }
}
