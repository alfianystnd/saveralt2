package id.icapps.savera.service.devices.binary_sensor.protocol.parameter;

import id.icapps.savera.service.devices.binary_sensor.protocol.constants.ParameterId;
import id.icapps.savera.service.devices.binary_sensor.protocol.constants.ReportState;

/* loaded from: classes17.dex */
public class ReportStatus extends Parameter {
    ReportState reportState;

    public ReportStatus(ReportState reportState) {
        super(ParameterId.PARAMETER_ID_REPORT_STATUS, reportState.getReportStateByte());
        this.reportState = reportState;
    }

    public static ReportStatus decode(byte[] data) {
        return new ReportStatus(ReportState.fromReportStateByte(data[0]));
    }
}
