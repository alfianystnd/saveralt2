package id.icapps.savera.service.devices.xiaomi.services;

import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.provider.ContactsContract;
import android.text.TextUtils;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.model.Contact;
import id.icapps.savera.proto.xiaomi.XiaomiProto;
import id.icapps.savera.service.devices.xiaomi.XiaomiSupport;
import id.icapps.savera.util.StringUtils;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes6.dex */
public class XiaomiPhonebookService extends AbstractXiaomiService {
    private static final int CMD_ADD_CONTACT_LIST = 5;
    private static final int CMD_GET_CONTACT = 2;
    private static final int CMD_GET_CONTACT_RESPONSE = 3;
    private static final int CMD_SET_CONTACT_LIST = 7;
    public static final Integer COMMAND_TYPE = 21;
    private static final Logger LOG = LoggerFactory.getLogger(XiaomiPhonebookService.class.getSimpleName());

    public XiaomiPhonebookService(XiaomiSupport support) {
        super(support);
    }

    @Override // id.icapps.savera.service.devices.xiaomi.services.AbstractXiaomiService
    public void handleCommand(XiaomiProto.Command cmd) {
        if (cmd.getType() != COMMAND_TYPE.intValue()) {
            throw new IllegalArgumentException("Not a phonebook command");
        }
        XiaomiProto.Phonebook payload = cmd.getPhonebook();
        if (payload == null) {
            LOG.warn("Received phonebook command without phonebook payload");
        }
        switch (cmd.getSubtype()) {
            case 2:
                if (payload == null || TextUtils.isEmpty(payload.getRequestedPhoneNumber())) {
                    LOG.error("Receive request for contact info without payload or requested phone number");
                    return;
                } else {
                    handleContactRequest(payload.getRequestedPhoneNumber());
                    return;
                }
            default:
                LOG.warn("Unhandled Phonebook command {}", Integer.valueOf(cmd.getSubtype()));
                return;
        }
    }

    public void handleContactRequest(String phoneNumber) {
        LOG.debug("Received request for contact info for {}", phoneNumber);
        XiaomiProto.ContactInfo contact = getContactInfoForPhoneNumber(phoneNumber);
        getSupport().sendCommand("send requested contact information", XiaomiProto.Command.newBuilder().setType(COMMAND_TYPE.intValue()).setSubtype(3).setPhonebook(XiaomiProto.Phonebook.newBuilder().setContactInfo(contact)).build());
    }

    private XiaomiProto.ContactInfo getContactInfoForPhoneNumber(String number) {
        Context context = getSupport().getContext();
        String currentPrivacyMode = GBApplication.getPrefs().getString("pref_call_privacy_mode", GBApplication.getContext().getString(C1661R.string.p_call_privacy_mode_off));
        if (currentPrivacyMode.equals(context.getString(C1661R.string.p_call_privacy_mode_complete))) {
            return XiaomiProto.ContactInfo.newBuilder().setDisplayName("********").setPhoneNumber(number).build();
        }
        if (currentPrivacyMode.equals(context.getString(C1661R.string.p_call_privacy_mode_name))) {
            return XiaomiProto.ContactInfo.newBuilder().setDisplayName("").setPhoneNumber(number).build();
        }
        String name = "";
        if (!TextUtils.isEmpty(number)) {
            Uri uri = Uri.withAppendedPath(ContactsContract.PhoneLookup.ENTERPRISE_CONTENT_FILTER_URI, Uri.encode(number));
            try {
                Cursor contactLookup = getSupport().getContext().getContentResolver().query(uri, new String[]{"display_name"}, null, null, null);
                if (contactLookup != null) {
                    try {
                        if (contactLookup.getCount() > 0) {
                            contactLookup.moveToNext();
                            name = contactLookup.getString(0);
                        }
                    } finally {
                    }
                }
                if (contactLookup != null) {
                    contactLookup.close();
                }
            } catch (SecurityException e) {
            }
        }
        XiaomiProto.ContactInfo.Builder contactInfoBuilder = XiaomiProto.ContactInfo.newBuilder();
        if (TextUtils.isEmpty(name) && currentPrivacyMode.equals(context.getString(C1661R.string.p_call_privacy_mode_number))) {
            name = "********";
        }
        contactInfoBuilder.setPhoneNumber(number);
        contactInfoBuilder.setDisplayName(name);
        return contactInfoBuilder.build();
    }

    public void setContacts(List<Contact> contacts) {
        XiaomiProto.ContactList.Builder contactList = XiaomiProto.ContactList.newBuilder();
        int numContacts = Math.min(contacts.size(), 10);
        for (int i = 0; i < numContacts; i++) {
            Contact contact = contacts.get(i);
            if (!StringUtils.isNullOrEmpty(contact.getName()) && !StringUtils.isNullOrEmpty(contact.getNumber())) {
                contactList.addContactInfo(XiaomiProto.ContactInfo.newBuilder().setDisplayName(contact.getName()).setPhoneNumber(contact.getNumber()));
            }
        }
        getSupport().sendCommand("send contact list", XiaomiProto.Command.newBuilder().setType(COMMAND_TYPE.intValue()).setSubtype(7).setPhonebook(XiaomiProto.Phonebook.newBuilder().setContactList(contactList)).build());
    }
}
