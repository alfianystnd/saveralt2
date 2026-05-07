package p010j$.time;

import androidx.constraintlayout.core.motion.utils.TypedValues;
import java.io.DataOutput;
import java.io.InvalidObjectException;
import java.io.ObjectInputStream;
import java.io.Serializable;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TimeZone;
import org.apache.commons.lang3.time.TimeZones;
import org.slf4j.Marker;
import p010j$.time.format.DateTimeFormatterBuilder;
import p010j$.time.format.TextStyle;
import p010j$.time.temporal.TemporalAccessor;
import p010j$.time.temporal.TemporalField;
import p010j$.time.temporal.TemporalQueries;
import p010j$.time.temporal.TemporalQuery;
import p010j$.time.temporal.UnsupportedTemporalTypeException;
import p010j$.time.temporal.ValueRange;
import p010j$.time.zone.ZoneRules;
import p010j$.time.zone.ZoneRulesException;
import p010j$.time.zone.ZoneRulesProvider;
import p010j$.util.Objects;
import p010j$.util.TimeZoneRetargetClass;

/* loaded from: classes18.dex */
public abstract class ZoneId implements Serializable {
    public static final Map<String, String> SHORT_IDS = ZoneId$$ExternalSyntheticBackport1.m735m(new Map.Entry[]{ZoneId$$ExternalSyntheticBackport0.m734m("ACT", "Australia/Darwin"), ZoneId$$ExternalSyntheticBackport0.m734m("AET", "Australia/Sydney"), ZoneId$$ExternalSyntheticBackport0.m734m("AGT", "America/Argentina/Buenos_Aires"), ZoneId$$ExternalSyntheticBackport0.m734m("ART", "Africa/Cairo"), ZoneId$$ExternalSyntheticBackport0.m734m("AST", "America/Anchorage"), ZoneId$$ExternalSyntheticBackport0.m734m("BET", "America/Sao_Paulo"), ZoneId$$ExternalSyntheticBackport0.m734m("BST", "Asia/Dhaka"), ZoneId$$ExternalSyntheticBackport0.m734m("CAT", "Africa/Harare"), ZoneId$$ExternalSyntheticBackport0.m734m("CNT", "America/St_Johns"), ZoneId$$ExternalSyntheticBackport0.m734m("CST", "America/Chicago"), ZoneId$$ExternalSyntheticBackport0.m734m("CTT", "Asia/Shanghai"), ZoneId$$ExternalSyntheticBackport0.m734m("EAT", "Africa/Addis_Ababa"), ZoneId$$ExternalSyntheticBackport0.m734m("ECT", "Europe/Paris"), ZoneId$$ExternalSyntheticBackport0.m734m("IET", "America/Indiana/Indianapolis"), ZoneId$$ExternalSyntheticBackport0.m734m("IST", "Asia/Kolkata"), ZoneId$$ExternalSyntheticBackport0.m734m("JST", "Asia/Tokyo"), ZoneId$$ExternalSyntheticBackport0.m734m("MIT", "Pacific/Apia"), ZoneId$$ExternalSyntheticBackport0.m734m("NET", "Asia/Yerevan"), ZoneId$$ExternalSyntheticBackport0.m734m("NST", "Pacific/Auckland"), ZoneId$$ExternalSyntheticBackport0.m734m("PLT", "Asia/Karachi"), ZoneId$$ExternalSyntheticBackport0.m734m("PNT", "America/Phoenix"), ZoneId$$ExternalSyntheticBackport0.m734m("PRT", "America/Puerto_Rico"), ZoneId$$ExternalSyntheticBackport0.m734m("PST", "America/Los_Angeles"), ZoneId$$ExternalSyntheticBackport0.m734m("SST", "Pacific/Guadalcanal"), ZoneId$$ExternalSyntheticBackport0.m734m("VST", "Asia/Ho_Chi_Minh"), ZoneId$$ExternalSyntheticBackport0.m734m("EST", "-05:00"), ZoneId$$ExternalSyntheticBackport0.m734m("MST", "-07:00"), ZoneId$$ExternalSyntheticBackport0.m734m("HST", "-10:00")});
    private static final long serialVersionUID = 8352817235686L;

    public abstract String getId();

    public abstract ZoneRules getRules();

    /* JADX INFO: Access modifiers changed from: package-private */
    public abstract void write(DataOutput dataOutput);

    public static ZoneId systemDefault() {
        return TimeZoneRetargetClass.toZoneId(TimeZone.getDefault());
    }

    public static Set<String> getAvailableZoneIds() {
        return new HashSet(ZoneRulesProvider.getAvailableZoneIds());
    }

    /* renamed from: of */
    public static ZoneId m732of(String zoneId, Map<String, String> aliasMap) {
        Objects.requireNonNull(zoneId, "zoneId");
        Objects.requireNonNull(aliasMap, "aliasMap");
        String id2 = (String) Objects.requireNonNullElse(aliasMap.get(zoneId), zoneId);
        return m731of(id2);
    }

    /* renamed from: of */
    public static ZoneId m731of(String zoneId) {
        return m733of(zoneId, true);
    }

