package id.icapps.savera.service.devices.qhybrid.requests.fossil.file;

import android.content.Context;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.btle.actions.SetProgressAction;
import id.icapps.savera.service.devices.qhybrid.adapter.fossil.FossilWatchAdapter;
import id.icapps.savera.util.C2505GB;

/* loaded from: classes9.dex */
public class FirmwareFilePutRequest extends FilePutRawRequest {
    public FirmwareFilePutRequest(byte[] firmwareBytes, FossilWatchAdapter adapter) {
        super((short) 255, firmwareBytes, adapter);
    }

    @Override // id.icapps.savera.service.devices.qhybrid.requests.fossil.file.FilePutRawRequest
    public void onPacketWritten(TransactionBuilder transactionBuilder, int packetNr, int packetCount) {
        int progressPercent = (int) ((packetNr / packetCount) * 100.0f);
        transactionBuilder.add(new SetProgressAction(GBApplication.getContext().getString(C1661R.string.updatefirmwareoperation_update_in_progress), true, progressPercent, GBApplication.getContext()));
    }

    @Override // id.icapps.savera.service.devices.qhybrid.requests.fossil.file.FilePutRawRequest
    public void onFilePut(boolean success) {
        Context context = GBApplication.getContext();
        if (success) {
            C2505GB.updateInstallNotification(context.getString(C1661R.string.updatefirmwareoperation_update_complete), false, 100, context);
        } else {
            C2505GB.updateInstallNotification(context.getString(C1661R.string.updatefirmwareoperation_write_failed), false, 0, context);
        }
    }
}
