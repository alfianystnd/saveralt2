package org.apache.commons.lang3;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.function.Predicate;
import p010j$.util.function.Predicate$CC;
import p010j$.util.stream.Stream;

/* loaded from: classes19.dex */
public class RuntimeEnvironment {
    /* JADX WARN: Generic types in debug info not equals: j$.util.stream.Stream != java.util.stream.Stream<java.lang.String> */
    private static Boolean containsLine(String path, final String line) {
        Stream convert;
        try {
            convert = Stream.VivifiedWrapper.convert(Files.lines(Paths.get(path, new String[0])));
            try {
                Boolean valueOf = Boolean.valueOf(convert.anyMatch(new Predicate() { // from class: org.apache.commons.lang3.RuntimeEnvironment$$ExternalSyntheticLambda1
                    @Override // java.util.function.Predicate
                    public /* synthetic */ Predicate and(Predicate predicate) {
                        return Predicate$CC.$default$and(this, predicate);
                    }

                    @Override // java.util.function.Predicate
                    public /* synthetic */ Predicate negate() {
                        return Predicate$CC.$default$negate(this);
                    }

                    @Override // java.util.function.Predicate
                    /* renamed from: or */
                    public /* synthetic */ Predicate mo298or(Predicate predicate) {
                        return Predicate$CC.$default$or(this, predicate);
                    }

                    @Override // java.util.function.Predicate
                    public final boolean test(Object obj) {
                        boolean contains;
                        contains = ((String) obj).contains(line);
                        return contains;
                    }
                }));
                if (convert != null) {
                    convert.close();
                }
                return valueOf;
            } finally {
            }
        } catch (IOException e) {
            return false;
        }
    }

    public static Boolean inContainer() {
        return Boolean.valueOf(inDocker().booleanValue() || inPodman().booleanValue());
    }

    static Boolean inDocker() {
        return containsLine("/proc/1/cgroup", "/docker");
    }

    static Boolean inPodman() {
        return containsLine("/proc/1/environ", "container=podman");
    }

    static Boolean inWsl() {
        return containsLine("/proc/1/environ", "container=wslcontainer_host_id");
    }

    @Deprecated
    public RuntimeEnvironment() {
    }
}
