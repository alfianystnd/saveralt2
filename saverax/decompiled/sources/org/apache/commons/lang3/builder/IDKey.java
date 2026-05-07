package org.apache.commons.lang3.builder;

/* loaded from: classes19.dex */
final class IDKey {

    /* renamed from: id */
    private final int f883id;
    private final Object value;

    /* JADX INFO: Access modifiers changed from: package-private */
    public IDKey(Object value) {
        this.f883id = System.identityHashCode(value);
        this.value = value;
    }

    public boolean equals(Object other) {
        if (!(other instanceof IDKey)) {
            return false;
        }
        IDKey idKey = (IDKey) other;
        return this.f883id == idKey.f883id && this.value == idKey.value;
    }

    public int hashCode() {
        return this.f883id;
    }
}
