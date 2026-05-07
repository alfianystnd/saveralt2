package id.icapps.savera.service.devices.casio.gwb5600;

import id.icapps.savera.service.devices.casio.Casio2C2DSupport;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import p010j$.time.DayOfWeek;
import p010j$.time.Instant;
import p010j$.time.LocalTime;
import p010j$.time.Month;
import p010j$.time.ZoneId;
import p010j$.time.ZoneOffset;
import p010j$.time.zone.ZoneOffsetTransition;
import p010j$.time.zone.ZoneOffsetTransitionRule;
import p010j$.time.zone.ZoneRules;

/* loaded from: classes8.dex */
public class CasioGWB5600TimeZone {
    static final byte DST_SETTING_AUTO = 2;
    static final byte DST_SETTING_ON = 1;
    static final WatchDstRules[] watchDstRules = {new WatchDstRules(0, 4, 2, ZoneOffsetTransitionRule.m783of(Month.MARCH, 25, DayOfWeek.SUNDAY, LocalTime.m702of(1, 0), false, ZoneOffsetTransitionRule.TimeDefinition.UTC, ZoneOffset.ofTotalSeconds(0), ZoneOffset.ofTotalSeconds(0), ZoneOffset.ofTotalSeconds(3600)), ZoneOffsetTransitionRule.m783of(Month.OCTOBER, 25, DayOfWeek.SUNDAY, LocalTime.m702of(1, 0), false, ZoneOffsetTransitionRule.TimeDefinition.UTC, ZoneOffset.ofTotalSeconds(0), ZoneOffset.ofTotalSeconds(3600), ZoneOffset.ofTotalSeconds(0))), new WatchDstRules(4, 4, 2, ZoneOffsetTransitionRule.m783of(Month.MARCH, 25, DayOfWeek.SUNDAY, LocalTime.m702of(1, 0), false, ZoneOffsetTransitionRule.TimeDefinition.UTC, ZoneOffset.ofTotalSeconds(3600), ZoneOffset.ofTotalSeconds(3600), ZoneOffset.ofTotalSeconds(7200)), ZoneOffsetTransitionRule.m783of(Month.OCTOBER, 25, DayOfWeek.SUNDAY, LocalTime.m702of(1, 0), false, ZoneOffsetTransitionRule.TimeDefinition.UTC, ZoneOffset.ofTotalSeconds(3600), ZoneOffset.ofTotalSeconds(7200), ZoneOffset.ofTotalSeconds(3600))), new WatchDstRules(8, 4, 2, ZoneOffsetTransitionRule.m783of(Month.MARCH, 25, DayOfWeek.SUNDAY, LocalTime.m702of(1, 0), false, ZoneOffsetTransitionRule.TimeDefinition.UTC, ZoneOffset.ofTotalSeconds(7200), ZoneOffset.ofTotalSeconds(7200), ZoneOffset.ofTotalSeconds(10800)), ZoneOffsetTransitionRule.m783of(Month.OCTOBER, 25, DayOfWeek.SUNDAY, LocalTime.m702of(1, 0), false, ZoneOffsetTransitionRule.TimeDefinition.UTC, ZoneOffset.ofTotalSeconds(7200), ZoneOffset.ofTotalSeconds(10800), ZoneOffset.ofTotalSeconds(7200))), new WatchDstRules(8, 4, 12, ZoneOffsetTransitionRule.m783of(Month.MARCH, 25, DayOfWeek.SUNDAY, LocalTime.m702of(0, 0), false, ZoneOffsetTransitionRule.TimeDefinition.WALL, ZoneOffset.ofTotalSeconds(7200), ZoneOffset.ofTotalSeconds(7200), ZoneOffset.ofTotalSeconds(10800)), ZoneOffsetTransitionRule.m783of(Month.OCTOBER, 25, DayOfWeek.SUNDAY, LocalTime.m702of(0, 0), false, ZoneOffsetTransitionRule.TimeDefinition.WALL, ZoneOffset.ofTotalSeconds(7200), ZoneOffset.ofTotalSeconds(10800), ZoneOffset.ofTotalSeconds(7200))), new WatchDstRules(8, 4, 42, ZoneOffsetTransitionRule.m783of(Month.MARCH, 23, DayOfWeek.FRIDAY, LocalTime.m702of(2, 0), false, ZoneOffsetTransitionRule.TimeDefinition.WALL, ZoneOffset.ofTotalSeconds(7200), ZoneOffset.ofTotalSeconds(7200), ZoneOffset.ofTotalSeconds(10800)), ZoneOffsetTransitionRule.m783of(Month.OCTOBER, 25, DayOfWeek.SUNDAY, LocalTime.m702of(2, 0), false, ZoneOffsetTransitionRule.TimeDefinition.WALL, ZoneOffset.ofTotalSeconds(7200), ZoneOffset.ofTotalSeconds(10800), ZoneOffset.ofTotalSeconds(7200))), new WatchDstRules(38, 4, 4, ZoneOffsetTransitionRule.m783of(Month.APRIL, 1, DayOfWeek.SUNDAY, LocalTime.m702of(2, 0), false, ZoneOffsetTransitionRule.TimeDefinition.STANDARD, ZoneOffset.ofTotalSeconds(34200), ZoneOffset.ofTotalSeconds(37800), ZoneOffset.ofTotalSeconds(34200)), ZoneOffsetTransitionRule.m783of(Month.OCTOBER, 1, DayOfWeek.SUNDAY, LocalTime.m702of(2, 0), false, ZoneOffsetTransitionRule.TimeDefinition.STANDARD, ZoneOffset.ofTotalSeconds(34200), ZoneOffset.ofTotalSeconds(34200), ZoneOffset.ofTotalSeconds(37800))), new WatchDstRules(40, 4, 4, ZoneOffsetTransitionRule.m783of(Month.APRIL, 1, DayOfWeek.SUNDAY, LocalTime.m702of(2, 0), false, ZoneOffsetTransitionRule.TimeDefinition.STANDARD, ZoneOffset.ofTotalSeconds(36000), ZoneOffset.ofTotalSeconds(39600), ZoneOffset.ofTotalSeconds(36000)), ZoneOffsetTransitionRule.m783of(Month.OCTOBER, 1, DayOfWeek.SUNDAY, LocalTime.m702of(2, 0), false, ZoneOffsetTransitionRule.TimeDefinition.STANDARD, ZoneOffset.ofTotalSeconds(36000), ZoneOffset.ofTotalSeconds(36000), ZoneOffset.ofTotalSeconds(39600))), new WatchDstRules(42, 2, 18, ZoneOffsetTransitionRule.m783of(Month.APRIL, 1, DayOfWeek.SUNDAY, LocalTime.m702of(2, 0), false, ZoneOffsetTransitionRule.TimeDefinition.WALL, ZoneOffset.ofTotalSeconds(37800), ZoneOffset.ofTotalSeconds(39600), ZoneOffset.ofTotalSeconds(37800)), ZoneOffsetTransitionRule.m783of(Month.OCTOBER, 1, DayOfWeek.SUNDAY, LocalTime.m702of(2, 0), false, ZoneOffsetTransitionRule.TimeDefinition.WALL, ZoneOffset.ofTotalSeconds(37800), ZoneOffset.ofTotalSeconds(37800), ZoneOffset.ofTotalSeconds(39600))), new WatchDstRules(44, 4, 4, ZoneOffsetTransitionRule.m783of(Month.APRIL, 1, DayOfWeek.SUNDAY, LocalTime.m702of(2, 0), false, ZoneOffsetTransitionRule.TimeDefinition.STANDARD, ZoneOffset.ofTotalSeconds(39600), ZoneOffset.ofTotalSeconds(43200), ZoneOffset.ofTotalSeconds(39600)), ZoneOffsetTransitionRule.m783of(Month.OCTOBER, 1, DayOfWeek.SUNDAY, LocalTime.m702of(2, 0), false, ZoneOffsetTransitionRule.TimeDefinition.STANDARD, ZoneOffset.ofTotalSeconds(39600), ZoneOffset.ofTotalSeconds(39600), ZoneOffset.ofTotalSeconds(43200))), new WatchDstRules(48, 4, 5, ZoneOffsetTransitionRule.m783of(Month.APRIL, 1, DayOfWeek.SUNDAY, LocalTime.m702of(2, 0), false, ZoneOffsetTransitionRule.TimeDefinition.STANDARD, ZoneOffset.ofTotalSeconds(43200), ZoneOffset.ofTotalSeconds(46800), ZoneOffset.ofTotalSeconds(43200)), ZoneOffsetTransitionRule.m783of(Month.SEPTEMBER, 24, DayOfWeek.SUNDAY, LocalTime.m702of(2, 0), false, ZoneOffsetTransitionRule.TimeDefinition.STANDARD, ZoneOffset.ofTotalSeconds(43200), ZoneOffset.ofTotalSeconds(43200), ZoneOffset.ofTotalSeconds(46800))), new WatchDstRules(51, 4, 23, ZoneOffsetTransitionRule.m783of(Month.APRIL, 1, DayOfWeek.SUNDAY, LocalTime.m702of(2, 45), false, ZoneOffsetTransitionRule.TimeDefinition.STANDARD, ZoneOffset.ofTotalSeconds(45900), ZoneOffset.ofTotalSeconds(49500), ZoneOffset.ofTotalSeconds(45900)), ZoneOffsetTransitionRule.m783of(Month.SEPTEMBER, 24, DayOfWeek.SUNDAY, LocalTime.m702of(2, 45), false, ZoneOffsetTransitionRule.TimeDefinition.STANDARD, ZoneOffset.ofTotalSeconds(45900), ZoneOffset.ofTotalSeconds(45900), ZoneOffset.ofTotalSeconds(49500))), new WatchDstRules(220, 4, 1, ZoneOffsetTransitionRule.m783of(Month.MARCH, 8, DayOfWeek.SUNDAY, LocalTime.m702of(2, 0), false, ZoneOffsetTransitionRule.TimeDefinition.WALL, ZoneOffset.ofTotalSeconds(-32400), ZoneOffset.ofTotalSeconds(-32400), ZoneOffset.ofTotalSeconds(-28800)), ZoneOffsetTransitionRule.m783of(Month.NOVEMBER, 1, DayOfWeek.SUNDAY, LocalTime.m702of(2, 0), false, ZoneOffsetTransitionRule.TimeDefinition.WALL, ZoneOffset.ofTotalSeconds(-32400), ZoneOffset.ofTotalSeconds(-28800), ZoneOffset.ofTotalSeconds(-32400))), new WatchDstRules(224, 4, 1, ZoneOffsetTransitionRule.m783of(Month.MARCH, 8, DayOfWeek.SUNDAY, LocalTime.m702of(2, 0), false, ZoneOffsetTransitionRule.TimeDefinition.WALL, ZoneOffset.ofTotalSeconds(-28800), ZoneOffset.ofTotalSeconds(-28800), ZoneOffset.ofTotalSeconds(-25200)), ZoneOffsetTransitionRule.m783of(Month.NOVEMBER, 1, DayOfWeek.SUNDAY, LocalTime.m702of(2, 0), false, ZoneOffsetTransitionRule.TimeDefinition.WALL, ZoneOffset.ofTotalSeconds(-28800), ZoneOffset.ofTotalSeconds(-25200), ZoneOffset.ofTotalSeconds(-28800))), new WatchDstRules(228, 4, 1, ZoneOffsetTransitionRule.m783of(Month.MARCH, 8, DayOfWeek.SUNDAY, LocalTime.m702of(2, 0), false, ZoneOffsetTransitionRule.TimeDefinition.WALL, ZoneOffset.ofTotalSeconds(-25200), ZoneOffset.ofTotalSeconds(-25200), ZoneOffset.ofTotalSeconds(-21600)), ZoneOffsetTransitionRule.m783of(Month.NOVEMBER, 1, DayOfWeek.SUNDAY, LocalTime.m702of(2, 0), false, ZoneOffsetTransitionRule.TimeDefinition.WALL, ZoneOffset.ofTotalSeconds(-25200), ZoneOffset.ofTotalSeconds(-21600), ZoneOffset.ofTotalSeconds(-25200))), new WatchDstRules(232, 4, 1, ZoneOffsetTransitionRule.m783of(Month.MARCH, 8, DayOfWeek.SUNDAY, LocalTime.m702of(2, 0), false, ZoneOffsetTransitionRule.TimeDefinition.WALL, ZoneOffset.ofTotalSeconds(-21600), ZoneOffset.ofTotalSeconds(-21600), ZoneOffset.ofTotalSeconds(-18000)), ZoneOffsetTransitionRule.m783of(Month.NOVEMBER, 1, DayOfWeek.SUNDAY, LocalTime.m702of(2, 0), false, ZoneOffsetTransitionRule.TimeDefinition.WALL, ZoneOffset.ofTotalSeconds(-21600), ZoneOffset.ofTotalSeconds(-18000), ZoneOffset.ofTotalSeconds(-21600))), new WatchDstRules(232, 4, 28, ZoneOffsetTransitionRule.m783of(Month.APRIL, 2, DayOfWeek.SUNDAY, LocalTime.m702of(3, 0), false, ZoneOffsetTransitionRule.TimeDefinition.UTC, ZoneOffset.ofTotalSeconds(-21600), ZoneOffset.ofTotalSeconds(-18000), ZoneOffset.ofTotalSeconds(-21600)), ZoneOffsetTransitionRule.m783of(Month.SEPTEMBER, 2, DayOfWeek.SUNDAY, LocalTime.m702of(4, 0), false, ZoneOffsetTransitionRule.TimeDefinition.UTC, ZoneOffset.ofTotalSeconds(-21600), ZoneOffset.ofTotalSeconds(-21600), ZoneOffset.ofTotalSeconds(-18000))), new WatchDstRules(236, 4, 1, ZoneOffsetTransitionRule.m783of(Month.MARCH, 8, DayOfWeek.SUNDAY, LocalTime.m702of(2, 0), false, ZoneOffsetTransitionRule.TimeDefinition.WALL, ZoneOffset.ofTotalSeconds(-18000), ZoneOffset.ofTotalSeconds(-18000), ZoneOffset.ofTotalSeconds(-14400)), ZoneOffsetTransitionRule.m783of(Month.NOVEMBER, 1, DayOfWeek.SUNDAY, LocalTime.m702of(2, 0), false, ZoneOffsetTransitionRule.TimeDefinition.WALL, ZoneOffset.ofTotalSeconds(-18000), ZoneOffset.ofTotalSeconds(-14400), ZoneOffset.ofTotalSeconds(-18000))), new WatchDstRules(236, 4, 21, ZoneOffsetTransitionRule.m783of(Month.MARCH, 8, DayOfWeek.SUNDAY, LocalTime.m702of(0, 0), false, ZoneOffsetTransitionRule.TimeDefinition.STANDARD, ZoneOffset.ofTotalSeconds(-18000), ZoneOffset.ofTotalSeconds(-18000), ZoneOffset.ofTotalSeconds(-14400)), ZoneOffsetTransitionRule.m783of(Month.NOVEMBER, 1, DayOfWeek.SUNDAY, LocalTime.m702of(0, 0), false, ZoneOffsetTransitionRule.TimeDefinition.STANDARD, ZoneOffset.ofTotalSeconds(-18000), ZoneOffset.ofTotalSeconds(-14400), ZoneOffset.ofTotalSeconds(-18000))), new WatchDstRules(240, 4, 27, ZoneOffsetTransitionRule.m783of(Month.APRIL, 2, DayOfWeek.SUNDAY, LocalTime.m702of(3, 0), false, ZoneOffsetTransitionRule.TimeDefinition.UTC, ZoneOffset.ofTotalSeconds(-14400), ZoneOffset.ofTotalSeconds(-10800), ZoneOffset.ofTotalSeconds(-14400)), ZoneOffsetTransitionRule.m783of(Month.SEPTEMBER, 2, DayOfWeek.SUNDAY, LocalTime.m702of(4, 0), false, ZoneOffsetTransitionRule.TimeDefinition.UTC, ZoneOffset.ofTotalSeconds(-14400), ZoneOffset.ofTotalSeconds(-14400), ZoneOffset.ofTotalSeconds(-10800))), new WatchDstRules(240, 4, 1, ZoneOffsetTransitionRule.m783of(Month.MARCH, 8, DayOfWeek.SUNDAY, LocalTime.m702of(2, 0), false, ZoneOffsetTransitionRule.TimeDefinition.WALL, ZoneOffset.ofTotalSeconds(-14400), ZoneOffset.ofTotalSeconds(-14400), ZoneOffset.ofTotalSeconds(-10800)), ZoneOffsetTransitionRule.m783of(Month.NOVEMBER, 1, DayOfWeek.SUNDAY, LocalTime.m702of(2, 0), false, ZoneOffsetTransitionRule.TimeDefinition.WALL, ZoneOffset.ofTotalSeconds(-14400), ZoneOffset.ofTotalSeconds(-10800), ZoneOffset.ofTotalSeconds(-14400))), new WatchDstRules(240, 4, 9, ZoneOffsetTransitionRule.m783of(Month.MARCH, 22, DayOfWeek.SUNDAY, LocalTime.m702of(0, 0), false, ZoneOffsetTransitionRule.TimeDefinition.WALL, ZoneOffset.ofTotalSeconds(-14400), ZoneOffset.ofTotalSeconds(-10800), ZoneOffset.ofTotalSeconds(-14400)), ZoneOffsetTransitionRule.m783of(Month.OCTOBER, 1, DayOfWeek.SUNDAY, LocalTime.m702of(0, 0), false, ZoneOffsetTransitionRule.TimeDefinition.WALL, ZoneOffset.ofTotalSeconds(-14400), ZoneOffset.ofTotalSeconds(-14400), ZoneOffset.ofTotalSeconds(-10800))), new WatchDstRules(242, 4, 1, ZoneOffsetTransitionRule.m783of(Month.MARCH, 8, DayOfWeek.SUNDAY, LocalTime.m702of(2, 0), false, ZoneOffsetTransitionRule.TimeDefinition.WALL, ZoneOffset.ofTotalSeconds(-12600), ZoneOffset.ofTotalSeconds(-12600), ZoneOffset.ofTotalSeconds(-9000)), ZoneOffsetTransitionRule.m783of(Month.NOVEMBER, 1, DayOfWeek.SUNDAY, LocalTime.m702of(2, 0), false, ZoneOffsetTransitionRule.TimeDefinition.WALL, ZoneOffset.ofTotalSeconds(-12600), ZoneOffset.ofTotalSeconds(-9000), ZoneOffset.ofTotalSeconds(-12600))), new WatchDstRules(252, 4, 2, ZoneOffsetTransitionRule.m783of(Month.MARCH, 25, DayOfWeek.SUNDAY, LocalTime.m702of(1, 0), false, ZoneOffsetTransitionRule.TimeDefinition.UTC, ZoneOffset.ofTotalSeconds(-3600), ZoneOffset.ofTotalSeconds(-3600), ZoneOffset.ofTotalSeconds(0)), ZoneOffsetTransitionRule.m783of(Month.OCTOBER, 25, DayOfWeek.SUNDAY, LocalTime.m702of(1, 0), false, ZoneOffsetTransitionRule.TimeDefinition.UTC, ZoneOffset.ofTotalSeconds(-3600), ZoneOffset.ofTotalSeconds(0), ZoneOffset.ofTotalSeconds(-3600)))};
    private byte dstOffset;
    private byte dstRules;
    private byte dstSetting;
    private byte[] name;
    private byte[] number;
    private byte offset;

