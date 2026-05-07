package co.nstant.in.cbor;

import co.nstant.in.cbor.decoder.ArrayDecoder;
import co.nstant.in.cbor.decoder.ByteStringDecoder;
import co.nstant.in.cbor.decoder.MapDecoder;
import co.nstant.in.cbor.decoder.NegativeIntegerDecoder;
import co.nstant.in.cbor.decoder.SpecialDecoder;
import co.nstant.in.cbor.decoder.TagDecoder;
import co.nstant.in.cbor.decoder.UnicodeStringDecoder;
import co.nstant.in.cbor.decoder.UnsignedIntegerDecoder;
import co.nstant.in.cbor.model.Array;
import co.nstant.in.cbor.model.DataItem;
import co.nstant.in.cbor.model.LanguageTaggedString;
import co.nstant.in.cbor.model.MajorType;
import co.nstant.in.cbor.model.Number;
import co.nstant.in.cbor.model.RationalNumber;
import co.nstant.in.cbor.model.Tag;
import co.nstant.in.cbor.model.UnicodeString;
import j$.util.Objects;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.LinkedList;
import java.util.List;

/* loaded from: classes.dex */
public class CborDecoder {
    private static /* synthetic */ int[] $SWITCH_TABLE$co$nstant$in$cbor$model$MajorType;
    private final ArrayDecoder arrayDecoder;
    private final ByteStringDecoder byteStringDecoder;
    private final InputStream inputStream;
    private final MapDecoder mapDecoder;
    private final NegativeIntegerDecoder negativeIntegerDecoder;
    private final SpecialDecoder specialDecoder;
    private final TagDecoder tagDecoder;
    private final UnicodeStringDecoder unicodeStringDecoder;
    private final UnsignedIntegerDecoder unsignedIntegerDecoder;
    private boolean autoDecodeInfinitiveArrays = true;
    private boolean autoDecodeInfinitiveMaps = true;
    private boolean autoDecodeInfinitiveByteStrings = true;
    private boolean autoDecodeInfinitiveUnicodeStrings = true;
    private boolean autoDecodeRationalNumbers = true;
    private boolean autoDecodeLanguageTaggedStrings = true;
    private boolean rejectDuplicateKeys = false;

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

    public CborDecoder(InputStream inputStream) {
        Objects.requireNonNull(inputStream);
        this.inputStream = inputStream;
        this.unsignedIntegerDecoder = new UnsignedIntegerDecoder(this, inputStream);
        this.negativeIntegerDecoder = new NegativeIntegerDecoder(this, inputStream);
        this.byteStringDecoder = new ByteStringDecoder(this, inputStream);
        this.unicodeStringDecoder = new UnicodeStringDecoder(this, inputStream);
        this.arrayDecoder = new ArrayDecoder(this, inputStream);
        this.mapDecoder = new MapDecoder(this, inputStream);
        this.tagDecoder = new TagDecoder(this, inputStream);
        this.specialDecoder = new SpecialDecoder(this, inputStream);
    }

    public static List<DataItem> decode(byte[] bytes) throws CborException {
        return new CborDecoder(new ByteArrayInputStream(bytes)).decode();
    }

    public List<DataItem> decode() throws CborException {
        List<DataItem> dataItems = new LinkedList<>();
        while (true) {
            DataItem dataItem = decodeNext();
            if (dataItem != null) {
                dataItems.add(dataItem);
            } else {
                return dataItems;
            }
        }
    }

    public void decode(DataItemListener dataItemListener) throws CborException {
        Objects.requireNonNull(dataItemListener);
        DataItem dataItem = decodeNext();
        while (dataItem != null) {
            dataItemListener.onDataItem(dataItem);
            dataItem = decodeNext();
        }
    }

