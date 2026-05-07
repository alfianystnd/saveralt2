package id.icapps.savera.service.devices.huawei.requests;

import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.packets.EphemerisFileUpload;
import id.icapps.savera.service.devices.huawei.HuaweiSupportProvider;
import id.icapps.savera.service.devices.huawei.requests.Request;
import java.util.List;

/* loaded from: classes10.dex */
public class SendEphemerisFileUploadChunk extends Request {
    byte[] fileChunk;
    int packetCount;
    short transferSize;

    public SendEphemerisFileUploadChunk(HuaweiSupportProvider support, byte[] fileChunk, short transferSize, int packetCount) {
        super(support);
        this.serviceId = (byte) 28;
        this.commandId = (byte) 5;
        this.fileChunk = fileChunk;
        this.transferSize = transferSize;
        this.packetCount = packetCount;
        this.addToResponse = false;
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected List<byte[]> createRequest() throws Request.RequestCreationException {
        try {
            return new EphemerisFileUpload.UploadData.FileNextChunkSend(this.paramsProvider).serializeFileChunk1c(this.fileChunk, this.transferSize, this.packetCount);
        } catch (HuaweiPacket.SerializeException e) {
            throw new Request.RequestCreationException(e.getMessage());
        }
    }
}
