package id.icapps.savera.service.devices.casio.gwb5600;

import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import id.icapps.savera.deviceevents.GBDeviceEventFindPhone;
import id.icapps.savera.devices.casio.CasioConstants;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.btle.actions.SetDeviceStateAction;
import id.icapps.savera.service.devices.casio.Casio2C2DSupport;
import j$.time.Instant;
import j$.time.ZoneId;
import j$.time.ZonedDateTime;
import j$.time.format.TextStyle;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes8.dex */
public class CasioGWB5600DeviceSupport extends Casio2C2DSupport {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) CasioGWB5600DeviceSupport.class);

    public CasioGWB5600DeviceSupport() {
        super(LOG);
    }

    @Override // id.icapps.savera.service.devices.casio.Casio2C2DSupport
    public Casio2C2DSupport.DevicePreference[] supportedDevicePreferences() {
        return new Casio2C2DSupport.DevicePreference[]{new Casio2C2DSupport.LanguagePreference(), new Casio2C2DSupport.TimeFormatPreference(), new Casio2C2DSupport.DayMonthOrderPreference(), new Casio2C2DSupport.OperatingSoundPreference(), new Casio2C2DSupport.HourlyChimePreference(), new Casio2C2DSupport.AutoLightPreference(), new Casio2C2DSupport.LongerLightDurationPreference(), new Casio2C2DSupport.PowerSavingPreference(), new Casio2C2DSupport.ConnectionDurationPreference(), new Casio2C2DSupport.TimeSyncPreference()};
    }

    @Override // id.icapps.savera.service.DeviceSupport
    public boolean useAutoConnect() {
        return false;
    }

    @Override // id.icapps.savera.service.devices.casio.CasioSupport, id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.service.DeviceSupport
    public boolean connectFirstTime() {
        setAutoReconnect(true);
        return connect();
    }

    @Override // id.icapps.savera.service.devices.casio.Casio2C2DSupport, id.icapps.savera.service.btle.AbstractBTLEDeviceSupport
    protected TransactionBuilder initializeDevice(TransactionBuilder builder) {
        if (getCharacteristic(CasioConstants.CASIO_READ_REQUEST_FOR_ALL_FEATURES_CHARACTERISTIC_UUID) == null || getCharacteristic(CasioConstants.CASIO_ALL_FEATURES_CHARACTERISTIC_UUID) == null) {
            LOG.info("Reconnecting to discover characteristics");
            disconnect();
            connect();
            return builder;
        }
        builder.add(new SetDeviceStateAction(getDevice(), GBDevice.State.INITIALIZING, getContext()));
        super.initializeDevice(builder);
        requestFeature(builder, new Casio2C2DSupport.FeatureRequest((byte) 16), new Casio2C2DSupport.ResponseHandler() { // from class: id.icapps.savera.service.devices.casio.gwb5600.CasioGWB5600DeviceSupport$$ExternalSyntheticLambda1
            @Override // id.icapps.savera.service.devices.casio.Casio2C2DSupport.ResponseHandler
            public final void handle(byte[] bArr) {
                CasioGWB5600DeviceSupport.this.m688x8a663a70(bArr);
            }
        });
        return builder;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$initializeDevice$0$id-icapps-savera-service-devices-casio-gwb5600-CasioGWB5600DeviceSupport, reason: not valid java name */
    public /* synthetic */ void m688x8a663a70(byte[] data) {
        if (data.length > 8 && data[8] == 2) {
            setInitialized();
        } else {
            requestWorldClocks();
        }
    }

    private void requestWorldClocks() {
        TransactionBuilder builder = createTransactionBuilder("requestWorldClocks");
        HashSet<Casio2C2DSupport.FeatureRequest> requests = new HashSet<>();
        for (byte i = 0; i < 6; i = (byte) (i + 1)) {
            requests.addAll(CasioGWB5600TimeZone.requests(i));
        }
        requestFeatures(builder, requests, new Casio2C2DSupport.ResponsesHandler() { // from class: id.icapps.savera.service.devices.casio.gwb5600.CasioGWB5600DeviceSupport$$ExternalSyntheticLambda0
            @Override // id.icapps.savera.service.devices.casio.Casio2C2DSupport.ResponsesHandler
            public final void handle(Casio2C2DSupport.FeatureResponses featureResponses) {
                CasioGWB5600DeviceSupport.this.m689x46f0a54d(featureResponses);
            }
        });
        builder.queue(getQueue());
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$requestWorldClocks$1$id-icapps-savera-service-devices-casio-gwb5600-CasioGWB5600DeviceSupport, reason: not valid java name */
    public /* synthetic */ void m689x46f0a54d(Casio2C2DSupport.FeatureResponses responses) {
        TransactionBuilder clockBuilder = createTransactionBuilder("setClocks");
        setClocks(clockBuilder, responses);
        clockBuilder.add(new SetDeviceStateAction(getDevice(), GBDevice.State.INITIALIZED, getContext()));
        clockBuilder.queue(getQueue());
    }

    private void setClocks(TransactionBuilder builder, Map<Casio2C2DSupport.FeatureRequest, byte[]> responses) {
        ZoneId tz = ZoneId.systemDefault();
        Instant now = Instant.now().plusSeconds(2L);
        CasioGWB5600TimeZone[] timezones = {CasioGWB5600TimeZone.fromZoneId(tz, now, tz.getDisplayName(TextStyle.SHORT, Locale.getDefault())), CasioGWB5600TimeZone.fromWatchResponses(responses, 1), CasioGWB5600TimeZone.fromWatchResponses(responses, 2), CasioGWB5600TimeZone.fromWatchResponses(responses, 3), CasioGWB5600TimeZone.fromWatchResponses(responses, 4), CasioGWB5600TimeZone.fromWatchResponses(responses, 5)};
        for (int i = 5; i >= 0; i--) {
            if (i % 2 == 0) {
                writeAllFeatures(builder, CasioGWB5600TimeZone.dstWatchStateBytes(i, timezones[i], i + 1, timezones[i + 1]));
            }
            writeAllFeatures(builder, timezones[i].dstSettingBytes(i));
            writeAllFeatures(builder, timezones[i].worldCityBytes(i));
        }
        writeCurrentTime(builder, ZonedDateTime.ofInstant(now, tz));
    }

    @Override // id.icapps.savera.service.devices.casio.Casio2C2DSupport, id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.btle.GattCallback
    public boolean onCharacteristicChanged(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic) {
        UUID characteristicUUID = characteristic.getUuid();
        byte[] data = characteristic.getValue();
        if (data.length == 0) {
            return true;
        }
        if (characteristicUUID.equals(CasioConstants.CASIO_ALL_FEATURES_CHARACTERISTIC_UUID) && data[0] == 10) {
            GBDeviceEventFindPhone event = new GBDeviceEventFindPhone();
            if (data[1] == 2) {
                event.event = GBDeviceEventFindPhone.Event.START_VIBRATE;
            } else {
                event.event = GBDeviceEventFindPhone.Event.STOP;
            }
            evaluateGBDeviceEvent(event);
            return true;
        }
        return super.onCharacteristicChanged(gatt, characteristic);
    }
}
