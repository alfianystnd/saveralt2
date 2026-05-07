package id.icapps.savera.service.devices.huawei.requests;

import android.location.Location;
import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.packets.GpsAndTime;
import id.icapps.savera.service.devices.huawei.HuaweiSupportProvider;
import id.icapps.savera.service.devices.huawei.requests.Request;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes10.dex */
public class SendGpsDataRequest extends Request {
    GpsAndTime.GpsParameters.Response gpsParametersResponse;
    Location lastLocation;
    Location location;

    public SendGpsDataRequest(HuaweiSupportProvider support, Location location, Location lastLocation, GpsAndTime.GpsParameters.Response gpsParametersResponse) {
        super(support);
        this.serviceId = (byte) 24;
        this.commandId = (byte) 3;
        this.location = location;
        this.lastLocation = lastLocation;
        this.gpsParametersResponse = gpsParametersResponse;
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected List<byte[]> createRequest() throws Request.RequestCreationException {
        ArrayList<GpsAndTime.GpsData.Request.GpsDataContainer> gpsList = new ArrayList<>();
        GpsAndTime.GpsData.Request.GpsDataContainer gpsData = new GpsAndTime.GpsData.Request.GpsDataContainer();
        long timeOffset = 1000;
        float distance = 0.0f;
        if (this.lastLocation != null) {
            timeOffset = this.location.getTime() - this.lastLocation.getTime();
            distance = this.location.distanceTo(this.lastLocation);
        }
        if (this.gpsParametersResponse.supportsSpeed && this.location.hasSpeed()) {
            gpsData.hasSpeed = true;
            gpsData.speed = (short) this.location.getSpeed();
        }
        if (this.gpsParametersResponse.supportsAltitude && this.location.hasAltitude()) {
            gpsData.hasAltitude = true;
            gpsData.altitude = (short) this.location.getAltitude();
        }
        if (this.gpsParametersResponse.supportsLatLon) {
            gpsData.hasLatLon = true;
            gpsData.lat = this.location.getLatitude();
            gpsData.lon = this.location.getLongitude();
        }
        if (this.gpsParametersResponse.supportsDirection && this.location.hasBearing()) {
            gpsData.hasBearing = true;
            gpsData.bearing = this.location.getBearing();
        }
        if (this.gpsParametersResponse.supportsPrecision && this.location.hasAccuracy()) {
            gpsData.hasAccuracy = true;
            gpsData.accuracy = this.location.getAccuracy();
        }
        if (this.gpsParametersResponse.supportsDistance) {
            gpsData.hasDistance = true;
            gpsData.distance = (int) distance;
        }
        long currentTime = System.currentTimeMillis();
        gpsData.hasStartTime = true;
        gpsData.startTime = (int) ((currentTime - timeOffset) / 1000);
        gpsData.hasEndTime = true;
        gpsData.endTime = (int) (currentTime / 1000);
        gpsList.add(gpsData);
        try {
            return new GpsAndTime.GpsData.Request(this.paramsProvider, gpsList).serialize();
        } catch (HuaweiPacket.CryptoException e) {
            throw new Request.RequestCreationException(e);
        }
    }
}