    private CasioGWB5600TimeZone(byte[] name, byte[] number, byte offset, byte dstOffset, byte dstRules, byte dstSetting) {
        this.name = name;
        this.number = number;
        this.offset = offset;
        this.dstOffset = dstOffset;
        this.dstRules = dstRules;
        this.dstSetting = dstSetting;
    }

    public static Set<Casio2C2DSupport.FeatureRequest> requests(int slot) {
        HashSet<Casio2C2DSupport.FeatureRequest> requests = new HashSet<>();
        requests.add(new Casio2C2DSupport.FeatureRequest((byte) 29, (byte) ((slot / 2) * 2)));
        requests.add(new Casio2C2DSupport.FeatureRequest((byte) 30, (byte) slot));
        requests.add(new Casio2C2DSupport.FeatureRequest((byte) 31, (byte) slot));
        return requests;
    }

    public static byte[] dstWatchStateBytes(int slotA, CasioGWB5600TimeZone zoneA, int slotB, CasioGWB5600TimeZone zoneB) {
        return new byte[]{29, (byte) slotA, (byte) slotB, zoneA.dstSetting, zoneB.dstSetting, zoneA.number[0], zoneA.number[1], zoneB.number[0], zoneB.number[1], -1, -1, -1, -1};
    }

    public byte[] dstSettingBytes(int slot) {
        return new byte[]{30, (byte) slot, this.number[0], this.number[1], this.offset, this.dstOffset, this.dstRules};
    }

