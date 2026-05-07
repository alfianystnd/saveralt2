package id.icapps.savera.service.devices.pebble;

import android.util.Pair;
import id.icapps.savera.deviceevents.GBDeviceEvent;
import id.icapps.savera.deviceevents.GBDeviceEventFindPhone;
import id.icapps.savera.deviceevents.GBDeviceEventSendBytes;
import id.icapps.savera.model.WeatherSpec;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes8.dex */
public class AppMessageHandlerGBPebble extends AppMessageHandler {
    private static final int KEY_FIND_PHONE_START = 1;
    private static final int KEY_FIND_PHONE_STOP = 2;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) AppMessageHandlerMisfit.class);

    @Override // id.icapps.savera.service.devices.pebble.AppMessageHandler
    public /* bridge */ /* synthetic */ byte[] encodeUpdateWeather(WeatherSpec weatherSpec) {
        return super.encodeUpdateWeather(weatherSpec);
    }

    @Override // id.icapps.savera.service.devices.pebble.AppMessageHandler
    public /* bridge */ /* synthetic */ UUID getUUID() {
        return super.getUUID();
    }

    @Override // id.icapps.savera.service.devices.pebble.AppMessageHandler
    public /* bridge */ /* synthetic */ boolean isEnabled() {
        return super.isEnabled();
    }

    @Override // id.icapps.savera.service.devices.pebble.AppMessageHandler
    public /* bridge */ /* synthetic */ GBDeviceEvent[] onAppStart() {
        return super.onAppStart();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public AppMessageHandlerGBPebble(UUID uuid, PebbleProtocol pebbleProtocol) {
        super(uuid, pebbleProtocol);
    }

    @Override // id.icapps.savera.service.devices.pebble.AppMessageHandler
    public GBDeviceEvent[] handleMessage(ArrayList<Pair<Integer, Object>> pairs) {
        GBDeviceEventFindPhone gbDeviceEventFindPhone = null;
        Iterator<Pair<Integer, Object>> it = pairs.iterator();
        while (it.hasNext()) {
            Pair<Integer, Object> pair = it.next();
            switch (((Integer) pair.first).intValue()) {
                case 1:
                    LOG.info("find phone start");
                    gbDeviceEventFindPhone = new GBDeviceEventFindPhone();
                    gbDeviceEventFindPhone.event = GBDeviceEventFindPhone.Event.START;
                    break;
                case 2:
                    LOG.info("find phone stop");
                    gbDeviceEventFindPhone = new GBDeviceEventFindPhone();
                    gbDeviceEventFindPhone.event = GBDeviceEventFindPhone.Event.STOP;
                    break;
                default:
                    LOG.info("unhandled key: " + pair.first);
                    break;
            }
        }
        GBDeviceEventSendBytes sendBytesAck = new GBDeviceEventSendBytes();
        sendBytesAck.encodedBytes = this.mPebbleProtocol.encodeApplicationMessageAck(this.mUUID, this.mPebbleProtocol.last_id);
        return new GBDeviceEvent[]{sendBytesAck, gbDeviceEventFindPhone};
    }
}
