package id.icapps.savera.service.devices.huami.amazfitcor;

import android.content.Context;
import android.net.Uri;
import id.icapps.savera.C1661R;
import id.icapps.savera.devices.huami.HuamiFWHelper;
import id.icapps.savera.devices.huami.amazfitcor.AmazfitCorFWHelper;
import id.icapps.savera.devices.qhybrid.PackageConfigHelper;
import id.icapps.savera.model.DeviceService;
import id.icapps.savera.model.MusicStateSpec;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.devices.huami.amazfitbip.AmazfitBipSupport;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

/* loaded from: classes8.dex */
public class AmazfitCorSupport extends AmazfitBipSupport {
    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.service.devices.huami.amazfitbip.AmazfitBipSupport, id.icapps.savera.service.devices.huami.HuamiSupport
    public AmazfitCorSupport setDisplayItems(TransactionBuilder builder) {
        Map<String, Integer> keyPosMap = new LinkedHashMap<>();
        keyPosMap.put("status", 1);
        keyPosMap.put(PackageConfigHelper.DB_TABLE, 2);
        keyPosMap.put("activity", 3);
        keyPosMap.put(DeviceService.EXTRA_WEATHER, 4);
        keyPosMap.put("alarm", 5);
        keyPosMap.put("timer", 6);
        keyPosMap.put("settings", 7);
        keyPosMap.put("alipay", 8);
        keyPosMap.put("music", 9);
        setDisplayItemsOld(builder, false, C1661R.array.pref_cor_display_items_default, keyPosMap);
        return this;
    }

    @Override // id.icapps.savera.service.devices.huami.HuamiSupport, id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetMusicState(MusicStateSpec stateSpec) {
        if (this.mediaManager.onSetMusicState(stateSpec)) {
            sendMusicStateToDevice(null, this.mediaManager.getBufferMusicStateSpec());
        }
    }

    @Override // id.icapps.savera.service.devices.huami.amazfitbip.AmazfitBipSupport, id.icapps.savera.service.devices.huami.HuamiSupport
    public HuamiFWHelper createFWHelper(Uri uri, Context context) throws IOException {
        return new AmazfitCorFWHelper(uri, context);
    }
}
