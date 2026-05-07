package id.icapps.savera.service.devices.garmin.fit.baseTypes;

import ch.qos.logback.core.net.SyslogConstants;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.ByteBuffer;

/* JADX WARN: Enum visitor error
jadx.core.utils.exceptions.JadxRuntimeException: Init of enum field 'ENUM' uses external variables
	at jadx.core.dex.visitors.EnumVisitor.createEnumFieldByConstructor(EnumVisitor.java:451)
	at jadx.core.dex.visitors.EnumVisitor.processEnumFieldByField(EnumVisitor.java:372)
	at jadx.core.dex.visitors.EnumVisitor.processEnumFieldByWrappedInsn(EnumVisitor.java:337)
	at jadx.core.dex.visitors.EnumVisitor.extractEnumFieldsFromFilledArray(EnumVisitor.java:322)
	at jadx.core.dex.visitors.EnumVisitor.extractEnumFieldsFromInsn(EnumVisitor.java:262)
	at jadx.core.dex.visitors.EnumVisitor.extractEnumFieldsFromInvoke(EnumVisitor.java:293)
	at jadx.core.dex.visitors.EnumVisitor.extractEnumFieldsFromInsn(EnumVisitor.java:266)
	at jadx.core.dex.visitors.EnumVisitor.convertToEnum(EnumVisitor.java:151)
	at jadx.core.dex.visitors.EnumVisitor.visit(EnumVisitor.java:100)
 */
/* JADX WARN: Failed to restore enum class, 'enum' modifier and super class removed */
/* loaded from: classes8.dex */
public final class BaseType {
    private static final /* synthetic */ BaseType[] $VALUES;
    public static final BaseType BASE_TYPE_BYTE;
    public static final BaseType ENUM;
    public static final BaseType FLOAT32;
    public static final BaseType FLOAT64;
    public static final BaseType SINT16;
    public static final BaseType SINT32;
    public static final BaseType SINT64;
    public static final BaseType SINT8;
    public static final BaseType STRING;
    public static final BaseType UINT16;
    public static final BaseType UINT16Z;
    public static final BaseType UINT32;
    public static final BaseType UINT32Z;
    public static final BaseType UINT64;
    public static final BaseType UINT64Z;
    public static final BaseType UINT8;
    public static final BaseType UINT8Z;
    private final BaseTypeInterface baseTypeInterface;
    private final int identifier;

    private static /* synthetic */ BaseType[] $values() {
        return new BaseType[]{ENUM, SINT8, UINT8, SINT16, UINT16, SINT32, UINT32, STRING, FLOAT32, FLOAT64, UINT8Z, UINT16Z, UINT32Z, BASE_TYPE_BYTE, SINT64, UINT64, UINT64Z};
    }

    public static BaseType valueOf(String name) {
        return (BaseType) Enum.valueOf(BaseType.class, name);
    }

    public static BaseType[] values() {
        return (BaseType[]) $VALUES.clone();
    }

