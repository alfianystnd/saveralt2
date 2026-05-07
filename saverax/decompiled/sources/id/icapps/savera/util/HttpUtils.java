package id.icapps.savera.util;

import com.bumptech.glide.load.Key;
import java.net.URL;
import java.net.URLDecoder;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes3.dex */
public class HttpUtils {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) HttpUtils.class);

    private HttpUtils() {
    }

    public static Map<String, String> urlQueryParameters(URL url) {
        String query = url.getQuery();
        if (org.apache.commons.lang3.StringUtils.isBlank(query)) {
            return Collections.emptyMap();
        }
        Map<String, String> queryParameters = new LinkedHashMap<>();
        String[] pairs = query.split("&");
        for (String pair : pairs) {
            String[] parts = pair.split("=", 2);
            try {
                String key = URLDecoder.decode(parts[0], Key.STRING_CHARSET_NAME);
                if (parts.length == 2) {
                    queryParameters.put(key, URLDecoder.decode(parts[1], Key.STRING_CHARSET_NAME));
                } else {
                    queryParameters.put(key, "");
                }
            } catch (Exception e) {
                LOG.error("Failed to decode query", (Throwable) e);
            }
        }
        return queryParameters;
    }
}
