package id.icapps.savera.service.devices.huawei.requests;

import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.packets.Alarms;
import id.icapps.savera.entities.Alarm;
import id.icapps.savera.service.devices.huawei.HuaweiSupportProvider;
import id.icapps.savera.service.devices.huawei.requests.Request;
import java.util.List;

/* loaded from: classes10.dex */
public class GetSmartAlarmList extends Request {
    public GetSmartAlarmList(HuaweiSupportProvider support) {
        super(support);
        this.serviceId = (byte) 8;
        this.commandId = (byte) 4;
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected boolean requestSupported() {
        return this.supportProvider.getHuaweiCoordinator().supportsChangingAlarm() && this.supportProvider.getHuaweiCoordinator().supportsSmartAlarm(this.supportProvider.getDevice());
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected List<byte[]> createRequest() throws Request.RequestCreationException {
        try {
            return new Alarms.SmartAlarmList.Request(this.supportProvider.getParamsProvider()).serialize();
        } catch (HuaweiPacket.CryptoException e) {
            throw new Request.RequestCreationException(e);
        }
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected void processResponse() throws Request.ResponseParseException {
        if (!(this.receivedPacket instanceof Alarms.SmartAlarmList.Response)) {
            throw new Request.ResponseTypeMismatchException(this.receivedPacket, Alarms.SmartAlarmList.Response.class);
        }
        Alarms.SmartAlarm smartAlarm = ((Alarms.SmartAlarmList.Response) this.receivedPacket).smartAlarm;
        if (smartAlarm != null) {
            this.supportProvider.saveAlarms(new Alarm[]{new Alarm(0L, 0L, 0, smartAlarm.status, true, Integer.valueOf(smartAlarm.aheadTime), false, smartAlarm.repeat, smartAlarm.startHour, smartAlarm.startMinute, false, "Smart alarm", "")});
        } else {
            this.supportProvider.saveAlarms(new Alarm[]{new Alarm(0L, 0L, 0, false, true, null, false, 0, 0, 0, true, "Smart alarm", "")});
        }
    }
}
