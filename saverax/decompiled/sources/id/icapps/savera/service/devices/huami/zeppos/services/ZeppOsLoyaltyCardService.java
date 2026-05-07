package id.icapps.savera.service.devices.huami.zeppos.services;

import id.icapps.savera.capabilities.loyaltycards.BarcodeFormat;
import id.icapps.savera.capabilities.loyaltycards.LoyaltyCard;
import id.icapps.savera.deviceevents.GBDeviceEventUpdatePreferences;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.devices.huami.zeppos.AbstractZeppOsService;
import id.icapps.savera.service.devices.huami.zeppos.ZeppOsSupport;
import id.icapps.savera.util.MapUtils;
import id.icapps.savera.util.Prefs;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import p010j$.util.Objects;

/* loaded from: classes9.dex */
public class ZeppOsLoyaltyCardService extends AbstractZeppOsService {
    private static final byte CMD_ADD = 9;
    private static final byte CMD_ADD_ACK = 10;
    private static final byte CMD_CAPABILITIES_REQUEST = 1;
    private static final byte CMD_CAPABILITIES_RESPONSE = 2;
    private static final byte CMD_REQUEST = 5;
    private static final byte CMD_RESPONSE = 6;
    private static final byte CMD_SET = 3;
    private static final byte CMD_SET_ACK = 4;
    private static final byte CMD_UPDATE = 7;
    private static final byte CMD_UPDATE_ACK = 8;
    private static final short ENDPOINT = 60;
    public static final String PREF_VERSION = "zepp_os_loyalty_cards_version";
    private final List<Integer> supportedColors;
    private final List<BarcodeFormat> supportedFormats;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) ZeppOsLoyaltyCardService.class);
    private static final Map<BarcodeFormat, Byte> BARCODE_FORMAT_CODES = new HashMap<BarcodeFormat, Byte>() { // from class: id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsLoyaltyCardService.1
        {
            put(BarcodeFormat.CODE_128, (byte) 0);
            put(BarcodeFormat.CODE_39, (byte) 1);
            put(BarcodeFormat.ITF, (byte) 2);
            put(BarcodeFormat.QR_CODE, (byte) 3);
            put(BarcodeFormat.PDF_417, (byte) 4);
            put(BarcodeFormat.DATA_MATRIX, (byte) 5);
            put(BarcodeFormat.UPC_A, (byte) 6);
            put(BarcodeFormat.EAN_13, (byte) 7);
            put(BarcodeFormat.EAN_8, (byte) 8);
        }
    };
    private static final Map<Integer, Byte> COLOR_CODES = new HashMap<Integer, Byte>() { // from class: id.icapps.savera.service.devices.huami.zeppos.services.ZeppOsLoyaltyCardService.2
        {
            put(6735594, (byte) 0);
            put(36805, (byte) 1);
            put(12689405, (byte) 2);
            put(8934882, (byte) 3);
            put(16486025, (byte) 4);
            put(14629684, (byte) 5);
            put(16755459, (byte) 6);
            put(16755319, (byte) 7);
            put(15161344, (byte) 8);
            put(6738104, (byte) 9);
            put(40570, (byte) 10);
            put(16764264, (byte) 11);
        }
    };

    public ZeppOsLoyaltyCardService(ZeppOsSupport support) {
        super(support, false);
        this.supportedFormats = new ArrayList();
        this.supportedColors = new ArrayList();
    }

    @Override // id.icapps.savera.service.devices.huami.zeppos.AbstractZeppOsService
    public short getEndpoint() {
        return ENDPOINT;
    }

    @Override // id.icapps.savera.service.devices.huami.zeppos.AbstractZeppOsService
    public void handlePayload(byte[] payload) {
        switch (payload[0]) {
            case 2:
                LOG.info("Loyalty cards capabilities, version1={}, version2={}", Byte.valueOf(payload[1]), Byte.valueOf(payload[2]));
                this.supportedFormats.clear();
                this.supportedColors.clear();
                int version = payload[1];
                if (version != 1 || payload[2] != 1) {
                    LOG.warn("Unexpected loyalty cards service version");
                    return;
                }
                int pos = 3 + 1;
                byte numSupportedCardTypes = payload[3];
                Map<Byte, BarcodeFormat> barcodeFormatCodes = MapUtils.reverse(BARCODE_FORMAT_CODES);
                int i = 0;
                while (i < numSupportedCardTypes) {
                    BarcodeFormat barcodeFormat = barcodeFormatCodes.get(Byte.valueOf(payload[pos]));
                    if (barcodeFormat == null) {
                        LOG.warn("Unknown barcode format {}", String.format("0x%02x", Byte.valueOf(payload[pos])));
                    } else {
                        this.supportedFormats.add(barcodeFormat);
                    }
                    i++;
                    pos++;
                }
                int i2 = pos + 1;
                byte numSupportedColors = payload[pos];
                Map<Byte, Integer> colorCodes = MapUtils.reverse(COLOR_CODES);
                for (int i3 = 0; i3 < numSupportedColors; i3++) {
                    Integer color = colorCodes.get(Byte.valueOf(payload[i2]));
                    if (color == null) {
                        LOG.warn("Unknown color {}", String.format("0x%02x", Byte.valueOf(payload[i2])));
                    } else {
                        this.supportedColors.add(color);
                    }
                }
                getSupport().evaluateGBDeviceEvent(new GBDeviceEventUpdatePreferences(PREF_VERSION, Integer.valueOf(version)));
                return;
            case 3:
            default:
                LOG.warn("Unexpected loyalty cards byte {}", String.format("0x%02x", Byte.valueOf(payload[0])));
                return;
            case 4:
                LOG.info("Loyalty cards set ACK, status = {}", Byte.valueOf(payload[1]));
                return;
        }
    }

    @Override // id.icapps.savera.service.devices.huami.zeppos.AbstractZeppOsService
    public void initialize(TransactionBuilder builder) {
        requestCapabilities(builder);
    }

    public boolean isSupported() {
        return (this.supportedFormats.isEmpty() || this.supportedColors.isEmpty()) ? false : true;
    }

    public List<BarcodeFormat> getSupportedFormats() {
        return this.supportedFormats;
    }

    public void requestCapabilities(TransactionBuilder builder) {
        write(builder, (byte) 1);
    }

    public void setCards(List<LoyaltyCard> cards) {
        LOG.info("Setting {} loyalty cards", Integer.valueOf(cards.size()));
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        List<LoyaltyCard> supportedCards = filterSupportedCards(cards);
        baos.write(3);
        baos.write(supportedCards.size());
        for (LoyaltyCard card : supportedCards) {
            try {
                baos.write(encodeCard(card));
            } catch (Exception e) {
                LOG.error("Failed to encode card", (Throwable) e);
                return;
            }
        }
        write("set loyalty cards", baos.toByteArray());
    }

    private List<LoyaltyCard> filterSupportedCards(List<LoyaltyCard> cards) {
        List<LoyaltyCard> ret = new ArrayList<>();
        for (LoyaltyCard card : cards) {
            if (this.supportedFormats.contains(card.getBarcodeFormat())) {
                ret.add(card);
            }
        }
        return ret;
    }

    private byte[] encodeCard(LoyaltyCard card) {
        Byte barcodeFormatCode = BARCODE_FORMAT_CODES.get(card.getBarcodeFormat());
        if (barcodeFormatCode == null) {
            LOG.error("Unsupported barcode format {}", card.getBarcodeFormat());
            return null;
        }
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try {
            baos.write(card.getName().getBytes(StandardCharsets.UTF_8));
            baos.write(0);
            baos.write(card.getCardId().getBytes(StandardCharsets.UTF_8));
            baos.write(0);
            if (card.getBarcodeId() != null) {
                baos.write(card.getBarcodeId().getBytes(StandardCharsets.UTF_8));
            } else {
                baos.write(card.getCardId().getBytes(StandardCharsets.UTF_8));
            }
            baos.write(0);
            baos.write(barcodeFormatCode.byteValue());
            if (card.getColor() != null) {
                baos.write(findNearestColorCode(card.getColor().intValue()));
            } else {
                baos.write(0);
            }
            return baos.toByteArray();
        } catch (Exception e) {
            LOG.error("Failed to encode card", (Throwable) e);
            return null;
        }
    }

    private byte findNearestColorCode(int color) {
        float f = 255.0f;
        double r = ((color >> 16) & 255) / 255.0f;
        double g = ((color >> 8) & 255) / 255.0f;
        double b = (color & 255) / 255.0f;
        int nearestColor = 6735594;
        double minDistance = 3.4028234663852886E38d;
        Iterator<Integer> it = COLOR_CODES.keySet().iterator();
        while (it.hasNext()) {
            Integer colorPreset = it.next();
            double rPreset = ((colorPreset.intValue() >> 16) & 255) / f;
            double r2 = r;
            double gPreset = ((colorPreset.intValue() >> 8) & 255) / f;
            int nearestColor2 = nearestColor;
            double bPreset = (colorPreset.intValue() & 255) / 255.0f;
            Iterator<Integer> it2 = it;
            double minDistance2 = minDistance;
            double minDistance3 = gPreset - g;
            minDistance = Math.sqrt(Math.pow(rPreset - r2, 2.0d) + Math.pow(minDistance3, 2.0d) + Math.pow(bPreset - b, 2.0d));
            if (minDistance >= minDistance2) {
                nearestColor = nearestColor2;
                minDistance = minDistance2;
            } else {
                int nearestColor3 = colorPreset.intValue();
                nearestColor = nearestColor3;
            }
            it = it2;
            r = r2;
            f = 255.0f;
        }
        return ((Byte) Objects.requireNonNull(COLOR_CODES.get(Integer.valueOf(nearestColor)))).byteValue();
    }

    public static boolean isSupported(Prefs devicePrefs) {
        return devicePrefs.getInt(PREF_VERSION, 0) == 1;
    }
}
