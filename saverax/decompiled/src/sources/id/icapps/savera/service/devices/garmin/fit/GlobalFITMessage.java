package id.icapps.savera.service.devices.garmin.fit;

import ch.qos.logback.core.net.SyslogConstants;
import cyanogenmod.providers.DataUsageContract;
import de.cketti.library.changelog.ChangeLog;
import id.icapps.savera.activities.CameraActivity;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.devices.huawei.HuaweiConstants;
import id.icapps.savera.devices.lefun.commands.NotificationCommand;
import id.icapps.savera.devices.miband.MiBandConst;
import id.icapps.savera.devices.pebble.PebbleIconID;
import id.icapps.savera.externalevents.opentracks.Track;
import id.icapps.savera.model.ActivitySummaryEntries;
import id.icapps.savera.service.btle.profiles.deviceinfo.DeviceInfoProfile;
import id.icapps.savera.service.devices.garmin.fit.FieldDefinitionFactory;
import id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseType;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/* loaded from: classes7.dex */
public class GlobalFITMessage {
    private final List<FieldDefinitionPrimitive> fieldDefinitionPrimitives;
    private final String name;
    private final int number;
    public static GlobalFITMessage FILE_ID = new GlobalFITMessage(0, "FILE_ID", Arrays.asList(new FieldDefinitionPrimitive(0, BaseType.ENUM, "type", FieldDefinitionFactory.FIELD.FILE_TYPE), new FieldDefinitionPrimitive(1, BaseType.UINT16, "manufacturer"), new FieldDefinitionPrimitive(2, BaseType.UINT16, "product"), new FieldDefinitionPrimitive(3, BaseType.UINT32Z, "serial_number"), new FieldDefinitionPrimitive(4, BaseType.UINT32, "time_created", FieldDefinitionFactory.FIELD.TIMESTAMP), new FieldDefinitionPrimitive(5, BaseType.UINT16, "number"), new FieldDefinitionPrimitive(6, BaseType.UINT16, "manufacturer_partner"), new FieldDefinitionPrimitive(8, BaseType.STRING, 20, "product_name")));
    public static GlobalFITMessage DEVICE_SETTINGS = new GlobalFITMessage(2, "DEVICE_SETTINGS", Arrays.asList(new FieldDefinitionPrimitive(0, BaseType.UINT8, "active_time_zone"), new FieldDefinitionPrimitive(1, BaseType.UINT32, "utc_offset"), new FieldDefinitionPrimitive(2, BaseType.UINT32, "time_offset"), new FieldDefinitionPrimitive(4, BaseType.ENUM, "time_mode"), new FieldDefinitionPrimitive(5, BaseType.SINT8, "time_zone_offset"), new FieldDefinitionPrimitive(12, BaseType.ENUM, "backlight_mode"), new FieldDefinitionPrimitive(36, BaseType.ENUM, "activity_tracker_enabled"), new FieldDefinitionPrimitive(46, BaseType.ENUM, "move_alert_enabled"), new FieldDefinitionPrimitive(47, BaseType.ENUM, "date_mode"), new FieldDefinitionPrimitive(55, BaseType.ENUM, "display_orientation"), new FieldDefinitionPrimitive(56, BaseType.ENUM, "mounting_side"), new FieldDefinitionPrimitive(57, BaseType.UINT16, "default_page"), new FieldDefinitionPrimitive(58, BaseType.UINT16, "autosync_min_steps"), new FieldDefinitionPrimitive(59, BaseType.UINT16, "autosync_min_time"), new FieldDefinitionPrimitive(86, BaseType.ENUM, "ble_auto_upload_enabled"), new FieldDefinitionPrimitive(90, BaseType.UINT32, "auto_activity_detect")));
    public static GlobalFITMessage USER_PROFILE = new GlobalFITMessage(3, "USER_PROFILE", Arrays.asList(new FieldDefinitionPrimitive(0, BaseType.STRING, 8, "friendly_name"), new FieldDefinitionPrimitive(1, BaseType.ENUM, "gender"), new FieldDefinitionPrimitive(2, BaseType.UINT8, "age"), new FieldDefinitionPrimitive(3, BaseType.UINT8, "height"), new FieldDefinitionPrimitive(4, BaseType.UINT16, "weight", 10, 0), new FieldDefinitionPrimitive(5, BaseType.ENUM, DeviceSettingsPreferenceConst.PREF_LANGUAGE, FieldDefinitionFactory.FIELD.LANGUAGE), new FieldDefinitionPrimitive(6, BaseType.ENUM, "elev_setting", FieldDefinitionFactory.FIELD.MEASUREMENT_SYSTEM), new FieldDefinitionPrimitive(7, BaseType.ENUM, "weight_setting", FieldDefinitionFactory.FIELD.MEASUREMENT_SYSTEM), new FieldDefinitionPrimitive(8, BaseType.UINT8, "resting_heart_rate"), new FieldDefinitionPrimitive(10, BaseType.UINT8, "default_max_biking_heart_rate"), new FieldDefinitionPrimitive(11, BaseType.UINT8, "default_max_heart_rate"), new FieldDefinitionPrimitive(12, BaseType.ENUM, "hr_setting"), new FieldDefinitionPrimitive(13, BaseType.ENUM, "speed_setting", FieldDefinitionFactory.FIELD.MEASUREMENT_SYSTEM), new FieldDefinitionPrimitive(14, BaseType.ENUM, "dist_setting", FieldDefinitionFactory.FIELD.MEASUREMENT_SYSTEM), new FieldDefinitionPrimitive(16, BaseType.ENUM, "power_setting"), new FieldDefinitionPrimitive(17, BaseType.ENUM, "activity_class"), new FieldDefinitionPrimitive(18, BaseType.ENUM, "position_setting"), new FieldDefinitionPrimitive(21, BaseType.ENUM, "temperature_setting", FieldDefinitionFactory.FIELD.MEASUREMENT_SYSTEM), new FieldDefinitionPrimitive(28, BaseType.UINT32, "wake_time"), new FieldDefinitionPrimitive(29, BaseType.UINT32, "sleep_time"), new FieldDefinitionPrimitive(30, BaseType.ENUM, "height_setting", FieldDefinitionFactory.FIELD.MEASUREMENT_SYSTEM), new FieldDefinitionPrimitive(31, BaseType.UINT16, "user_running_step_length"), new FieldDefinitionPrimitive(32, BaseType.UINT16, "user_walking_step_length")));
    public static GlobalFITMessage ZONES_TARGET = new GlobalFITMessage(7, "ZONES_TARGET", Arrays.asList(new FieldDefinitionPrimitive(3, BaseType.UINT16, "functional_threshold_power"), new FieldDefinitionPrimitive(1, BaseType.UINT8, "max_heart_rate"), new FieldDefinitionPrimitive(2, BaseType.UINT8, "threshold_heart_rate"), new FieldDefinitionPrimitive(5, BaseType.ENUM, "hr_calc_type"), new FieldDefinitionPrimitive(7, BaseType.ENUM, "pwr_calc_type")));
    public static GlobalFITMessage SPORT = new GlobalFITMessage(12, "SPORT", Arrays.asList(new FieldDefinitionPrimitive(0, BaseType.ENUM, "sport"), new FieldDefinitionPrimitive(1, BaseType.ENUM, "sub_sport"), new FieldDefinitionPrimitive(3, BaseType.STRING, 24, "name")));
    public static GlobalFITMessage GOALS = new GlobalFITMessage(15, "GOALS", Arrays.asList(new FieldDefinitionPrimitive(4, BaseType.ENUM, "type", FieldDefinitionFactory.FIELD.GOAL_TYPE), new FieldDefinitionPrimitive(7, BaseType.UINT32, "target_value"), new FieldDefinitionPrimitive(11, BaseType.ENUM, "source", FieldDefinitionFactory.FIELD.GOAL_SOURCE)));
    public static GlobalFITMessage SESSION = new GlobalFITMessage(18, "SESSION", Arrays.asList(new FieldDefinitionPrimitive(0, BaseType.ENUM, "event"), new FieldDefinitionPrimitive(1, BaseType.ENUM, "event_type"), new FieldDefinitionPrimitive(2, BaseType.UINT32, "start_time"), new FieldDefinitionPrimitive(3, BaseType.SINT32, "start_latitude", FieldDefinitionFactory.FIELD.COORDINATE), new FieldDefinitionPrimitive(4, BaseType.SINT32, "start_longitude", FieldDefinitionFactory.FIELD.COORDINATE), new FieldDefinitionPrimitive(5, BaseType.ENUM, "sport"), new FieldDefinitionPrimitive(6, BaseType.ENUM, "sub_sport"), new FieldDefinitionPrimitive(7, BaseType.UINT32, "total_elapsed_time"), new FieldDefinitionPrimitive(8, BaseType.UINT32, "total_timer_time"), new FieldDefinitionPrimitive(9, BaseType.UINT32, "total_distance"), new FieldDefinitionPrimitive(10, BaseType.UINT32, "total_steps"), new FieldDefinitionPrimitive(11, BaseType.UINT16, "total_calories"), new FieldDefinitionPrimitive(16, BaseType.UINT8, "average_heart_rate"), new FieldDefinitionPrimitive(17, BaseType.UINT8, "max_heart_rate"), new FieldDefinitionPrimitive(18, BaseType.UINT8, "average_cadence"), new FieldDefinitionPrimitive(19, BaseType.UINT8, "max_cadence"), new FieldDefinitionPrimitive(22, BaseType.UINT16, "total_ascent"), new FieldDefinitionPrimitive(23, BaseType.UINT16, "total_descent"), new FieldDefinitionPrimitive(25, BaseType.UINT16, "first_lap_index"), new FieldDefinitionPrimitive(26, BaseType.UINT16, "num_laps"), new FieldDefinitionPrimitive(29, BaseType.SINT32, "nec_latitude", FieldDefinitionFactory.FIELD.COORDINATE), new FieldDefinitionPrimitive(30, BaseType.SINT32, "nec_longitude", FieldDefinitionFactory.FIELD.COORDINATE), new FieldDefinitionPrimitive(31, BaseType.SINT32, "swc_latitude", FieldDefinitionFactory.FIELD.COORDINATE), new FieldDefinitionPrimitive(32, BaseType.SINT32, "swc_longitude", FieldDefinitionFactory.FIELD.COORDINATE), new FieldDefinitionPrimitive(38, BaseType.SINT32, "end_latitude", FieldDefinitionFactory.FIELD.COORDINATE), new FieldDefinitionPrimitive(39, BaseType.SINT32, "end_longitude", FieldDefinitionFactory.FIELD.COORDINATE), new FieldDefinitionPrimitive(PebbleIconID.NOTIFICATION_FACETIME, BaseType.STRING, 64, "sport_profile_name"), new FieldDefinitionPrimitive(124, BaseType.UINT32, "enhanced_avg_speed", 1000, 0), new FieldDefinitionPrimitive(HuaweiConstants.CryptoTags.initVector, BaseType.UINT32, "enhanced_max_speed", 1000, 0), new FieldDefinitionPrimitive(169, BaseType.UINT16, "enhanced_avg_respiration_rate", 100, 0), new FieldDefinitionPrimitive(170, BaseType.UINT16, "enhanced_max_respiration_rate", 100, 0), new FieldDefinitionPrimitive(178, BaseType.UINT16, "estimated_sweat_loss"), new FieldDefinitionPrimitive(180, BaseType.UINT16, "enhanced_min_respiration_rate", 100, 0), new FieldDefinitionPrimitive(194, BaseType.UINT8, "avg_spo2"), new FieldDefinitionPrimitive(195, BaseType.UINT8, "avg_stress"), new FieldDefinitionPrimitive(197, BaseType.UINT8, ActivitySummaryEntries.HRV_SDRR), new FieldDefinitionPrimitive(198, BaseType.UINT8, ActivitySummaryEntries.HRV_RMSSD), new FieldDefinitionPrimitive(253, BaseType.UINT32, "timestamp", FieldDefinitionFactory.FIELD.TIMESTAMP)));
    public static GlobalFITMessage LAP = new GlobalFITMessage(19, "LAP", Arrays.asList(new FieldDefinitionPrimitive(3, BaseType.SINT32, "start_lat", FieldDefinitionFactory.FIELD.COORDINATE), new FieldDefinitionPrimitive(4, BaseType.SINT32, "start_long", FieldDefinitionFactory.FIELD.COORDINATE), new FieldDefinitionPrimitive(5, BaseType.SINT32, "end_lat", FieldDefinitionFactory.FIELD.COORDINATE), new FieldDefinitionPrimitive(6, BaseType.SINT32, "end_long", FieldDefinitionFactory.FIELD.COORDINATE), new FieldDefinitionPrimitive(7, BaseType.UINT32, "total_elapsed_time", 1000, 0), new FieldDefinitionPrimitive(8, BaseType.UINT32, "total_timer_time", 1000, 0), new FieldDefinitionPrimitive(9, BaseType.UINT32, "total_distance", 100, 0), new FieldDefinitionPrimitive(21, BaseType.UINT16, "total_ascent"), new FieldDefinitionPrimitive(22, BaseType.UINT16, "total_descent"), new FieldDefinitionPrimitive(253, BaseType.UINT32, "timestamp", FieldDefinitionFactory.FIELD.TIMESTAMP)));
    public static GlobalFITMessage RECORD = new GlobalFITMessage(20, "RECORD", Arrays.asList(new FieldDefinitionPrimitive(0, BaseType.SINT32, "latitude", FieldDefinitionFactory.FIELD.COORDINATE), new FieldDefinitionPrimitive(1, BaseType.SINT32, "longitude", FieldDefinitionFactory.FIELD.COORDINATE), new FieldDefinitionPrimitive(2, BaseType.UINT16, "altitude", 5, 500), new FieldDefinitionPrimitive(3, BaseType.UINT8, MiBandConst.PREF_MI2_DISPLAY_ITEM_HEART_RATE), new FieldDefinitionPrimitive(4, BaseType.UINT8, "cadence"), new FieldDefinitionPrimitive(5, BaseType.UINT32, MiBandConst.PREF_MI2_DISPLAY_ITEM_DISTANCE, 100, 0), new FieldDefinitionPrimitive(6, BaseType.UINT16, "speed", 1000, 0), new FieldDefinitionPrimitive(7, BaseType.UINT16, "power"), new FieldDefinitionPrimitive(29, BaseType.UINT32, "accumulated_power"), new FieldDefinitionPrimitive(39, BaseType.UINT16, "oscillation", 10, 0), new FieldDefinitionPrimitive(42, BaseType.ENUM, "activity"), new FieldDefinitionPrimitive(53, BaseType.UINT8, "fractional_cadence", 128, 0), new FieldDefinitionPrimitive(73, BaseType.UINT32, "enhanced_speed", 1000, 0), new FieldDefinitionPrimitive(78, BaseType.UINT32, "enhanced_altitude", 5, 500), new FieldDefinitionPrimitive(83, BaseType.UINT16, "vertical_ratio", 100, 0), new FieldDefinitionPrimitive(85, BaseType.UINT16, "step_length", 10, 0), new FieldDefinitionPrimitive(SyslogConstants.LOG_LOCAL1, BaseType.UINT8, "wrist_heart_rate"), new FieldDefinitionPrimitive(143, BaseType.UINT8, "body_battery"), new FieldDefinitionPrimitive(253, BaseType.UINT32, "timestamp", FieldDefinitionFactory.FIELD.TIMESTAMP)));
    public static GlobalFITMessage EVENT = new GlobalFITMessage(21, CameraActivity.intentExtraEvent, Arrays.asList(new FieldDefinitionPrimitive(0, BaseType.ENUM, "event"), new FieldDefinitionPrimitive(1, BaseType.ENUM, "event_type"), new FieldDefinitionPrimitive(3, BaseType.UINT32, "data"), new FieldDefinitionPrimitive(4, BaseType.UINT8, "event_group"), new FieldDefinitionPrimitive(253, BaseType.UINT32, "timestamp", FieldDefinitionFactory.FIELD.TIMESTAMP)));
    public static GlobalFITMessage DEVICE_INFO = new GlobalFITMessage(23, DeviceInfoProfile.EXTRA_DEVICE_INFO, Arrays.asList(new FieldDefinitionPrimitive(2, BaseType.UINT16, "manufacturer"), new FieldDefinitionPrimitive(3, BaseType.UINT32Z, "serial_number"), new FieldDefinitionPrimitive(4, BaseType.UINT16, "product"), new FieldDefinitionPrimitive(5, BaseType.UINT16, "software_version"), new FieldDefinitionPrimitive(253, BaseType.UINT32, "timestamp", FieldDefinitionFactory.FIELD.TIMESTAMP)));
    public static GlobalFITMessage COURSE = new GlobalFITMessage(31, "COURSE", Arrays.asList(new FieldDefinitionPrimitive(4, BaseType.ENUM, "sport"), new FieldDefinitionPrimitive(5, BaseType.STRING, 16, "name")));
    public static GlobalFITMessage FILE_CREATOR = new GlobalFITMessage(49, "FILE_CREATOR", Arrays.asList(new FieldDefinitionPrimitive(0, BaseType.UINT16, "software_version"), new FieldDefinitionPrimitive(1, BaseType.UINT8, "hardware_version")));
    public static GlobalFITMessage MONITORING = new GlobalFITMessage(55, "MONITORING", Arrays.asList(new FieldDefinitionPrimitive(2, BaseType.UINT32, MiBandConst.PREF_MI2_DISPLAY_ITEM_DISTANCE), new FieldDefinitionPrimitive(3, BaseType.UINT32, "cycles"), new FieldDefinitionPrimitive(4, BaseType.UINT32, "active_time"), new FieldDefinitionPrimitive(5, BaseType.ENUM, "activity_type"), new FieldDefinitionPrimitive(19, BaseType.UINT16, "active_calories"), new FieldDefinitionPrimitive(29, BaseType.UINT16, "duration_min"), new FieldDefinitionPrimitive(24, BaseType.BASE_TYPE_BYTE, "current_activity_type_intensity"), new FieldDefinitionPrimitive(26, BaseType.UINT16, "timestamp_16"), new FieldDefinitionPrimitive(27, BaseType.UINT8, MiBandConst.PREF_MI2_DISPLAY_ITEM_HEART_RATE), new FieldDefinitionPrimitive(253, BaseType.UINT32, "timestamp", FieldDefinitionFactory.FIELD.TIMESTAMP)));
    public static GlobalFITMessage MONITORING_INFO = new GlobalFITMessage(103, "MONITORING_INFO", Arrays.asList(new FieldDefinitionPrimitive(0, BaseType.UINT32, "local_timestamp"), new FieldDefinitionPrimitive(1, BaseType.ENUM, "activity_type", FieldDefinitionFactory.FIELD.ARRAY), new FieldDefinitionPrimitive(3, BaseType.UINT16, "steps_to_distance", FieldDefinitionFactory.FIELD.ARRAY, 5000, 0), new FieldDefinitionPrimitive(4, BaseType.UINT16, "steps_to_calories", FieldDefinitionFactory.FIELD.ARRAY, 5000, 0), new FieldDefinitionPrimitive(5, BaseType.UINT16, "resting_metabolic_rate"), new FieldDefinitionPrimitive(253, BaseType.UINT32, "timestamp", FieldDefinitionFactory.FIELD.TIMESTAMP)));
    public static GlobalFITMessage CONNECTIVITY = new GlobalFITMessage(127, "CONNECTIVITY", Arrays.asList(new FieldDefinitionPrimitive(0, BaseType.ENUM, "bluetooth_enabled"), new FieldDefinitionPrimitive(3, BaseType.STRING, 20, "name"), new FieldDefinitionPrimitive(4, BaseType.ENUM, "live_tracking_enabled"), new FieldDefinitionPrimitive(5, BaseType.ENUM, "weather_conditions_enabled"), new FieldDefinitionPrimitive(6, BaseType.ENUM, "weather_alerts_enabled"), new FieldDefinitionPrimitive(7, BaseType.ENUM, "auto_activity_upload_enabled"), new FieldDefinitionPrimitive(8, BaseType.ENUM, "course_download_enabled"), new FieldDefinitionPrimitive(9, BaseType.ENUM, "workout_download_enabled"), new FieldDefinitionPrimitive(10, BaseType.ENUM, "gps_ephemeris_download_enabled")));
    public static GlobalFITMessage WEATHER = new GlobalFITMessage(128, "WEATHER", Arrays.asList(new FieldDefinitionPrimitive(0, BaseType.ENUM, "weather_report"), new FieldDefinitionPrimitive(1, BaseType.SINT8, "temperature", FieldDefinitionFactory.FIELD.TEMPERATURE), new FieldDefinitionPrimitive(2, BaseType.ENUM, "condition", FieldDefinitionFactory.FIELD.WEATHER_CONDITION), new FieldDefinitionPrimitive(3, BaseType.UINT16, "wind_direction"), new FieldDefinitionPrimitive(4, BaseType.UINT16, "wind_speed", 298, 0), new FieldDefinitionPrimitive(5, BaseType.UINT8, "precipitation_probability"), new FieldDefinitionPrimitive(6, BaseType.SINT8, "temperature_feels_like", FieldDefinitionFactory.FIELD.TEMPERATURE), new FieldDefinitionPrimitive(7, BaseType.UINT8, "relative_humidity"), new FieldDefinitionPrimitive(8, BaseType.STRING, 15, "location"), new FieldDefinitionPrimitive(9, BaseType.UINT32, "observed_at_time", FieldDefinitionFactory.FIELD.TIMESTAMP), new FieldDefinitionPrimitive(10, BaseType.SINT32, "observed_location_lat"), new FieldDefinitionPrimitive(11, BaseType.SINT32, "observed_location_long"), new FieldDefinitionPrimitive(12, BaseType.ENUM, "day_of_week", FieldDefinitionFactory.FIELD.DAY_OF_WEEK), new FieldDefinitionPrimitive(13, BaseType.SINT8, "high_temperature", FieldDefinitionFactory.FIELD.TEMPERATURE), new FieldDefinitionPrimitive(14, BaseType.SINT8, "low_temperature", FieldDefinitionFactory.FIELD.TEMPERATURE), new FieldDefinitionPrimitive(15, BaseType.SINT8, "dew_point", FieldDefinitionFactory.FIELD.TEMPERATURE), new FieldDefinitionPrimitive(16, BaseType.FLOAT32, "uv_index"), new FieldDefinitionPrimitive(17, BaseType.ENUM, "air_quality", FieldDefinitionFactory.FIELD.WEATHER_AQI), new FieldDefinitionPrimitive(253, BaseType.UINT32, "timestamp", FieldDefinitionFactory.FIELD.TIMESTAMP)));
    public static GlobalFITMessage PHYSIOLOGICAL_METRICS = new GlobalFITMessage(140, "PHYSIOLOGICAL_METRICS", Arrays.asList(new FieldDefinitionPrimitive(4, BaseType.UINT8, "aerobic_effect", 10, 0), new FieldDefinitionPrimitive(7, BaseType.SINT32, "met_max", 65536, 0), new FieldDefinitionPrimitive(9, BaseType.UINT16, "recovery_time", 1, 0), new FieldDefinitionPrimitive(14, BaseType.UINT16, "lactate_threshold_heart_rate", 1, 0), new FieldDefinitionPrimitive(20, BaseType.UINT8, "anaerobic_effect", 10, 0), new FieldDefinitionPrimitive(253, BaseType.UINT32, "timestamp", FieldDefinitionFactory.FIELD.TIMESTAMP)));
    public static GlobalFITMessage WATCHFACE_SETTINGS = new GlobalFITMessage(159, "WATCHFACE_SETTINGS", Arrays.asList(new FieldDefinitionPrimitive(0, BaseType.ENUM, "mode"), new FieldDefinitionPrimitive(1, BaseType.BASE_TYPE_BYTE, "layout")));
    public static GlobalFITMessage GPS_METADATA = new GlobalFITMessage(SyslogConstants.LOG_LOCAL4, "GPS_METADATA", Arrays.asList(new FieldDefinitionPrimitive(3, BaseType.UINT32, "enhanced_altitude"), new FieldDefinitionPrimitive(4, BaseType.UINT32, "enhanced_speed")));
    public static GlobalFITMessage TIMESTAMP_CORRELATION = new GlobalFITMessage(162, "TIMESTAMP_CORRELATION", Arrays.asList(new FieldDefinitionPrimitive(3, BaseType.UINT32, "local_timestamp"), new FieldDefinitionPrimitive(253, BaseType.UINT32, "timestamp", FieldDefinitionFactory.FIELD.TIMESTAMP)));
    public static GlobalFITMessage FIELD_DESCRIPTION = new GlobalFITMessage(206, "FIELD_DESCRIPTION", Arrays.asList(new FieldDefinitionPrimitive(0, BaseType.UINT8, "developer_data_index"), new FieldDefinitionPrimitive(1, BaseType.UINT8, "field_definition_number"), new FieldDefinitionPrimitive(2, BaseType.UINT8, "fit_base_type_id"), new FieldDefinitionPrimitive(3, BaseType.STRING, 64, "field_name"), new FieldDefinitionPrimitive(8, BaseType.STRING, 16, "units")));
    public static GlobalFITMessage DEVELOPER_DATA = new GlobalFITMessage(207, "DEVELOPER_DATA", Arrays.asList(new FieldDefinitionPrimitive(1, BaseType.BASE_TYPE_BYTE, 16, "application_id"), new FieldDefinitionPrimitive(3, BaseType.UINT8, "developer_data_index")));
    public static GlobalFITMessage MONITORING_HR_DATA = new GlobalFITMessage(211, "MONITORING_HR_DATA", Arrays.asList(new FieldDefinitionPrimitive(0, BaseType.UINT8, "resting_heart_rate"), new FieldDefinitionPrimitive(1, BaseType.UINT8, "current_day_resting_heart_rate"), new FieldDefinitionPrimitive(253, BaseType.UINT32, "timestamp", FieldDefinitionFactory.FIELD.TIMESTAMP)));
    public static GlobalFITMessage TIME_IN_ZONE = new GlobalFITMessage(216, "TIME_IN_ZONE", Arrays.asList(new FieldDefinitionPrimitive(0, BaseType.UINT16, "reference_message"), new FieldDefinitionPrimitive(1, BaseType.UINT16, "reference_index"), new FieldDefinitionPrimitive(2, BaseType.UINT32, "time_in_zone", FieldDefinitionFactory.FIELD.HR_TIME_IN_ZONE), new FieldDefinitionPrimitive(6, BaseType.UINT8, "hr_zone_high_boundary", FieldDefinitionFactory.FIELD.HR_ZONE_HIGH_BOUNDARY), new FieldDefinitionPrimitive(10, BaseType.ENUM, "hr_calc_type"), new FieldDefinitionPrimitive(11, BaseType.UINT8, "max_heart_rate"), new FieldDefinitionPrimitive(12, BaseType.UINT8, "resting_heart_rate"), new FieldDefinitionPrimitive(13, BaseType.UINT8, "threshold_heart_rate"), new FieldDefinitionPrimitive(253, BaseType.UINT32, "timestamp", FieldDefinitionFactory.FIELD.TIMESTAMP)));
    public static GlobalFITMessage ALARM_SETTINGS = new GlobalFITMessage(222, "ALARM_SETTINGS", Arrays.asList(new FieldDefinitionPrimitive(0, BaseType.UINT16, "time", FieldDefinitionFactory.FIELD.ALARM)));
    public static GlobalFITMessage SET = new GlobalFITMessage(225, "SET", Arrays.asList(new FieldDefinitionPrimitive(0, BaseType.UINT32, "duration", 1000, 0), new FieldDefinitionPrimitive(3, BaseType.UINT16, "repetitions"), new FieldDefinitionPrimitive(4, BaseType.UINT16, "weight", 16, 0), new FieldDefinitionPrimitive(5, BaseType.UINT8, "set_type"), new FieldDefinitionPrimitive(6, BaseType.UINT32, "start_time", FieldDefinitionFactory.FIELD.TIMESTAMP), new FieldDefinitionPrimitive(7, BaseType.UINT16, Track.CATEGORY), new FieldDefinitionPrimitive(10, BaseType.UINT16, "message_index"), new FieldDefinitionPrimitive(NotificationCommand.MAX_MESSAGE_LENGTH, BaseType.UINT32, "timestamp", FieldDefinitionFactory.FIELD.TIMESTAMP)));
    public static GlobalFITMessage STRESS_LEVEL = new GlobalFITMessage(227, "STRESS_LEVEL", Arrays.asList(new FieldDefinitionPrimitive(0, BaseType.SINT16, "stress_level_value"), new FieldDefinitionPrimitive(1, BaseType.UINT32, "stress_level_time", FieldDefinitionFactory.FIELD.TIMESTAMP), new FieldDefinitionPrimitive(3, BaseType.SINT8, "body_energy")));
    public static GlobalFITMessage SPO2 = new GlobalFITMessage(269, "SPO2", Arrays.asList(new FieldDefinitionPrimitive(0, BaseType.UINT8, "reading_spo2"), new FieldDefinitionPrimitive(1, BaseType.UINT8, "reading_confidence"), new FieldDefinitionPrimitive(2, BaseType.UINT8, "mode"), new FieldDefinitionPrimitive(253, BaseType.UINT32, "timestamp", FieldDefinitionFactory.FIELD.TIMESTAMP)));
    public static GlobalFITMessage SLEEP_DATA_INFO = new GlobalFITMessage(273, "SLEEP_DATA_INFO", Arrays.asList(new FieldDefinitionPrimitive(0, BaseType.UINT8, "unk0"), new FieldDefinitionPrimitive(1, BaseType.UINT16, "sample_length"), new FieldDefinitionPrimitive(2, BaseType.UINT32, "local_timestamp"), new FieldDefinitionPrimitive(3, BaseType.ENUM, "unk3"), new FieldDefinitionPrimitive(4, BaseType.STRING, ChangeLog.ReleaseTag.ATTRIBUTE_VERSION), new FieldDefinitionPrimitive(253, BaseType.UINT32, "timestamp", FieldDefinitionFactory.FIELD.TIMESTAMP)));
    public static GlobalFITMessage SLEEP_DATA_RAW = new GlobalFITMessage(274, "SLEEP_DATA_RAW", Arrays.asList(new FieldDefinitionPrimitive(0, BaseType.BASE_TYPE_BYTE, DataUsageContract.BYTES)));
    public static GlobalFITMessage SLEEP_STAGE = new GlobalFITMessage(275, "SLEEP_STAGE", Arrays.asList(new FieldDefinitionPrimitive(0, BaseType.ENUM, "sleep_stage", FieldDefinitionFactory.FIELD.SLEEP_STAGE), new FieldDefinitionPrimitive(253, BaseType.UINT32, "timestamp", FieldDefinitionFactory.FIELD.TIMESTAMP)));
    public static GlobalFITMessage RESPIRATION_RATE = new GlobalFITMessage(297, "RESPIRATION_RATE", Arrays.asList(new FieldDefinitionPrimitive(0, BaseType.SINT16, "respiration_rate", 100, 0), new FieldDefinitionPrimitive(253, BaseType.UINT32, "timestamp", FieldDefinitionFactory.FIELD.TIMESTAMP)));
    public static GlobalFITMessage SLEEP_STATS = new GlobalFITMessage(346, "SLEEP_STATS", Arrays.asList(new FieldDefinitionPrimitive[0]));
    public static GlobalFITMessage HRV_SUMMARY = new GlobalFITMessage(370, "HRV_SUMMARY", Arrays.asList(new FieldDefinitionPrimitive(0, BaseType.UINT16, "weekly_average", 128, 0), new FieldDefinitionPrimitive(1, BaseType.UINT16, "last_night_average", 128, 0), new FieldDefinitionPrimitive(2, BaseType.UINT16, "last_night_5_min_high", 128, 0), new FieldDefinitionPrimitive(3, BaseType.UINT16, "baseline_low_upper", 128, 0), new FieldDefinitionPrimitive(4, BaseType.UINT16, "baseline_balanced_lower", 128, 0), new FieldDefinitionPrimitive(5, BaseType.UINT16, "baseline_balanced_upper", 128, 0), new FieldDefinitionPrimitive(6, BaseType.ENUM, "status", FieldDefinitionFactory.FIELD.HRV_STATUS), new FieldDefinitionPrimitive(253, BaseType.UINT32, "timestamp", FieldDefinitionFactory.FIELD.TIMESTAMP)));
    public static GlobalFITMessage HRV_VALUE = new GlobalFITMessage(371, "HRV_VALUE", Arrays.asList(new FieldDefinitionPrimitive(0, BaseType.UINT16, "value", 128, 0), new FieldDefinitionPrimitive(253, BaseType.UINT32, "timestamp", FieldDefinitionFactory.FIELD.TIMESTAMP)));
    public static GlobalFITMessage SKIN_TEMP_RAW = new GlobalFITMessage(397, "SKIN_TEMP_RAW", Arrays.asList(new FieldDefinitionPrimitive(1, BaseType.FLOAT32, "deviation"), new FieldDefinitionPrimitive(253, BaseType.UINT32, "timestamp", FieldDefinitionFactory.FIELD.TIMESTAMP)));
    public static GlobalFITMessage SKIN_TEMP_OVERNIGHT = new GlobalFITMessage(398, "SKIN_TEMP_OVERNIGHT", Arrays.asList(new FieldDefinitionPrimitive(0, BaseType.UINT32, "local_timestamp"), new FieldDefinitionPrimitive(1, BaseType.FLOAT32, "average_deviation"), new FieldDefinitionPrimitive(2, BaseType.FLOAT32, "average_7_day_deviation"), new FieldDefinitionPrimitive(3, BaseType.UINT8, "unk3"), new FieldDefinitionPrimitive(253, BaseType.UINT32, "timestamp", FieldDefinitionFactory.FIELD.TIMESTAMP)));
    public static Map<Integer, GlobalFITMessage> KNOWN_MESSAGES = new HashMap<Integer, GlobalFITMessage>() { // from class: id.icapps.savera.service.devices.garmin.fit.GlobalFITMessage.1
        {
            put(0, GlobalFITMessage.FILE_ID);
            put(2, GlobalFITMessage.DEVICE_SETTINGS);
            put(3, GlobalFITMessage.USER_PROFILE);
            put(7, GlobalFITMessage.ZONES_TARGET);
            put(12, GlobalFITMessage.SPORT);
            put(15, GlobalFITMessage.GOALS);
            put(18, GlobalFITMessage.SESSION);
            put(19, GlobalFITMessage.LAP);
            put(20, GlobalFITMessage.RECORD);
            put(21, GlobalFITMessage.EVENT);
            put(23, GlobalFITMessage.DEVICE_INFO);
            put(31, GlobalFITMessage.COURSE);
            put(49, GlobalFITMessage.FILE_CREATOR);
            put(55, GlobalFITMessage.MONITORING);
            put(103, GlobalFITMessage.MONITORING_INFO);
            put(127, GlobalFITMessage.CONNECTIVITY);
            put(128, GlobalFITMessage.WEATHER);
            put(140, GlobalFITMessage.PHYSIOLOGICAL_METRICS);
            put(159, GlobalFITMessage.WATCHFACE_SETTINGS);
            put(Integer.valueOf(SyslogConstants.LOG_LOCAL4), GlobalFITMessage.GPS_METADATA);
            put(162, GlobalFITMessage.TIMESTAMP_CORRELATION);
            put(206, GlobalFITMessage.FIELD_DESCRIPTION);
            put(207, GlobalFITMessage.DEVELOPER_DATA);
            put(211, GlobalFITMessage.MONITORING_HR_DATA);
            put(216, GlobalFITMessage.TIME_IN_ZONE);
            put(222, GlobalFITMessage.ALARM_SETTINGS);
            put(225, GlobalFITMessage.SET);
            put(227, GlobalFITMessage.STRESS_LEVEL);
            put(269, GlobalFITMessage.SPO2);
            put(273, GlobalFITMessage.SLEEP_DATA_INFO);
            put(274, GlobalFITMessage.SLEEP_DATA_RAW);
            put(275, GlobalFITMessage.SLEEP_STAGE);
            put(297, GlobalFITMessage.RESPIRATION_RATE);
            put(346, GlobalFITMessage.SLEEP_STATS);
            put(370, GlobalFITMessage.HRV_SUMMARY);
            put(371, GlobalFITMessage.HRV_VALUE);
            put(397, GlobalFITMessage.SKIN_TEMP_RAW);
            put(398, GlobalFITMessage.SKIN_TEMP_OVERNIGHT);
        }
    };

