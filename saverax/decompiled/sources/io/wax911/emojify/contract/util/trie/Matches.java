package io.wax911.emojify.contract.util.trie;

import kotlin.Metadata;
import kotlin.jvm.internal.DefaultConstructorMarker;

/* compiled from: Matches.kt */
@Metadata(m858d1 = {"\u0000\"\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\n\u0002\u0010\u000b\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\b6\u0018\u00002\u00020\u0001:\u0003\u0007\b\tB\t\b\u0004¢\u0006\u0004\b\u0002\u0010\u0003J\u0006\u0010\u0004\u001a\u00020\u0005J\u0006\u0010\u0006\u001a\u00020\u0005\u0082\u0001\u0003\n\u000b\f¨\u0006\r"}, m859d2 = {"Lio/wax911/emojify/contract/util/trie/Matches;", "", "<init>", "()V", "exactMatch", "", "impossibleMatch", "EXACTLY", "POSSIBLY", "IMPOSSIBLE", "Lio/wax911/emojify/contract/util/trie/Matches$EXACTLY;", "Lio/wax911/emojify/contract/util/trie/Matches$IMPOSSIBLE;", "Lio/wax911/emojify/contract/util/trie/Matches$POSSIBLY;", "contract_release"}, m860k = 1, m861mv = {2, 0, 0}, m863xi = 48)
/* loaded from: classes19.dex */
public abstract class Matches {
    public /* synthetic */ Matches(DefaultConstructorMarker defaultConstructorMarker) {
        this();
    }

    private Matches() {
    }

    /* compiled from: Matches.kt */
    @Metadata(m858d1 = {"\u0000$\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000e\n\u0000\bÆ\n\u0018\u00002\u00020\u0001B\t\b\u0002¢\u0006\u0004\b\u0002\u0010\u0003J\u0013\u0010\u0004\u001a\u00020\u00052\b\u0010\u0006\u001a\u0004\u0018\u00010\u0007HÖ\u0003J\t\u0010\b\u001a\u00020\tHÖ\u0001J\t\u0010\n\u001a\u00020\u000bHÖ\u0001¨\u0006\f"}, m859d2 = {"Lio/wax911/emojify/contract/util/trie/Matches$EXACTLY;", "Lio/wax911/emojify/contract/util/trie/Matches;", "<init>", "()V", "equals", "", "other", "", "hashCode", "", "toString", "", "contract_release"}, m860k = 1, m861mv = {2, 0, 0}, m863xi = 48)
    /* loaded from: classes19.dex */
    public static final /* data */ class EXACTLY extends Matches {
        public static final EXACTLY INSTANCE = new EXACTLY();

        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof EXACTLY)) {
                return false;
            }
            return true;
        }

        public int hashCode() {
            return 1901818013;
        }

        public String toString() {
            return "EXACTLY";
        }

        private EXACTLY() {
            super(null);
        }
    }

    /* compiled from: Matches.kt */
    @Metadata(m858d1 = {"\u0000$\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000e\n\u0000\bÆ\n\u0018\u00002\u00020\u0001B\t\b\u0002¢\u0006\u0004\b\u0002\u0010\u0003J\u0013\u0010\u0004\u001a\u00020\u00052\b\u0010\u0006\u001a\u0004\u0018\u00010\u0007HÖ\u0003J\t\u0010\b\u001a\u00020\tHÖ\u0001J\t\u0010\n\u001a\u00020\u000bHÖ\u0001¨\u0006\f"}, m859d2 = {"Lio/wax911/emojify/contract/util/trie/Matches$POSSIBLY;", "Lio/wax911/emojify/contract/util/trie/Matches;", "<init>", "()V", "equals", "", "other", "", "hashCode", "", "toString", "", "contract_release"}, m860k = 1, m861mv = {2, 0, 0}, m863xi = 48)
    /* loaded from: classes19.dex */
    public static final /* data */ class POSSIBLY extends Matches {
        public static final POSSIBLY INSTANCE = new POSSIBLY();

        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof POSSIBLY)) {
                return false;
            }
            return true;
        }

        public int hashCode() {
            return 1950025652;
        }

        public String toString() {
            return "POSSIBLY";
        }

        private POSSIBLY() {
            super(null);
        }
    }

    /* compiled from: Matches.kt */
    @Metadata(m858d1 = {"\u0000$\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000e\n\u0000\bÆ\n\u0018\u00002\u00020\u0001B\t\b\u0002¢\u0006\u0004\b\u0002\u0010\u0003J\u0013\u0010\u0004\u001a\u00020\u00052\b\u0010\u0006\u001a\u0004\u0018\u00010\u0007HÖ\u0003J\t\u0010\b\u001a\u00020\tHÖ\u0001J\t\u0010\n\u001a\u00020\u000bHÖ\u0001¨\u0006\f"}, m859d2 = {"Lio/wax911/emojify/contract/util/trie/Matches$IMPOSSIBLE;", "Lio/wax911/emojify/contract/util/trie/Matches;", "<init>", "()V", "equals", "", "other", "", "hashCode", "", "toString", "", "contract_release"}, m860k = 1, m861mv = {2, 0, 0}, m863xi = 48)
    /* loaded from: classes19.dex */
    public static final /* data */ class IMPOSSIBLE extends Matches {
        public static final IMPOSSIBLE INSTANCE = new IMPOSSIBLE();

        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof IMPOSSIBLE)) {
                return false;
            }
            return true;
        }

        public int hashCode() {
            return -2117149436;
        }

        public String toString() {
            return "IMPOSSIBLE";
        }

        private IMPOSSIBLE() {
            super(null);
        }
    }

    public final boolean exactMatch() {
        return this instanceof EXACTLY;
    }

    public final boolean impossibleMatch() {
        return this instanceof IMPOSSIBLE;
    }
}
