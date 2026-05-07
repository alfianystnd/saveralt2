package id.icapps.savera.devices;

import android.app.Activity;
import android.content.Context;
import android.net.Uri;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBException;
import id.icapps.savera.activities.ControlCenterv2;
import id.icapps.savera.entities.AbstractActivitySample;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.Device;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.impl.GBDeviceCandidate;
import id.icapps.savera.model.ActivityKind;
import id.icapps.savera.service.DeviceSupport;
import id.icapps.savera.service.devices.unknown.UnknownDeviceSupport;
import java.util.List;

/* loaded from: classes3.dex */
public class UnknownDeviceCoordinator extends AbstractDeviceCoordinator {
    private final UnknownSampleProvider sampleProvider = new UnknownSampleProvider();

    /* loaded from: classes3.dex */
    private static final class UnknownSampleProvider implements SampleProvider<AbstractActivitySample> {
        private UnknownSampleProvider() {
        }

        @Override // id.icapps.savera.devices.SampleProvider
        public ActivityKind normalizeType(int rawType) {
            return ActivityKind.UNKNOWN;
        }

        @Override // id.icapps.savera.devices.SampleProvider
        public int toRawActivityKind(ActivityKind activityKind) {
            return 0;
        }

        @Override // id.icapps.savera.devices.SampleProvider
        public float normalizeIntensity(int rawIntensity) {
            return 0.0f;
        }

        @Override // id.icapps.savera.devices.SampleProvider
        public List<AbstractActivitySample> getAllActivitySamples(int timestamp_from, int timestamp_to) {
            return null;
        }

        @Override // id.icapps.savera.devices.SampleProvider
        public List<AbstractActivitySample> getActivitySamples(int timestamp_from, int timestamp_to) {
            return null;
        }

        @Override // id.icapps.savera.devices.SampleProvider
        public void addGBActivitySample(AbstractActivitySample activitySample) {
        }

        @Override // id.icapps.savera.devices.SampleProvider
        public void addGBActivitySamples(AbstractActivitySample[] activitySamples) {
        }

        @Override // id.icapps.savera.devices.SampleProvider
        public AbstractActivitySample createActivitySample() {
            return null;
        }

        @Override // id.icapps.savera.devices.SampleProvider
        public AbstractActivitySample getLatestActivitySample() {
            return null;
        }

        @Override // id.icapps.savera.devices.SampleProvider
        public AbstractActivitySample getFirstActivitySample() {
            return null;
        }
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public boolean supports(GBDeviceCandidate candidate) {
        return false;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator
    protected void deleteDevice(GBDevice gbDevice, Device device, DaoSession session) throws GBException {
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public Class<? extends Activity> getPairingActivity() {
        return ControlCenterv2.class;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public SampleProvider<?> getSampleProvider(GBDevice device, DaoSession session) {
        return new UnknownSampleProvider();
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public InstallHandler findInstallHandler(Uri uri, Context context) {
        return null;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public String getManufacturer() {
        return "Generic";
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public Class<? extends Activity> getAppsManagementActivity() {
        return null;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public Class<? extends DeviceSupport> getDeviceSupportClass() {
        return UnknownDeviceSupport.class;
    }

    @Override // id.icapps.savera.devices.DeviceCoordinator
    public int getDeviceNameResource() {
        return C1661R.string.devicetype_unknown;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getDefaultIconResource() {
        return C1661R.drawable.ic_device_unknown;
    }

    @Override // id.icapps.savera.devices.AbstractDeviceCoordinator, id.icapps.savera.devices.DeviceCoordinator
    public int getDisabledIconResource() {
        return C1661R.drawable.ic_device_unknown_disabled;
    }
}
