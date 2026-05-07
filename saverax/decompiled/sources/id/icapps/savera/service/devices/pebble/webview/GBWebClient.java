package id.icapps.savera.service.devices.pebble.webview;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Message;
import android.os.RemoteException;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import androidx.core.app.NotificationCompat;
import id.icapps.savera.GBApplication;
import id.icapps.savera.devices.miband.MiBandConst;
import id.icapps.savera.model.Weather;
import id.icapps.savera.util.WebViewSingleton;
import java.io.ByteArrayInputStream;
import java.util.HashMap;
import java.util.Map;
import net.e175.klaus.solarpositioning.DeltaT;
import net.e175.klaus.solarpositioning.SPA;
import net.e175.klaus.solarpositioning.SunriseTransitSet;
import org.apache.commons.lang3.StringUtils;
import org.json.JSONException;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.Marker;
import p010j$.time.LocalDate;
import p010j$.time.ZonedDateTime;

/* loaded from: classes10.dex */
public class GBWebClient extends WebViewClient {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) GBWebClient.class);
    private String[] AllowedDomains = {"openweathermap.org", "rawgit.com", "tagesschau.de"};

    @Override // android.webkit.WebViewClient
    public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
        Uri parsedUri = request.getUrl();
        LOG.debug("WEBVIEW shouldInterceptRequest URL: " + parsedUri.toString());
        WebResourceResponse mimickedReply = mimicReply(parsedUri);
        if (mimickedReply != null) {
            return mimickedReply;
        }
        return super.shouldInterceptRequest(view, request);
    }

    @Override // android.webkit.WebViewClient
    public WebResourceResponse shouldInterceptRequest(WebView view, String url) {
        LOG.debug("WEBVIEW shouldInterceptRequest URL (legacy): " + url);
        Uri parsedUri = Uri.parse(url);
        WebResourceResponse mimickedReply = mimicReply(parsedUri);
        if (mimickedReply != null) {
            return mimickedReply;
        }
        return super.shouldInterceptRequest(view, url);
    }

    private WebResourceResponse mimicReply(Uri requestedUri) {
        if (requestedUri.getHost() != null && StringUtils.indexOfAny(requestedUri.getHost(), this.AllowedDomains) != -1) {
            if (WebViewSingleton.getInstance().internetHelperBound) {
                LOG.debug("WEBVIEW forwarding request to the internet helper");
                Bundle bundle = new Bundle();
                bundle.putString("URL", requestedUri.toString());
                Message webRequest = Message.obtain();
                webRequest.setData(bundle);
                try {
                    return WebViewSingleton.getInstance().send(webRequest);
                } catch (RemoteException | InterruptedException e) {
                    LOG.warn("Error downloading data from " + requestedUri, (Throwable) e);
                    return null;
                }
            }
            if (StringUtils.endsWith(requestedUri.getHost(), "openweathermap.org")) {
                LOG.debug("WEBVIEW request to openweathermap.org detected of type: " + requestedUri.getPath() + " params: " + requestedUri.getQuery());
                return mimicOpenWeatherMapResponse(requestedUri.getPath(), requestedUri.getQueryParameter("units"));
            }
            if (StringUtils.endsWith(requestedUri.getHost(), "rawgit.com")) {
                LOG.debug("WEBVIEW request to rawgit.com detected of type: " + requestedUri.getPath() + " params: " + requestedUri.getQuery());
                return mimicRawGitResponse(requestedUri.getPath());
            }
            LOG.debug("WEBVIEW request to allowed domain detected but not intercepted: " + requestedUri.toString());
            return null;
        }
        LOG.debug("WEBVIEW request:" + requestedUri.toString() + " not intercepted");
        return null;
    }

    @Override // android.webkit.WebViewClient
    public boolean shouldOverrideUrlLoading(WebView view, String url) {
        Uri parsedUri = Uri.parse(url);
        if (parsedUri.getScheme().startsWith("http")) {
            Intent i = new Intent("android.intent.action.VIEW", Uri.parse(url));
            i.setFlags(268468224);
            GBApplication.getContext().startActivity(i);
            return true;
        }
        if (parsedUri.getScheme().startsWith("pebblejs")) {
            view.loadUrl(url.replaceFirst("^pebblejs://close#", "file:///android_asset/app_config/configure.html?config=true&json="));
            return true;
        }
        if (parsedUri.getScheme().equals("data")) {
            view.loadUrl(url);
            return true;
        }
        LOG.debug("WEBVIEW Ignoring unhandled scheme: " + parsedUri.getScheme());
        return true;
    }

    private WebResourceResponse mimicRawGitResponse(String path) {
        if ("/aHcVolle/TrekVolle/master/online.html".equals(path)) {
            Map<String, String> headers = new HashMap<>();
            headers.put("Access-Control-Allow-Origin", Marker.ANY_MARKER);
            return new WebResourceResponse("text/html", "utf-8", 200, "OK", headers, new ByteArrayInputStream(MiBandConst.MI_1.getBytes()));
        }
        return null;
    }

    private WebResourceResponse mimicOpenWeatherMapResponse(String type, String units) {
        if (Weather.getInstance() == null) {
            LOG.warn("WEBVIEW - Weather instance is null, cannot update weather");
            return null;
        }
        CurrentPosition currentPosition = new CurrentPosition();
        try {
            JSONObject resp = Weather.getInstance().createReconstructedOWMWeatherReply();
            if ("/data/2.5/weather".equals(type) && resp != null) {
                JSONObject main = resp.getJSONObject("main");
                convertTemps(main, units);
                JSONObject wind = resp.getJSONObject("wind");
                convertSpeeds(wind, units);
                resp.put("cod", 200);
                resp.put("coord", coordObject(currentPosition));
                resp.put(NotificationCompat.CATEGORY_SYSTEM, sysObject(currentPosition));
                LOG.info("WEBVIEW - mimic openweather response" + resp.toString());
                Map<String, String> headers = new HashMap<>();
                headers.put("Access-Control-Allow-Origin", Marker.ANY_MARKER);
                return new WebResourceResponse("application/json", "utf-8", 200, "OK", headers, new ByteArrayInputStream(resp.toString().getBytes()));
            }
            LOG.warn("WEBVIEW - cannot mimick request of type " + type + " (unsupported or lack of data)");
            return null;
        } catch (JSONException e) {
            LOG.warn("Error building the JSON weather message.", (Throwable) e);
            return null;
        }
    }

    private static JSONObject sysObject(CurrentPosition currentPosition) throws JSONException {
        SunriseTransitSet sunriseTransitSet = SPA.calculateSunriseTransitSet(ZonedDateTime.now(), currentPosition.getLatitude(), currentPosition.getLongitude(), DeltaT.estimate(LocalDate.now()));
        JSONObject sys = new JSONObject();
        sys.put("country", "World");
        sys.put("sunrise", sunriseTransitSet.getSunrise().toInstant().getEpochSecond());
        sys.put(MiBandConst.PREF_NIGHT_MODE_SUNSET, sunriseTransitSet.getSunset().toInstant().getEpochSecond());
        return sys;
    }

    private static void convertSpeeds(JSONObject wind, String units) throws JSONException {
        if ("metric".equals(units)) {
            wind.put("speed", wind.getDouble("speed") * 3.5999999046325684d);
        } else if ("imperial".equals(units)) {
            wind.put("speed", wind.getDouble("speed") * 2.236999988555908d);
        }
    }

    private static void convertTemps(JSONObject main, String units) throws JSONException {
        if ("metric".equals(units)) {
            main.put("temp", ((Integer) main.get("temp")).intValue() - 273);
            main.put("temp_min", ((Integer) main.get("temp_min")).intValue() - 273);
            main.put("temp_max", ((Integer) main.get("temp_max")).intValue() - 273);
        } else if ("imperial".equals(units)) {
            main.put("temp", ((((Integer) main.get("temp")).intValue() - 273.15f) * 1.8f) + 32.0f);
            main.put("temp_min", ((((Integer) main.get("temp_min")).intValue() - 273.15f) * 1.8f) + 32.0f);
            main.put("temp_max", ((((Integer) main.get("temp_max")).intValue() - 273.15f) * 1.8f) + 32.0f);
        }
    }

    private static JSONObject coordObject(CurrentPosition currentPosition) throws JSONException {
        JSONObject coord = new JSONObject();
        coord.put("lat", currentPosition.getLatitude());
        coord.put("lon", currentPosition.getLongitude());
        return coord;
    }
}
