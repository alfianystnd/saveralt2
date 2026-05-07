package id.icapps.savera.service.devices.huawei.requests;

import android.content.SharedPreferences;
import id.icapps.savera.GBApplication;
import id.icapps.savera.devices.huawei.HuaweiConstants;
import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.packets.DeviceConfig;
import id.icapps.savera.service.devices.huawei.HuaweiSupportProvider;
import id.icapps.savera.service.devices.huawei.requests.Request;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes10.dex */
public class GetDndLiftWristTypeRequest extends Request {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) GetDndLiftWristTypeRequest.class);

    public GetDndLiftWristTypeRequest(HuaweiSupportProvider support) {
        super(support);
        this.serviceId = (byte) 1;
        this.commandId = (byte) 29;
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected boolean requestSupported() {
        return this.supportProvider.getHuaweiCoordinator().supportsQueryDndLiftWristDisturbType();
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected List<byte[]> createRequest() throws Request.RequestCreationException {
        try {
            return new DeviceConfig.DndLiftWristType.Request(this.paramsProvider).serialize();
        } catch (HuaweiPacket.CryptoException e) {
            throw new Request.RequestCreationException(e);
        }
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected void processResponse() throws Request.ResponseParseException {
        LOG.debug("handle DND Allow Content");
        if (!(this.receivedPacket instanceof DeviceConfig.DndLiftWristType.Response)) {
            throw new Request.ResponseTypeMismatchException(this.receivedPacket, DeviceConfig.DndLiftWristType.Response.class);
        }
        SharedPreferences sharedPrefs = GBApplication.getDeviceSpecificSharedPrefs(this.supportProvider.getDeviceMac());
        SharedPreferences.Editor editor = sharedPrefs.edit();
        editor.putInt(HuaweiConstants.PREF_HUAWEI_DND_LIFT_WRIST_TYPE, ((DeviceConfig.DndLiftWristType.Response) this.receivedPacket).dndLiftWristType);
        editor.apply();
    }
}
