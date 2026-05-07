package id.icapps.savera.devices.lefun.commands;

import java.nio.ByteBuffer;

/* loaded from: classes15.dex */
public class GetStepsDataCommand extends BaseCommand {
    private int calories;
    private byte day;
    private byte daysAgo;
    private int distance;
    private byte month;
    private int steps;
    private byte year;

    public byte getDaysAgo() {
        return this.daysAgo;
    }

    public void setDaysAgo(byte daysAgo) {
        if (daysAgo < 0 || daysAgo > 6) {
            throw new IllegalArgumentException("Days ago must be between 0 and 6 inclusive");
        }
        this.daysAgo = daysAgo;
    }

    public byte getYear() {
        return this.year;
    }

    public byte getMonth() {
        return this.month;
    }

    public byte getDay() {
        return this.day;
    }

    public int getSteps() {
        return this.steps;
    }

    public int getDistance() {
        return this.distance;
    }

    public int getCalories() {
        return this.calories;
    }

    @Override // id.icapps.savera.devices.lefun.commands.BaseCommand
    protected void deserializeParams(byte id2, ByteBuffer params) {
        validateIdAndLength(id2, params, (byte) 18, 16);
        this.daysAgo = params.get();
        this.year = params.get();
        this.month = params.get();
        this.day = params.get();
        this.steps = params.getInt();
        this.distance = params.getInt();
        this.calories = params.getInt();
    }

    @Override // id.icapps.savera.devices.lefun.commands.BaseCommand
    protected byte serializeParams(ByteBuffer params) {
        params.put(this.daysAgo);
        return (byte) 18;
    }
}