    GlobalFITMessage(int number, String name, List<FieldDefinitionPrimitive> fieldDefinitionPrimitives) {
        this.number = number;
        this.name = name;
        this.fieldDefinitionPrimitives = fieldDefinitionPrimitives;
    }

    public static GlobalFITMessage fromNumber(int number) {
        GlobalFITMessage found = KNOWN_MESSAGES.get(Integer.valueOf(number));
        if (found != null) {
            return found;
        }
        return new GlobalFITMessage(number, "UNK_" + number, null);
    }

    public String name() {
        return this.name;
    }

    public int getNumber() {
        return this.number;
    }

    public List<FieldDefinitionPrimitive> getFieldDefinitionPrimitives() {
        return this.fieldDefinitionPrimitives;
    }

    public List<FieldDefinition> getFieldDefinitions(int... ids) {
        if (this.fieldDefinitionPrimitives == null) {
            return null;
        }
        List<FieldDefinition> subset = new ArrayList<>(ids.length);
        for (int id2 : ids) {
            for (FieldDefinitionPrimitive fieldDefinitionPrimitive : this.fieldDefinitionPrimitives) {
                if (fieldDefinitionPrimitive.number == id2) {
                    subset.add(FieldDefinitionFactory.create(fieldDefinitionPrimitive.number, fieldDefinitionPrimitive.size, fieldDefinitionPrimitive.type, fieldDefinitionPrimitive.baseType, fieldDefinitionPrimitive.name, fieldDefinitionPrimitive.scale, fieldDefinitionPrimitive.offset));
                }
            }
        }
        return subset;
    }

