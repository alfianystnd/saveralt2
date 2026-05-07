package id.icapps.savera.service.devices.garmin.http;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.Callable;

/* loaded from: classes4.dex */
public class GarminHttpResponse {
    private Callable<Void> onDataSuccessfullySentListener;
    private int status = 200;
    private final Map<String, String> headers = new LinkedHashMap();
    private byte[] body = new byte[0];

    public int getStatus() {
        return this.status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public Map<String, String> getHeaders() {
        return this.headers;
    }

    public byte[] getBody() {
        return this.body;
    }

    public void setBody(byte[] body) {
        this.body = body;
    }

    public Callable<Void> getOnDataSuccessfullySentListener() {
        return this.onDataSuccessfullySentListener;
    }

    public void setOnDataSuccessfullySentListener(Callable<Void> onDataSuccessfullySentListener) {
        this.onDataSuccessfullySentListener = onDataSuccessfullySentListener;
    }
}
