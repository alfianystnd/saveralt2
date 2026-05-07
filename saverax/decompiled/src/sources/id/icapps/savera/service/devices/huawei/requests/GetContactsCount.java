package id.icapps.savera.service.devices.huawei.requests;

import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.packets.Contacts;
import id.icapps.savera.service.devices.huawei.HuaweiSupportProvider;
import id.icapps.savera.service.devices.huawei.requests.Request;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes10.dex */
public class GetContactsCount extends Request {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) GetContactsCount.class);

    public GetContactsCount(HuaweiSupportProvider support) {
        super(support);
        this.serviceId = (byte) 3;
        this.commandId = (byte) 2;
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected boolean requestSupported() {
        return this.supportProvider.getHuaweiCoordinator().supportsContacts();
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected List<byte[]> createRequest() throws Request.RequestCreationException {
        try {
            return new Contacts.ContactsCount.Request(this.paramsProvider).serialize();
        } catch (HuaweiPacket.CryptoException e) {
            throw new Request.RequestCreationException(e);
        }
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected void processResponse() throws Request.ResponseParseException {
        LOG.debug("handle contacts count");
        if (!(this.receivedPacket instanceof Contacts.ContactsCount.Response)) {
            throw new Request.ResponseTypeMismatchException(this.receivedPacket, Contacts.ContactsCount.Response.class);
        }
        int count = ((Contacts.ContactsCount.Response) this.receivedPacket).maxCount;
        this.supportProvider.getHuaweiCoordinator().saveMaxContactsCount(count);
    }
}
