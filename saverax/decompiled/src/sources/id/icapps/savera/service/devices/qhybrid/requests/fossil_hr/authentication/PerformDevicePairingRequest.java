package id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.authentication;

/* loaded from: classes15.dex */
public class PerformDevicePairingRequest extends CheckDevicePairingRequest {
    @Override // id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.authentication.CheckDevicePairingRequest, id.icapps.savera.service.devices.qhybrid.requests.Request
    public byte[] getStartSequence() {
        return new byte[]{2, 22};
    }
}
