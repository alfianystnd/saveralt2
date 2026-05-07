package co.nstant.in.cbor.model;

import java.math.BigInteger;

/* loaded from: classes.dex */
public class UnsignedInteger extends Number {
    public UnsignedInteger(long value) {
        this(BigInteger.valueOf(value));
        assertTrue(value >= 0, "value " + value + " is not >= 0");
    }

    public UnsignedInteger(BigInteger value) {
        super(MajorType.UNSIGNED_INTEGER, value);
    }
}
