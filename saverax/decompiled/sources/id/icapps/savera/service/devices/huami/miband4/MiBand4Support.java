package id.icapps.savera.service.devices.huami.miband4;

import android.content.Context;
import android.net.Uri;
import id.icapps.savera.devices.huami.HuamiCoordinator;
import id.icapps.savera.devices.huami.HuamiFWHelper;
import id.icapps.savera.devices.huami.miband4.MiBand4FWHelper;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.devices.huami.miband3.MiBand3Support;
import id.icapps.savera.service.devices.huami.operations.update.UpdateFirmwareOperation;
import id.icapps.savera.service.devices.huami.operations.update.UpdateFirmwareOperationNew;
import java.io.IOException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes16.dex */
public class MiBand4Support extends MiBand3Support {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) MiBand4Support.class);

    @Override // id.icapps.savera.service.devices.huami.HuamiSupport
    public byte getCryptFlags() {
        return Byte.MIN_VALUE;
    }

    @Override // id.icapps.savera.service.devices.huami.HuamiSupport
    protected boolean notificationHasExtraHeader() {
        return true;
    }

    @Override // id.icapps.savera.service.devices.huami.miband3.MiBand3Support, id.icapps.savera.service.devices.huami.amazfitbip.AmazfitBipSupport, id.icapps.savera.service.devices.huami.HuamiSupport
    public HuamiFWHelper createFWHelper(Uri uri, Context context) throws IOException {
        return new MiBand4FWHelper(uri, context);
    }

    @Override // id.icapps.savera.service.devices.huami.HuamiSupport
    public UpdateFirmwareOperation createUpdateFirmwareOperation(Uri uri) {
        return new UpdateFirmwareOperationNew(uri, this);
    }

    @Override // id.icapps.savera.service.devices.huami.HuamiSupport
    public void phase3Initialize(TransactionBuilder builder) {
        super.phase3Initialize(builder);
        LOG.info("phase3Initialize...");
        if (HuamiCoordinator.getOverwriteSettingsOnConnection(getDevice().getAddress())) {
            setActivateDisplayOnLiftWristSensitivity(builder);
        }
    }
}