    public FieldDefinition getFieldDefinition(int id2, int size) {
        if (this.fieldDefinitionPrimitives == null) {
            return null;
        }
        for (FieldDefinitionPrimitive fieldDefinitionPrimitive : this.fieldDefinitionPrimitives) {
            if (fieldDefinitionPrimitive.number == id2) {
                return FieldDefinitionFactory.create(fieldDefinitionPrimitive.number, size, fieldDefinitionPrimitive.type, fieldDefinitionPrimitive.baseType, fieldDefinitionPrimitive.name, fieldDefinitionPrimitive.scale, fieldDefinitionPrimitive.offset);
            }
        }
        return null;
    }

    /* loaded from: classes7.dex */
    public static class FieldDefinitionPrimitive {
        private final BaseType baseType;
        private final String name;
        private final int number;
        private final int offset;
        private final int scale;
        private final int size;
        private final FieldDefinitionFactory.FIELD type;

        public FieldDefinitionPrimitive(int number, BaseType baseType, int size, String name, FieldDefinitionFactory.FIELD type, int scale, int offset) {
            this.number = number;
            this.baseType = baseType;
            this.size = size;
            this.name = name;
            this.type = type;
            this.scale = scale;
            this.offset = offset;
        }

        public FieldDefinitionPrimitive(int number, BaseType baseType, String name, FieldDefinitionFactory.FIELD type, int scale, int offset) {
            this(number, baseType, baseType.getSize(), name, type, scale, offset);
        }

        public FieldDefinitionPrimitive(int number, BaseType baseType, String name, FieldDefinitionFactory.FIELD type) {
            this(number, baseType, baseType.getSize(), name, type, 1, 0);
        }

        public FieldDefinitionPrimitive(int number, BaseType baseType, String name) {
            this(number, baseType, baseType.getSize(), name, null, 1, 0);
        }

        public FieldDefinitionPrimitive(int number, BaseType baseType, int size, String name) {
            this(number, baseType, size, name, null, 1, 0);
        }

        public FieldDefinitionPrimitive(int number, BaseType baseType, String name, int scale, int offset) {
            this(number, baseType, baseType.getSize(), name, null, scale, offset);
        }

        public int getNumber() {
            return this.number;
        }

        public BaseType getBaseType() {
            return this.baseType;
        }

        public String getName() {
            return this.name;
        }

        public FieldDefinitionFactory.FIELD getType() {
            return this.type;
        }

        public int getScale() {
            return this.scale;
        }

        public int getOffset() {
            return this.offset;
        }

        public int getSize() {
            return this.size;
        }
    }
}
