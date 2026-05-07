package id.icapps.savera.service.devices.withingssteelhr.communication.conversation;

import android.content.SharedPreferences;
import android.text.TextUtils;
import id.icapps.savera.GBApplication;
import id.icapps.savera.devices.huami.HuamiConst;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.service.devices.withingssteelhr.WithingsSteelHRDeviceSupport;
import id.icapps.savera.service.devices.withingssteelhr.activity.WithingsActivityType;
import id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.WithingsStructure;
import id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.WorkoutScreenList;
import id.icapps.savera.service.devices.withingssteelhr.communication.message.Message;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/* loaded from: classes12.dex */
public class WorkoutScreenListHandler extends AbstractResponseHandler {
    public WorkoutScreenListHandler(WithingsSteelHRDeviceSupport support) {
        super(support);
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.conversation.ResponseHandler
    public void handleResponse(Message response) {
        List<WithingsStructure> data = response.getDataStructures();
        if (data != null && !data.isEmpty()) {
            WorkoutScreenList screenList = (WorkoutScreenList) data.get(0);
            saveScreenList(screenList);
        }
    }

    private void saveScreenList(WorkoutScreenList screenList) {
        int[] workoutIds = screenList.getWorkoutIds();
        List<String> prefValues = new ArrayList<>();
        for (int currentId : workoutIds) {
            if (currentId > 0) {
                WithingsActivityType type = WithingsActivityType.fromCode(currentId);
                prefValues.add(type.name().toLowerCase(Locale.ROOT));
            }
        }
        String workoutActivityTypes = TextUtils.join(",", prefValues);
        GBDevice device = this.support.getDevice();
        SharedPreferences prefs = GBApplication.getDeviceSpecificSharedPrefs(device.getAddress());
        prefs.edit().putString(HuamiConst.PREF_WORKOUT_ACTIVITY_TYPES_SORTABLE, workoutActivityTypes).apply();
    }
}
