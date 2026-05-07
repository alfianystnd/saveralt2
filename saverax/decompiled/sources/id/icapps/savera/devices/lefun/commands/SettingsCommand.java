package id.icapps.savera.devices.lefun.commands;

import java.nio.ByteBuffer;

/* loaded from: classes15.dex */
public class SettingsCommand extends BaseCommand {
    public static final byte AM_PM_12_HOUR = 1;
    public static final byte AM_PM_24_HOUR = 0;
    public static final byte MEASUREMENT_UNIT_IMPERIAL = 1;
    public static final byte MEASUREMENT_UNIT_METRIC = 0;
    private byte amPmIndicator;
    private byte measurementUnit;

    /* renamed from: op */
    private byte f566op;
    private byte option1;
    private boolean setSuccess;

    public byte getOp() {
        return this.f566op;
    }

    public void setOp(byte op) {
        if (op != 0 && op != 1) {
            throw new IllegalArgumentException("Operation must be get or set");
        }
        this.f566op = op;
    }

    public byte getOption1() {
        return this.option1;
    }

    public void setOption1(byte option1) {
        if (option1 != -1 && (option1 < 0 || option1 > 24)) {
            throw new IllegalArgumentException("option1 must be between 0 and 24 inclusive");
        }
        this.option1 = option1;
    }

    public byte getAmPmIndicator() {
        return this.amPmIndicator;
    }

    public void setAmPmIndicator(byte amPmIndicator) {
        if (amPmIndicator != -1 && amPmIndicator != 1 && amPmIndicator != 0) {
            throw new IllegalArgumentException("Indicator must be 12 or 24 hours");
        }
        this.amPmIndicator = amPmIndicator;
    }

    public byte getMeasurementUnit() {
        return this.measurementUnit;
    }

    public void setMeasurementUnit(byte measurementUnit) {
        if (measurementUnit != -1 && measurementUnit != 0 && measurementUnit != 1) {
            throw new IllegalArgumentException("Unit must be metric or imperial");
        }
        this.measurementUnit = measurementUnit;
    }

    public boolean isSetSuccess() {
        return this.setSuccess;
    }

    @Override // id.icapps.savera.devices.lefun.commands.BaseCommand
    protected void deserializeParams(byte id2, ByteBuffer params) {
        validateId(id2, (byte) 2);
        int paramsLength = params.limit() - params.position();
        if (paramsLength < 1) {
            throwUnexpectedLength();
        }
        this.f566op = params.get();
        if (this.f566op != 0) {
            if (this.f566op == 1) {
                if (paramsLength != 2) {
                    throwUnexpectedLength();
                }
                this.setSuccess = params.get() == 1;
                return;
            }
            throw new IllegalArgumentException("Invalid operation type received");
        }
        if (paramsLength != 4) {
            throwUnexpectedLength();
        }
        this.option1 = params.get();
        this.amPmIndicator = params.get();
        this.measurementUnit = params.get();
    }

    @Override // id.icapps.savera.devices.lefun.commands.BaseCommand
    protected byte serializeParams(ByteBuffer params) {
        params.put(this.f566op);
        if (this.f566op == 1) {
            params.put(this.option1);
            params.put(this.amPmIndicator);
            params.put(this.measurementUnit);
            return (byte) 2;
        }
        return (byte) 2;
    }
}
