package id.icapps.savera.devices.qhybrid;

import android.content.Context;
import android.net.Uri;
import id.icapps.savera.C1661R;
import id.icapps.savera.activities.InstallActivity;
import id.icapps.savera.devices.InstallHandler;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.DeviceType;
import id.icapps.savera.model.GenericItem;
import id.icapps.savera.util.UriHelper;
import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/* loaded from: classes13.dex */
public class FossilInstallHandler implements InstallHandler {
    private final Context mContext;
    private boolean mIsValid;
    private String mVersion;

    /* JADX INFO: Access modifiers changed from: package-private */
    public FossilInstallHandler(Uri uri, Context context) {
        this.mVersion = "(Unknown version)";
        this.mContext = context;
        try {
            UriHelper uriHelper = UriHelper.get(uri, this.mContext);
            try {
                InputStream in = new BufferedInputStream(uriHelper.openInputStream());
                try {
                    byte[] bytes = new byte[32];
                    int read = in.read(bytes);
                    if (read < 32) {
                        this.mIsValid = false;
                        in.close();
                        return;
                    }
                    ByteBuffer buf = ByteBuffer.wrap(bytes);
                    buf.order(ByteOrder.LITTLE_ENDIAN);
                    int header0 = buf.getInt();
                    buf.getInt();
                    int header2 = buf.getInt();
                    int header3 = buf.getInt();
                    if (header0 == 1 && header2 == 73728 && header3 == 73728) {
                        buf.getInt();
                        int version1 = buf.get() % 255;
                        int version2 = buf.get() & 255;
                        this.mVersion = "DN0.0." + version1 + "." + version2;
                        in.close();
                        this.mIsValid = true;
                        return;
                    }
                    this.mIsValid = false;
                    in.close();
                } finally {
                }
            } catch (Exception e) {
                this.mIsValid = false;
            }
        } catch (IOException e2) {
            this.mIsValid = false;
        }
    }

    @Override // id.icapps.savera.devices.InstallHandler
    public void validateInstallation(InstallActivity installActivity, GBDevice device) {
        if (device.isBusy()) {
            installActivity.setInfoText(device.getBusyTask());
            installActivity.setInstallEnabled(false);
            return;
        }
        if (device.getType() != DeviceType.FOSSILQHYBRID || !device.isConnected()) {
            installActivity.setInfoText("Element cannot be installed 3");
            installActivity.setInstallEnabled(false);
            return;
        }
        GenericItem installItem = new GenericItem();
        installItem.setIcon(C1661R.drawable.ic_firmware);
        installItem.setName("Fossil Hybrid Firmware");
        installItem.setDetails(this.mVersion);
        installActivity.setInfoText(this.mContext.getString(C1661R.string.firmware_install_warning, "(unknown)"));
        installActivity.setInstallEnabled(true);
        installActivity.setInstallItem(installItem);
    }

    @Override // id.icapps.savera.devices.InstallHandler
    public void onStartInstall(GBDevice device) {
    }

    @Override // id.icapps.savera.devices.InstallHandler
    public boolean isValid() {
        return this.mIsValid;
    }
}