    /* JADX WARN: Multi-variable type inference failed */
    static {
        final boolean z = true;
        final int i = 255;
        final boolean z2 = false;
        ENUM = new BaseType("ENUM", 0, 0, new BaseTypeInterface(z, i) { // from class: id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseTypeByte
            private final int invalid;
            private final int max;
            private final int min;
            private final int size = 1;
            private final boolean unsigned;

            /* JADX INFO: Access modifiers changed from: package-private */
            {
                if (z) {
                    this.min = 0;
                    this.max = 255;
                } else {
                    this.min = -128;
                    this.max = 127;
                }
                this.invalid = i;
                this.unsigned = z;
            }

            @Override // id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseTypeInterface
            public int getByteSize() {
                return 1;
            }

            @Override // id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseTypeInterface
            public Object decode(ByteBuffer byteBuffer, double scale, int offset) {
                int b = this.unsigned ? BaseTypeByte$$ExternalSyntheticBackport0.m616m(byteBuffer.get()) : byteBuffer.get();
                if (b < this.min || b > this.max || b == this.invalid) {
                    return null;
                }
                return Double.valueOf((b / scale) - offset);
            }

            @Override // id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseTypeInterface
            public void encode(ByteBuffer byteBuffer, Object o, double scale, int offset) {
                if (o == null) {
                    invalidate(byteBuffer);
                    return;
                }
                int i2 = (int) ((((Number) o).intValue() + offset) * scale);
                if (i2 < this.min || i2 > this.max) {
                    invalidate(byteBuffer);
                } else {
                    byteBuffer.put((byte) i2);
                }
            }

            @Override // id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseTypeInterface
            public void invalidate(ByteBuffer byteBuffer) {
                byteBuffer.put((byte) this.invalid);
            }
        });
        final int i2 = 127;
        SINT8 = new BaseType("SINT8", 1, 1, new BaseTypeInterface(z2, i2) { // from class: id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseTypeByte
            private final int invalid;
            private final int max;
            private final int min;
            private final int size = 1;
            private final boolean unsigned;

            /* JADX INFO: Access modifiers changed from: package-private */
            {
                if (z2) {
                    this.min = 0;
                    this.max = 255;
                } else {
                    this.min = -128;
                    this.max = 127;
                }
                this.invalid = i2;
                this.unsigned = z2;
            }

            @Override // id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseTypeInterface
            public int getByteSize() {
                return 1;
            }

            @Override // id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseTypeInterface
            public Object decode(ByteBuffer byteBuffer, double scale, int offset) {
                int b = this.unsigned ? BaseTypeByte$$ExternalSyntheticBackport0.m616m(byteBuffer.get()) : byteBuffer.get();
                if (b < this.min || b > this.max || b == this.invalid) {
                    return null;
                }
                return Double.valueOf((b / scale) - offset);
            }

            @Override // id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseTypeInterface
            public void encode(ByteBuffer byteBuffer, Object o, double scale, int offset) {
                if (o == null) {
                    invalidate(byteBuffer);
                    return;
                }
                int i22 = (int) ((((Number) o).intValue() + offset) * scale);
                if (i22 < this.min || i22 > this.max) {
                    invalidate(byteBuffer);
                } else {
                    byteBuffer.put((byte) i22);
                }
            }

            @Override // id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseTypeInterface
            public void invalidate(ByteBuffer byteBuffer) {
                byteBuffer.put((byte) this.invalid);
            }
        });
        UINT8 = new BaseType("UINT8", 2, 2, new BaseTypeInterface(z, i) { // from class: id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseTypeByte
            private final int invalid;
            private final int max;
            private final int min;
            private final int size = 1;
            private final boolean unsigned;

            /* JADX INFO: Access modifiers changed from: package-private */
            {
                if (z) {
                    this.min = 0;
                    this.max = 255;
                } else {
                    this.min = -128;
                    this.max = 127;
                }
                this.invalid = i;
                this.unsigned = z;
            }

            @Override // id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseTypeInterface
            public int getByteSize() {
                return 1;
            }

            @Override // id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseTypeInterface
            public Object decode(ByteBuffer byteBuffer, double scale, int offset) {
                int b = this.unsigned ? BaseTypeByte$$ExternalSyntheticBackport0.m616m(byteBuffer.get()) : byteBuffer.get();
                if (b < this.min || b > this.max || b == this.invalid) {
                    return null;
                }
                return Double.valueOf((b / scale) - offset);
            }

            @Override // id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseTypeInterface
            public void encode(ByteBuffer byteBuffer, Object o, double scale, int offset) {
                if (o == null) {
                    invalidate(byteBuffer);
                    return;
                }
                int i22 = (int) ((((Number) o).intValue() + offset) * scale);
                if (i22 < this.min || i22 > this.max) {
                    invalidate(byteBuffer);
                } else {
                    byteBuffer.put((byte) i22);
                }
            }

            @Override // id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseTypeInterface
            public void invalidate(ByteBuffer byteBuffer) {
                byteBuffer.put((byte) this.invalid);
            }
        });
        final int i3 = 32767;
        final Object[] objArr = 0 == true ? 1 : 0;
        SINT16 = new BaseType("SINT16", 3, 131, new BaseTypeInterface(objArr, i3) { // from class: id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseTypeShort
            private final int invalid;
            private final int max;
            private final int min;
            private final int size = 2;
            private final boolean unsigned;

            /* JADX INFO: Access modifiers changed from: package-private */
            {
                if (objArr) {
                    this.min = 0;
                    this.max = 65535;
                } else {
                    this.min = -32768;
                    this.max = 32767;
                }
                this.invalid = i3;
                this.unsigned = objArr;
            }

            @Override // id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseTypeInterface
            public int getByteSize() {
                return 2;
            }

            @Override // id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseTypeInterface
            public Object decode(ByteBuffer byteBuffer, double scale, int offset) {
                int s = this.unsigned ? BaseTypeShort$$ExternalSyntheticBackport0.m618m(byteBuffer.getShort()) : byteBuffer.getShort();
                if (s < this.min || s > this.max || s == this.invalid) {
                    return null;
                }
                return Double.valueOf((s / scale) - offset);
            }

            @Override // id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseTypeInterface
            public void encode(ByteBuffer byteBuffer, Object o, double scale, int offset) {
                if (o == null) {
                    invalidate(byteBuffer);
                    return;
                }
                int i4 = (int) ((((Number) o).intValue() + offset) * scale);
                if (i4 < this.min || i4 > this.max) {
                    invalidate(byteBuffer);
                } else {
                    byteBuffer.putShort((short) i4);
                }
            }

            @Override // id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseTypeInterface
            public void invalidate(ByteBuffer byteBuffer) {
                byteBuffer.putShort((short) this.invalid);
            }
        });
        final int i4 = 65535;
        UINT16 = new BaseType("UINT16", 4, 132, new BaseTypeInterface(z, i4) { // from class: id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseTypeShort
            private final int invalid;
            private final int max;
            private final int min;
            private final int size = 2;
            private final boolean unsigned;

            /* JADX INFO: Access modifiers changed from: package-private */
            {
                if (z) {
                    this.min = 0;
                    this.max = 65535;
                } else {
                    this.min = -32768;
                    this.max = 32767;
                }
                this.invalid = i4;
                this.unsigned = z;
            }

            @Override // id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseTypeInterface
            public int getByteSize() {
                return 2;
            }

            @Override // id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseTypeInterface
            public Object decode(ByteBuffer byteBuffer, double scale, int offset) {
                int s = this.unsigned ? BaseTypeShort$$ExternalSyntheticBackport0.m618m(byteBuffer.getShort()) : byteBuffer.getShort();
                if (s < this.min || s > this.max || s == this.invalid) {
                    return null;
                }
                return Double.valueOf((s / scale) - offset);
            }

            @Override // id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseTypeInterface
            public void encode(ByteBuffer byteBuffer, Object o, double scale, int offset) {
                if (o == null) {
                    invalidate(byteBuffer);
                    return;
                }
                int i42 = (int) ((((Number) o).intValue() + offset) * scale);
                if (i42 < this.min || i42 > this.max) {
                    invalidate(byteBuffer);
                } else {
                    byteBuffer.putShort((short) i42);
                }
            }

            @Override // id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseTypeInterface
            public void invalidate(ByteBuffer byteBuffer) {
                byteBuffer.putShort((short) this.invalid);
            }
        });
        final long j = 2147483647L;
        final Object[] objArr2 = 0 == true ? 1 : 0;
        SINT32 = new BaseType("SINT32", 5, 133, new BaseTypeInterface(objArr2, j) { // from class: id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseTypeInt
            private final long invalid;
            private final long max;
            private final long min;
            private final int size = 4;
            private final boolean unsigned;

            /* JADX INFO: Access modifiers changed from: package-private */
            {
                if (objArr2) {
                    this.min = 0L;
                    this.max = 4294967295L;
                } else {
                    this.min = -2147483648L;
                    this.max = 2147483647L;
                }
                this.invalid = j;
                this.unsigned = objArr2;
            }

            @Override // id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseTypeInterface
            public int getByteSize() {
                return 4;
            }

            @Override // id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseTypeInterface
            public Object decode(ByteBuffer byteBuffer, double scale, int offset) {
                long i5 = this.unsigned ? BaseTypeInt$$ExternalSyntheticBackport0.m617m(byteBuffer.getInt()) : byteBuffer.getInt();
                if (i5 < this.min || i5 > this.max || i5 == this.invalid) {
                    return null;
                }
                return Double.valueOf((i5 / scale) - offset);
            }

            @Override // id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseTypeInterface
            public void encode(ByteBuffer byteBuffer, Object o, double scale, int offset) {
                if (o == null) {
                    invalidate(byteBuffer);
                    return;
                }
                long l = (long) ((((Number) o).longValue() + offset) * scale);
                if (l < this.min || l > this.max) {
                    invalidate(byteBuffer);
                } else {
                    byteBuffer.putInt((int) l);
                }
            }

            @Override // id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseTypeInterface
            public void invalidate(ByteBuffer byteBuffer) {
                byteBuffer.putInt((int) this.invalid);
            }
        });
        final long j2 = 4294967295L;
        UINT32 = new BaseType("UINT32", 6, 134, new BaseTypeInterface(z, j2) { // from class: id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseTypeInt
            private final long invalid;
            private final long max;
            private final long min;
            private final int size = 4;
            private final boolean unsigned;

            /* JADX INFO: Access modifiers changed from: package-private */
            {
                if (z) {
                    this.min = 0L;
                    this.max = 4294967295L;
                } else {
                    this.min = -2147483648L;
                    this.max = 2147483647L;
                }
                this.invalid = j2;
                this.unsigned = z;
            }

            @Override // id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseTypeInterface
            public int getByteSize() {
                return 4;
            }

            @Override // id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseTypeInterface
            public Object decode(ByteBuffer byteBuffer, double scale, int offset) {
                long i5 = this.unsigned ? BaseTypeInt$$ExternalSyntheticBackport0.m617m(byteBuffer.getInt()) : byteBuffer.getInt();
                if (i5 < this.min || i5 > this.max || i5 == this.invalid) {
                    return null;
                }
                return Double.valueOf((i5 / scale) - offset);
            }

            @Override // id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseTypeInterface
            public void encode(ByteBuffer byteBuffer, Object o, double scale, int offset) {
                if (o == null) {
                    invalidate(byteBuffer);
                    return;
                }
                long l = (long) ((((Number) o).longValue() + offset) * scale);
                if (l < this.min || l > this.max) {
                    invalidate(byteBuffer);
                } else {
                    byteBuffer.putInt((int) l);
                }
            }

            @Override // id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseTypeInterface
            public void invalidate(ByteBuffer byteBuffer) {
                byteBuffer.putInt((int) this.invalid);
            }
        });
        final Object[] objArr3 = 0 == true ? 1 : 0;
        STRING = new BaseType("STRING", 7, 7, new BaseTypeInterface(z, objArr3) { // from class: id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseTypeByte
            private final int invalid;
            private final int max;
            private final int min;
            private final int size = 1;
            private final boolean unsigned;

            /* JADX INFO: Access modifiers changed from: package-private */
            {
                if (z) {
                    this.min = 0;
                    this.max = 255;
                } else {
                    this.min = -128;
                    this.max = 127;
                }
                this.invalid = objArr3;
                this.unsigned = z;
            }

            @Override // id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseTypeInterface
            public int getByteSize() {
                return 1;
            }

            @Override // id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseTypeInterface
            public Object decode(ByteBuffer byteBuffer, double scale, int offset) {
                int b = this.unsigned ? BaseTypeByte$$ExternalSyntheticBackport0.m616m(byteBuffer.get()) : byteBuffer.get();
                if (b < this.min || b > this.max || b == this.invalid) {
                    return null;
                }
                return Double.valueOf((b / scale) - offset);
            }

            @Override // id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseTypeInterface
            public void encode(ByteBuffer byteBuffer, Object o, double scale, int offset) {
                if (o == null) {
                    invalidate(byteBuffer);
                    return;
                }
                int i22 = (int) ((((Number) o).intValue() + offset) * scale);
                if (i22 < this.min || i22 > this.max) {
                    invalidate(byteBuffer);
                } else {
                    byteBuffer.put((byte) i22);
                }
            }

            @Override // id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseTypeInterface
            public void invalidate(ByteBuffer byteBuffer) {
                byteBuffer.put((byte) this.invalid);
            }
        });
        FLOAT32 = new BaseType("FLOAT32", 8, SyslogConstants.LOG_LOCAL1, new BaseTypeInterface() { // from class: id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseTypeFloat
            private final int size = 4;
            private final double min = -3.4028234663852886E38d;
            private final double max = 3.4028234663852886E38d;
            private final double invalid = Float.intBitsToFloat(-1);

            @Override // id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseTypeInterface
            public int getByteSize() {
                return 4;
            }

            @Override // id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseTypeInterface
            public Object decode(ByteBuffer byteBuffer, double scale, int offset) {
                float f = byteBuffer.getFloat();
                if (f < this.min || f > this.max || Float.isNaN(f) || f == this.invalid) {
                    return null;
                }
                return Double.valueOf((f / scale) - offset);
            }

            @Override // id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseTypeInterface
            public void encode(ByteBuffer byteBuffer, Object o, double scale, int offset) {
                if (o == null) {
                    invalidate(byteBuffer);
                    return;
                }
                float f = (float) ((((Number) o).floatValue() + offset) * scale);
                if (f < this.min || f > this.max) {
                    invalidate(byteBuffer);
                } else {
                    byteBuffer.putFloat(f);
                }
            }

            @Override // id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseTypeInterface
            public void invalidate(ByteBuffer byteBuffer) {
                byteBuffer.putFloat((float) this.invalid);
            }
        });
        FLOAT64 = new BaseType("FLOAT64", 9, 137, new BaseTypeInterface() { // from class: id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseTypeDouble
            private final int size = 8;
            private final double min = -1.7976931348623157E308d;
            private final double max = Double.MAX_VALUE;
            private final double invalid = Double.longBitsToDouble(-1);

            @Override // id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseTypeInterface
            public int getByteSize() {
                return 8;
            }

            @Override // id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseTypeInterface
            public Object decode(ByteBuffer byteBuffer, double scale, int offset) {
                double d = byteBuffer.getDouble();
                if (d < this.min || d > this.max || Double.isNaN(d) || d == this.invalid) {
                    return null;
                }
                return Double.valueOf((d / scale) - offset);
            }

            @Override // id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseTypeInterface
            public void encode(ByteBuffer byteBuffer, Object o, double scale, int offset) {
                if (o == null) {
                    invalidate(byteBuffer);
                    return;
                }
                double d = (((Number) o).doubleValue() + offset) * scale;
                if (d < this.min || d > this.max) {
                    invalidate(byteBuffer);
                } else {
                    byteBuffer.putDouble(d);
                }
            }

            @Override // id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseTypeInterface
            public void invalidate(ByteBuffer byteBuffer) {
                byteBuffer.putDouble(this.invalid);
            }
        });
        final Object[] objArr4 = 0 == true ? 1 : 0;
        UINT8Z = new BaseType("UINT8Z", 10, 10, new BaseTypeInterface(z, objArr4) { // from class: id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseTypeByte
            private final int invalid;
            private final int max;
            private final int min;
            private final int size = 1;
            private final boolean unsigned;

            /* JADX INFO: Access modifiers changed from: package-private */
            {
                if (z) {
                    this.min = 0;
                    this.max = 255;
                } else {
                    this.min = -128;
                    this.max = 127;
                }
                this.invalid = objArr4;
                this.unsigned = z;
            }

            @Override // id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseTypeInterface
            public int getByteSize() {
                return 1;
            }

            @Override // id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseTypeInterface
            public Object decode(ByteBuffer byteBuffer, double scale, int offset) {
                int b = this.unsigned ? BaseTypeByte$$ExternalSyntheticBackport0.m616m(byteBuffer.get()) : byteBuffer.get();
                if (b < this.min || b > this.max || b == this.invalid) {
                    return null;
                }
                return Double.valueOf((b / scale) - offset);
            }

            @Override // id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseTypeInterface
            public void encode(ByteBuffer byteBuffer, Object o, double scale, int offset) {
                if (o == null) {
                    invalidate(byteBuffer);
                    return;
                }
                int i22 = (int) ((((Number) o).intValue() + offset) * scale);
                if (i22 < this.min || i22 > this.max) {
                    invalidate(byteBuffer);
                } else {
                    byteBuffer.put((byte) i22);
                }
            }

            @Override // id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseTypeInterface
            public void invalidate(ByteBuffer byteBuffer) {
                byteBuffer.put((byte) this.invalid);
            }
        });
        final Object[] objArr5 = 0 == true ? 1 : 0;
        UINT16Z = new BaseType("UINT16Z", 11, 139, new BaseTypeInterface(z, objArr5) { // from class: id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseTypeShort
            private final int invalid;
            private final int max;
            private final int min;
            private final int size = 2;
            private final boolean unsigned;

            /* JADX INFO: Access modifiers changed from: package-private */
            {
                if (z) {
                    this.min = 0;
                    this.max = 65535;
                } else {
                    this.min = -32768;
                    this.max = 32767;
                }
                this.invalid = objArr5;
                this.unsigned = z;
            }

            @Override // id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseTypeInterface
            public int getByteSize() {
                return 2;
            }

            @Override // id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseTypeInterface
            public Object decode(ByteBuffer byteBuffer, double scale, int offset) {
                int s = this.unsigned ? BaseTypeShort$$ExternalSyntheticBackport0.m618m(byteBuffer.getShort()) : byteBuffer.getShort();
                if (s < this.min || s > this.max || s == this.invalid) {
                    return null;
                }
                return Double.valueOf((s / scale) - offset);
            }

            @Override // id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseTypeInterface
            public void encode(ByteBuffer byteBuffer, Object o, double scale, int offset) {
                if (o == null) {
                    invalidate(byteBuffer);
                    return;
                }
                int i42 = (int) ((((Number) o).intValue() + offset) * scale);
                if (i42 < this.min || i42 > this.max) {
                    invalidate(byteBuffer);
                } else {
                    byteBuffer.putShort((short) i42);
                }
            }

            @Override // id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseTypeInterface
            public void invalidate(ByteBuffer byteBuffer) {
                byteBuffer.putShort((short) this.invalid);
            }
        });
        final long j3 = 0;
        UINT32Z = new BaseType("UINT32Z", 12, 140, new BaseTypeInterface(z, j3) { // from class: id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseTypeInt
            private final long invalid;
            private final long max;
            private final long min;
            private final int size = 4;
            private final boolean unsigned;

            /* JADX INFO: Access modifiers changed from: package-private */
            {
                if (z) {
                    this.min = 0L;
                    this.max = 4294967295L;
                } else {
                    this.min = -2147483648L;
                    this.max = 2147483647L;
                }
                this.invalid = j3;
                this.unsigned = z;
            }

            @Override // id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseTypeInterface
            public int getByteSize() {
                return 4;
            }

            @Override // id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseTypeInterface
            public Object decode(ByteBuffer byteBuffer, double scale, int offset) {
                long i5 = this.unsigned ? BaseTypeInt$$ExternalSyntheticBackport0.m617m(byteBuffer.getInt()) : byteBuffer.getInt();
                if (i5 < this.min || i5 > this.max || i5 == this.invalid) {
                    return null;
                }
                return Double.valueOf((i5 / scale) - offset);
            }

            @Override // id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseTypeInterface
            public void encode(ByteBuffer byteBuffer, Object o, double scale, int offset) {
                if (o == null) {
                    invalidate(byteBuffer);
                    return;
                }
                long l = (long) ((((Number) o).longValue() + offset) * scale);
                if (l < this.min || l > this.max) {
                    invalidate(byteBuffer);
                } else {
                    byteBuffer.putInt((int) l);
                }
            }

            @Override // id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseTypeInterface
            public void invalidate(ByteBuffer byteBuffer) {
                byteBuffer.putInt((int) this.invalid);
            }
        });
        BASE_TYPE_BYTE = new BaseType("BASE_TYPE_BYTE", 13, 13, new BaseTypeInterface(z, i) { // from class: id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseTypeByte
            private final int invalid;
            private final int max;
            private final int min;
            private final int size = 1;
            private final boolean unsigned;

            /* JADX INFO: Access modifiers changed from: package-private */
            {
                if (z) {
                    this.min = 0;
                    this.max = 255;
                } else {
                    this.min = -128;
                    this.max = 127;
                }
                this.invalid = i;
                this.unsigned = z;
            }

            @Override // id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseTypeInterface
            public int getByteSize() {
                return 1;
            }

            @Override // id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseTypeInterface
            public Object decode(ByteBuffer byteBuffer, double scale, int offset) {
                int b = this.unsigned ? BaseTypeByte$$ExternalSyntheticBackport0.m616m(byteBuffer.get()) : byteBuffer.get();
                if (b < this.min || b > this.max || b == this.invalid) {
                    return null;
                }
                return Double.valueOf((b / scale) - offset);
            }

            @Override // id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseTypeInterface
            public void encode(ByteBuffer byteBuffer, Object o, double scale, int offset) {
                if (o == null) {
                    invalidate(byteBuffer);
                    return;
                }
                int i22 = (int) ((((Number) o).intValue() + offset) * scale);
                if (i22 < this.min || i22 > this.max) {
                    invalidate(byteBuffer);
                } else {
                    byteBuffer.put((byte) i22);
                }
            }

            @Override // id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseTypeInterface
            public void invalidate(ByteBuffer byteBuffer) {
                byteBuffer.put((byte) this.invalid);
            }
        });
        final long j4 = Long.MAX_VALUE;
        final Object[] objArr6 = 0 == true ? 1 : 0;
        SINT64 = new BaseType("SINT64", 14, 142, new BaseTypeInterface(objArr6, j4) { // from class: id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseTypeLong
            private final long invalid;
            private final BigInteger max;
            private final BigInteger min;
            private final int size = 8;
            private final boolean unsigned;

            /* JADX INFO: Access modifiers changed from: package-private */
            {
                if (objArr6) {
                    this.min = BigInteger.valueOf(0L);
                    this.max = BigInteger.valueOf(-1L);
                } else {
                    this.min = BigInteger.valueOf(Long.MIN_VALUE);
                    this.max = BigInteger.valueOf(Long.MAX_VALUE);
                }
                this.invalid = j4;
                this.unsigned = objArr6;
            }

            @Override // id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseTypeInterface
            public int getByteSize() {
                return 8;
            }

            @Override // id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseTypeInterface
            public Object decode(ByteBuffer byteBuffer, double scale, int offset) {
                BigInteger i5 = BigInteger.valueOf(this.unsigned ? byteBuffer.getLong() & (-1) : byteBuffer.getLong());
                if ((this.unsigned || (i5.compareTo(this.min) >= 0 && i5.compareTo(this.max) <= 0)) && i5.compareTo(BigInteger.valueOf(this.invalid)) != 0) {
                    return Long.valueOf(new BigDecimal(i5).divide(BigDecimal.valueOf(scale)).subtract(BigDecimal.valueOf(offset)).toBigInteger().longValue());
                }
                return null;
            }

            @Override // id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseTypeInterface
            public void encode(ByteBuffer byteBuffer, Object o, double scale, int offset) {
                if (o == null) {
                    invalidate(byteBuffer);
                    return;
                }
                BigInteger i5 = new BigDecimal(((Number) o).longValue()).multiply(BigDecimal.valueOf(scale)).add(BigDecimal.valueOf(offset)).toBigInteger();
                if (!this.unsigned && (i5.compareTo(this.min) < 0 || i5.compareTo(this.max) > 0)) {
                    invalidate(byteBuffer);
                } else {
                    byteBuffer.putLong(i5.longValue());
                }
            }

            @Override // id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseTypeInterface
            public void invalidate(ByteBuffer byteBuffer) {
                byteBuffer.putLong(this.invalid);
            }
        });
        final long j5 = -1;
        UINT64 = new BaseType("UINT64", 15, 143, new BaseTypeInterface(z, j5) { // from class: id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseTypeLong
            private final long invalid;
            private final BigInteger max;
            private final BigInteger min;
            private final int size = 8;
            private final boolean unsigned;

            /* JADX INFO: Access modifiers changed from: package-private */
            {
                if (z) {
                    this.min = BigInteger.valueOf(0L);
                    this.max = BigInteger.valueOf(-1L);
                } else {
                    this.min = BigInteger.valueOf(Long.MIN_VALUE);
                    this.max = BigInteger.valueOf(Long.MAX_VALUE);
                }
                this.invalid = j5;
                this.unsigned = z;
            }

            @Override // id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseTypeInterface
            public int getByteSize() {
                return 8;
            }

            @Override // id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseTypeInterface
            public Object decode(ByteBuffer byteBuffer, double scale, int offset) {
                BigInteger i5 = BigInteger.valueOf(this.unsigned ? byteBuffer.getLong() & (-1) : byteBuffer.getLong());
                if ((this.unsigned || (i5.compareTo(this.min) >= 0 && i5.compareTo(this.max) <= 0)) && i5.compareTo(BigInteger.valueOf(this.invalid)) != 0) {
                    return Long.valueOf(new BigDecimal(i5).divide(BigDecimal.valueOf(scale)).subtract(BigDecimal.valueOf(offset)).toBigInteger().longValue());
                }
                return null;
            }

            @Override // id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseTypeInterface
            public void encode(ByteBuffer byteBuffer, Object o, double scale, int offset) {
                if (o == null) {
                    invalidate(byteBuffer);
                    return;
                }
                BigInteger i5 = new BigDecimal(((Number) o).longValue()).multiply(BigDecimal.valueOf(scale)).add(BigDecimal.valueOf(offset)).toBigInteger();
                if (!this.unsigned && (i5.compareTo(this.min) < 0 || i5.compareTo(this.max) > 0)) {
                    invalidate(byteBuffer);
                } else {
                    byteBuffer.putLong(i5.longValue());
                }
            }

            @Override // id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseTypeInterface
            public void invalidate(ByteBuffer byteBuffer) {
                byteBuffer.putLong(this.invalid);
            }
        });
        UINT64Z = new BaseType("UINT64Z", 16, 143, new BaseTypeInterface(z, j3) { // from class: id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseTypeLong
            private final long invalid;
            private final BigInteger max;
            private final BigInteger min;
            private final int size = 8;
            private final boolean unsigned;

            /* JADX INFO: Access modifiers changed from: package-private */
            {
                if (z) {
                    this.min = BigInteger.valueOf(0L);
                    this.max = BigInteger.valueOf(-1L);
                } else {
                    this.min = BigInteger.valueOf(Long.MIN_VALUE);
                    this.max = BigInteger.valueOf(Long.MAX_VALUE);
                }
                this.invalid = j3;
                this.unsigned = z;
            }

            @Override // id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseTypeInterface
            public int getByteSize() {
                return 8;
            }

            @Override // id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseTypeInterface
            public Object decode(ByteBuffer byteBuffer, double scale, int offset) {
                BigInteger i5 = BigInteger.valueOf(this.unsigned ? byteBuffer.getLong() & (-1) : byteBuffer.getLong());
                if ((this.unsigned || (i5.compareTo(this.min) >= 0 && i5.compareTo(this.max) <= 0)) && i5.compareTo(BigInteger.valueOf(this.invalid)) != 0) {
                    return Long.valueOf(new BigDecimal(i5).divide(BigDecimal.valueOf(scale)).subtract(BigDecimal.valueOf(offset)).toBigInteger().longValue());
                }
                return null;
            }

            @Override // id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseTypeInterface
            public void encode(ByteBuffer byteBuffer, Object o, double scale, int offset) {
                if (o == null) {
                    invalidate(byteBuffer);
                    return;
                }
                BigInteger i5 = new BigDecimal(((Number) o).longValue()).multiply(BigDecimal.valueOf(scale)).add(BigDecimal.valueOf(offset)).toBigInteger();
                if (!this.unsigned && (i5.compareTo(this.min) < 0 || i5.compareTo(this.max) > 0)) {
                    invalidate(byteBuffer);
                } else {
                    byteBuffer.putLong(i5.longValue());
                }
            }

            @Override // id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseTypeInterface
            public void invalidate(ByteBuffer byteBuffer) {
                byteBuffer.putLong(this.invalid);
            }
        });
        $VALUES = $values();
    }

