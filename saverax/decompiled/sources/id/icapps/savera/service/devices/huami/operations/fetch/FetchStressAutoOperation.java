package id.icapps.savera.service.devices.huami.operations.fetch;

import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.devices.huami.HuamiCoordinator;
import id.icapps.savera.devices.huami.HuamiStressSampleProvider;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.Device;
import id.icapps.savera.entities.HuamiStressSample;
import id.icapps.savera.entities.User;
import id.icapps.savera.model.StressSample;
import id.icapps.savera.service.devices.huami.HuamiSupport;
import id.icapps.savera.util.C2505GB;
import java.util.ArrayList;
import java.util.GregorianCalendar;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes9.dex */
public class FetchStressAutoOperation extends AbstractRepeatingFetchOperation {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) FetchStressAutoOperation.class);

    public FetchStressAutoOperation(HuamiSupport support) {
        super(support, HuamiFetchDataType.STRESS_AUTOMATIC);
    }

    @Override // id.icapps.savera.service.devices.huami.operations.fetch.AbstractFetchOperation
    protected String taskDescription() {
        return getContext().getString(C1661R.string.busy_task_fetch_stress_data);
    }

    @Override // id.icapps.savera.service.devices.huami.operations.fetch.AbstractRepeatingFetchOperation
    protected boolean handleActivityData(GregorianCalendar timestamp, byte[] bytes) {
        List<HuamiStressSample> samples = new ArrayList<>();
        for (byte b : bytes) {
            if (b == -1) {
                timestamp.add(12, 1);
            } else {
                int stress = b & 255;
                LOG.trace("Stress (auto) at {}: {}", timestamp.getTime(), Integer.valueOf(stress));
                HuamiStressSample sample = new HuamiStressSample();
                sample.setTimestamp(timestamp.getTimeInMillis());
                sample.setTypeNum(StressSample.Type.AUTOMATIC.getNum());
                sample.setStress(stress);
                samples.add(sample);
                timestamp.add(12, 1);
            }
        }
        timestamp.add(12, -1);
        return persistSamples(samples);
    }

    protected boolean persistSamples(List<HuamiStressSample> samples) {
        try {
            DBHandler handler = GBApplication.acquireDB();
            try {
                DaoSession session = handler.getDaoSession();
                Device device = DBHelper.getDevice(getDevice(), session);
                User user = DBHelper.getUser(session);
                HuamiCoordinator coordinator = (HuamiCoordinator) getDevice().getDeviceCoordinator();
                HuamiStressSampleProvider sampleProvider = coordinator.getStressSampleProvider(getDevice(), session);
                for (HuamiStressSample sample : samples) {
                    sample.setDevice(device);
                    sample.setUser(user);
                }
                LOG.debug("Will persist {} auto stress samples", Integer.valueOf(samples.size()));
                sampleProvider.addSamples(samples);
                if (handler != null) {
                    handler.close();
                }
                return true;
            } finally {
            }
        } catch (Exception e) {
            C2505GB.toast(getContext(), "Error saving auto stress samples", 1, 3, e);
            return false;
        }
    }

    @Override // id.icapps.savera.service.devices.huami.operations.fetch.AbstractFetchOperation
    protected String getLastSyncTimeKey() {
        return "lastStressAutoTimeMillis";
    }
}
