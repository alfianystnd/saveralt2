package id.icapps.savera.service.devices.huawei.requests;

import id.icapps.savera.GBApplication;
import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.packets.FitnessData;
import id.icapps.savera.model.ActivityUser;
import id.icapps.savera.service.devices.huawei.HuaweiSupportProvider;
import id.icapps.savera.service.devices.huawei.requests.Request;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes10.dex */
public class SendFitnessGoalRequest extends Request {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) SendFitnessGoalRequest.class);

    public SendFitnessGoalRequest(HuaweiSupportProvider support) {
        super(support);
        this.serviceId = (byte) 7;
        this.commandId = (byte) 1;
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected boolean requestSupported() {
        return this.supportProvider.getHuaweiCoordinator().supportsMotionGoal();
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected List<byte[]> createRequest() throws Request.RequestCreationException {
        try {
            int stepGoal = GBApplication.getPrefs().getInt("fitness_goal", ActivityUser.defaultUserStepsGoal);
            return new FitnessData.MotionGoal.Request(this.paramsProvider, (byte) 1, (byte) 0, stepGoal, 0, (short) 0).serialize();
        } catch (HuaweiPacket.CryptoException e) {
            throw new Request.RequestCreationException(e);
        }
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected void processResponse() {
        LOG.debug("handle Send Fitness Goal Request");
    }
}
