package id.icapps.savera.service.devices.um25.Data;

import java.io.Serializable;

/* loaded from: classes15.dex */
public class CaptureGroup implements Serializable {
    private int flownCurrent;
    private int flownWattage;
    private int index;

    public CaptureGroup(int index, int flownCurrent, int flownWattage) {
        this.flownCurrent = flownCurrent;
        this.flownWattage = flownWattage;
        this.index = index;
    }

    public int getIndex() {
        return this.index;
    }

    public void setIndex(int index) {
        this.index = index;
    }

    public int getFlownCurrent() {
        return this.flownCurrent;
    }

    public void setFlownCurrent(int flownCurrent) {
        this.flownCurrent = flownCurrent;
    }

    public int getFlownWattage() {
        return this.flownWattage;
    }

    public void setFlownWattage(int flownWattage) {
        this.flownWattage = flownWattage;
    }
}
