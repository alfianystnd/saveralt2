package id.icapps.savera.service;

import android.bluetooth.BluetoothAdapter;
import android.content.Context;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBException;
import id.icapps.savera.devices.DeviceCoordinator;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.DeviceType;
import id.icapps.savera.service.ServiceDeviceSupport;
import id.icapps.savera.service.devices.pebble.PebbleSupport;
import id.icapps.savera.util.C2505GB;
import java.lang.reflect.Constructor;
import java.util.EnumSet;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes14.dex */
public class DeviceSupportFactory {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) DeviceSupportFactory.class);
    private final BluetoothAdapter mBtAdapter = BluetoothAdapter.getDefaultAdapter();
    private final Context mContext;

    /* JADX INFO: Access modifiers changed from: package-private */
    public DeviceSupportFactory(Context context) {
        this.mContext = context;
    }

    public synchronized DeviceSupport createDeviceSupport(GBDevice device) throws GBException {
        DeviceSupport deviceSupport;
        String deviceAddress = device.getAddress();
        int indexFirstColon = deviceAddress.indexOf(":");
        if (indexFirstColon > 0) {
            if (indexFirstColon == deviceAddress.lastIndexOf(":")) {
                deviceSupport = createTCPDeviceSupport(device);
            } else {
                deviceSupport = createBTDeviceSupport(device);
            }
        } else {
            deviceSupport = createClassNameDeviceSupport(device);
        }
        if (deviceSupport != null) {
            return deviceSupport;
        }
        checkBtAvailability();
        return null;
    }

    private DeviceSupport createClassNameDeviceSupport(GBDevice device) throws GBException {
        String className = device.getAddress();
        try {
            Class<?> deviceSupportClass = Class.forName(className);
            Constructor<?> constructor = deviceSupportClass.getConstructor(new Class[0]);
            DeviceSupport support = (DeviceSupport) constructor.newInstance(new Object[0]);
            support.setContext(device, null, this.mContext);
            return support;
        } catch (ClassNotFoundException e) {
            return null;
        } catch (Exception e2) {
            throw new GBException("Error creating DeviceSupport instance for " + className, e2);
        }
    }

    private void checkBtAvailability() {
        if (this.mBtAdapter == null) {
            C2505GB.toast(this.mContext.getString(C1661R.string.bluetooth_is_not_supported_), 0, 2);
        } else if (!this.mBtAdapter.isEnabled()) {
            C2505GB.toast(this.mContext.getString(C1661R.string.bluetooth_is_disabled_), 0, 2);
        }
    }

    private ServiceDeviceSupport createServiceDeviceSupport(GBDevice device) throws GBException {
        DeviceCoordinator coordinator = device.getDeviceCoordinator();
        Class supportClass = coordinator.getDeviceSupportClass();
        try {
            Constructor supportConstructor = supportClass.getConstructor(DeviceType.class);
            DeviceSupport supportInstance = supportConstructor.newInstance(device.getType());
            return new ServiceDeviceSupport(supportInstance, coordinator.getInitialFlags());
        } catch (NoSuchMethodException e) {
            try {
                DeviceSupport supportInstance2 = supportClass.newInstance();
                return new ServiceDeviceSupport(supportInstance2, coordinator.getInitialFlags());
            } catch (ReflectiveOperationException e2) {
                LOG.error("error calling DeviceSupport constructor with zero arguments");
                throw new GBException(e2);
            }
        } catch (ReflectiveOperationException e3) {
            LOG.error("error calling DeviceSupport constructor with argument 'DeviceType'");
            throw new GBException(e3);
        }
    }

    private DeviceSupport createBTDeviceSupport(GBDevice gbDevice) throws GBException {
        if (this.mBtAdapter != null && this.mBtAdapter.isEnabled()) {
            try {
                DeviceSupport deviceSupport = createServiceDeviceSupport(gbDevice);
                if (deviceSupport != null) {
                    deviceSupport.setContext(gbDevice, this.mBtAdapter, this.mContext);
                    return deviceSupport;
                }
                return null;
            } catch (Exception e) {
                throw new GBException(this.mContext.getString(C1661R.string.cannot_connect_bt_address_invalid_), e);
            }
        }
        return null;
    }

    private DeviceSupport createTCPDeviceSupport(GBDevice gbDevice) throws GBException {
        try {
            DeviceSupport deviceSupport = new ServiceDeviceSupport(new PebbleSupport(), EnumSet.of(ServiceDeviceSupport.Flags.BUSY_CHECKING));
            deviceSupport.setContext(gbDevice, this.mBtAdapter, this.mContext);
            return deviceSupport;
        } catch (Exception e) {
            throw new GBException("cannot connect to " + gbDevice, e);
        }
    }
}
