package id.icapps.savera.service.devices.huawei.requests;

import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.packets.DeviceConfig;
import id.icapps.savera.service.devices.huawei.HuaweiSupportProvider;
import id.icapps.savera.service.devices.huawei.requests.Request;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes10.dex */
public class GetSupportedCommandsRequest extends Request {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) GetSupportedCommandsRequest.class);
    private final List<Byte> activatedServices;
    private final Map<Integer, byte[]> commandsPerService;
    Request.RequestCallback dynamicServicesReq;

    public GetSupportedCommandsRequest(HuaweiSupportProvider support, List<Byte> activatedServices) {
        super(support);
        this.dynamicServicesReq = new Request.RequestCallback() { // from class: id.icapps.savera.service.devices.huawei.requests.GetSupportedCommandsRequest.1
            @Override // id.icapps.savera.service.devices.huawei.requests.Request.RequestCallback
            public void call() {
                GetSupportedCommandsRequest.this.supportProvider.initializeDynamicServices();
            }
        };
        this.serviceId = (byte) 1;
        this.commandId = (byte) 3;
        this.commandsPerService = DeviceConfig.SupportedCommands.commandsPerService;
        this.activatedServices = activatedServices;
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected List<byte[]> createRequest() throws Request.RequestCreationException {
        DeviceConfig.SupportedCommands.Request commandsRequest = new DeviceConfig.SupportedCommands.Request(this.paramsProvider);
        byte nextService = this.activatedServices.remove(0).byteValue();
        boolean fits = commandsRequest.addCommandsForService(nextService, this.commandsPerService.get(Integer.valueOf(nextService)));
        while (fits && this.activatedServices.size() > 0) {
            nextService = this.activatedServices.remove(0).byteValue();
            fits = commandsRequest.addCommandsForService(nextService, this.commandsPerService.get(Integer.valueOf(nextService)));
        }
        if (!fits) {
            this.activatedServices.add(0, Byte.valueOf(nextService));
        }
        try {
            return commandsRequest.serialize();
        } catch (HuaweiPacket.CryptoException e) {
            throw new Request.RequestCreationException(e);
        }
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected void processResponse() throws Request.ResponseParseException {
        LOG.debug("handle Supported Commands");
        if (!(this.receivedPacket instanceof DeviceConfig.SupportedCommands.Response)) {
            throw new Request.ResponseTypeMismatchException(this.receivedPacket, DeviceConfig.SupportedCommands.Response.class);
        }
        for (DeviceConfig.SupportedCommands.Response.CommandsList commandsList : ((DeviceConfig.SupportedCommands.Response) this.receivedPacket).commandsLists) {
            this.supportProvider.getHuaweiCoordinator().addCommandsForService(commandsList.service, commandsList.commands);
        }
        if (this.activatedServices.size() > 0) {
            nextRequest(new GetSupportedCommandsRequest(this.supportProvider, this.activatedServices));
            return;
        }
        this.supportProvider.getHuaweiCoordinator().printCommandsPerService();
        if (this.supportProvider.getHuaweiCoordinator().supportsExpandCapability()) {
            GetExpandCapabilityRequest nextRequest = new GetExpandCapabilityRequest(this.supportProvider);
            nextRequest.setFinalizeReq(this.dynamicServicesReq);
            nextRequest(nextRequest);
            return;
        }
        this.dynamicServicesReq.call();
    }
}
