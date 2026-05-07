package io.wax911.emojify.parser.action;

import kotlin.Metadata;
import kotlin.jvm.internal.DefaultConstructorMarker;

/* compiled from: FitzpatrickAction.kt */
@Metadata(m858d1 = {"\u0000\u001a\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\b6\u0018\u00002\u00020\u0001:\u0003\u0004\u0005\u0006B\t\b\u0004¢\u0006\u0004\b\u0002\u0010\u0003\u0082\u0001\u0003\u0007\b\t¨\u0006\n"}, m859d2 = {"Lio/wax911/emojify/parser/action/FitzpatrickAction;", "", "<init>", "()V", "PARSE", "REMOVE", "IGNORE", "Lio/wax911/emojify/parser/action/FitzpatrickAction$IGNORE;", "Lio/wax911/emojify/parser/action/FitzpatrickAction$PARSE;", "Lio/wax911/emojify/parser/action/FitzpatrickAction$REMOVE;", "emojify_release"}, m860k = 1, m861mv = {2, 0, 0}, m863xi = 48)
/* loaded from: classes19.dex */
public abstract class FitzpatrickAction {
    public /* synthetic */ FitzpatrickAction(DefaultConstructorMarker defaultConstructorMarker) {
        this();
    }

    private FitzpatrickAction() {
    }

    /* compiled from: FitzpatrickAction.kt */
    @Metadata(m858d1 = {"\u0000$\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000e\n\u0000\bÆ\n\u0018\u00002\u00020\u0001B\t\b\u0002¢\u0006\u0004\b\u0002\u0010\u0003J\u0013\u0010\u0004\u001a\u00020\u00052\b\u0010\u0006\u001a\u0004\u0018\u00010\u0007HÖ\u0003J\t\u0010\b\u001a\u00020\tHÖ\u0001J\t\u0010\n\u001a\u00020\u000bHÖ\u0001¨\u0006\f"}, m859d2 = {"Lio/wax911/emojify/parser/action/FitzpatrickAction$PARSE;", "Lio/wax911/emojify/parser/action/FitzpatrickAction;", "<init>", "()V", "equals", "", "other", "", "hashCode", "", "toString", "", "emojify_release"}, m860k = 1, m861mv = {2, 0, 0}, m863xi = 48)
    /* loaded from: classes19.dex */
    public static final /* data */ class PARSE extends FitzpatrickAction {
        public static final PARSE INSTANCE = new PARSE();

        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof PARSE)) {
                return false;
            }
            return true;
        }

        public int hashCode() {
            return -1303629925;
        }

        public String toString() {
            return "PARSE";
        }

        private PARSE() {
            super(null);
        }
    }

    /* compiled from: FitzpatrickAction.kt */
    @Metadata(m858d1 = {"\u0000$\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000e\n\u0000\bÆ\n\u0018\u00002\u00020\u0001B\t\b\u0002¢\u0006\u0004\b\u0002\u0010\u0003J\u0013\u0010\u0004\u001a\u00020\u00052\b\u0010\u0006\u001a\u0004\u0018\u00010\u0007HÖ\u0003J\t\u0010\b\u001a\u00020\tHÖ\u0001J\t\u0010\n\u001a\u00020\u000bHÖ\u0001¨\u0006\f"}, m859d2 = {"Lio/wax911/emojify/parser/action/FitzpatrickAction$REMOVE;", "Lio/wax911/emojify/parser/action/FitzpatrickAction;", "<init>", "()V", "equals", "", "other", "", "hashCode", "", "toString", "", "emojify_release"}, m860k = 1, m861mv = {2, 0, 0}, m863xi = 48)
    /* loaded from: classes19.dex */
    public static final /* data */ class REMOVE extends FitzpatrickAction {
        public static final REMOVE INSTANCE = new REMOVE();

        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof REMOVE)) {
                return false;
            }
            return true;
        }

        public int hashCode() {
            return -1697021828;
        }

        public String toString() {
            return "REMOVE";
        }

        private REMOVE() {
            super(null);
        }
    }

    /* compiled from: FitzpatrickAction.kt */
    @Metadata(m858d1 = {"\u0000$\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000e\n\u0000\bÆ\n\u0018\u00002\u00020\u0001B\t\b\u0002¢\u0006\u0004\b\u0002\u0010\u0003J\u0013\u0010\u0004\u001a\u00020\u00052\b\u0010\u0006\u001a\u0004\u0018\u00010\u0007HÖ\u0003J\t\u0010\b\u001a\u00020\tHÖ\u0001J\t\u0010\n\u001a\u00020\u000bHÖ\u0001¨\u0006\f"}, m859d2 = {"Lio/wax911/emojify/parser/action/FitzpatrickAction$IGNORE;", "Lio/wax911/emojify/parser/action/FitzpatrickAction;", "<init>", "()V", "equals", "", "other", "", "hashCode", "", "toString", "", "emojify_release"}, m860k = 1, m861mv = {2, 0, 0}, m863xi = 48)
    /* loaded from: classes19.dex */
    public static final /* data */ class IGNORE extends FitzpatrickAction {
        public static final IGNORE INSTANCE = new IGNORE();

        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof IGNORE)) {
                return false;
            }
            return true;
        }

        public int hashCode() {
            return -1952807478;
        }

        public String toString() {
            return "IGNORE";
        }

        private IGNORE() {
            super(null);
        }
    }
}