    public DataItem decodeNext() throws CborException {
        try {
            int symbol = this.inputStream.read();
            if (symbol == -1) {
                return null;
            }
            switch ($SWITCH_TABLE$co$nstant$in$cbor$model$MajorType()[MajorType.ofByte(symbol).ordinal()]) {
                case 2:
                    return this.unsignedIntegerDecoder.decode(symbol);
                case 3:
                    return this.negativeIntegerDecoder.decode(symbol);
                case 4:
                    return this.byteStringDecoder.decode(symbol);
                case 5:
                    return this.unicodeStringDecoder.decode(symbol);
                case 6:
                    return this.arrayDecoder.decode(symbol);
                case 7:
                    return this.mapDecoder.decode(symbol);
                case 8:
                    Tag tag = this.tagDecoder.decode(symbol);
                    DataItem next = decodeNext();
                    if (next == null) {
                        throw new CborException("Unexpected end of stream: tag without following data item.");
                    }
                    if (this.autoDecodeRationalNumbers && tag.getValue() == 30) {
                        return decodeRationalNumber(next);
                    }
                    if (this.autoDecodeLanguageTaggedStrings && tag.getValue() == 38) {
                        return decodeLanguageTaggedString(next);
                    }
                    DataItem itemToTag = next;
                    while (itemToTag.hasTag()) {
                        itemToTag = itemToTag.getTag();
                    }
                    itemToTag.setTag(tag);
                    return next;
                case 9:
                    return this.specialDecoder.decode(symbol);
                default:
                    throw new CborException("Not implemented major type " + symbol);
            }
        } catch (IOException ioException) {
            throw new CborException(ioException);
        }
    }