    public static ZoneId ofOffset(String prefix, ZoneOffset offset) {
        Objects.requireNonNull(prefix, "prefix");
        Objects.requireNonNull(offset, TypedValues.CycleType.S_WAVE_OFFSET);
        if (prefix.isEmpty()) {
            return offset;
        }
        if (!prefix.equals(TimeZones.GMT_ID) && !prefix.equals("UTC") && !prefix.equals("UT")) {
            throw new IllegalArgumentException("prefix should be GMT, UTC or UT, is: " + prefix);
        }
        if (offset.getTotalSeconds() != 0) {
            prefix = prefix.concat(offset.getId());
        }
        return new ZoneRegion(prefix, offset.getRules());
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: of */
    public static ZoneId m733of(String zoneId, boolean checkAvailable) {
        Objects.requireNonNull(zoneId, "zoneId");
        if (zoneId.length() <= 1 || zoneId.startsWith(Marker.ANY_NON_NULL_MARKER) || zoneId.startsWith("-")) {
            return ZoneOffset.m736of(zoneId);
        }
        if (zoneId.startsWith("UTC") || zoneId.startsWith(TimeZones.GMT_ID)) {
            return ofWithPrefix(zoneId, 3, checkAvailable);
        }
        if (zoneId.startsWith("UT")) {
            return ofWithPrefix(zoneId, 2, checkAvailable);
        }
        return ZoneRegion.ofId(zoneId, checkAvailable);
    }

    private static ZoneId ofWithPrefix(String zoneId, int prefixLength, boolean checkAvailable) {
        String prefix = zoneId.substring(0, prefixLength);
        if (zoneId.length() == prefixLength) {
            return ofOffset(prefix, ZoneOffset.UTC);
        }
        if (zoneId.charAt(prefixLength) != '+' && zoneId.charAt(prefixLength) != '-') {
            return ZoneRegion.ofId(zoneId, checkAvailable);
        }
        try {
            ZoneOffset offset = ZoneOffset.m736of(zoneId.substring(prefixLength));
            if (offset == ZoneOffset.UTC) {
                return ofOffset(prefix, offset);
            }
            return ofOffset(prefix, offset);
        } catch (DateTimeException ex) {
            throw new DateTimeException("Invalid ID for offset-based ZoneId: " + zoneId, ex);
        }
    }

    public static ZoneId from(TemporalAccessor temporal) {
        ZoneId obj = (ZoneId) temporal.query(TemporalQueries.zone());
        if (obj == null) {
            throw new DateTimeException("Unable to obtain ZoneId from TemporalAccessor: " + temporal + " of type " + temporal.getClass().getName());
        }
        return obj;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public ZoneId() {
        if (getClass() != ZoneOffset.class && getClass() != ZoneRegion.class) {
            throw new AssertionError("Invalid subclass");
        }
    }

    public String getDisplayName(TextStyle style, Locale locale) {
        return new DateTimeFormatterBuilder().appendZoneText(style).toFormatter(locale).format(toTemporal());
    }

    private TemporalAccessor toTemporal() {
        return new TemporalAccessor() { // from class: j$.time.ZoneId.1
            @Override // p010j$.time.temporal.TemporalAccessor
            public /* synthetic */ int get(TemporalField temporalField) {
                return TemporalAccessor.CC.$default$get(this, temporalField);
            }

            @Override // p010j$.time.temporal.TemporalAccessor
            public /* synthetic */ ValueRange range(TemporalField temporalField) {
                return TemporalAccessor.CC.$default$range(this, temporalField);
            }

            @Override // p010j$.time.temporal.TemporalAccessor
            public boolean isSupported(TemporalField field) {
                return false;
            }

            @Override // p010j$.time.temporal.TemporalAccessor
            public long getLong(TemporalField field) {
                throw new UnsupportedTemporalTypeException("Unsupported field: " + field);
            }

            /* JADX WARN: Generic types in debug info not equals: j$.time.temporal.TemporalQuery != java.time.temporal.TemporalQuery<R> */
            @Override // p010j$.time.temporal.TemporalAccessor
            public <R> R query(TemporalQuery<R> temporalQuery) {
                if (temporalQuery == TemporalQueries.zoneId()) {
                    return (R) ZoneId.this;
                }
                return (R) TemporalAccessor.CC.$default$query(this, temporalQuery);
            }
        };
    }

    public ZoneId normalized() {
        try {
            ZoneRules rules = getRules();
            if (rules.isFixedOffset()) {
                return rules.getOffset(Instant.EPOCH);
            }
        } catch (ZoneRulesException e) {
        }
        return this;
    }

    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj instanceof ZoneId) {
            ZoneId other = (ZoneId) obj;
            return getId().equals(other.getId());
        }
        return false;
    }

    public int hashCode() {
        return getId().hashCode();
    }

    private void readObject(ObjectInputStream s) {
        throw new InvalidObjectException("Deserialization via serialization delegate");
    }

    public String toString() {
        return getId();
    }

    private Object writeReplace() {
        return new Ser((byte) 7, this);
    }
}
