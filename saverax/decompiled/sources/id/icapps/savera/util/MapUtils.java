package id.icapps.savera.util;

import java.util.HashMap;
import java.util.Map;

/* loaded from: classes3.dex */
public final class MapUtils {
    public static <V, K> Map<V, K> reverse(Map<K, V> map) {
        Map<V, K> reversed = new HashMap<>();
        for (Map.Entry<K, V> entry : map.entrySet()) {
            if (!reversed.containsKey(entry.getValue())) {
                reversed.put(entry.getValue(), entry.getKey());
            }
        }
        return reversed;
    }
}
