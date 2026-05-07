package id.icapps.savera.service.devices.garmin.fit.messages;

import id.icapps.savera.service.devices.garmin.FileType;
import id.icapps.savera.service.devices.garmin.fit.RecordData;
import id.icapps.savera.service.devices.garmin.fit.RecordDefinition;
import id.icapps.savera.service.devices.garmin.fit.RecordHeader;

/* loaded from: classes10.dex */
public class FitFileId extends RecordData {
    public FitFileId(RecordDefinition recordDefinition, RecordHeader recordHeader) {
        super(recordDefinition, recordHeader);
        int globalNumber = recordDefinition.getGlobalFITMessage().getNumber();
        if (globalNumber != 0) {
            throw new IllegalArgumentException("FitFileId expects global messages of 0, got " + globalNumber);
        }
    }

    public FileType.FILETYPE getType() {
        return (FileType.FILETYPE) getFieldByNumber(0);
    }

    public Integer getManufacturer() {
        return (Integer) getFieldByNumber(1);
    }

    public Integer getProduct() {
        return (Integer) getFieldByNumber(2);
    }

    public Long getSerialNumber() {
        return (Long) getFieldByNumber(3);
    }

    public Long getTimeCreated() {
        return (Long) getFieldByNumber(4);
    }

    public Integer getNumber() {
        return (Integer) getFieldByNumber(5);
    }

    public Integer getManufacturerPartner() {
        return (Integer) getFieldByNumber(6);
    }

    public String getProductName() {
        return (String) getFieldByNumber(8);
    }
}
