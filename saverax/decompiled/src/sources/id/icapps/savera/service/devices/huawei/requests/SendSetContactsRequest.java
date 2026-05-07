package id.icapps.savera.service.devices.huawei.requests;

import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.packets.Contacts;
import id.icapps.savera.model.Contact;
import id.icapps.savera.service.devices.huawei.HuaweiSupportProvider;
import id.icapps.savera.service.devices.huawei.requests.Request;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes10.dex */
public class SendSetContactsRequest extends Request {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) SendSetContactsRequest.class);
    private final ArrayList<? extends Contact> contacts;
    int maxCount;

    public SendSetContactsRequest(HuaweiSupportProvider support, ArrayList<? extends Contact> contacts, int maxCount) {
        super(support);
        this.serviceId = (byte) 3;
        this.commandId = (byte) 1;
        this.contacts = contacts;
        this.maxCount = maxCount;
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected List<byte[]> createRequest() throws Request.RequestCreationException {
        try {
            return new Contacts.ContactsSet.Request(this.paramsProvider, this.contacts, this.maxCount).serialize();
        } catch (HuaweiPacket.CryptoException e) {
            throw new Request.RequestCreationException(e);
        }
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected void processResponse() {
        if (this.receivedPacket instanceof Contacts.ContactsSet.Response) {
            if (((Contacts.ContactsSet.Response) this.receivedPacket).isOk) {
                LOG.debug("Contacts set");
                return;
            } else {
                LOG.warn("Error set contacts");
                return;
            }
        }
        LOG.error("Set Contacts response is not of type ContactsSet response");
    }
}
