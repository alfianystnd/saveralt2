package id.icapps.savera.service.devices.garmin.http;

import id.icapps.savera.proto.garmin.GdiHttpService;
import id.icapps.savera.util.HttpUtils;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/* loaded from: classes4.dex */
public class GarminHttpRequest {
    private final Map<String, String> headers;
    private final String path;
    private final Map<String, String> query;
    private final GdiHttpService.HttpService.RawRequest rawRequest;
    private final String url;

    public GarminHttpRequest(GdiHttpService.HttpService.RawRequest rawRequest) {
        this.rawRequest = rawRequest;
        try {
            URL netUrl = new URL(rawRequest.getUrl());
            this.url = rawRequest.getUrl();
            this.path = netUrl.getPath();
            this.query = HttpUtils.urlQueryParameters(netUrl);
            this.headers = headersToMap(rawRequest.getHeaderList());
        } catch (MalformedURLException e) {
            throw new IllegalArgumentException("Failed to parse url", e);
        }
    }

    public GdiHttpService.HttpService.RawRequest getRawRequest() {
        return this.rawRequest;
    }

    public String getUrl() {
        return this.url;
    }

    public String getPath() {
        return this.path;
    }

    public Map<String, String> getQuery() {
        return this.query;
    }

    public Map<String, String> getHeaders() {
        return this.headers;
    }

    private static Map<String, String> headersToMap(List<GdiHttpService.HttpService.Header> headers) {
        Map<String, String> ret = new HashMap<>();
        for (GdiHttpService.HttpService.Header header : headers) {
            ret.put(header.getKey().toLowerCase(Locale.ROOT), header.getValue());
        }
        return ret;
    }
}
