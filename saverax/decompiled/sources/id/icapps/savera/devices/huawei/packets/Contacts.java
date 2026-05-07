package id.icapps.savera.devices.huawei.packets;

import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.HuaweiTLV;
import id.icapps.savera.model.Contact;
import java.util.ArrayList;

/* loaded from: classes17.dex */
public class Contacts {

    /* renamed from: id */
    public static final byte f427id = 3;

    /* loaded from: classes17.dex */
    public static class ContactsSet {

        /* renamed from: id */
        public static final byte f429id = 1;

        /* loaded from: classes17.dex */
        public static class Request extends HuaweiPacket {
            public Request(HuaweiPacket.ParamsProvider paramsProvider, ArrayList<? extends Contact> contacts, int maxCount) {
                super(paramsProvider);
                this.serviceId = (byte) 3;
                this.commandId = (byte) 1;
                HuaweiTLV contacts_tlv = new HuaweiTLV();
                for (int i = 0; i < maxCount; i++) {
                    HuaweiTLV contact = new HuaweiTLV().put(3, (byte) (i + 1));
                    if (i < contacts.size()) {
                        contact.put(4, contacts.get(i).getName()).put(133, new HuaweiTLV().put(134, new HuaweiTLV().put(7, "Mobile").put(8, contacts.get(i).getNumber())));
                    }
                    contacts_tlv.put(130, contact);
                }
                this.tlv = new HuaweiTLV().put(129, contacts_tlv);
                this.complete = true;
                this.isEncrypted = true;
            }
        }

        /* loaded from: classes17.dex */
        public static class Response extends HuaweiPacket {
            public boolean isOk;

            public Response(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
                this.serviceId = (byte) 3;
                this.commandId = (byte) 1;
            }

            @Override // id.icapps.savera.devices.huawei.HuaweiPacket
            public void parseTlv() throws HuaweiPacket.ParseException {
                this.isOk = this.tlv.getInteger(127).intValue() == 100000;
            }
        }
    }

    /* loaded from: classes17.dex */
    public static class ContactsCount {

        /* renamed from: id */
        public static final byte f428id = 2;

        /* loaded from: classes17.dex */
        public static class Request extends HuaweiPacket {
            public Request(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
                this.serviceId = (byte) 3;
                this.commandId = (byte) 2;
                this.tlv = new HuaweiTLV().put(1).put(2);
                this.complete = true;
                this.isEncrypted = true;
            }
        }

        /* loaded from: classes17.dex */
        public static class Response extends HuaweiPacket {
            public int maxCount;

            public Response(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
                this.serviceId = (byte) 3;
                this.commandId = (byte) 2;
            }

            @Override // id.icapps.savera.devices.huawei.HuaweiPacket
            public void parseTlv() throws HuaweiPacket.ParseException {
                this.maxCount = this.tlv.getByte(1).byteValue();
            }
        }
    }
}
