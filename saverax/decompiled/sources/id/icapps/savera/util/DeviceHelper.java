package id.icapps.savera.util;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.content.Context;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.GBException;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.devices.DeviceCoordinator;
import id.icapps.savera.entities.Device;
import id.icapps.savera.entities.DeviceAttributes;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.impl.GBDeviceCandidate;
import id.icapps.savera.model.BatteryConfig;
import id.icapps.savera.model.DeviceType;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.ToIntFunction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import p010j$.util.Comparator;

/* loaded from: classes3.dex */
public class DeviceHelper {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) DeviceHelper.class);
    private static final DeviceHelper instance = new DeviceHelper();
    private DeviceType[] orderedDeviceTypes = null;
    private final HashMap<String, DeviceType> deviceTypeCache = new HashMap<>();

    public static DeviceHelper getInstance() {
        return instance;
    }

    public GBDevice findAvailableDevice(String deviceAddress, Context context) {
        Set<GBDevice> availableDevices = getAvailableDevices(context);
        for (GBDevice availableDevice : availableDevices) {
            if (deviceAddress.equals(availableDevice.getAddress())) {
                return availableDevice;
            }
        }
        return null;
    }

    public Set<GBDevice> getAvailableDevices(Context context) {
        BluetoothAdapter btAdapter = BluetoothAdapter.getDefaultAdapter();
        if (btAdapter == null) {
            C2505GB.toast(context, context.getString(C1661R.string.bluetooth_is_not_supported_), 0, 2);
        } else if (!btAdapter.isEnabled()) {
            C2505GB.toast(context, context.getString(C1661R.string.bluetooth_is_disabled_), 0, 2);
        }
        Set<GBDevice> availableDevices = new LinkedHashSet<>(getDatabaseDevices());
        GBApplication.getPrefs();
        return availableDevices;
    }

    public GBDevice toSupportedDevice(BluetoothDevice device) {
        GBDeviceCandidate candidate = new GBDeviceCandidate(device, (short) 0, device.getUuids());
        candidate.refreshNameIfUnknown();
        return toSupportedDevice(candidate);
    }

    public GBDevice toSupportedDevice(GBDeviceCandidate candidate) {
        DeviceType resolvedType = resolveDeviceType(candidate);
        return resolvedType.getDeviceCoordinator().createDevice(candidate, resolvedType);
    }

    private DeviceType[] getOrderedDeviceTypes() {
        if (this.orderedDeviceTypes == null) {
            ArrayList<DeviceType> orderedDevices = new ArrayList<>(Arrays.asList(DeviceType.values()));
            Collections.sort(orderedDevices, Comparator.CC.comparingInt(new ToIntFunction() { // from class: id.icapps.savera.util.DeviceHelper$$ExternalSyntheticLambda0
                @Override // java.util.function.ToIntFunction
                public final int applyAsInt(Object obj) {
                    int orderPriority;
                    orderPriority = ((DeviceType) obj).getDeviceCoordinator().getOrderPriority();
                    return orderPriority;
                }
            }));
            this.orderedDeviceTypes = (DeviceType[]) orderedDevices.toArray(new DeviceType[0]);
        }
        return this.orderedDeviceTypes;
    }

    public DeviceType resolveDeviceType(GBDeviceCandidate deviceCandidate) {
        return resolveDeviceType(deviceCandidate, true);
    }

    public DeviceType resolveDeviceType(GBDeviceCandidate deviceCandidate, boolean useCache) {
        synchronized (this) {
            if (useCache) {
                DeviceType cachedType = this.deviceTypeCache.get(deviceCandidate.getMacAddress().toLowerCase());
                if (cachedType != null) {
                    return cachedType;
                }
            }
            for (DeviceType type : getOrderedDeviceTypes()) {
                if (type.getDeviceCoordinator().supports(deviceCandidate)) {
                    this.deviceTypeCache.put(deviceCandidate.getMacAddress().toLowerCase(), type);
                    return type;
                }
            }
            this.deviceTypeCache.put(deviceCandidate.getMacAddress().toLowerCase(), DeviceType.UNKNOWN);
            return DeviceType.UNKNOWN;
        }
    }

    public DeviceCoordinator resolveCoordinator(GBDeviceCandidate device) {
        return resolveDeviceType(device).getDeviceCoordinator();
    }

    private List<GBDevice> getDatabaseDevices() {
        List<GBDevice> result = new ArrayList<>();
        try {
            DBHandler lockHandler = GBApplication.acquireDB();
            try {
                List<Device> activeDevices = DBHelper.getActiveDevices(lockHandler.getDaoSession());
                for (Device dbDevice : activeDevices) {
                    GBDevice gbDevice = toGBDevice(dbDevice);
                    if (gbDevice != null && gbDevice.getType().isSupported()) {
                        result.add(gbDevice);
                    }
                }
                if (lockHandler != null) {
                    lockHandler.close();
                }
                return result;
            } finally {
            }
        } catch (Exception e) {
            C2505GB.toast(GBApplication.getContext().getString(C1661R.string.error_retrieving_devices_database), 0, 3, e);
            return Collections.emptyList();
        }
    }

    public GBDevice toGBDevice(Device dbDevice) {
        DeviceType deviceType = DeviceType.fromName(dbDevice.getTypeName());
        GBDevice gbDevice = new GBDevice(dbDevice.getIdentifier(), dbDevice.getName(), dbDevice.getAlias(), dbDevice.getParentFolder(), deviceType);
        DeviceCoordinator coordinator = gbDevice.getDeviceCoordinator();
        for (BatteryConfig batteryConfig : coordinator.getBatteryConfig(gbDevice)) {
            gbDevice.setBatteryIcon(batteryConfig.getBatteryIcon(), batteryConfig.getBatteryIndex());
            gbDevice.setBatteryLabel(batteryConfig.getBatteryLabel(), batteryConfig.getBatteryIndex());
        }
        List<DeviceAttributes> deviceAttributesList = dbDevice.getDeviceAttributesList();
        if (deviceAttributesList.size() > 0) {
            gbDevice.setModel(dbDevice.getModel());
            DeviceAttributes attrs = deviceAttributesList.get(0);
            gbDevice.setFirmwareVersion(attrs.getFirmwareVersion1());
            gbDevice.setFirmwareVersion2(attrs.getFirmwareVersion2());
            gbDevice.setVolatileAddress(attrs.getVolatileIdentifier());
        }
        return gbDevice;
    }

    public boolean removeBond(GBDevice device) throws GBException {
        BluetoothDevice remoteDevice;
        BluetoothAdapter defaultAdapter = BluetoothAdapter.getDefaultAdapter();
        if (defaultAdapter != null && (remoteDevice = defaultAdapter.getRemoteDevice(device.getAddress())) != null) {
            try {
                Method method = BluetoothDevice.class.getMethod("removeBond", null);
                Object result = method.invoke(remoteDevice, null);
                return Boolean.TRUE.equals(result);
            } catch (Exception e) {
                throw new GBException("Error removing bond to device: " + device, e);
            }
        }
        return false;
    }
}
