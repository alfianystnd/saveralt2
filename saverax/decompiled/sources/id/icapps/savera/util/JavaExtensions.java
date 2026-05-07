package id.icapps.savera.util;

/* loaded from: classes3.dex */
public class JavaExtensions {
    public static <T> T coalesce(T one, T two) {
        return one != null ? one : two;
    }
}
