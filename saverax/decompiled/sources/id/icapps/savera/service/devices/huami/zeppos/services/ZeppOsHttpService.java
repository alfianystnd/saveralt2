package id.icapps.savera.service.devices.huami.zeppos.services;

import id.icapps.savera.service.devices.huami.zeppos.AbstractZeppOsService;
import id.icapps.savera.service.devices.huami.zeppos.ZeppOsSupport;
import id.icapps.savera.service.devices.huami.zeppos.ZeppOsWeather;
import id.icapps.savera.util.HttpUtils;
import id.icapps.savera.util.StringUtils;
import java.net.MalformedURLException;
import java.net.URL;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes9.dex */
public class ZeppOsHttpService extends AbstractZeppOsService {
    public static final byte CMD_REQUEST = 1;
    public static final byte CMD_RESPONSE = 2;
    private static final short ENDPOINT = 1;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) ZeppOsHttpService.class);
    public static final byte RESPONSE_NO_INTERNET = 2;
    public static final byte RESPONSE_SUCCESS = 1;

    public ZeppOsHttpService(ZeppOsSupport support) {
        super(support, true);
    }

    @Override // id.icapps.savera.service.devices.huami.zeppos.AbstractZeppOsService
    public short getEndpoint() {
        return (short) 1;
    }

    @Override // id.icapps.savera.service.devices.huami.zeppos.AbstractZeppOsService
    public void handlePayload(byte[] payload) {
        switch (payload[0]) {
            case 1:
                int pos = 1 + 1;
                byte requestId = payload[1];
                String method = StringUtils.untilNullTerminator(payload, pos);
                if (method == null) {
                    LOG.error("Failed to decode method from payload");
                    return;
                }
                String url = StringUtils.untilNullTerminator(payload, pos + method.length() + 1);
                if (url == null) {
                    LOG.error("Failed to decode method from payload");
                    return;
                } else {
                    LOG.info("Got HTTP {} request: {}", method, url);
                    handleUrlRequest(requestId, method, url);
                    return;
                }
            default:
                LOG.warn("Unexpected HTTP payload byte {}", String.format("0x%02x", Byte.valueOf(payload[0])));
                return;
        }
    }

    private void handleUrlRequest(byte requestId, String method, String urlString) {
        if (!"GET".equals(method)) {
            LOG.error("Unable to handle HTTP method {}", method);
            replyHttpNoInternet(requestId);
            return;
        }
        try {
            URL url = new URL(urlString);
            String path = url.getPath();
            Map<String, String> query = HttpUtils.urlQueryParameters(url);
            if (path.startsWith("/weather/")) {
                ZeppOsWeather.Response response = ZeppOsWeather.handleHttpRequest(path, query);
                replyHttpSuccess(requestId, response.getHttpStatusCode(), response.toJson());
            } else {
                LOG.error("Unhandled URL {}", url);
                replyHttpNoInternet(requestId);
            }
        } catch (MalformedURLException e) {
            LOG.error("Failed to parse url", (Throwable) e);
            replyHttpNoInternet(requestId);
        }
    }

    private void replyHttpNoInternet(byte requestId) {
        LOG.info("Replying with no internet to http request {}", Byte.valueOf(requestId));
        byte[] cmd = {2, requestId, 2, 0, 0, 0, 0};
        write("http reply no internet", cmd);
    }

    private void replyHttpSuccess(byte requestId, int status, String content) {
        LOG.debug("Replying with http {} request {} with {}", Integer.valueOf(status), Byte.valueOf(requestId), content);
        byte[] contentBytes = content.getBytes(StandardCharsets.UTF_8);
        ByteBuffer buf = ByteBuffer.allocate(contentBytes.length + 8);
        buf.order(ByteOrder.LITTLE_ENDIAN);
        buf.put((byte) 2);
        buf.put(requestId);
        buf.put((byte) 1);
        buf.put((byte) status);
        buf.putInt(contentBytes.length);
        buf.put(contentBytes);
        write("http reply success", buf.array());
    }
}
