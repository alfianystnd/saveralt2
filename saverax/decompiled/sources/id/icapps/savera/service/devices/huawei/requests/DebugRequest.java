package id.icapps.savera.service.devices.huawei.requests;

import id.icapps.savera.GBApplication;
import id.icapps.savera.devices.huawei.HuaweiConstants;
import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.HuaweiTLV;
import id.icapps.savera.devices.miband.MiBandConst;
import id.icapps.savera.devices.pebble.PebbleIconID;
import id.icapps.savera.service.devices.huawei.HuaweiSupportProvider;
import id.icapps.savera.service.devices.huawei.requests.Request;
import id.icapps.savera.util.C2505GB;
import java.util.List;
import org.apache.commons.lang3.BooleanUtils;

/* loaded from: classes10.dex */
public class DebugRequest extends Request {
    public DebugRequest(HuaweiSupportProvider support) {
        super(support);
        this.serviceId = (byte) 0;
        this.commandId = (byte) 0;
        this.addToResponse = false;
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected List<byte[]> createRequest() throws Request.RequestCreationException {
        String debugString = GBApplication.getDeviceSpecificSharedPrefs(this.supportProvider.getDevice().getAddress()).getString(HuaweiConstants.PREF_HUAWEI_DEBUG_REQUEST, "1,1,false,(1,/),(2,/),(3,/),(4,/)");
        HuaweiPacket packet = parseDebugString(debugString);
        try {
            return packet.serialize();
        } catch (HuaweiPacket.CryptoException e) {
            throw new Request.RequestCreationException(e);
        }
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    public HuaweiPacket parseDebugString(String debugString) throws Request.RequestCreationException {
        char c;
        HuaweiPacket packet = new HuaweiPacket(this.paramsProvider);
        int nextComma = debugString.indexOf(44);
        if (nextComma < 1 || debugString.length() - 0 < 2) {
            throw new Request.RequestCreationException("Invalid debug command");
        }
        if (debugString.charAt(0 + 1) == 'x') {
            packet.serviceId = Short.valueOf(debugString.substring(0 + 2, nextComma), 16).byteValue();
        } else {
            packet.serviceId = Short.valueOf(debugString.substring(0, nextComma)).byteValue();
        }
        int current = nextComma + 1;
        int nextComma2 = debugString.indexOf(44, current);
        if (nextComma2 < 1 || debugString.length() - current < 2) {
            throw new Request.RequestCreationException("Invalid debug command");
        }
        if (debugString.charAt(current + 1) == 'x') {
            packet.commandId = Short.valueOf(debugString.substring(current + 2, nextComma2), 16).byteValue();
        } else {
            packet.commandId = Short.valueOf(debugString.substring(current, nextComma2)).byteValue();
        }
        int current2 = nextComma2 + 1;
        int nextComma3 = debugString.indexOf(44, current2);
        if (nextComma3 < 1 || debugString.length() - current2 < 2) {
            throw new Request.RequestCreationException("Invalid debug command");
        }
        String substring = debugString.substring(current2, nextComma3);
        char c2 = 65535;
        switch (substring.hashCode()) {
            case 102:
                if (substring.equals("f")) {
                    c = 3;
                    break;
                }
                c = 65535;
                break;
            case PebbleIconID.NOTIFICATION_SLACK /* 116 */:
                if (substring.equals("t")) {
                    c = 1;
                    break;
                }
                c = 65535;
                break;
            case 3569038:
                if (substring.equals(BooleanUtils.TRUE)) {
                    c = 0;
                    break;
                }
                c = 65535;
                break;
            case 97196323:
                if (substring.equals(BooleanUtils.FALSE)) {
                    c = 2;
                    break;
                }
                c = 65535;
                break;
            default:
                c = 65535;
                break;
        }
        switch (c) {
            case 0:
            case 1:
                packet.setEncryption(true);
                break;
            case 2:
            case 3:
                packet.setEncryption(false);
                break;
            default:
                throw new Request.RequestCreationException("Boolean is not a boolean");
        }
        int current3 = nextComma3 + 1;
        int nextComma4 = debugString.indexOf(44, current3);
        if (debugString.length() - current3 < 1) {
            throw new Request.RequestCreationException("Invalid debug command");
        }
        if (nextComma4 < 0) {
            nextComma4 = debugString.length();
        }
        String substring2 = debugString.substring(current3, nextComma4);
        switch (substring2.hashCode()) {
            case 102:
                if (substring2.equals("f")) {
                    c2 = 3;
                    break;
                }
                break;
            case PebbleIconID.NOTIFICATION_SLACK /* 116 */:
                if (substring2.equals("t")) {
                    c2 = 1;
                    break;
                }
                break;
            case 3569038:
                if (substring2.equals(BooleanUtils.TRUE)) {
                    c2 = 0;
                    break;
                }
                break;
            case 97196323:
                if (substring2.equals(BooleanUtils.FALSE)) {
                    c2 = 2;
                    break;
                }
                break;
        }
        switch (c2) {
            case 0:
            case 1:
                packet.setSliced(true);
                break;
            case 2:
            case 3:
                packet.setSliced(false);
                break;
            default:
                throw new Request.RequestCreationException("Boolean is not a boolean");
        }
        int current4 = nextComma4 + 1;
        if (current4 < debugString.length()) {
            HuaweiTlvParseReturn retv = parseTlv(debugString.substring(current4));
            if (retv.parsedCount.intValue() + current4 != debugString.length()) {
                throw new Request.RequestCreationException("Invalid debug command");
            }
            packet.setTlv(retv.tlv);
        }
        packet.complete = true;
        return packet;
    }

    private HuaweiTlvParseReturn parseTlv(String tlvString) throws Request.RequestCreationException {
        byte tag;
        HuaweiTLV tlv = new HuaweiTLV();
        int current = 0;
        while (current < tlvString.length()) {
            if (tlvString.charAt(current) != '(') {
                throw new Request.RequestCreationException("Invalid debug command");
            }
            int current2 = current + 1;
            int nextDelim = tlvString.indexOf(44, current2);
            if (nextDelim < 1 || tlvString.length() - current2 < 2) {
                throw new Request.RequestCreationException("Invalid debug command");
            }
            if (tlvString.charAt(current2 + 1) == 'x') {
                tag = Short.valueOf(tlvString.substring(current2 + 2, nextDelim), 16).byteValue();
            } else {
                tag = Short.valueOf(tlvString.substring(current2, nextDelim)).byteValue();
            }
            int current3 = nextDelim + 1;
            int nextDelim2 = tlvString.indexOf(41, current3);
            if (nextDelim2 < 1) {
                throw new Request.RequestCreationException("Invalid debug command");
            }
            if (tlvString.charAt(current3) != '(') {
                char type = tlvString.charAt(current3);
                String value = tlvString.substring(current3 + 1, nextDelim2);
                switch (type) {
                    case '-':
                        tlv.put(tag, value);
                        break;
                    case '/':
                        tlv.put(tag);
                        break;
                    case 'B':
                        tlv.put((int) tag, Byte.parseByte(value));
                        break;
                    case PebbleIconID.TV_SHOW /* 73 */:
                        tlv.put(tag, Integer.parseInt(value));
                        break;
                    case PebbleIconID.SETTINGS /* 83 */:
                        tlv.put((int) tag, Short.parseShort(value));
                        break;
                    case PebbleIconID.THUMBS_UP /* 97 */:
                        tlv.put(tag, C2505GB.hexStringToByteArray(value));
                        break;
                    case PebbleIconID.ARROW_UP /* 98 */:
                        tlv.put(tag, value.equals(MiBandConst.MI_1));
                        break;
                    default:
                        throw new Request.RequestCreationException("Invalid tag type");
                }
                current = nextDelim2 + 1;
            } else {
                HuaweiTlvParseReturn retv = parseTlv(tlvString.substring(current3));
                tlv.put(tag, retv.tlv);
                current = current3 + retv.parsedCount.intValue() + 1;
            }
            if (current != tlvString.length() && tlvString.charAt(current) != ')') {
                if (tlvString.charAt(current) != ',') {
                    throw new Request.RequestCreationException("Invalid debug command");
                }
                current++;
            }
            return new HuaweiTlvParseReturn(tlv, Integer.valueOf(current));
        }
        return new HuaweiTlvParseReturn(tlv, Integer.valueOf(current));
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes10.dex */
    public static class HuaweiTlvParseReturn {
        public Integer parsedCount;
        public HuaweiTLV tlv;

        HuaweiTlvParseReturn(HuaweiTLV tlv, Integer parsedCount) {
            this.tlv = tlv;
            this.parsedCount = parsedCount;
        }
    }
}
