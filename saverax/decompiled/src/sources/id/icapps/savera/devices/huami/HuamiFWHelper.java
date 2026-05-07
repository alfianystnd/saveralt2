package id.icapps.savera.devices.huami;

import android.content.Context;
import android.graphics.Bitmap;
import android.net.Uri;
import id.icapps.savera.GBApplication;
import id.icapps.savera.devices.miband.AbstractMiBandFWHelper;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.service.devices.huami.AbstractHuamiFirmwareInfo;
import id.icapps.savera.service.devices.huami.HuamiFirmwareType;
import java.io.IOException;

/* loaded from: classes4.dex */
public abstract class HuamiFWHelper extends AbstractMiBandFWHelper {
    protected AbstractHuamiFirmwareInfo firmwareInfo;

    public HuamiFWHelper(Uri uri, Context context) throws IOException {
        super(uri, context);
    }

    @Override // id.icapps.savera.devices.miband.AbstractMiBandFWHelper
    public String format(int version) {
        return this.firmwareInfo.toVersion(version);
    }

    @Override // id.icapps.savera.devices.miband.AbstractMiBandFWHelper
    public String getFirmwareKind() {
        return GBApplication.getContext().getString(getFirmwareInfo().getFirmwareType().getNameResId());
    }

    @Override // id.icapps.savera.devices.miband.AbstractMiBandFWHelper
    public int getFirmwareVersion() {
        return this.firmwareInfo.getFirmwareVersion();
    }

    @Override // id.icapps.savera.devices.miband.AbstractMiBandFWHelper
    public int getFirmware2Version() {
        return 0;
    }

    @Override // id.icapps.savera.devices.miband.AbstractMiBandFWHelper
    public String getHumanFirmwareVersion2() {
        return "";
    }

    @Override // id.icapps.savera.devices.miband.AbstractMiBandFWHelper
    protected int[] getWhitelistedFirmwareVersions() {
        return this.firmwareInfo.getWhitelistedVersions();
    }

    @Override // id.icapps.savera.devices.miband.AbstractMiBandFWHelper
    public boolean isFirmwareGenerallyCompatibleWith(GBDevice device) {
        return this.firmwareInfo.isGenerallyCompatibleWith(device);
    }

    @Override // id.icapps.savera.devices.miband.AbstractMiBandFWHelper
    public boolean isSingleFirmware() {
        return true;
    }

    @Override // id.icapps.savera.devices.miband.AbstractMiBandFWHelper
    public void checkValid() throws IllegalArgumentException {
        this.firmwareInfo.checkValid();
    }

    @Override // id.icapps.savera.devices.miband.AbstractMiBandFWHelper
    public HuamiFirmwareType getFirmwareType() {
        return this.firmwareInfo.getFirmwareType();
    }

    @Override // id.icapps.savera.devices.miband.AbstractMiBandFWHelper
    public void unsetFwBytes() {
        super.unsetFwBytes();
        this.firmwareInfo.unsetFwBytes();
    }

    public AbstractHuamiFirmwareInfo getFirmwareInfo() {
        return this.firmwareInfo;
    }

    @Override // id.icapps.savera.devices.miband.AbstractMiBandFWHelper
    public Bitmap getPreview() {
        if (this.firmwareInfo != null) {
            return this.firmwareInfo.getPreview();
        }
        return null;
    }
}
