package co.nstant.in.cbor;

import co.nstant.in.cbor.encoder.ArrayEncoder;
import co.nstant.in.cbor.encoder.ByteStringEncoder;
import co.nstant.in.cbor.encoder.MapEncoder;
import co.nstant.in.cbor.encoder.NegativeIntegerEncoder;
import co.nstant.in.cbor.encoder.SpecialEncoder;
import co.nstant.in.cbor.encoder.TagEncoder;
import co.nstant.in.cbor.encoder.UnicodeStringEncoder;
import co.nstant.in.cbor.encoder.UnsignedIntegerEncoder;
import co.nstant.in.cbor.model.Array;
import co.nstant.in.cbor.model.ByteString;
import co.nstant.in.cbor.model.DataItem;
import co.nstant.in.cbor.model.MajorType;
import co.nstant.in.cbor.model.Map;
import co.nstant.in.cbor.model.NegativeInteger;
import co.nstant.in.cbor.model.SimpleValue;
import co.nstant.in.cbor.model.Special;
import co.nstant.in.cbor.model.Tag;
import co.nstant.in.cbor.model.UnicodeString;
import co.nstant.in.cbor.model.UnsignedInteger;
import j$.util.Objects;
import java.io.OutputStream;
import java.util.List;

/* loaded from: classes.dex */
public class CborEncoder {
    private static /* synthetic */ int[] $SWITCH_TABLE$co$nstant$in$cbor$model$MajorType;
    private final ArrayEncoder arrayEncoder;
    private final ByteStringEncoder byteStringEncoder;
    private boolean canonical = true;
    private final MapEncoder mapEncoder;
    private final NegativeIntegerEncoder negativeIntegerEncoder;
    private final SpecialEncoder specialEncoder;
    private final TagEncoder tagEncoder;
    private final UnicodeStringEncoder unicodeStringEncoder;
    private final UnsignedIntegerEncoder unsignedIntegerEncoder;

    static /* synthetic */ int[] $SWITCH_TABLE$co$nstant$in$cbor$model$MajorType() {
        int[] iArr = $SWITCH_TABLE$co$nstant$in$cbor$model$MajorType;
        if (iArr != null) {
            return iArr;
        }
        int[] iArr2 = new int[MajorType.values().length];
        try {
            iArr2[MajorType.ARRAY.ordinal()] = 6;
        } catch (NoSuchFieldError e) {
        }
        try {
            iArr2[MajorType.BYTE_STRING.ordinal()] = 4;
        } catch (NoSuchFieldError e2) {
        }
        try {
            iArr2[MajorType.INVALID.ordinal()] = 1;
        } catch (NoSuchFieldError e3) {
        }
        try {
            iArr2[MajorType.MAP.ordinal()] = 7;
        } catch (NoSuchFieldError e4) {
        }
        try {
            iArr2[MajorType.NEGATIVE_INTEGER.ordinal()] = 3;
        } catch (NoSuchFieldError e5) {
        }
        try {
            iArr2[MajorType.SPECIAL.ordinal()] = 9;
        } catch (NoSuchFieldError e6) {
        }
        try {
            iArr2[MajorType.TAG.ordinal()] = 8;
        } catch (NoSuchFieldError e7) {
        }
        try {
            iArr2[MajorType.UNICODE_STRING.ordinal()] = 5;
        } catch (NoSuchFieldError e8) {
        }
        try {
            iArr2[MajorType.UNSIGNED_INTEGER.ordinal()] = 2;
        } catch (NoSuchFieldError e9) {
        }
        $SWITCH_TABLE$co$nstant$in$cbor$model$MajorType = iArr2;
        return iArr2;
    }

