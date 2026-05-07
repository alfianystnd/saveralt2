package id.icapps.savera.service.devices.miband.operations;

import id.icapps.savera.devices.miband.MiBandService;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.devices.miband.MiBandSupport;

/* loaded from: classes17.dex */
public abstract class AbstractMiBand1Operation extends AbstractMiBandOperation<MiBandSupport> {
    /* JADX INFO: Access modifiers changed from: protected */
    public AbstractMiBand1Operation(MiBandSupport support) {
        super(support);
    }

    @Override // id.icapps.savera.service.devices.miband.operations.AbstractMiBandOperation
    protected void enableOtherNotifications(TransactionBuilder builder, boolean enable) {
        builder.notify(getCharacteristic(MiBandService.UUID_CHARACTERISTIC_REALTIME_STEPS), enable).notify(getCharacteristic(MiBandService.UUID_CHARACTERISTIC_SENSOR_DATA), enable);
    }
}
