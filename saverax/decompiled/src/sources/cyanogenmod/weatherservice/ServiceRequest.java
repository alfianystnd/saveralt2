package cyanogenmod.weatherservice;

import android.os.RemoteException;
import cyanogenmod.weather.RequestInfo;

/* loaded from: classes19.dex */
public final class ServiceRequest {
    private final IWeatherProviderServiceClient mClient;
    private final RequestInfo mInfo;
    private Status mStatus = Status.IN_PROGRESS;

    /* loaded from: classes19.dex */
    private enum Status {
        IN_PROGRESS,
        COMPLETED,
        CANCELLED,
        FAILED,
        REJECTED
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public ServiceRequest(RequestInfo info, IWeatherProviderServiceClient client) {
        this.mInfo = info;
        this.mClient = client;
    }

    public RequestInfo getRequestInfo() {
        return this.mInfo;
    }

    public void complete(ServiceRequestResult result) {
        synchronized (this) {
            if (this.mStatus.equals(Status.IN_PROGRESS)) {
                try {
                    int requestType = this.mInfo.getRequestType();
                    switch (requestType) {
                        case 1:
                        case 2:
                            if (result.getWeatherInfo() != null) {
                                this.mClient.setServiceRequestState(this.mInfo, result, 1);
                                break;
                            } else {
                                throw new IllegalStateException("The service request result doesn't contain a valid WeatherInfo object");
                            }
                        case 3:
                            if (result.getLocationLookupList() != null && result.getLocationLookupList().size() > 0) {
                                this.mClient.setServiceRequestState(this.mInfo, result, 1);
                                break;
                            }
                            this.mClient.setServiceRequestState(this.mInfo, null, -4);
                            break;
                    }
                } catch (RemoteException e) {
                }
                this.mStatus = Status.COMPLETED;
            }
        }
    }

    public void fail() {
        synchronized (this) {
            if (this.mStatus.equals(Status.IN_PROGRESS)) {
                try {
                    int requestType = this.mInfo.getRequestType();
                    switch (requestType) {
                        case 1:
                        case 2:
                            this.mClient.setServiceRequestState(this.mInfo, null, -1);
                            break;
                        case 3:
                            this.mClient.setServiceRequestState(this.mInfo, null, -1);
                            break;
                    }
                } catch (RemoteException e) {
                }
                this.mStatus = Status.FAILED;
            }
        }
    }

    /* JADX WARN: Failed to find 'out' block for switch in B:5:0x000b. Please report as an issue. */
    public void reject(int status) {
        synchronized (this) {
            if (this.mStatus.equals(Status.IN_PROGRESS)) {
                switch (status) {
                    case -3:
                    case -2:
                        try {
                            this.mClient.setServiceRequestState(this.mInfo, null, status);
                        } catch (RemoteException e) {
                            e.printStackTrace();
                        }
                        this.mStatus = Status.REJECTED;
                        break;
                    default:
                        throw new IllegalArgumentException("Can't reject with status " + status);
                }
            }
        }
    }

    public void cancel() {
        synchronized (this) {
            this.mStatus = Status.CANCELLED;
        }
    }
}
