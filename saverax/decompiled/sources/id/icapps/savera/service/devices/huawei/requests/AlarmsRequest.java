package id.icapps.savera.service.devices.huawei.requests;

import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.packets.Alarms;
import id.icapps.savera.model.Alarm;
import id.icapps.savera.service.devices.huawei.HuaweiSupportProvider;
import id.icapps.savera.service.devices.huawei.requests.Request;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes10.dex */
public class AlarmsRequest extends Request {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) AlarmsRequest.class);
    private Alarms.EventAlarmsRequest eventAlarmsRequest;
    private Alarms.SmartAlarmRequest smartAlarmRequest;

    public AlarmsRequest(HuaweiSupportProvider support, boolean smart) {
        super(support);
        this.eventAlarmsRequest = null;
        this.smartAlarmRequest = null;
        this.serviceId = (byte) 8;
        this.commandId = smart ? (byte) 2 : (byte) 1;
        if (!smart) {
            this.eventAlarmsRequest = new Alarms.EventAlarmsRequest(support.getParamsProvider());
        }
    }

    public void addEventAlarm(Alarm alarm, boolean increasePosition) {
        if (!alarm.getUnused()) {
            byte position = (byte) alarm.getPosition();
            if (increasePosition) {
                position = (byte) (position + 1);
            }
            this.eventAlarmsRequest.addEventAlarm(new Alarms.EventAlarm(position, alarm.getEnabled(), (byte) alarm.getHour(), (byte) alarm.getMinute(), (byte) alarm.getRepetition(), alarm.getTitle()));
        }
    }

    public void buildSmartAlarm(Alarm alarm) {
        Integer smartWakeupInterval = alarm.getSmartWakeupInterval();
        this.smartAlarmRequest = new Alarms.SmartAlarmRequest(this.paramsProvider, new Alarms.SmartAlarm(alarm.getEnabled() && !alarm.getUnused(), (byte) alarm.getHour(), (byte) alarm.getMinute(), (byte) alarm.getRepetition(), smartWakeupInterval == null ? (byte) 5 : smartWakeupInterval.byteValue()));
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected List<byte[]> createRequest() throws Request.RequestCreationException {
        try {
            if (this.eventAlarmsRequest != null) {
                return this.eventAlarmsRequest.serialize();
            }
            if (this.smartAlarmRequest != null) {
                return this.smartAlarmRequest.serialize();
            }
            throw new Request.RequestCreationException("No alarms set");
        } catch (HuaweiPacket.CryptoException e) {
            throw new Request.RequestCreationException(e);
        }
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected void processResponse() {
        LOG.debug("handle Alarm");
    }
}
