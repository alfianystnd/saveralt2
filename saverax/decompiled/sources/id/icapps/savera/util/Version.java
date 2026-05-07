package id.icapps.savera.util;

/* loaded from: classes3.dex */
public class Version implements Comparable<Version> {
    private String version;

    public final String get() {
        return this.version;
    }

    public Version(String version) {
        if (version == null) {
            throw new IllegalArgumentException("Version can not be null");
        }
        String version2 = version.trim();
        if (!version2.matches("[0-9]+(\\.[0-9]+)*")) {
            throw new IllegalArgumentException("Invalid version format");
        }
        this.version = version2;
    }

    public boolean smallerOrEqualThan(Version that) {
        return !greaterThan(that);
    }

    public boolean greaterOrEqualThan(Version that) {
        return !smallerThan(that);
    }

    public boolean smallerThan(Version that) {
        return compareTo(that) == -1;
    }

    public boolean greaterThan(Version that) {
        return compareTo(that) == 1;
    }

    public boolean sameAs(Version that) {
        return compareTo(that) == 0;
    }

    @Override // java.lang.Comparable
    public int compareTo(Version that) {
        if (that == null) {
            return 1;
        }
        String[] thisParts = get().split("\\.");
        String[] thatParts = that.get().split("\\.");
        int length = Math.max(thisParts.length, thatParts.length);
        int i = 0;
        while (true) {
            if (i >= length) {
                return 0;
            }
            int thisPart = i < thisParts.length ? Integer.parseInt(thisParts[i]) : 0;
            int thatPart = i < thatParts.length ? Integer.parseInt(thatParts[i]) : 0;
            if (thisPart < thatPart) {
                return -1;
            }
            if (thisPart > thatPart) {
                return 1;
            }
            i++;
        }
    }

    public boolean equals(Object that) {
        if (this == that) {
            return true;
        }
        return that != null && getClass() == that.getClass() && compareTo((Version) that) == 0;
    }

    public int hashCode() {
        return this.version.hashCode();
    }

    public String toString() {
        return this.version;
    }
}
