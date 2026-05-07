package id.icapps.savera.devices.miband;

import android.content.Context;
import android.net.Uri;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.service.devices.huami.HuamiFirmwareType;
import id.icapps.savera.service.devices.miband.AbstractMiFirmwareInfo;
import java.io.IOException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes9.dex */
public class MiBandFWHelper extends AbstractMiBandFWHelper {
    public static final int FW_16779790 = 16779790;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) MiBandFWHelper.class);
    private AbstractMiFirmwareInfo firmwareInfo;
    private final int[] whitelistedFirmwareVersion;

    public MiBandFWHelper(Uri uri, Context context) throws IOException {
        super(uri, context);
        this.whitelistedFirmwareVersion = new int[]{16779534, 16779547, 16779568, 16779585, 16779779, 16779782, 16779787, 68094986, 68158215, 68158486, 68160271, 84870926};
    }

    @Override // id.icapps.savera.devices.miband.AbstractMiBandFWHelper
    public String getFirmwareKind() {
        return GBApplication.getContext().getString(C1661R.string.kind_firmware);
    }

    @Override // id.icapps.savera.devices.miband.AbstractMiBandFWHelper
    public int getFirmwareVersion() {
        return this.firmwareInfo.getFirst().getFirmwareVersion();
    }

    @Override // id.icapps.savera.devices.miband.AbstractMiBandFWHelper
    public int getFirmware2Version() {
        return this.firmwareInfo.getFirst().getFirmwareVersion();
    }

    @Override // id.icapps.savera.devices.miband.AbstractMiBandFWHelper
    public String getHumanFirmwareVersion2() {
        return format(this.firmwareInfo.getSecond().getFirmwareVersion());
    }

    @Override // id.icapps.savera.devices.miband.AbstractMiBandFWHelper
    protected int[] getWhitelistedFirmwareVersions() {
        return this.whitelistedFirmwareVersion;
    }

    @Override // id.icapps.savera.devices.miband.AbstractMiBandFWHelper
    public boolean isFirmwareGenerallyCompatibleWith(GBDevice device) {
        return this.firmwareInfo.isGenerallyCompatibleWith(device);
    }

    @Override // id.icapps.savera.devices.miband.AbstractMiBandFWHelper
    public boolean isSingleFirmware() {
        return this.firmwareInfo.isSingleMiBandFirmware();
    }

    @Override // id.icapps.savera.devices.miband.AbstractMiBandFWHelper
    protected void determineFirmwareInfo(byte[] wholeFirmwareBytes) {
        this.firmwareInfo = AbstractMiFirmwareInfo.determineFirmwareInfoFor(wholeFirmwareBytes);
    }

    @Override // id.icapps.savera.devices.miband.AbstractMiBandFWHelper
    public void checkValid() throws IllegalArgumentException {
        this.firmwareInfo.checkValid();
    }

    @Override // id.icapps.savera.devices.miband.AbstractMiBandFWHelper
    public HuamiFirmwareType getFirmwareType() {
        return null;
    }

    public static AbstractMiFirmwareInfo determineFirmwareInfoFor(byte[] wholeFirmwareBytes) {
        return AbstractMiFirmwareInfo.determineFirmwareInfoFor(wholeFirmwareBytes);
    }

    public AbstractMiFirmwareInfo getFirmwareInfo() {
        return this.firmwareInfo;
    }
}
