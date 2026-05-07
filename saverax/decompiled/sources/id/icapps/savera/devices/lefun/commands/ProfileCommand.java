package id.icapps.savera.devices.lefun.commands;

import java.nio.ByteBuffer;

/* loaded from: classes15.dex */
public class ProfileCommand extends BaseCommand {
    public static final byte GENDER_FEMALE = 0;
    public static final byte GENDER_MALE = 1;
    private byte age;
    private byte gender;
    private byte height;

    /* renamed from: op */
    private byte f564op;
    private boolean setSuccess;
    private byte weight;

    public byte getOp() {
        return this.f564op;
    }

    public void setOp(byte op) {
        if (op != 0 && op != 1) {
            throw new IllegalArgumentException("Operation must be get or set");
        }
        this.f564op = op;
    }

    public byte getGender() {
        return this.gender;
    }

    public void setGender(byte gender) {
        if (gender != 0 && gender != 1) {
            throw new IllegalArgumentException("Invalid gender");
        }
        this.gender = gender;
    }

    public byte getHeight() {
        return this.height;
    }

    public void setHeight(byte height) {
        int intHeight = height & 255;
        if (intHeight < 40 || intHeight > 210) {
            throw new IllegalArgumentException("Height must be between 40 and 210 cm inclusive");
        }
        this.height = height;
    }

    public byte getWeight() {
        return this.weight;
    }

    public void setWeight(byte weight) {
        int intWeight = weight & 255;
        if (intWeight < 5 || intWeight > 200) {
            throw new IllegalArgumentException("Weight must be between 5 and 200 kg inclusive");
        }
        this.weight = weight;
    }

    public byte getAge() {
        return this.age;
    }

    public void setAge(byte age) {
        if (age < 0 || age > 110) {
            throw new IllegalArgumentException("Age must be between 0 and 110 years inclusive");
        }
        this.age = age;
    }

    public boolean isSetSuccess() {
        return this.setSuccess;
    }

    @Override // id.icapps.savera.devices.lefun.commands.BaseCommand
    protected void deserializeParams(byte id2, ByteBuffer params) {
        validateId(id2, (byte) 6);
        int paramsLength = params.limit() - params.position();
        if (paramsLength < 1) {
            throwUnexpectedLength();
        }
        this.f564op = params.get();
        if (this.f564op != 0) {
            if (this.f564op == 1) {
                if (paramsLength != 2) {
                    throwUnexpectedLength();
                }
                this.setSuccess = params.get() == 1;
                return;
            }
            throw new IllegalArgumentException("Invalid operation type received");
        }
        if (paramsLength != 5) {
            throwUnexpectedLength();
        }
        this.gender = params.get();
        this.height = params.get();
        this.weight = params.get();
        this.age = params.get();
    }

    @Override // id.icapps.savera.devices.lefun.commands.BaseCommand
    protected byte serializeParams(ByteBuffer params) {
        params.put(this.f564op);
        if (this.f564op == 1) {
            params.put(this.gender);
            params.put(this.height);
            params.put(this.weight);
            params.put(this.age);
            return (byte) 6;
        }
        return (byte) 6;
    }
}
