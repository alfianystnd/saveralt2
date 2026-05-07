package id.icapps.savera.service.devices.garmin.agps;

import androidx.documentfile.provider.DocumentFile;
import com.android.volley.toolbox.HttpHeaderParser;
import id.icapps.savera.deviceevents.GBDeviceEventUpdatePreferences;
import id.icapps.savera.devices.garmin.GarminPreferences;
import id.icapps.savera.service.devices.garmin.GarminSupport;
import id.icapps.savera.service.devices.garmin.http.GarminHttpRequest;
import id.icapps.savera.service.devices.garmin.http.GarminHttpResponse;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.CheckSums;
import id.icapps.savera.util.FileUtils;
import id.icapps.savera.util.Prefs;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Callable;
import no.nordicsemi.android.dfu.DfuBaseService;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import p010j$.time.Instant;
import p010j$.util.Objects;

/* loaded from: classes10.dex */
public class AgpsHandler {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) AgpsHandler.class);
    private static final String QUERY_CONSTELLATIONS = "constellations";
    private final GarminSupport deviceSupport;

    public AgpsHandler(GarminSupport deviceSupport) {
        this.deviceSupport = deviceSupport;
    }

    public GarminHttpResponse handleAgpsRequest(GarminHttpRequest request) {
        saveKnownUrl(request.getUrl());
        try {
            DocumentFile agpsFile = this.deviceSupport.getAgpsFile(request.getUrl());
            if (agpsFile == null) {
                LOG.warn("File with AGPS data for {} does not exist.", request.getUrl());
                return null;
            }
            InputStream agpsIn = this.deviceSupport.getContext().getContentResolver().openInputStream(agpsFile.getUri());
            try {
                if (agpsIn == null) {
                    LOG.error("Failed to open input stream for agps file {}", agpsFile.getUri());
                    if (agpsIn != null) {
                        agpsIn.close();
                    }
                    return null;
                }
                GarminHttpResponse response = new GarminHttpResponse();
                byte[] rawBytes = FileUtils.readAll(agpsIn, 1048576L);
                String fileHash = C2505GB.hexdump(CheckSums.md5(rawBytes)).toLowerCase(Locale.ROOT);
                String etag = "\"" + fileHash + "\"";
                response.getHeaders().put("etag", etag);
                if (request.getHeaders().containsKey("if-none-match")) {
                    String ifNoneMatch = request.getHeaders().get("if-none-match");
                    LOG.debug("agps request hash = {}, file hash = {}", ifNoneMatch, etag);
                    if (etag.equals(ifNoneMatch)) {
                        response.setBody(new byte[0]);
                        response.setStatus(304);
                        if (agpsIn != null) {
                            agpsIn.close();
                        }
                        return response;
                    }
                }
                response.getHeaders().put("cache-control", "max-age=14400");
                GarminAgpsFile garminAgpsFile = new GarminAgpsFile(rawBytes);
                if (request.getQuery().containsKey(QUERY_CONSTELLATIONS)) {
                    String[] requestedConstellations = ((String) Objects.requireNonNull(request.getQuery().get(QUERY_CONSTELLATIONS))).split(",");
                    if (!garminAgpsFile.isValidTar(requestedConstellations)) {
                        reportError(request.getUrl());
                        if (agpsIn != null) {
                            agpsIn.close();
                        }
                        return null;
                    }
                } else if (request.getPath().contains("/rxnetworks/")) {
                    if (!garminAgpsFile.isValidRxNetworks()) {
                        reportError(request.getUrl());
                        if (agpsIn != null) {
                            agpsIn.close();
                        }
                        return null;
                    }
                } else {
                    if (!request.getPath().startsWith("/ephemeris/cpe/sony")) {
                        LOG.warn("Refusing to send agps for unknown url");
                        if (agpsIn != null) {
                            agpsIn.close();
                        }
                        return null;
                    }
                    if (!garminAgpsFile.isValidSonyCpe()) {
                        reportError(request.getUrl());
                        if (agpsIn != null) {
                            agpsIn.close();
                        }
                        return null;
                    }
                }
                LOG.info("Sending new AGPS data (length: {}) to the device from {}", Integer.valueOf(rawBytes.length), agpsFile.getUri());
                if (request.getHeaders().containsKey("accept")) {
                    response.getHeaders().put(HttpHeaderParser.HEADER_CONTENT_TYPE, request.getHeaders().get("accept"));
                } else {
                    response.getHeaders().put(HttpHeaderParser.HEADER_CONTENT_TYPE, DfuBaseService.MIME_TYPE_OCTET_STREAM);
                }
                response.setStatus(200);
                response.setBody(rawBytes);
                response.setOnDataSuccessfullySentListener(getOnDataSuccessfullySentListener(request.getUrl()));
                if (agpsIn != null) {
                    agpsIn.close();
                }
                return response;
            } finally {
            }
        } catch (IOException e) {
            LOG.error("Unable to obtain AGPS data", (Throwable) e);
            reportError(request.getUrl());
            return null;
        }
    }

    public void saveKnownUrl(String url) {
        Prefs devicePrefs = this.deviceSupport.getDevicePrefs();
        List<String> knownAgpsUrls = new ArrayList<>(devicePrefs.getList(GarminPreferences.PREF_AGPS_KNOWN_URLS, Collections.emptyList(), StringUtils.f882LF));
        if (!knownAgpsUrls.contains(url)) {
            knownAgpsUrls.add(url);
            devicePrefs.getPreferences().edit().putString(GarminPreferences.PREF_AGPS_KNOWN_URLS, AgpsHandler$$ExternalSyntheticBackport0.m614m(StringUtils.f882LF, knownAgpsUrls)).apply();
        }
    }

    private void reportError(String url) {
        this.deviceSupport.evaluateGBDeviceEvent(new GBDeviceEventUpdatePreferences(GarminPreferences.agpsStatus(url), GarminAgpsStatus.ERROR.name()));
    }

    public Callable<Void> getOnDataSuccessfullySentListener(final String urlString) {
        return new Callable() { // from class: id.icapps.savera.service.devices.garmin.agps.AgpsHandler$$ExternalSyntheticLambda1
            @Override // java.util.concurrent.Callable
            public final Object call() {
                return AgpsHandler.this.m613x681f3b79(urlString);
            }
        };
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$getOnDataSuccessfullySentListener$0$id-icapps-savera-service-devices-garmin-agps-AgpsHandler */
    public /* synthetic */ Void m613x681f3b79(String urlString) throws Exception {
        LOG.info("AGPS data successfully sent to the device.");
        this.deviceSupport.evaluateGBDeviceEvent(new GBDeviceEventUpdatePreferences().withPreference(GarminPreferences.agpsStatus(urlString), GarminAgpsStatus.CURRENT.name()).withPreference(GarminPreferences.agpsUpdateTime(urlString), Long.valueOf(Instant.now().toEpochMilli())));
        return null;
    }
}
