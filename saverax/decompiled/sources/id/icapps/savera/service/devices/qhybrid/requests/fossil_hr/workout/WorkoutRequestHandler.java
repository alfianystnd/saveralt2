package id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.workout;

import android.content.Context;
import id.icapps.savera.GBApplication;
import id.icapps.savera.devices.miband.MiBandConst;
import id.icapps.savera.devices.qhybrid.QHybridConstants;
import id.icapps.savera.externalevents.opentracks.OpenTracksController;
import id.icapps.savera.model.ActivityKind;
import id.icapps.savera.util.C2505GB;
import org.json.JSONException;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import p010j$.util.Map;

/* loaded from: classes13.dex */
public class WorkoutRequestHandler {
    public static void addStateResponse(JSONObject workoutResponse, String type, String msg) throws JSONException {
        workoutResponse.put("workoutApp._.config.response", new JSONObject().put(C2505GB.DISPLAY_MESSAGE_MESSAGE, msg).put("type", type));
    }

    public static JSONObject handleRequest(Context context, int requestId, JSONObject workoutRequest) throws JSONException {
        Logger LOG = LoggerFactory.getLogger((Class<?>) WorkoutRequestHandler.class);
        JSONObject workoutResponse = new JSONObject();
        if (workoutRequest.optString("state").equals("started") && workoutRequest.optString(C2505GB.NOTIFICATION_CHANNEL_ID_GPS).equals("on")) {
            int activityType = workoutRequest.optInt("activity", -1);
            ActivityKind activityKind = (ActivityKind) Map.EL.getOrDefault(QHybridConstants.WORKOUT_TYPES_TO_ACTIVITY_KIND, Integer.valueOf(activityType), ActivityKind.UNKNOWN);
            LOG.info("Workout started, activity type is {}/{}", Integer.valueOf(activityType), activityKind);
            addStateResponse(workoutResponse, "success", "");
            OpenTracksController.startRecording(context, activityKind);
        } else if (!workoutRequest.optString("type").equals("req_distance")) {
            if (workoutRequest.optString("state").equals("paused")) {
                LOG.info("Workout paused");
                addStateResponse(workoutResponse, "success", "");
            } else if (workoutRequest.optString("state").equals("resumed")) {
                LOG.info("Workout resumed");
                addStateResponse(workoutResponse, "success", "");
            } else if (workoutRequest.optString("state").equals("end")) {
                LOG.info("Workout stopped");
                addStateResponse(workoutResponse, "success", "");
                OpenTracksController.stopRecording(context);
            } else if (workoutRequest.optString("type").equals("req_route")) {
                LOG.info("Workout route image requested, returning error");
                addStateResponse(workoutResponse, "error", "");
            } else {
                LOG.info("Request not recognized: " + workoutRequest);
            }
        } else {
            long timeSecs = Math.round(((float) GBApplication.app().getOpenTracksObserver().getTimeMillisChange()) / 1000.0f);
            float distanceCM = GBApplication.app().getOpenTracksObserver().getDistanceMeterChange() * 100.0f;
            LOG.info("Workout distance requested, returning {} cm, {} sec", Float.valueOf(distanceCM), Long.valueOf(timeSecs));
            workoutResponse.put("workoutApp._.config.gps", new JSONObject().put(MiBandConst.PREF_MI2_DISPLAY_ITEM_DISTANCE, distanceCM).put("duration", timeSecs));
        }
        return workoutResponse;
    }
}
