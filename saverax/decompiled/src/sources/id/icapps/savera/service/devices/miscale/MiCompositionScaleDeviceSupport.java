package id.icapps.savera.service.devices.miscale;

import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import android.content.Intent;
import android.os.Parcelable;
import id.icapps.savera.GBApplication;
import id.icapps.savera.R;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.deviceevents.GBDeviceEventVersionInfo;
import id.icapps.savera.devices.miband.MiBandService;
import id.icapps.savera.devices.miscale.MiScaleSampleProvider;
import id.icapps.savera.entities.MiScaleWeightSample;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.service.btle.AbstractBTLEDeviceSupport;
import id.icapps.savera.service.btle.GattCharacteristic;
import id.icapps.savera.service.btle.GattService;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.btle.actions.SetDeviceStateAction;
import id.icapps.savera.service.btle.profiles.IntentListener;
import id.icapps.savera.service.btle.profiles.deviceinfo.DeviceInfo;
import id.icapps.savera.service.btle.profiles.deviceinfo.DeviceInfoProfile;
import id.icapps.savera.util.GB;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes5.dex */
public class MiCompositionScaleDeviceSupport extends AbstractBTLEDeviceSupport {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) MiCompositionScaleDeviceSupport.class);
    private final DeviceInfoProfile<MiCompositionScaleDeviceSupport> deviceInfoProfile;
    private final GBDeviceEventVersionInfo versionCmd;

    public MiCompositionScaleDeviceSupport() {
        super(LOG);
        this.versionCmd = new GBDeviceEventVersionInfo();
        addSupportedService(GattService.UUID_SERVICE_GENERIC_ACCESS);
        addSupportedService(GattService.UUID_SERVICE_GENERIC_ATTRIBUTE);
        addSupportedService(GattService.UUID_SERVICE_DEVICE_INFORMATION);
        addSupportedService(GattService.UUID_SERVICE_BODY_COMPOSITION);
        addSupportedService(UUID.fromString(MiBandService.UUID_SERVICE_WEIGHT_SERVICE));
        this.deviceInfoProfile = new DeviceInfoProfile<>(this);
        IntentListener mListener = new IntentListener() { // from class: id.icapps.savera.service.devices.miscale.MiCompositionScaleDeviceSupport$$ExternalSyntheticLambda0
            @Override // id.icapps.savera.service.btle.profiles.IntentListener
            public final void notify(Intent intent) {
                MiCompositionScaleDeviceSupport.this.m703x70282579(intent);
            }
        };
        this.deviceInfoProfile.addListener(mListener);
        addSupportedProfile(this.deviceInfoProfile);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$new$0$id-icapps-savera-service-devices-miscale-MiCompositionScaleDeviceSupport, reason: not valid java name */
    public /* synthetic */ void m703x70282579(Intent intent) {
        Parcelable deviceInfo;
        if (DeviceInfoProfile.ACTION_DEVICE_INFO.equals(intent.getAction()) && (deviceInfo = intent.getParcelableExtra(DeviceInfoProfile.EXTRA_DEVICE_INFO)) != null) {
            handleDeviceInfo((DeviceInfo) deviceInfo);
        }
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport
    protected TransactionBuilder initializeDevice(TransactionBuilder builder) {
        builder.add(new SetDeviceStateAction(getDevice(), GBDevice.State.INITIALIZING, getContext()));
        LOG.debug("Requesting Device Info!");
        this.deviceInfoProfile.requestDeviceInfo(builder);
        builder.add(new SetDeviceStateAction(getDevice(), GBDevice.State.INITIALIZED, getContext()));
        builder.setCallback(this);
        builder.notify(getCharacteristic(GattCharacteristic.UUID_CHARACTERISTIC_BODY_COMPOSITION_MEASUREMENT), true);
        return builder;
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.btle.GattCallback
    public boolean onCharacteristicChanged(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic) {
        if (super.onCharacteristicChanged(gatt, characteristic)) {
            return true;
        }
        UUID characteristicUUID = characteristic.getUuid();
        boolean stabilized = false;
        if (!characteristicUUID.equals(GattCharacteristic.UUID_CHARACTERISTIC_BODY_COMPOSITION_MEASUREMENT)) {
            return false;
        }
        byte[] data = characteristic.getValue();
        byte flags = data[1];
        if (testBit(flags, 5) && !testBit(flags, 7)) {
            stabilized = true;
        }
        if (stabilized) {
            int year = characteristic.getIntValue(18, 2).intValue();
            int month = characteristic.getIntValue(17, 4).intValue();
            int day = characteristic.getIntValue(17, 5).intValue();
            int hour = characteristic.getIntValue(17, 6).intValue();
            int minute = characteristic.getIntValue(17, 7).intValue();
            int second = characteristic.getIntValue(17, 8).intValue();
            Calendar c = GregorianCalendar.getInstance();
            c.set(year, month - 1, day, hour, minute, second);
            Date date = c.getTime();
            float weightKg = WeightMeasurement.weightToKg(characteristic.getIntValue(18, 11).intValue(), flags);
            handleWeightInfo(date, weightKg);
        }
        return true;
    }

    private boolean testBit(byte value, int offset) {
        return ((value >> offset) & 1) == 1;
    }

    private void handleDeviceInfo(DeviceInfo info) {
        LOG.debug("Device info: {}", info);
        this.versionCmd.hwVersion = info.getHardwareRevision();
        this.versionCmd.fwVersion = info.getSoftwareRevision();
        handleGBDeviceEvent(this.versionCmd);
    }

    private void handleWeightInfo(Date date, float weightKg) {
        GB.toast(getContext().getString(R.string.weight_kg, Float.valueOf(weightKg)), 0, 1);
        try {
            DBHandler db = GBApplication.acquireDB();
            try {
                MiScaleSampleProvider provider = new MiScaleSampleProvider(getDevice(), db.getDaoSession());
                Long userId = DBHelper.getUser(db.getDaoSession()).getId();
                Long deviceId = DBHelper.getDevice(getDevice(), db.getDaoSession()).getId();
                provider.addSample((MiScaleSampleProvider) new MiScaleWeightSample(date.getTime(), deviceId.longValue(), userId.longValue(), weightKg));
                if (db != null) {
                    db.close();
                }
            } finally {
            }
        } catch (Exception e) {
            LOG.error("Error saving weight sample", (Throwable) e);
        }
    }

    @Override // id.icapps.savera.service.DeviceSupport
    public boolean useAutoConnect() {
        return false;
    }
}