    /* renamed from: co.nstant.in.cbor.CborDecoder$1, reason: invalid class name */
    /* loaded from: classes.dex */
    static /* synthetic */ class AnonymousClass1 {
        static final /* synthetic */ int[] $SwitchMap$co$nstant$in$cbor$model$MajorType = new int[MajorType.values().length];

        static {
            try {
                $SwitchMap$co$nstant$in$cbor$model$MajorType[MajorType.ARRAY.ordinal()] = 1;
            } catch (NoSuchFieldError e) {
            }
            try {
                $SwitchMap$co$nstant$in$cbor$model$MajorType[MajorType.BYTE_STRING.ordinal()] = 2;
            } catch (NoSuchFieldError e2) {
            }
            try {
                $SwitchMap$co$nstant$in$cbor$model$MajorType[MajorType.MAP.ordinal()] = 3;
            } catch (NoSuchFieldError e3) {
            }
            try {
                $SwitchMap$co$nstant$in$cbor$model$MajorType[MajorType.NEGATIVE_INTEGER.ordinal()] = 4;
            } catch (NoSuchFieldError e4) {
            }
            try {
                $SwitchMap$co$nstant$in$cbor$model$MajorType[MajorType.UNICODE_STRING.ordinal()] = 5;
            } catch (NoSuchFieldError e5) {
            }
            try {
                $SwitchMap$co$nstant$in$cbor$model$MajorType[MajorType.UNSIGNED_INTEGER.ordinal()] = 6;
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
            try {
                $SwitchMap$co$nstant$in$cbor$model$MajorType[MajorType.INVALID.ordinal()] = 9;
            } catch (NoSuchFieldError e9) {
            }
        }
    }

    private DataItem decodeLanguageTaggedString(DataItem dataItem) throws CborException {
        if (!(dataItem instanceof Array)) {
            throw new CborException("Error decoding LanguageTaggedString: not an array");
        }
        Array array = (Array) dataItem;
        if (array.getDataItems().size() != 2) {
            throw new CborException("Error decoding LanguageTaggedString: array size is not 2");
        }
        DataItem languageDataItem = array.getDataItems().get(0);
        if (!(languageDataItem instanceof UnicodeString)) {
            throw new CborException("Error decoding LanguageTaggedString: first data item is not an UnicodeString");
        }
        DataItem stringDataItem = array.getDataItems().get(1);
        if (!(stringDataItem instanceof UnicodeString)) {
            throw new CborException("Error decoding LanguageTaggedString: second data item is not an UnicodeString");
        }
        UnicodeString language = (UnicodeString) languageDataItem;
        UnicodeString string = (UnicodeString) stringDataItem;
        return new LanguageTaggedString(language, string);
    }

    private DataItem decodeRationalNumber(DataItem dataItem) throws CborException {
        if (!(dataItem instanceof Array)) {
            throw new CborException("Error decoding RationalNumber: not an array");
        }
        Array array = (Array) dataItem;
        if (array.getDataItems().size() != 2) {
            throw new CborException("Error decoding RationalNumber: array size is not 2");
        }
        DataItem numeratorDataItem = array.getDataItems().get(0);
        if (!(numeratorDataItem instanceof Number)) {
            throw new CborException("Error decoding RationalNumber: first data item is not a number");
        }
        DataItem denominatorDataItem = array.getDataItems().get(1);
        if (!(denominatorDataItem instanceof Number)) {
            throw new CborException("Error decoding RationalNumber: second data item is not a number");
        }
        Number numerator = (Number) numeratorDataItem;
        Number denominator = (Number) denominatorDataItem;
        return new RationalNumber(numerator, denominator);
    }

    public boolean isAutoDecodeInfinitiveArrays() {
        return this.autoDecodeInfinitiveArrays;
    }

    public void setAutoDecodeInfinitiveArrays(boolean autoDecodeInfinitiveArrays) {
        this.autoDecodeInfinitiveArrays = autoDecodeInfinitiveArrays;
    }

    public boolean isAutoDecodeInfinitiveMaps() {
        return this.autoDecodeInfinitiveMaps;
    }

    public void setAutoDecodeInfinitiveMaps(boolean autoDecodeInfinitiveMaps) {
        this.autoDecodeInfinitiveMaps = autoDecodeInfinitiveMaps;
    }

    public boolean isAutoDecodeInfinitiveByteStrings() {
        return this.autoDecodeInfinitiveByteStrings;
    }

    public void setAutoDecodeInfinitiveByteStrings(boolean autoDecodeInfinitiveByteStrings) {
        this.autoDecodeInfinitiveByteStrings = autoDecodeInfinitiveByteStrings;
    }

    public boolean isAutoDecodeInfinitiveUnicodeStrings() {
        return this.autoDecodeInfinitiveUnicodeStrings;
    }

    public void setAutoDecodeInfinitiveUnicodeStrings(boolean autoDecodeInfinitiveUnicodeStrings) {
        this.autoDecodeInfinitiveUnicodeStrings = autoDecodeInfinitiveUnicodeStrings;
    }

    public boolean isAutoDecodeRationalNumbers() {
        return this.autoDecodeRationalNumbers;
    }

    public void setAutoDecodeRationalNumbers(boolean autoDecodeRationalNumbers) {
        this.autoDecodeRationalNumbers = autoDecodeRationalNumbers;
    }

    public boolean isAutoDecodeLanguageTaggedStrings() {
        return this.autoDecodeLanguageTaggedStrings;
    }

    public void setAutoDecodeLanguageTaggedStrings(boolean autoDecodeLanguageTaggedStrings) {
        this.autoDecodeLanguageTaggedStrings = autoDecodeLanguageTaggedStrings;
    }

    public boolean isRejectDuplicateKeys() {
        return this.rejectDuplicateKeys;
    }

    public void setRejectDuplicateKeys(boolean rejectDuplicateKeys) {
        this.rejectDuplicateKeys = rejectDuplicateKeys;
    }

    public void setMaxPreallocationSize(int maxSize) {
        this.unsignedIntegerDecoder.setMaxPreallocationSize(maxSize);
        this.negativeIntegerDecoder.setMaxPreallocationSize(maxSize);
        this.byteStringDecoder.setMaxPreallocationSize(maxSize);
        this.unicodeStringDecoder.setMaxPreallocationSize(maxSize);
        this.arrayDecoder.setMaxPreallocationSize(maxSize);
        this.mapDecoder.setMaxPreallocationSize(maxSize);
        this.tagDecoder.setMaxPreallocationSize(maxSize);
        this.specialDecoder.setMaxPreallocationSize(maxSize);
    }
}
