package id.icapps.savera.service.devices.garmin.communicator.p006v2;

import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import android.content.Intent;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import id.icapps.savera.GBApplication;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.devices.garmin.GarminActivitySampleProvider;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.Device;
import id.icapps.savera.entities.GarminActivitySample;
import id.icapps.savera.entities.User;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.ActivityKind;
import id.icapps.savera.model.DeviceService;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.btle.actions.SetDeviceStateAction;
import id.icapps.savera.service.devices.garmin.GarminSupport;
import id.icapps.savera.service.devices.garmin.GarminTimeUtils;
import id.icapps.savera.service.devices.garmin.communicator.CobsCoDec;
import id.icapps.savera.service.devices.garmin.communicator.ICommunicator;
import id.icapps.savera.util.C2505GB;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Arrays;
import java.util.Date;
import java.util.UUID;
import org.apache.commons.lang3.ArrayUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes7.dex */
public class CommunicatorV2 implements ICommunicator {
    private static final long GADGETBRIDGE_CLIENT_ID = 2;
    private BluetoothGattCharacteristic characteristicReceive;
    private BluetoothGattCharacteristic characteristicSend;
    private final GarminSupport mSupport;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) CommunicatorV2.class);
    public static final String BASE_UUID = "6A4E%04X-667B-11E3-949A-0800200C9A66";
    public static final UUID UUID_SERVICE_GARMIN_ML_GFDI = UUID.fromString(String.format(BASE_UUID, 10240));
    private int gfdiHandle = 0;
    public int maxWriteSize = 20;
    private int realtimeHrHandle = 0;
    private boolean realtimeHrOneShot = false;
    private int realtimeStepsHandle = 0;
    private int previousSteps = -1;
    private int realtimeAccelHandle = 0;
    private int realtimeSpo2Handle = 0;
    private int realtimeRespirationHandle = 0;
    private int realtimeHrvHandle = 0;
    public final CobsCoDec cobsCoDec = new CobsCoDec();

    public CommunicatorV2(GarminSupport garminSupport) {
        this.mSupport = garminSupport;
    }

    @Override // id.icapps.savera.service.devices.garmin.communicator.ICommunicator
    public void onMtuChanged(int mtu) {
        this.maxWriteSize = mtu - 3;
    }

    @Override // id.icapps.savera.service.devices.garmin.communicator.ICommunicator
    public void initializeDevice(TransactionBuilder builder) {
        for (int i = 10256; i <= 10260; i++) {
            this.characteristicReceive = this.mSupport.getCharacteristic(UUID.fromString(String.format(BASE_UUID, Integer.valueOf(i))));
            this.characteristicSend = this.mSupport.getCharacteristic(UUID.fromString(String.format(BASE_UUID, Integer.valueOf(i + 16))));
            if (this.characteristicSend != null && this.characteristicReceive != null) {
                LOG.debug("Using characteristics receive/send = {}/{}", this.characteristicReceive.getUuid(), this.characteristicSend.getUuid());
                builder.notify(this.characteristicReceive, true);
                builder.write(this.characteristicSend, closeAllServices());
                return;
            }
        }
        LOG.warn("Failed to find any known ML characteristics");
        builder.add(new SetDeviceStateAction(this.mSupport.getDevice(), GBDevice.State.NOT_CONNECTED, this.mSupport.getContext()));
    }

    @Override // id.icapps.savera.service.devices.garmin.communicator.ICommunicator
    public void sendMessage(String taskName, byte[] message) {
        if (message == null) {
            return;
        }
        if (this.gfdiHandle == 0) {
            LOG.error("CANNOT SENT GFDI MESSAGE, HANDLE NOT YET SET. MESSAGE {}", message);
            return;
        }
        byte[] payload = this.cobsCoDec.encode(message);
        TransactionBuilder builder = new TransactionBuilder(taskName);
        int remainingBytes = payload.length;
        if (remainingBytes > this.maxWriteSize - 1) {
            int position = 0;
            while (remainingBytes > 0) {
                byte[] fragment = Arrays.copyOfRange(payload, position, Math.min(remainingBytes, this.maxWriteSize - 1) + position);
                builder.write(this.characteristicSend, ArrayUtils.addAll(new byte[]{(byte) this.gfdiHandle}, fragment));
                position += fragment.length;
                remainingBytes -= fragment.length;
            }
        } else {
            builder.write(this.characteristicSend, ArrayUtils.addAll(new byte[]{(byte) this.gfdiHandle}, payload));
        }
        builder.queue(this.mSupport.getQueue());
    }

    @Override // id.icapps.savera.service.devices.garmin.communicator.ICommunicator
    public boolean onCharacteristicChanged(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic) {
        if (!characteristic.getUuid().equals(this.characteristicReceive.getUuid())) {
            return false;
        }
        ByteBuffer message = ByteBuffer.wrap(characteristic.getValue()).order(ByteOrder.LITTLE_ENDIAN);
        byte handle = message.get();
        if (handle == 0) {
            processHandleManagement(message);
            return true;
        }
        if (this.gfdiHandle == handle) {
            processGfdi(message);
            return true;
        }
        if (this.realtimeHrHandle == handle) {
            processRealtimeHeartRate(message);
            return true;
        }
        if (this.realtimeStepsHandle == handle) {
            processRealtimeSteps(message);
            return true;
        }
        if (this.realtimeAccelHandle == handle) {
            processRealtimeAccelerometer(message);
            return true;
        }
        if (this.realtimeSpo2Handle == handle) {
            processRealtimeSpo2(message);
            return true;
        }
        if (this.realtimeRespirationHandle == handle) {
            processRealtimeRespiration(message);
            return true;
        }
        if (this.realtimeHrvHandle == handle) {
            processRealtimeHrv(message);
            return true;
        }
        LOG.warn("Got message for unknown handle {}: {}", Byte.valueOf(handle), C2505GB.hexdump(characteristic.getValue()));
        return true;
    }

    @Override // id.icapps.savera.service.devices.garmin.communicator.ICommunicator
    public void onHeartRateTest() {
        this.realtimeHrOneShot = true;
        if (this.realtimeHrHandle == 0) {
            new TransactionBuilder("heart rate test").write(this.characteristicSend, registerService(Service.REALTIME_HR, false)).queue(this.mSupport.getQueue());
        }
    }

    @Override // id.icapps.savera.service.devices.garmin.communicator.ICommunicator
    public void onEnableRealtimeHeartRateMeasurement(boolean enable) {
        toggleService(Service.REALTIME_HR, this.realtimeHrHandle, enable);
    }

    @Override // id.icapps.savera.service.devices.garmin.communicator.ICommunicator
    public void onEnableRealtimeSteps(boolean enable) {
        if (toggleService(Service.REALTIME_STEPS, this.realtimeStepsHandle, enable)) {
            this.previousSteps = -1;
        }
    }

    private boolean toggleService(Service service, int currentHandle, boolean enable) {
        if (enable && currentHandle == 0) {
            new TransactionBuilder(service + " = true").write(this.characteristicSend, registerService(service, false)).queue(this.mSupport.getQueue());
            return true;
        }
        if (enable || currentHandle == 0) {
            return false;
        }
        new TransactionBuilder(service + " = false").write(this.characteristicSend, closeService(service, currentHandle)).queue(this.mSupport.getQueue());
        return true;
    }

    private void processHandleManagement(ByteBuffer message) {
        byte type = message.get();
        long incomingClientID = message.getLong();
        if (incomingClientID != 2) {
            LOG.warn("Ignoring incoming message, client ID {} is not ours. Message: {}", Long.valueOf(incomingClientID), C2505GB.hexdump(message.array()));
            return;
        }
        RequestType requestType = RequestType.fromCode(type);
        if (requestType == null) {
            LOG.error("Unknown request type {}. Message: {}", Byte.valueOf(type), message.array());
            return;
        }
        switch (requestType) {
            case REGISTER_ML_REQ:
            case CLOSE_HANDLE_REQ:
            case CLOSE_ALL_REQ:
            case UNK_REQ:
                LOG.warn("Received handle request, expecting responses. Message: {}", message.array());
                return;
            case REGISTER_ML_RESP:
                short registeredServiceCode = message.getShort();
                Service registeredService = Service.fromCode(registeredServiceCode);
                byte status = message.get();
                if (registeredService == null) {
                    LOG.error("Got register response status={} for unknown service {}", Byte.valueOf(status), Short.valueOf(registeredServiceCode));
                    return;
                }
                if (status != 0) {
                    LOG.warn("Failed to register {}, status={}", registeredService, Byte.valueOf(status));
                    return;
                }
                int handle = message.get();
                int reliable = message.get();
                LOG.debug("Got register response for {}, handle={}, reliable={}", registeredService, Integer.valueOf(handle), Integer.valueOf(reliable));
                switch (registeredService) {
                    case GFDI:
                        this.gfdiHandle = handle;
                        return;
                    case REGISTRATION:
                    case REALTIME_CALORIES:
                    case REALTIME_INTENSITY:
                    case REALTIME_STRESS:
                    case REALTIME_BODY_BATTERY:
                    default:
                        return;
                    case REALTIME_HR:
                        this.realtimeHrHandle = handle;
                        return;
                    case REALTIME_STEPS:
                        this.realtimeStepsHandle = handle;
                        return;
                    case REALTIME_HRV:
                        this.realtimeHrvHandle = handle;
                        return;
                    case REALTIME_ACCELEROMETER:
                        this.realtimeAccelHandle = handle;
                        new TransactionBuilder("start realtime accel").write(this.characteristicSend, new byte[]{(byte) handle, 1}).queue(this.mSupport.getQueue());
                        return;
                    case REALTIME_SPO2:
                        this.realtimeSpo2Handle = handle;
                        return;
                    case REALTIME_RESPIRATION:
                        this.realtimeRespirationHandle = handle;
                        return;
                }
            case CLOSE_HANDLE_RESP:
                short serviceCode = message.getShort();
                Service service = Service.fromCode(serviceCode);
                LOG.debug("Received close handle response: service={}, handle={}, status={}", service, Integer.valueOf(message.get()), Byte.valueOf(message.get()));
                if (service != null) {
                    switch (service) {
                        case GFDI:
                            this.gfdiHandle = 0;
                            return;
                        case REGISTRATION:
                        case REALTIME_CALORIES:
                        case REALTIME_INTENSITY:
                        case REALTIME_STRESS:
                        case REALTIME_BODY_BATTERY:
                        default:
                            return;
                        case REALTIME_HR:
                            this.realtimeHrHandle = 0;
                            return;
                        case REALTIME_STEPS:
                            this.realtimeStepsHandle = 0;
                            return;
                        case REALTIME_HRV:
                            this.realtimeHrvHandle = 0;
                            return;
                        case REALTIME_ACCELEROMETER:
                            this.realtimeAccelHandle = 0;
                            return;
                        case REALTIME_SPO2:
                            this.realtimeSpo2Handle = 0;
                            return;
                        case REALTIME_RESPIRATION:
                            this.realtimeRespirationHandle = 0;
                            return;
                    }
                }
                return;
            case UNK_HANDLE:
            default:
                return;
            case CLOSE_ALL_RESP:
                LOG.debug("Received close all handles response. Message: {}", message.array());
                this.gfdiHandle = 0;
                this.realtimeHrHandle = 0;
                this.realtimeStepsHandle = 0;
                this.realtimeAccelHandle = 0;
                this.realtimeSpo2Handle = 0;
                this.realtimeRespirationHandle = 0;
                this.realtimeHrvHandle = 0;
                new TransactionBuilder("open GFDI").write(this.characteristicSend, registerService(Service.GFDI, false)).queue(this.mSupport.getQueue());
                return;
            case UNK_RESP:
                LOG.debug("Received unknown. Message: {}", message.array());
                return;
        }
    }

    private void processGfdi(ByteBuffer message) {
        byte[] partial = new byte[message.remaining()];
        message.get(partial);
        this.cobsCoDec.receivedBytes(partial);
        this.mSupport.onMessage(this.cobsCoDec.retrieveMessage());
    }

    private void processRealtimeHeartRate(ByteBuffer buf) {
        byte type = buf.get();
        int hr = buf.get();
        int resting = buf.get();
        LOG.debug("Got realtime HR: type={} hr={} resting={}", Byte.valueOf(type), Integer.valueOf(hr), Integer.valueOf(resting));
        if (hr > 0) {
            broadcastRealtimeActivity(hr, -1);
            if (this.realtimeHrOneShot && this.realtimeHrHandle != 0) {
                onEnableRealtimeHeartRateMeasurement(false);
            }
        }
    }

    private void processRealtimeSteps(ByteBuffer buf) {
        int steps = buf.getInt();
        int goal = buf.getInt();
        LOG.debug("Got realtime steps: steps={} goal={}", Integer.valueOf(steps), Integer.valueOf(goal));
        if (this.previousSteps == -1) {
            this.previousSteps = steps;
        }
        broadcastRealtimeActivity(-1, steps - this.previousSteps);
        this.previousSteps = steps;
    }

    private void processRealtimeAccelerometer(ByteBuffer message) {
        byte[] partial = new byte[message.remaining()];
        message.get(partial);
        LOG.debug("Got realtime accel: {}", C2505GB.hexdump(partial));
    }

    private void processRealtimeSpo2(ByteBuffer message) {
        int spo2 = message.get();
        int garminTs = message.getInt();
        LOG.debug("Got realtime SpO2 at {}: {}", new Date(GarminTimeUtils.garminTimestampToJavaMillis(garminTs)), Integer.valueOf(spo2));
    }

    private void processRealtimeRespiration(ByteBuffer message) {
        int breathsPerMinute = message.get();
        LOG.debug("Got realtime respiration: {}", Integer.valueOf(breathsPerMinute));
    }

    private void processRealtimeHrv(ByteBuffer message) {
        short rr = message.getShort();
        int unk = message.getInt();
        LOG.debug("Got realtime HRV: rr={}, unk={}", Short.valueOf(rr), Integer.valueOf(unk));
    }

    private byte[] closeAllServices() {
        ByteBuffer toSend = ByteBuffer.allocate(13).order(ByteOrder.LITTLE_ENDIAN);
        toSend.put((byte) 0);
        toSend.put((byte) RequestType.CLOSE_ALL_REQ.ordinal());
        toSend.putLong(2L);
        toSend.putShort((short) 0);
        return toSend.array();
    }

    private byte[] registerService(Service service, boolean reliable) {
        ByteBuffer toSend = ByteBuffer.allocate(13).order(ByteOrder.LITTLE_ENDIAN);
        toSend.put((byte) 0);
        toSend.put((byte) RequestType.REGISTER_ML_REQ.ordinal());
        toSend.putLong(2L);
        toSend.putShort(service.getCode());
        toSend.put((byte) (reliable ? 2 : 0));
        return toSend.array();
    }

    private byte[] closeService(Service service, int handle) {
        ByteBuffer toSend = ByteBuffer.allocate(13).order(ByteOrder.LITTLE_ENDIAN);
        toSend.put((byte) 0);
        toSend.put((byte) RequestType.CLOSE_HANDLE_REQ.ordinal());
        toSend.putLong(2L);
        toSend.putShort(service.getCode());
        toSend.put((byte) handle);
        return toSend.array();
    }

    private void broadcastRealtimeActivity(int hr, int steps) {
        try {
            DBHandler dbHandler = GBApplication.acquireDB();
            try {
                DaoSession session = dbHandler.getDaoSession();
                GBDevice gbDevice = this.mSupport.getDevice();
                Device device = DBHelper.getDevice(gbDevice, session);
                User user = DBHelper.getUser(session);
                GarminActivitySampleProvider provider = new GarminActivitySampleProvider(gbDevice, session);
                GarminActivitySample sample = provider.createActivitySample();
                sample.setDeviceId(device.getId().longValue());
                sample.setUserId(user.getId().longValue());
                sample.setTimestamp((int) (System.currentTimeMillis() / 1000));
                sample.setHeartRate(hr);
                sample.setSteps(steps);
                sample.setRawKind(ActivityKind.UNKNOWN.getCode());
                sample.setRawIntensity(-1);
                sample.setRawKind(ActivityKind.UNKNOWN.getCode());
                if (dbHandler != null) {
                    dbHandler.close();
                }
                Intent intent = new Intent(DeviceService.ACTION_REALTIME_SAMPLES).putExtra(GBDevice.EXTRA_DEVICE, this.mSupport.getDevice()).putExtra(DeviceService.EXTRA_REALTIME_SAMPLE, sample);
                LocalBroadcastManager.getInstance(this.mSupport.getContext()).sendBroadcast(intent);
            } finally {
            }
        } catch (Exception e) {
            LOG.error("Error creating activity sample", (Throwable) e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes7.dex */
    public enum RequestType {
        REGISTER_ML_REQ,
        REGISTER_ML_RESP,
        CLOSE_HANDLE_REQ,
        CLOSE_HANDLE_RESP,
        UNK_HANDLE,
        CLOSE_ALL_REQ,
        CLOSE_ALL_RESP,
        UNK_REQ,
        UNK_RESP;

        public static RequestType fromCode(int code) {
            for (RequestType requestType : values()) {
                if (requestType.ordinal() == code) {
                    return requestType;
                }
            }
            return null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes7.dex */
    public enum Service {
        GFDI(1),
        REGISTRATION(4),
        REALTIME_HR(6),
        REALTIME_STEPS(7),
        REALTIME_CALORIES(8),
        REALTIME_INTENSITY(10),
        REALTIME_HRV(12),
        REALTIME_STRESS(13),
        REALTIME_ACCELEROMETER(16),
        REALTIME_SPO2(19),
        REALTIME_BODY_BATTERY(20),
        REALTIME_RESPIRATION(21);

        private final short code;

        Service(int code) {
            this.code = (short) code;
        }

        public short getCode() {
            return this.code;
        }

        public static Service fromCode(int code) {
            for (Service service : values()) {
                if (service.code == code) {
                    return service;
                }
            }
            return null;
        }
    }
}
