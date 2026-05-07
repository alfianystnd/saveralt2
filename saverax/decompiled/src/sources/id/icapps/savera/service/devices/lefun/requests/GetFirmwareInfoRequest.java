package id.icapps.savera.service.devices.lefun.requests;

import id.icapps.savera.deviceevents.GBDeviceEventVersionInfo;
import id.icapps.savera.devices.lefun.commands.GetFirmwareInfoCommand;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.devices.lefun.LefunDeviceSupport;
import id.icapps.savera.service.devices.miband.operations.OperationStatus;

/* loaded from: classes10.dex */
public class GetFirmwareInfoRequest extends Request {
    public GetFirmwareInfoRequest(LefunDeviceSupport support, TransactionBuilder builder) {
        super(support, builder);
    }

    @Override // id.icapps.savera.service.devices.lefun.requests.Request
    public byte[] createRequest() {
        GetFirmwareInfoCommand cmd = new GetFirmwareInfoCommand();
        return cmd.serialize();
    }

    @Override // id.icapps.savera.service.devices.lefun.requests.Request
    public void handleResponse(byte[] data) {
        GetFirmwareInfoCommand cmd = new GetFirmwareInfoCommand();
        cmd.deserialize(data);
        int hardwareVersion = cmd.getHardwareVersion() & 65535;
        int softwareVersion = 65535 & cmd.getSoftwareVersion();
        GBDeviceEventVersionInfo versionInfo = new GBDeviceEventVersionInfo();
        versionInfo.fwVersion = String.format("%d.%d", Integer.valueOf(softwareVersion >> 8), Integer.valueOf(softwareVersion & 255));
        versionInfo.hwVersion = cmd.getTypeCode().substring(0, 3);
        getSupport().evaluateGBDeviceEvent(versionInfo);
        GBDevice device = getSupport().getDevice();
        device.setFirmwareVersion2(String.format("%d.%d", Integer.valueOf(hardwareVersion >> 8), Integer.valueOf(hardwareVersion & 255)));
        getSupport().completeInitialization();
        this.operationStatus = OperationStatus.FINISHED;
    }

    @Override // id.icapps.savera.service.devices.lefun.requests.Request
    public int getCommandId() {
        return 0;
    }
}
