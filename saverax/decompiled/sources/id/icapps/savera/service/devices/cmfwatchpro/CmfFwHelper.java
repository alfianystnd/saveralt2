package id.icapps.savera.service.devices.cmfwatchpro;

import android.content.Context;
import android.net.Uri;
import id.icapps.savera.devices.huami.HuamiConst;
import id.icapps.savera.devices.zetime.ZeTimeConstants;
import id.icapps.savera.util.ArrayUtils;
import id.icapps.savera.util.FileUtils;
import id.icapps.savera.util.StringUtils;
import id.icapps.savera.util.UriHelper;
import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes6.dex */
public class CmfFwHelper {
    static final /* synthetic */ boolean $assertionsDisabled = false;

    /* renamed from: fw */
    private byte[] f654fw;
    private String name;
    private boolean typeAgps;
    private boolean typeFirmware;
    private boolean typeWatchface;
    private final Uri uri;
    private String version;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) CmfFwHelper.class);
    private static final byte[] HEADER_WATCHFACE = {1, 0, 0, 2};
    private static final byte[] HEADER_FIRMWARE = {65, 79, ZeTimeConstants.CMD_GET_STEP_COUNT, 65};
    private static final byte[] HEADER_AGPS = {48, 48, 48, 48, 48, 48, 48, 49, 48, 48, 48, 48};

    public CmfFwHelper(Uri uri, Context context) {
        this.uri = uri;
        try {
            UriHelper uriHelper = UriHelper.get(uri, context);
            if (uriHelper.getFileSize() > 33554432) {
                LOG.warn("File size is larger than the maximum expected file size of {}", (Object) 33554432);
                return;
            }
            try {
                InputStream in = new BufferedInputStream(uriHelper.openInputStream());
                try {
                    this.f654fw = FileUtils.readAll(in, 33554432L);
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

    public Uri getUri() {
        return this.uri;
    }

    public boolean isValid() {
        return isWatchface() || isFirmware() || isAgps();
    }

    public boolean isWatchface() {
        return this.typeWatchface;
    }

    public boolean isFirmware() {
        return this.typeFirmware;
    }

    public boolean isAgps() {
        return this.typeAgps;
    }

    public String getDetails() {
        return this.name != null ? this.name : this.version != null ? this.version : HuamiConst.PREF_BUTTON_ACTION_SELECTION_OFF;
    }

    public byte[] getBytes() {
        return this.f654fw;
    }

    public String getName() {
        return this.name;
    }

    public String getVersion() {
        return this.version;
    }

    public void unsetFwBytes() {
        this.f654fw = null;
    }

    private void parseBytes() {
        if (parseAsWatchface()) {
            if (this.name == null) {
                throw new AssertionError();
            }
            this.typeWatchface = true;
        } else if (parseAsFirmware()) {
            if (this.version == null) {
                throw new AssertionError();
            }
            this.typeFirmware = true;
        } else if (parseAsAgps()) {
            this.typeAgps = true;
        }
    }

    private boolean parseAsWatchface() {
        if (!ArrayUtils.equals(this.f654fw, HEADER_WATCHFACE, 4)) {
            LOG.warn("File header not a watchface");
            return false;
        }
        String nameHeader = StringUtils.untilNullTerminator(this.f654fw, 8);
        if (nameHeader == null) {
            LOG.warn("watchface name not found in {}", this.uri);
            return false;
        }
        String nameTrailer = StringUtils.untilNullTerminator(this.f654fw, this.f654fw.length - 28);
        if (nameTrailer == null) {
            LOG.warn("watchface name not found at the end of {}", this.uri);
            return false;
        }
        if (!nameHeader.equals(nameTrailer)) {
            LOG.warn("Names in header and trailer do not match");
            return false;
        }
        this.name = nameHeader;
        return true;
    }

    private boolean parseAsFirmware() {
        if (!ArrayUtils.equals(this.f654fw, HEADER_FIRMWARE, 0)) {
            LOG.warn("File header not a firmware");
            return false;
        }
        String versionHeader = StringUtils.untilNullTerminator(this.f654fw, 64);
        if (versionHeader == null) {
            LOG.warn("firmware version not found in {}", this.uri);
            return false;
        }
        this.version = versionHeader;
        return true;
    }

    private boolean parseAsAgps() {
        if (!ArrayUtils.equals(this.f654fw, HEADER_AGPS, 0)) {
            LOG.warn("File header not agps");
            return false;
        }
        return true;
    }
}
