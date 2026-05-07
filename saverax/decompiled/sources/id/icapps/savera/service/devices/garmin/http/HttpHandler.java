package id.icapps.savera.service.devices.garmin.http;

import com.google.protobuf.ByteString;
import id.icapps.savera.proto.garmin.GdiHttpService;
import id.icapps.savera.service.devices.garmin.GarminSupport;
import id.icapps.savera.service.devices.garmin.agps.AgpsHandler;
import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.zip.GZIPOutputStream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes4.dex */
public class HttpHandler {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) HttpHandler.class);
    private final AgpsHandler agpsHandler;
    private final ContactsHandler contactsHandler;

    public HttpHandler(GarminSupport deviceSupport) {
        this.agpsHandler = new AgpsHandler(deviceSupport);
        this.contactsHandler = new ContactsHandler(deviceSupport);
    }

    public GdiHttpService.HttpService handle(GdiHttpService.HttpService httpService) {
        if (httpService.hasRawRequest()) {
            GdiHttpService.HttpService.RawResponse rawResponse = handleRawRequest(httpService.getRawRequest());
            if (rawResponse != null) {
                return GdiHttpService.HttpService.newBuilder().setRawResponse(rawResponse).build();
            }
            return null;
        }
        LOG.warn("Unsupported http service request {}", httpService);
        return null;
    }

    public GdiHttpService.HttpService.RawResponse handleRawRequest(GdiHttpService.HttpService.RawRequest rawRequest) {
        GarminHttpResponse response;
        LOG.debug("Got rawRequest: {} - {}", rawRequest.getMethod(), rawRequest.getUrl());
        GarminHttpRequest request = new GarminHttpRequest(rawRequest);
        if (request.getPath().startsWith("/weather/")) {
            LOG.info("Got weather request for {}", request.getPath());
            response = WeatherHandler.handleWeatherRequest(request);
        } else if (request.getPath().startsWith("/ephemeris/")) {
            LOG.info("Got AGPS request for {}", request.getPath());
            response = this.agpsHandler.handleAgpsRequest(request);
        } else if (request.getPath().startsWith("/device-gateway/usercontact/")) {
            LOG.info("Got contacts request for {}", request.getPath());
            response = this.contactsHandler.handleRequest(request);
        } else {
            LOG.warn("Unhandled path {}", request.getPath());
            response = null;
        }
        if (response == null) {
            return GdiHttpService.HttpService.RawResponse.newBuilder().setStatus(GdiHttpService.HttpService.Status.UNKNOWN_STATUS).build();
        }
        LOG.debug("Http response status={}", Integer.valueOf(response.getStatus()));
        return createRawResponse(request, response);
    }

    private static GdiHttpService.HttpService.RawResponse createRawResponse(GarminHttpRequest request, GarminHttpResponse response) {
        byte[] responseBody;
        List<GdiHttpService.HttpService.Header> responseHeaders = new ArrayList<>();
        for (Map.Entry<String, String> h : response.getHeaders().entrySet()) {
            responseHeaders.add(GdiHttpService.HttpService.Header.newBuilder().setKey(h.getKey()).setValue(h.getValue()).build());
        }
        if (response.getStatus() == 200 && request.getRawRequest().hasUseDataXfer() && request.getRawRequest().getUseDataXfer()) {
            LOG.debug("Data will be returned using data_xfer");
            int id2 = DataTransferHandler.registerData(response.getBody());
            if (response.getOnDataSuccessfullySentListener() != null) {
                DataTransferHandler.addOnDataSuccessfullySentListener(id2, response.getOnDataSuccessfullySentListener());
            }
            return GdiHttpService.HttpService.RawResponse.newBuilder().setStatus(GdiHttpService.HttpService.Status.OK).setHttpStatus(response.getStatus()).addAllHeader(responseHeaders).setXferData(GdiHttpService.HttpService.DataTransferItem.newBuilder().setId(id2).setSize(response.getBody().length).build()).build();
        }
        if ("gzip".equals(request.getHeaders().get("accept-encoding"))) {
            LOG.debug("Compressing response");
            responseHeaders.add(GdiHttpService.HttpService.Header.newBuilder().setKey("Content-Encoding").setValue("gzip").build());
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            try {
                GZIPOutputStream gzos = new GZIPOutputStream(baos);
                try {
                    gzos.write(response.getBody());
                    gzos.finish();
                    gzos.flush();
                    responseBody = baos.toByteArray();
                    gzos.close();
                } finally {
                }
            } catch (Exception e) {
                LOG.error("Failed to compress response", (Throwable) e);
                return null;
            }
        } else {
            responseBody = response.getBody();
        }
        return GdiHttpService.HttpService.RawResponse.newBuilder().setStatus(response.getStatus() / 100 == 2 ? GdiHttpService.HttpService.Status.OK : GdiHttpService.HttpService.Status.UNKNOWN_STATUS).setHttpStatus(response.getStatus()).setBody(ByteString.copyFrom(responseBody)).addAllHeader(responseHeaders).build();
    }
}