    public byte[] worldCityBytes(int slot) {
        byte[] bytes = {31, (byte) slot, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0};
        System.arraycopy(this.name, 0, bytes, 2, Math.min(this.name.length, 18));
        return bytes;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static CasioGWB5600TimeZone fromWatchResponses(Map<Casio2C2DSupport.FeatureRequest, byte[]> responses, int slot) {
        byte[] name = "unknown".getBytes(StandardCharsets.US_ASCII);
        byte[] number = {0, 0};
        byte offset = 0;
        byte dstOffset = 0;
        byte dstRules = 0;
        byte dstSetting = 0;
        for (byte[] response : responses.values()) {
            if (response[0] == 29 && response.length >= 9) {
                if (response[1] == slot) {
                    dstSetting = response[3];
                    number = new byte[]{response[5], response[6]};
                }
                if (response[2] == slot) {
                    dstSetting = response[4];
                    number = new byte[]{response[7], response[8]};
                }
            } else if (response[0] == 30 && response.length >= 7 && response[1] == slot) {
                number = new byte[]{response[2], response[3]};
                offset = response[4];
                dstOffset = response[5];
                dstRules = response[6];
            } else if (response[0] == 31 && response.length >= 2 && response[1] == slot) {
                int size = 0;
                while (size < response.length - 2 && response[size + 2] != 0) {
                    size++;
                }
                name = Arrays.copyOfRange(response, 2, size + 2);
            }
        }
        return new CasioGWB5600TimeZone(name, number, offset, dstOffset, dstRules, dstSetting);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static CasioGWB5600TimeZone fromZoneId(ZoneId zone, Instant time, String zoneName) {
        byte dstOffset;
        byte dstOffset2;
        byte dstRules;
        byte dstSetting;
        ZoneRules rules = zone.getRules();
        byte[] name = zoneName.getBytes(StandardCharsets.US_ASCII);
        byte[] number = {0, 0};
        byte offset = (byte) ((rules.getStandardOffset(time).getTotalSeconds() / 60) / 15);
        byte dstSetting2 = 0;
        ZoneOffsetTransition next = rules.nextTransition(time);
        int nextYear = next.getInstant().atZone(zone).getYear();
        ZoneOffsetTransition next2 = next == null ? null : rules.nextTransition(next.getInstant());
        int next2Year = next2 == null ? 0 : next2.getInstant().atZone(zone).getYear();
        if (next == null) {
            dstOffset2 = 0;
            dstRules = 0;
            dstSetting = 2;
        } else {
            if (rules.isDaylightSavings(time)) {
                dstOffset = (byte) ((rules.getDaylightSavings(time).getSeconds() / 60) / 15);
            } else {
                dstOffset = (byte) ((rules.getDaylightSavings(next.getInstant().plusSeconds(1L)).getSeconds() / 60) / 15);
            }
            byte dstRules2 = findWatchDstRules(offset, dstOffset, next, nextYear, next2, next2Year);
            if (dstRules2 != 0) {
                dstSetting2 = (byte) (0 | 2);
            }
            if (!rules.isDaylightSavings(time)) {
                dstOffset2 = dstOffset;
                dstRules = dstRules2;
                dstSetting = dstSetting2;
            } else {
                dstOffset2 = dstOffset;
                dstRules = dstRules2;
                dstSetting = (byte) (dstSetting2 | 1);
            }
        }
        return new CasioGWB5600TimeZone(name, number, offset, dstOffset2, dstRules, dstSetting);
    }

    static byte findWatchDstRules(byte offset, byte dstOffset, ZoneOffsetTransition next, int nextYear, ZoneOffsetTransition next2, int next2Year) {
        WatchDstRules candidate = null;
        for (WatchDstRules r : watchDstRules) {
            int match = r.matches(offset, dstOffset, next, nextYear, next2, next2Year);
            if (match == 2) {
                return r.dstRules;
            }
            if (match == 1 && candidate == null) {
                candidate = r;
            }
        }
        if (candidate != null) {
            return candidate.dstRules;
        }
        return (byte) 0;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* loaded from: classes8.dex */
    public static class WatchDstRules {
        final byte dstOffset;
        final byte dstRules;
        final byte offset;
        final ZoneOffsetTransitionRule ruleA;
        final ZoneOffsetTransitionRule ruleB;

        WatchDstRules(int offset, int dstOffset, int dstRules, ZoneOffsetTransitionRule ruleA, ZoneOffsetTransitionRule ruleB) {
            this.offset = (byte) offset;
            this.dstOffset = (byte) dstOffset;
            this.dstRules = (byte) dstRules;
            this.ruleA = ruleA;
            this.ruleB = ruleB;
        }

        int matches(byte offset, byte dstOffset, ZoneOffsetTransition next, int nextYear, ZoneOffsetTransition next2, int next2Year) {
            if (offset != this.offset || dstOffset != this.dstOffset) {
                return -1;
            }
            if (this.ruleA.createTransition(nextYear).equals(next)) {
                return this.ruleB.createTransition(next2Year).equals(next2) ? 2 : 1;
            }
            if (this.ruleB.createTransition(nextYear).equals(next)) {
                return this.ruleA.createTransition(next2Year).equals(next2) ? 2 : 1;
            }
            return 0;
        }
    }
}
