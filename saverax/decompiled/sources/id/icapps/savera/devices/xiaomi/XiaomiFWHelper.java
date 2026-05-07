package id.icapps.savera.devices.xiaomi;

import android.content.Context;
import android.graphics.Bitmap;
import android.net.Uri;
import id.icapps.savera.GBApplication;
import id.icapps.savera.devices.huami.HuamiConst;
import id.icapps.savera.devices.pebble.PebbleIconID;
import id.icapps.savera.service.btle.BLETypeConversions;
import id.icapps.savera.service.devices.xiaomi.XiaomiBitmapUtils;
import id.icapps.savera.util.ArrayUtils;
import id.icapps.savera.util.FileUtils;
import id.icapps.savera.util.StringUtils;
import id.icapps.savera.util.UriHelper;
import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.regex.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes11.dex */
public class XiaomiFWHelper {
    static final /* synthetic */ boolean $assertionsDisabled = false;

    /* renamed from: fw */
    private byte[] f579fw;

    /* renamed from: id */
    private String f580id;
    private String name;
    private boolean typeFirmware;
    private boolean typeWatchface;
    private final Uri uri;
    private boolean valid;
    private String version;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) XiaomiFWHelper.class);
    private static final String[] FACE_LOCALE_BITMAP_LIST = {"en_US", "zh_CN", "zh_TW", "ja_JP", "es_ES", "fr_FR", "de_DE", "ru_RU", "pt_BR", "pt_PT", "it_IT", "ko_KR", "tr_TR", "nl_NL", "th_TH", "sv_SE", "da_DK", "vi_VN", "nb_NO", "pl_PL", "fi_FI", "in_ID", "el_GR", "ro_RO", "cs_CZ", "uk_UA", "hu_HU", "sk_SK", "ar_EG", "iw_IL", "zh_HK"};

    public XiaomiFWHelper(Uri uri, Context context) {
        this.uri = uri;
        try {
            UriHelper uriHelper = UriHelper.get(uri, context);
            if (uriHelper.getFileSize() > 134217728) {
                LOG.warn("Firmware size is larger than the maximum expected file size of {}", (Object) 134217728);
                return;
            }
            try {
                InputStream in = new BufferedInputStream(uriHelper.openInputStream());
                try {
                    this.f579fw = FileUtils.readAll(in, 134217728L);
                    in.close();
                    parseBytes();
                } finally {
                }
            } catch (IOException e) {
                LOG.error("Failed to read bytes from {}", uri, e);
            }
        } catch (IOException e2) {
            LOG.error("Failed to get uri helper for {}", uri, e2);
        }
    }

    public boolean isValid() {
        return this.valid;
    }

    public boolean isWatchface() {
        return this.typeWatchface;
    }

    public boolean isFirmware() {
        return this.typeFirmware;
    }

    public String getDetails() {
        return this.name != null ? this.name : this.version != null ? this.version : HuamiConst.PREF_BUTTON_ACTION_SELECTION_OFF;
    }

    public byte[] getBytes() {
        return this.f579fw;
    }

    public String getId() {
        return this.f580id;
    }

    public String getName() {
        return this.name;
    }

    public String getVersion() {
        return this.version;
    }

    public void unsetFwBytes() {
        this.f579fw = null;
    }

    private void parseBytes() {
        if (parseAsWatchface()) {
            if (this.f580id == null) {
                throw new AssertionError();
            }
            this.valid = true;
            this.typeWatchface = true;
            return;
        }
        if (parseAsFirmware()) {
            if (this.version == null) {
                throw new AssertionError();
            }
            this.valid = true;
            this.typeFirmware = true;
            return;
        }
        this.valid = false;
    }

    private int findBestI18n(long availableLocales) {
        Locale userLocale = GBApplication.getLanguage();
        int found = -1;
        int fallbackLocale = -1;
        for (int i = 0; i < FACE_LOCALE_BITMAP_LIST.length; i++) {
            if (((1 << i) & availableLocales) != 0) {
                String[] localeParts = FACE_LOCALE_BITMAP_LIST[i].split("_");
                Locale locale = new Locale(localeParts[0], localeParts[1]);
                if (locale.getLanguage().equals(userLocale.getLanguage())) {
                    if (locale.getCountry().equals(userLocale.getCountry())) {
                        LOG.debug("Found locale match: {}", FACE_LOCALE_BITMAP_LIST[i]);
                        return i;
                    }
                    LOG.debug("Found language match for {}_{}: {}", userLocale.getLanguage(), userLocale.getCountry(), FACE_LOCALE_BITMAP_LIST[i]);
                    found = i;
                }
                if (fallbackLocale == -1) {
                    fallbackLocale = i;
                }
            }
        }
        if (found != -1) {
            return found;
        }
        if (fallbackLocale != -1) {
            LOG.debug("Using fallback locale {}", FACE_LOCALE_BITMAP_LIST[fallbackLocale]);
            return fallbackLocale;
        }
        LOG.debug("No translation available");
        return -1;
    }

    private String extractTranslatableString(int tableOffset, int tableSize) {
        if (tableOffset < 0 || tableSize < 0 || tableOffset + tableSize > this.f579fw.length) {
            LOG.error("i18n table out-of-bounds");
            return null;
        }
        ByteBuffer bb = ByteBuffer.wrap(this.f579fw, tableOffset, tableSize).order(ByteOrder.LITTLE_ENDIAN);
        long availableLocalizations = bb.getLong();
        int localizationsCount = Long.bitCount(availableLocalizations);
        if (tableSize < (localizationsCount * 4) + 8) {
            LOG.error("cannot decode i18n table (at least {} bytes required for length table, but localization block is only {} bytes)", Integer.valueOf((localizationsCount * 4) + 8), Integer.valueOf(tableSize));
            return null;
        }
        int targetLocale = findBestI18n(availableLocalizations);
        if (targetLocale == -1) {
            return null;
        }
        int targetOffset = 0;
        int targetSize = 0;
        int i = 0;
        while (availableLocalizations != 0) {
            if ((1 & availableLocalizations) != 0) {
                int size = bb.getInt();
                if (i < targetLocale) {
                    targetOffset += size;
                }
                if (i == targetLocale) {
                    targetSize = size;
                }
            }
            availableLocalizations >>= 1;
            i++;
        }
        int i2 = bb.remaining();
        if (i2 < targetOffset + targetSize) {
            LOG.error("cannot extract localization (at least {} bytes required, but only {} bytes remaining)", Integer.valueOf(targetOffset + targetSize), Integer.valueOf(bb.remaining()));
            return null;
        }
        bb.position(bb.position() + targetOffset);
        byte[] localizationBytes = new byte[targetSize];
        bb.get(localizationBytes);
        return new String(localizationBytes, StandardCharsets.UTF_8);
    }

    public Bitmap getWatchfacePreview() {
        if (!isWatchface() || this.f579fw == null) {
            return null;
        }
        ByteBuffer bb = ByteBuffer.wrap(this.f579fw).order(ByteOrder.LITTLE_ENDIAN);
        int previewOffset = bb.getInt(32);
        if (previewOffset == 0) {
            LOG.debug("No preview available (at offset 0)");
            return null;
        }
        if (previewOffset + 12 > this.f579fw.length) {
            LOG.debug("No preview available (header out-of-bounds)");
            return null;
        }
        bb.position(previewOffset);
        int bitmapType = bb.get() & 255;
        int compressionType = bb.get() & 255;
        bb.getShort();
        int width = bb.getShort() & 65535;
        int height = 65535 & bb.getShort();
        int bitmapSize = bb.getInt();
        byte[] bitmapData = new byte[bitmapSize];
        bb.get(bitmapData);
        if (compressionType != 0) {
            LOG.debug("Preview image compression type: {}", Integer.valueOf(compressionType));
            switch (compressionType) {
                case 4:
                    bitmapData = XiaomiBitmapUtils.decompressLvglRleV2(bitmapData);
                    break;
                case 8:
                    bitmapData = XiaomiBitmapUtils.decompressLvglRleV1(bitmapData);
                    break;
                default:
                    LOG.error("unknown compression type {}", Integer.valueOf(compressionType));
                    return null;
            }
            if (bitmapData == null) {
                LOG.error("decompression returned null");
                return null;
            }
        }
        return XiaomiBitmapUtils.decodeWatchfaceImage(bitmapData, bitmapType, compressionType == 8, width, height);
    }

    private boolean parseAsWatchface() {
        String localized;
        if (this.f579fw[0] != 90 || this.f579fw[1] != -91) {
            LOG.warn("File header not a watchface");
            return false;
        }
        this.f580id = StringUtils.untilNullTerminator(this.f579fw, 40);
        if (this.f580id == null) {
            LOG.warn("id not found in {}", this.uri);
            return false;
        }
        if (!Pattern.matches("^\\d+$", this.f580id)) {
            LOG.warn("Id {} not a number", this.f580id);
            return false;
        }
        if (ArrayUtils.equals(this.f579fw, new byte[]{-1, -1, -1, -1}, 104)) {
            LOG.debug("detected translatable face name");
            this.name = "";
            int tableOffset = BLETypeConversions.toUint32(this.f579fw, PebbleIconID.NOTIFICATION_SLACK);
            int tableSize = BLETypeConversions.toUint32(this.f579fw, 120);
            if (tableSize > 8 && (localized = extractTranslatableString(tableOffset, tableSize)) != null) {
                this.name = localized;
            }
        } else {
            this.name = StringUtils.untilNullTerminator(this.f579fw, 104);
            if (this.name == null) {
                LOG.warn("name not found in {}", this.uri);
                return false;
            }
        }
        return true;
    }

    private boolean parseAsFirmware() {
        return false;
    }
}
