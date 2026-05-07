package id.icapps.savera.service.devices.huawei.requests;

import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.packets.Alarms;
import id.icapps.savera.entities.Alarm;
import id.icapps.savera.service.devices.huawei.HuaweiSupportProvider;
import id.icapps.savera.service.devices.huawei.requests.Request;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes10.dex */
public class GetEventAlarmList extends Request {
    public GetEventAlarmList(HuaweiSupportProvider support) {
        super(support);
        this.serviceId = (byte) 8;
        this.commandId = (byte) 3;
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected boolean requestSupported() {
        return this.supportProvider.getHuaweiCoordinator().supportsChangingAlarm();
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected List<byte[]> createRequest() throws Request.RequestCreationException {
        try {
            return new Alarms.EventAlarmsList.Request(this.supportProvider.getParamsProvider()).serialize();
        } catch (HuaweiPacket.CryptoException e) {
            throw new Request.RequestCreationException(e);
        }
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected void processResponse() throws Request.ResponseParseException {
        int positionOffset;
        if (!(this.receivedPacket instanceof Alarms.EventAlarmsList.Response)) {
            throw new Request.ResponseTypeMismatchException(this.receivedPacket, Alarms.EventAlarmsList.Response.class);
        }
        List<Alarm> alarms = new ArrayList<>();
        if (this.supportProvider.getCoordinator().getHuaweiCoordinator().supportsSmartAlarm(this.supportProvider.getDevice())) {
            positionOffset = 0;
        } else {
            positionOffset = -1;
        }
        byte usedBitmap = 0;
        for (Alarms.EventAlarm eventAlarm : ((Alarms.EventAlarmsList.Response) this.receivedPacket).eventAlarms) {
            alarms.add(new Alarm(0L, 0L, eventAlarm.index + positionOffset, eventAlarm.status, false, null, false, eventAlarm.repeat, eventAlarm.startHour, eventAlarm.startMinute, false, eventAlarm.name, ""));
            usedBitmap = (byte) ((1 << eventAlarm.index) | usedBitmap);
        }
        for (int i = 1; i < 6; i++) {
            if (((1 << i) & usedBitmap) == 0) {
                alarms.add(new Alarm(0L, 0L, i + positionOffset, false, false, null, false, 0, 0, 0, true, "", ""));
            }
        }
        this.supportProvider.saveAlarms((Alarm[]) alarms.toArray(new Alarm[0]));
    }
}
