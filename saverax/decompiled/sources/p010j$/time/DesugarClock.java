package p010j$.time;

import java.io.Serializable;

/* loaded from: classes18.dex */
public abstract class DesugarClock {
    static final long NANOS_PER_MILLI = 1000000;

    private DesugarClock() {
    }

    public static Clock tickMillis(ZoneId zone) {
        return new DesugarTickClock(Clock.system(zone), NANOS_PER_MILLI);
    }

    /* loaded from: classes18.dex */
    static final class DesugarTickClock extends Clock implements Serializable {
        private static final long serialVersionUID = 6504659149906368850L;
        private final Clock baseClock;
        private final long tickNanos;

        DesugarTickClock(Clock baseClock, long tickNanos) {
            this.baseClock = baseClock;
            this.tickNanos = tickNanos;
        }

        @Override // p010j$.time.Clock
        public ZoneId getZone() {
            return this.baseClock.getZone();
        }

        @Override // p010j$.time.Clock
        public Clock withZone(ZoneId zone) {
            if (zone.equals(this.baseClock.getZone())) {
                return this;
            }
            return new DesugarTickClock(this.baseClock.withZone(zone), this.tickNanos);
        }

        @Override // p010j$.time.Clock
        public long millis() {
            long millis = this.baseClock.millis();
            return millis - Clock$TickClock$$ExternalSyntheticBackport0.m649m(millis, this.tickNanos / DesugarClock.NANOS_PER_MILLI);
        }

        @Override // p010j$.time.Clock
        public Instant instant() {
            if (this.tickNanos % DesugarClock.NANOS_PER_MILLI == 0) {
                long millis = this.baseClock.millis();
                return Instant.ofEpochMilli(millis - Clock$TickClock$$ExternalSyntheticBackport0.m649m(millis, this.tickNanos / DesugarClock.NANOS_PER_MILLI));
            }
            Instant instant = this.baseClock.instant();
            long nanos = instant.getNano();
            long adjust = Clock$TickClock$$ExternalSyntheticBackport0.m649m(nanos, this.tickNanos);
            return instant.minusNanos(adjust);
        }

        @Override // p010j$.time.Clock
        public boolean equals(Object obj) {
            if (!(obj instanceof DesugarTickClock)) {
                return false;
            }
            DesugarTickClock other = (DesugarTickClock) obj;
            return this.baseClock.equals(other.baseClock) && this.tickNanos == other.tickNanos;
        }

        @Override // p010j$.time.Clock
        public int hashCode() {
            return this.baseClock.hashCode() ^ ((int) (this.tickNanos ^ (this.tickNanos >>> 32)));
        }

        public String toString() {
            return "DesugarTickClock[" + this.baseClock + "," + Duration.ofNanos(this.tickNanos) + "]";
        }
    }
}
