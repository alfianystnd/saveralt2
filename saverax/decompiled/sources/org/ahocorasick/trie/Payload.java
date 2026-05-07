package org.ahocorasick.trie;

/* loaded from: classes19.dex */
public class Payload<T> implements Comparable<Payload<T>> {
    private final T data;
    private final String keyword;

    public Payload(String keyword, T data) {
        this.keyword = keyword;
        this.data = data;
    }

    public String getKeyword() {
        return this.keyword;
    }

    public T getData() {
        return this.data;
    }

    @Override // java.lang.Comparable
    public int compareTo(Payload<T> other) {
        return this.keyword.compareTo(other.getKeyword());
    }
}
