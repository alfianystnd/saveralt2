package id.icapps.savera.entities;

import id.icapps.savera.model.ValidByDate;
import java.util.Date;

/* loaded from: classes9.dex */
public class DeviceAttributes implements ValidByDate {
    private long deviceId;
    private String firmwareVersion1;
    private String firmwareVersion2;

    /* renamed from: id, reason: collision with root package name */
    private Long f184id;
    private Date validFromUTC;
    private Date validToUTC;
    private String volatileIdentifier;

    public DeviceAttributes() {
    }

    public DeviceAttributes(Long id2) {
        this.f184id = id2;
    }

    public DeviceAttributes(Long id2, String firmwareVersion1, String firmwareVersion2, Date validFromUTC, Date validToUTC, long deviceId, String volatileIdentifier) {
        this.f184id = id2;
        this.firmwareVersion1 = firmwareVersion1;
        this.firmwareVersion2 = firmwareVersion2;
        this.validFromUTC = validFromUTC;
        this.validToUTC = validToUTC;
        this.deviceId = deviceId;
        this.volatileIdentifier = volatileIdentifier;
    }

    public Long getId() {
        return this.f184id;
    }

    public void setId(Long id2) {
        this.f184id = id2;
    }

    public String getFirmwareVersion1() {
        return this.firmwareVersion1;
    }

    public void setFirmwareVersion1(String firmwareVersion1) {
        this.firmwareVersion1 = firmwareVersion1;
    }

    public String getFirmwareVersion2() {
        return this.firmwareVersion2;
    }

    public void setFirmwareVersion2(String firmwareVersion2) {
        this.firmwareVersion2 = firmwareVersion2;
    }

    @Override // id.icapps.savera.model.ValidByDate
    public Date getValidFromUTC() {
        return this.validFromUTC;
    }

    public void setValidFromUTC(Date validFromUTC) {
        this.validFromUTC = validFromUTC;
    }

    @Override // id.icapps.savera.model.ValidByDate
    public Date getValidToUTC() {
        return this.validToUTC;
    }

    public void setValidToUTC(Date validToUTC) {
        this.validToUTC = validToUTC;
    }

    public long getDeviceId() {
        return this.deviceId;
    }

    public void setDeviceId(long deviceId) {
        this.deviceId = deviceId;
    }

    public String getVolatileIdentifier() {
        return this.volatileIdentifier;
    }

    public void setVolatileIdentifier(String volatileIdentifier) {
        this.volatileIdentifier = volatileIdentifier;
    }
}
