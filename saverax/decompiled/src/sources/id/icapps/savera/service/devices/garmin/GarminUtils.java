package id.icapps.savera.service.devices.garmin;

import android.location.Location;
import android.os.Build;
import id.icapps.savera.proto.garmin.GdiCore;

/* loaded from: classes13.dex */
public final class GarminUtils {
    private GarminUtils() {
    }

    public static GdiCore.CoreService.LocationData toLocationData(Location location, GdiCore.CoreService.DataType dataType) {
        GdiCore.CoreService.LatLon positionForWatch = GdiCore.CoreService.LatLon.newBuilder().setLat((int) ((location.getLatitude() * 2.147483648E9d) / 180.0d)).setLon((int) ((location.getLongitude() * 2.147483648E9d) / 180.0d)).build();
        float vAccuracy = 0.0f;
        if (Build.VERSION.SDK_INT >= 26) {
            vAccuracy = location.getVerticalAccuracyMeters();
        }
        return GdiCore.CoreService.LocationData.newBuilder().setPosition(positionForWatch).setAltitude((float) location.getAltitude()).setTimestamp(GarminTimeUtils.javaMillisToGarminTimestamp(location.getTime())).setHAccuracy(location.getAccuracy()).setVAccuracy(vAccuracy).setPositionType(dataType).setBearing(location.getBearing()).setSpeed(location.getSpeed()).build();
    }
}
