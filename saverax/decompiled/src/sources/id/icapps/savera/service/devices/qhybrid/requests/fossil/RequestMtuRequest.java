package id.icapps.savera.service.devices.qhybrid.requests.fossil;

/* loaded from: classes5.dex */
public class RequestMtuRequest extends FossilRequest {
    private boolean finished = false;
    private int mtu;

    public RequestMtuRequest(int mtu) {
        this.mtu = mtu;
    }

    public int getMtu() {
        return this.mtu;
    }

    @Override // id.icapps.savera.service.devices.qhybrid.requests.fossil.FossilRequest
    public boolean isFinished() {
        return this.finished;
    }

    public void setFinished(boolean finished) {
        this.finished = finished;
    }

    @Override // id.icapps.savera.service.devices.qhybrid.requests.Request
    public byte[] getStartSequence() {
        return new byte[0];
    }
}
