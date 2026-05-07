package id.icapps.savera.devices.miband;

import android.content.Context;
import android.graphics.Bitmap;
import android.net.Uri;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.service.devices.huami.HuamiFirmwareType;
import id.icapps.savera.util.FileUtils;
import id.icapps.savera.util.UriHelper;
import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes9.dex */
public abstract class AbstractMiBandFWHelper {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) AbstractMiBandFWHelper.class);

    /* renamed from: fw */
    private byte[] f569fw;

    public abstract void checkValid() throws IllegalArgumentException;

    protected abstract void determineFirmwareInfo(byte[] bArr);

    public abstract int getFirmware2Version();

    public abstract String getFirmwareKind();

    public abstract HuamiFirmwareType getFirmwareType();

    public abstract int getFirmwareVersion();

    public abstract String getHumanFirmwareVersion2();

    protected abstract int[] getWhitelistedFirmwareVersions();

    public abstract boolean isFirmwareGenerallyCompatibleWith(GBDevice gBDevice);

    public abstract boolean isSingleFirmware();

    public AbstractMiBandFWHelper(Uri uri, Context context) throws IOException {
        UriHelper uriHelper = UriHelper.get(uri, context);
        if (uriHelper.getFileName().matches(".*\\.(pbw|pbz|pbl)")) {
            throw new IOException("Firmware has a filename that looks like a Pebble app/firmware.");
        }
        if (uriHelper.getFileSize() > getMaxExpectedFileSize()) {
            throw new IOException("Firmware size is larger than the maximum expected file size of " + getMaxExpectedFileSize());
        }
        try {
            InputStream in = new BufferedInputStream(uriHelper.openInputStream());
            try {
                this.f569fw = FileUtils.readAll(in, getMaxExpectedFileSize());
                determineFirmwareInfo(this.f569fw);
                in.close();
            } finally {
            }
        } catch (IOException ex) {
            throw ex;
        } catch (IllegalArgumentException ex2) {
            throw new IOException("This doesn't seem to be a Mi Band firmware: " + ex2.getLocalizedMessage(), ex2);
        } catch (Exception e) {
            throw new IOException("Error reading firmware file: " + uri.toString(), e);
        }
    }

    public static String formatFirmwareVersion(int version) {
        if (version == -1) {
            return GBApplication.getContext().getString(C1661R.string._unknown_);
        }
        return String.format(Locale.UK, "%d.%d.%d.%d", Integer.valueOf((version >> 24) & 255), Integer.valueOf((version >> 16) & 255), Integer.valueOf((version >> 8) & 255), Integer.valueOf(version & 255));
    }

    public String getHumanFirmwareVersion() {
        return format(getFirmwareVersion());
    }

    public String format(int version) {
        return formatFirmwareVersion(version);
    }

    public byte[] getFw() {
        if (this.f569fw == null) {
            throw new IllegalStateException("fw is null");
        }
        return this.f569fw;
    }

    public void unsetFwBytes() {
        this.f569fw = null;
    }

    public boolean isFirmwareWhitelisted() {
        for (int wlf : getWhitelistedFirmwareVersions()) {
            if (wlf == getFirmwareVersion()) {
                return true;
            }
        }
        return false;
    }

    public long getMaxExpectedFileSize() {
        return 16777216L;
    }

    public Bitmap getPreview() {
        return null;
    }
}
