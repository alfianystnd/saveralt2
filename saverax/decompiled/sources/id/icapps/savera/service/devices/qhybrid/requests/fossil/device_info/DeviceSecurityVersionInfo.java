package id.icapps.savera.service.devices.qhybrid.requests.fossil.device_info;

/* loaded from: classes10.dex */
public class DeviceSecurityVersionInfo implements DeviceInfo {
    private int versionMajor;
    private int versionMinor;

    @Override // id.icapps.savera.service.devices.qhybrid.requests.fossil.device_info.DeviceInfo
    public void parsePayload(byte[] payload) {
        this.versionMajor = payload[0];
        this.versionMinor = payload[1];
    }

    public String toString() {
        return this.versionMajor + "." + this.versionMinor;
    }
}
