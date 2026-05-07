package id.icapps.savera.service.devices.huawei.requests;

import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.packets.FitnessData;
import id.icapps.savera.model.ActivityUser;
import id.icapps.savera.service.devices.huawei.HuaweiSupportProvider;
import id.icapps.savera.service.devices.huawei.requests.Request;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import p010j$.time.LocalDate;

/* loaded from: classes10.dex */
public class SendFitnessUserInfoRequest extends Request {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) SendFitnessUserInfoRequest.class);

    public SendFitnessUserInfoRequest(HuaweiSupportProvider support) {
        super(support);
        this.serviceId = (byte) 7;
        this.commandId = (byte) 2;
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected List<byte[]> createRequest() throws Request.RequestCreationException {
        try {
            ActivityUser activityUser = new ActivityUser();
            byte gender = 3;
            if (activityUser.getGender() == 0) {
                gender = 2;
            } else if (activityUser.getGender() == 1) {
                gender = 1;
            }
            LocalDate dateOfBirth = activityUser.getDateOfBirth();
            int birthdayEncoded = dateOfBirth.getYear() << 16;
            return new FitnessData.UserInfo.Request(this.paramsProvider, activityUser.getHeightCm(), activityUser.getWeightKg(), activityUser.getAge(), birthdayEncoded + (dateOfBirth.getMonthValue() << 8) + dateOfBirth.getDayOfMonth(), gender).serialize();
        } catch (HuaweiPacket.CryptoException e) {
            throw new Request.RequestCreationException(e);
        }
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected void processResponse() {
        LOG.debug("handle Send Fitness UserInfo Request");
    }
}
