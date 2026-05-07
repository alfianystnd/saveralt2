package id.icapps.savera.service.devices.huami.zeppos.services;

import id.icapps.savera.deviceevents.GBDeviceEventUpdatePreferences;
import id.icapps.savera.model.Contact;
import id.icapps.savera.service.btle.BLETypeConversions;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.devices.huami.zeppos.AbstractZeppOsService;
import id.icapps.savera.service.devices.huami.zeppos.ZeppOsSupport;
import id.icapps.savera.util.StringUtils;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes9.dex */
public class ZeppOsContactsService extends AbstractZeppOsService {
    public static final byte CMD_CAPABILITIES_REQUEST = 1;
    public static final byte CMD_CAPABILITIES_RESPONSE = 2;
    public static final byte CMD_SET_LIST = 7;
    public static final byte CMD_SET_LIST_ACK = 8;
    private static final short ENDPOINT = 20;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) ZeppOsContactsService.class);
    public static final String PREF_CONTACTS_SLOT_COUNT = "zepp_os_contacts_slot_count";
    private int maxContacts;
    private int version;

    public ZeppOsContactsService(ZeppOsSupport support) {
        super(support, true);
        this.version = 0;
        this.maxContacts = 0;
    }

    @Override // id.icapps.savera.service.devices.huami.zeppos.AbstractZeppOsService
    public short getEndpoint() {
        return (short) 20;
    }

    @Override // id.icapps.savera.service.devices.huami.zeppos.AbstractZeppOsService
    public void handlePayload(byte[] payload) {
        switch (payload[0]) {
            case 2:
                this.version = payload[1];
                if (this.version != 1) {
                    LOG.warn("Unsupported contacts service version {}", Integer.valueOf(this.version));
                    return;
                }
                this.maxContacts = BLETypeConversions.toUint16(payload, 2);
                LOG.info("Contacts version={}, maxContacts={}", Integer.valueOf(this.version), Integer.valueOf(this.maxContacts));
                getSupport().evaluateGBDeviceEvent(new GBDeviceEventUpdatePreferences(PREF_CONTACTS_SLOT_COUNT, Integer.valueOf(this.maxContacts)));
                return;
            case 8:
                LOG.info("Got contacts set list ack, status = {}", Byte.valueOf(payload[1]));
                return;
            default:
                LOG.warn("Unexpected contacts byte {}", String.format("0x%02x", Byte.valueOf(payload[0])));
                return;
        }
    }

    @Override // id.icapps.savera.service.devices.huami.zeppos.AbstractZeppOsService
    public void initialize(TransactionBuilder builder) {
        requestCapabilities(builder);
    }

    public void requestCapabilities(TransactionBuilder builder) {
        write(builder, (byte) 1);
    }

    public void setContacts(List<Contact> contacts) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        if (contacts.size() > this.maxContacts) {
            LOG.warn("Number of contacts {} larger than max contacts {}, list will be truncated", Integer.valueOf(contacts.size()), Integer.valueOf(this.maxContacts));
        }
        int numContacts = Math.min(contacts.size(), this.maxContacts);
        try {
            baos.write(7);
            baos.write(BLETypeConversions.fromUint16(numContacts));
            for (int i = 0; i < numContacts; i++) {
                Contact contact = contacts.get(i);
                if (!StringUtils.isNullOrEmpty(contact.getName())) {
                    baos.write(contact.getName().getBytes(StandardCharsets.UTF_8));
                }
                baos.write(0);
                if (!StringUtils.isNullOrEmpty(contact.getNumber())) {
                    baos.write(contact.getNumber().getBytes(StandardCharsets.UTF_8));
                }
                baos.write(0);
            }
            write("set contacts", baos.toByteArray());
        } catch (Exception e) {
            LOG.error("Failed to create command", (Throwable) e);
        }
    }
}
