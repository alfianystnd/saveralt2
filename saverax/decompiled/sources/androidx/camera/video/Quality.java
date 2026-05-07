package androidx.camera.video;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/* loaded from: classes.dex */
public class Quality {

    /* renamed from: SD */
    public static final Quality f30SD = ConstantQuality.m190of(4, "SD");

    /* renamed from: HD */
    public static final Quality f29HD = ConstantQuality.m190of(5, "HD");
    public static final Quality FHD = ConstantQuality.m190of(6, "FHD");
    public static final Quality UHD = ConstantQuality.m190of(8, "UHD");
    public static final Quality LOWEST = ConstantQuality.m190of(0, "LOWEST");
    public static final Quality HIGHEST = ConstantQuality.m190of(1, "HIGHEST");
    static final Quality NONE = ConstantQuality.m190of(-1, "NONE");
    private static final Set<Quality> QUALITIES = new HashSet(Arrays.asList(LOWEST, HIGHEST, f30SD, f29HD, FHD, UHD));
    private static final List<Quality> QUALITIES_ORDER_BY_SIZE = Arrays.asList(UHD, FHD, f29HD, f30SD);

    private Quality() {
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static boolean containsQuality(Quality quality) {
        return QUALITIES.contains(quality);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static List<Quality> getSortedQualities() {
        return new ArrayList(QUALITIES_ORDER_BY_SIZE);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* loaded from: classes.dex */
    public static abstract class ConstantQuality extends Quality {
        /* JADX INFO: Access modifiers changed from: package-private */
        public abstract String getName();

        /* JADX INFO: Access modifiers changed from: package-private */
        public abstract int getValue();

        /* JADX INFO: Access modifiers changed from: package-private */
        public ConstantQuality() {
            super();
        }

        /* renamed from: of */
        static ConstantQuality m190of(int value, String name) {
            return new AutoValue_Quality_ConstantQuality(value, name);
        }
    }
}