    private BaseType(String str, int i, int identifier, BaseTypeInterface byteBaseType) {
        this.identifier = identifier;
        this.baseTypeInterface = byteBaseType;
    }

    public static BaseType fromIdentifier(int identifier) {
        for (BaseType baseType : values()) {
            if (baseType.getIdentifier() == identifier) {
                return baseType;
            }
        }
        throw new IllegalArgumentException("Unknown type " + identifier);
    }

    public int getSize() {
        return this.baseTypeInterface.getByteSize();
    }

    public int getIdentifier() {
        return this.identifier;
    }

    public Object decode(ByteBuffer byteBuffer, double scale, int offset) {
        Object raw = this.baseTypeInterface.decode(byteBuffer, scale, offset);
        if (raw == null) {
            return null;
        }
        if (!Number.class.isAssignableFrom(raw.getClass())) {
            return raw;
        }
        switch (ordinal()) {
            case 0:
            case 1:
            case 2:
            case 3:
            case 4:
            case 10:
            case 11:
            case 13:
                if (scale != 1.0d) {
                    return Float.valueOf(((Number) raw).floatValue());
                }
                return Integer.valueOf(((Number) raw).intValue());
            case 5:
            case 6:
            case 12:
            case 14:
            case 15:
            case 16:
                if (scale != 1.0d) {
                    return Double.valueOf(((Number) raw).doubleValue());
                }
                return Long.valueOf(((Number) raw).longValue());
            case 7:
            default:
                return raw;
            case 8:
                return Float.valueOf(((Number) raw).floatValue());
            case 9:
                return Double.valueOf(((Number) raw).doubleValue());
        }
    }

    public void encode(ByteBuffer byteBuffer, Object o, double scale, int offset) {
        this.baseTypeInterface.encode(byteBuffer, o, scale, offset);
    }

    public void invalidate(ByteBuffer byteBuffer) {
        this.baseTypeInterface.invalidate(byteBuffer);
    }
}
