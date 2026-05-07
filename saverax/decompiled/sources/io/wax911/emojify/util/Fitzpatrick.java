package io.wax911.emojify.util;

import java.util.Iterator;
import java.util.Locale;
import kotlin.Metadata;
import kotlin.Result;
import kotlin.ResultKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* compiled from: Fitzpatrick.kt */
@Metadata(m858d1 = {"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u000b\b\u0086\u0081\u0002\u0018\u0000 \r2\b\u0012\u0004\u0012\u00020\u00000\u0001:\u0001\rB\u0011\b\u0002\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0004\b\u0004\u0010\u0005R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0006\u0010\u0007j\u0002\b\bj\u0002\b\tj\u0002\b\nj\u0002\b\u000bj\u0002\b\f¨\u0006\u000e"}, m859d2 = {"Lio/wax911/emojify/util/Fitzpatrick;", "", "unicode", "", "<init>", "(Ljava/lang/String;ILjava/lang/String;)V", "getUnicode", "()Ljava/lang/String;", "TYPE_1_2", "TYPE_3", "TYPE_4", "TYPE_5", "TYPE_6", "Companion", "emojify_release"}, m860k = 1, m861mv = {2, 0, 0}, m863xi = 48)
/* loaded from: classes19.dex */
public enum Fitzpatrick {
    TYPE_1_2("🏻"),
    TYPE_3("🏼"),
    TYPE_4("🏽"),
    TYPE_5("🏾"),
    TYPE_6("🏿");

    private final String unicode;
    private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries($VALUES);

    /* renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);

    Fitzpatrick(String unicode) {
        this.unicode = unicode;
    }

    public final String getUnicode() {
        return this.unicode;
    }

    /* compiled from: Fitzpatrick.kt */
    @Metadata(m858d1 = {"\u0000\u001a\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0003\b\u0086\u0003\u0018\u00002\u00020\u0001B\t\b\u0002¢\u0006\u0004\b\u0002\u0010\u0003J\u0012\u0010\u0004\u001a\u0004\u0018\u00010\u00052\b\u0010\u0006\u001a\u0004\u0018\u00010\u0007J\u0010\u0010\b\u001a\u0004\u0018\u00010\u00052\u0006\u0010\t\u001a\u00020\u0007¨\u0006\n"}, m859d2 = {"Lio/wax911/emojify/util/Fitzpatrick$Companion;", "", "<init>", "()V", "fitzpatrickFromUnicode", "Lio/wax911/emojify/util/Fitzpatrick;", "unicode", "", "fitzpatrickFromType", "type", "emojify_release"}, m860k = 1, m861mv = {2, 0, 0}, m863xi = 48)
    /* loaded from: classes19.dex */
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        public final Fitzpatrick fitzpatrickFromUnicode(String unicode) {
            Object obj;
            Iterator<E> it = Fitzpatrick.getEntries().iterator();
            while (true) {
                if (!it.hasNext()) {
                    obj = null;
                    break;
                }
                obj = it.next();
                Fitzpatrick it2 = (Fitzpatrick) obj;
                if (Intrinsics.areEqual(it2.getUnicode(), unicode)) {
                    break;
                }
            }
            return (Fitzpatrick) obj;
        }

        public final Fitzpatrick fitzpatrickFromType(String type) {
            Object m1269constructorimpl;
            Intrinsics.checkNotNullParameter(type, "type");
            try {
                Result.Companion companion = Result.INSTANCE;
                Companion companion2 = this;
                Locale ROOT = Locale.ROOT;
                Intrinsics.checkNotNullExpressionValue(ROOT, "ROOT");
                String upperCase = type.toUpperCase(ROOT);
                Intrinsics.checkNotNullExpressionValue(upperCase, "toUpperCase(...)");
                m1269constructorimpl = Result.m1269constructorimpl(Fitzpatrick.valueOf(upperCase));
            } catch (Throwable th) {
                Result.Companion companion3 = Result.INSTANCE;
                m1269constructorimpl = Result.m1269constructorimpl(ResultKt.createFailure(th));
            }
            Throwable p0 = Result.m1272exceptionOrNullimpl(m1269constructorimpl);
            if (p0 != null) {
                p0.printStackTrace();
            }
            if (Result.m1275isFailureimpl(m1269constructorimpl)) {
                m1269constructorimpl = null;
            }
            return (Fitzpatrick) m1269constructorimpl;
        }
    }

    public static EnumEntries<Fitzpatrick> getEntries() {
        return $ENTRIES;
    }
}