    public CborEncoder(OutputStream outputStream) {
        Objects.requireNonNull(outputStream);
        this.unsignedIntegerEncoder = new UnsignedIntegerEncoder(this, outputStream);
        this.negativeIntegerEncoder = new NegativeIntegerEncoder(this, outputStream);
        this.byteStringEncoder = new ByteStringEncoder(this, outputStream);
        this.unicodeStringEncoder = new UnicodeStringEncoder(this, outputStream);
        this.arrayEncoder = new ArrayEncoder(this, outputStream);
        this.mapEncoder = new MapEncoder(this, outputStream);
        this.tagEncoder = new TagEncoder(this, outputStream);
        this.specialEncoder = new SpecialEncoder(this, outputStream);
    }

    public void encode(List<DataItem> dataItems) throws CborException {
        for (DataItem dataItem : dataItems) {
            encode(dataItem);
        }
    }

    public void encode(DataItem dataItem) throws CborException {
        if (dataItem == null) {
            dataItem = SimpleValue.NULL;
        }
        if (dataItem.hasTag()) {
            Tag tagDi = dataItem.getTag();
            encode(tagDi);
        }
        switch ($SWITCH_TABLE$co$nstant$in$cbor$model$MajorType()[dataItem.getMajorType().ordinal()]) {
            case 2:
                this.unsignedIntegerEncoder.encode((UnsignedInteger) dataItem);
                return;
            case 3:
                this.negativeIntegerEncoder.encode((NegativeInteger) dataItem);
                return;
            case 4:
                this.byteStringEncoder.encode((ByteString) dataItem);
                return;
            case 5:
                this.unicodeStringEncoder.encode((UnicodeString) dataItem);
                return;
            case 6:
                this.arrayEncoder.encode((Array) dataItem);
                return;
            case 7:
                this.mapEncoder.encode((Map) dataItem);
                return;
            case 8:
                this.tagEncoder.encode((Tag) dataItem);
                return;
            case 9:
                this.specialEncoder.encode((Special) dataItem);
                return;
            default:
                throw new CborException("Unknown major type");
        }
    }

    /* renamed from: co.nstant.in.cbor.CborEncoder$1, reason: invalid class name */
    /* loaded from: classes.dex */
    static /* synthetic */ class AnonymousClass1 {
        static final /* synthetic */ int[] $SwitchMap$co$nstant$in$cbor$model$MajorType = new int[MajorType.values().length];

        static {
            try {
                $SwitchMap$co$nstant$in$cbor$model$MajorType[MajorType.UNSIGNED_INTEGER.ordinal()] = 1;
            } catch (NoSuchFieldError e) {
            }
            try {
                $SwitchMap$co$nstant$in$cbor$model$MajorType[MajorType.NEGATIVE_INTEGER.ordinal()] = 2;
            } catch (NoSuchFieldError e2) {
            }
            try {
                $SwitchMap$co$nstant$in$cbor$model$MajorType[MajorType.BYTE_STRING.ordinal()] = 3;
            } catch (NoSuchFieldError e3) {
            }
            try {
                $SwitchMap$co$nstant$in$cbor$model$MajorType[MajorType.UNICODE_STRING.ordinal()] = 4;
            } catch (NoSuchFieldError e4) {
            }
            try {
                $SwitchMap$co$nstant$in$cbor$model$MajorType[MajorType.ARRAY.ordinal()] = 5;
            } catch (NoSuchFieldError e5) {
            }
            try {
                $SwitchMap$co$nstant$in$cbor$model$MajorType[MajorType.MAP.ordinal()] = 6;
            } catch (NoSuchFieldError e6) {
            }
            try {
                $SwitchMap$co$nstant$in$cbor$model$MajorType[MajorType.SPECIAL.ordinal()] = 7;
            } catch (NoSuchFieldError e7) {
            }
            try {
                $SwitchMap$co$nstant$in$cbor$model$MajorType[MajorType.TAG.ordinal()] = 8;
            } catch (NoSuchFieldError e8) {
            }
        }
    }

    public boolean isCanonical() {
        return this.canonical;
    }

    public CborEncoder nonCanonical() {
        this.canonical = false;
        return this;
    }
}
