package id.icapps.savera.service.devices.um25.Data;

import java.io.Serializable;

/* loaded from: classes15.dex */
public class MeasurementData implements Serializable {
    private int cableResistance;
    private CaptureGroup[] captureGroups;
    private int chargedCurrent;
    private int chargedWattage;
    private int chargingSeconds;
    private int current;
    private int temperatureCelcius;
    private int temperatureFahreheit;
    private int thresholdCurrent;
    private int voltage;
    private int voltageDataNegative;
    private int voltageDataPositive;
    private int wattage;

    public MeasurementData(int voltage, int current, int wattage, int temperatureCelcius, int temperatureFahreheit, CaptureGroup[] captureGroups, int voltageDataPositive, int voltageDataNegative, int chargedCurrent, int chargedWattage, int thresholdCurrent, int chargingSeconds, int cableResistance) {
        this.voltage = voltage;
        this.current = current;
        this.wattage = wattage;
        this.temperatureCelcius = temperatureCelcius;
        this.temperatureFahreheit = temperatureFahreheit;
        this.captureGroups = captureGroups;
        this.voltageDataPositive = voltageDataPositive;
        this.voltageDataNegative = voltageDataNegative;
        this.chargedCurrent = chargedCurrent;
        this.chargedWattage = chargedWattage;
        this.thresholdCurrent = thresholdCurrent;
        this.chargingSeconds = chargingSeconds;
        this.cableResistance = cableResistance;
    }

    public int getVoltage() {
        return this.voltage;
    }

    public int getCurrent() {
        return this.current;
    }

    public int getWattage() {
        return this.wattage;
    }

    public int getTemperatureCelcius() {
        return this.temperatureCelcius;
    }

    public int getTemperatureFahreheit() {
        return this.temperatureFahreheit;
    }

    public CaptureGroup[] getCaptureGroups() {
        return this.captureGroups;
    }

    public int getVoltageDataPositive() {
        return this.voltageDataPositive;
    }

    public int getVoltageDataNegative() {
        return this.voltageDataNegative;
    }

    public int getChargedCurrent() {
        return this.chargedCurrent;
    }

    public int getChargedWattage() {
        return this.chargedWattage;
    }

    public int getThresholdCurrent() {
        return this.thresholdCurrent * 10;
    }

    public int getChargingSeconds() {
        return this.chargingSeconds;
    }

    public int getCableResistance() {
        return this.cableResistance;
    }
}
