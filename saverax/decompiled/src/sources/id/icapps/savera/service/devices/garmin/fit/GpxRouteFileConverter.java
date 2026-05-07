package id.icapps.savera.service.devices.garmin.fit;

import id.icapps.savera.devices.liveview.LiveviewConstants;
import id.icapps.savera.devices.miband.MiBandConst;
import id.icapps.savera.model.GPSCoordinate;
import id.icapps.savera.service.devices.casio.Casio2C2DSupport;
import id.icapps.savera.service.devices.garmin.FileType;
import id.icapps.savera.service.devices.garmin.fit.enums.GarminSport;
import id.icapps.savera.service.devices.garmin.fit.messages.FitRecordDataFactory;
import id.icapps.savera.util.StringUtils;
import id.icapps.savera.util.gpx.GpxParser;
import id.icapps.savera.util.gpx.model.GpxFile;
import id.icapps.savera.util.gpx.model.GpxTrack;
import id.icapps.savera.util.gpx.model.GpxTrackPoint;
import id.icapps.savera.util.gpx.model.GpxTrackSegment;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes7.dex */
public class GpxRouteFileConverter {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) GpxRouteFileConverter.class);
    private FitFile convertedFile;
    private final GpxFile gpxFile;
    private String name;
    final double speed = 1.4d;
    final int activity = GarminSport.GENERIC.getType();
    private final long timestamp = System.currentTimeMillis() / 1000;

    public GpxRouteFileConverter(byte[] xmlBytes) {
        this.gpxFile = GpxParser.parseGpx(xmlBytes);
        try {
            this.convertedFile = convertGpxToRoute(this.gpxFile);
        } catch (Exception e) {
            LOG.error(e.getMessage());
            this.convertedFile = null;
        }
    }

    private static RecordData getFileCreatorRecordData() {
        RecordData fileCreatorRecord = FitRecordDataFactory.create(new RecordDefinition(new RecordHeader((byte) 65), ByteOrder.BIG_ENDIAN, GlobalFITMessage.FILE_CREATOR, GlobalFITMessage.FILE_CREATOR.getFieldDefinitions(0), null), new RecordHeader((byte) 1));
        fileCreatorRecord.setFieldByName("software_version", 1);
        return fileCreatorRecord;
    }

    public FitFile getConvertedFile() {
        return this.convertedFile;
    }

    public boolean isValid() {
        return this.convertedFile != null;
    }

    public String getName() {
        if (this.gpxFile == null) {
            return "";
        }
        if (!StringUtils.isNullOrEmpty(this.name)) {
            return this.name;
        }
        if (!StringUtils.isNullOrEmpty(this.gpxFile.getName())) {
            return this.gpxFile.getName();
        }
        return String.valueOf(this.timestamp);
    }

    private FitFile convertGpxToRoute(GpxFile gpxFile) {
        if (gpxFile.getTracks().isEmpty()) {
            LOG.error("Gpx file contains no Tracks.");
            return null;
        }
        GpxTrack track = gpxFile.getTracks().get(0);
        if (track.getTrackSegments().isEmpty()) {
            LOG.error("Gpx track contains no segment.");
            return null;
        }
        GpxTrackSegment gpxTrackSegment = track.getTrackSegments().get(0);
        List<GpxTrackPoint> gpxTrackPointList = gpxTrackSegment.getTrackPoints();
        if (!gpxTrackPointList.isEmpty()) {
            this.name = track.getName();
            RecordHeader gpxDataPointRecordHeader = new RecordHeader((byte) 5);
            RecordDefinition gpxDataPointRecordDefinition = new RecordDefinition(new RecordHeader(Casio2C2DSupport.FEATURE_SETTING_FOR_USER_PROFILE), ByteOrder.BIG_ENDIAN, GlobalFITMessage.RECORD, GlobalFITMessage.RECORD.getFieldDefinitions(0, 1, 2, 5, 253), null);
            ArrayList arrayList = new ArrayList();
            long runningTs = this.timestamp;
            GPSCoordinate prevPoint = gpxTrackPointList.get(0);
            double totalDistance = 0.0d;
            double totalDescent = 0.0d;
            double totalDistance2 = 0.0d;
            long runningTs2 = runningTs;
            GPSCoordinate prevPoint2 = prevPoint;
            for (GPSCoordinate point : gpxTrackPointList) {
                totalDistance2 += point.getAscent(prevPoint2);
                totalDescent += point.getDescent(prevPoint2);
                totalDistance += point.getDistance(prevPoint2);
                runningTs2 += (long) (point.getDistance(prevPoint2) / 1.4d);
                RecordData gpxDataPointRecord = FitRecordDataFactory.create(gpxDataPointRecordDefinition, gpxDataPointRecordHeader);
                gpxDataPointRecord.setFieldByName("latitude", Double.valueOf(point.getLatitude()));
                gpxDataPointRecord.setFieldByName("longitude", Double.valueOf(point.getLongitude()));
                gpxDataPointRecord.setFieldByName("altitude", Double.valueOf(point.getAltitude()));
                gpxDataPointRecord.setFieldByName(MiBandConst.PREF_MI2_DISPLAY_ITEM_DISTANCE, Double.valueOf(totalDistance));
                gpxDataPointRecord.setFieldByName("timestamp", Long.valueOf(runningTs2));
                prevPoint2 = point;
                arrayList.add(gpxDataPointRecord);
            }
            RecordData lapRecord = getLapRecordData(gpxTrackPointList);
            lapRecord.setFieldByName("total_distance", Double.valueOf(totalDistance));
            lapRecord.setFieldByName("total_ascent", Double.valueOf(totalDistance2));
            lapRecord.setFieldByName("total_descent", Double.valueOf(totalDescent));
            lapRecord.setFieldByName("total_elapsed_time", Long.valueOf(runningTs2 - this.timestamp));
            lapRecord.setFieldByName("total_timer_time", Long.valueOf(runningTs2 - this.timestamp));
            List<RecordData> courseFileDataRecords = new ArrayList<>();
            courseFileDataRecords.add(getFileIdRecordData());
            courseFileDataRecords.add(getFileCreatorRecordData());
            courseFileDataRecords.add(getCourseRecordData());
            courseFileDataRecords.add(lapRecord);
            RecordHeader eventRecordHeader = new RecordHeader((byte) 4);
            RecordDefinition eventRecordDefinition = new RecordDefinition(new RecordHeader((byte) 68), ByteOrder.BIG_ENDIAN, GlobalFITMessage.EVENT, GlobalFITMessage.EVENT.getFieldDefinitions(0, 1, 4, 253), null);
            courseFileDataRecords.add(getEventRecordData(eventRecordDefinition, eventRecordHeader, this.timestamp, 0));
            courseFileDataRecords.add(getEventRecordData(eventRecordDefinition, eventRecordHeader, runningTs2, 9));
            courseFileDataRecords.addAll(arrayList);
            return new FitFile(courseFileDataRecords);
        }
        LOG.error("Gpx track segment contains no point");
        return null;
    }

    private RecordData getEventRecordData(RecordDefinition eventRecordDefinition, RecordHeader eventRecordHeader, long timestamp, int eventType) {
        RecordData startEvent = FitRecordDataFactory.create(eventRecordDefinition, eventRecordHeader);
        startEvent.setFieldByName("timestamp", Long.valueOf(timestamp));
        startEvent.setFieldByName("event", 0);
        startEvent.setFieldByName("event_group", 0);
        startEvent.setFieldByName("event_type", Integer.valueOf(eventType));
        return startEvent;
    }

    private RecordData getLapRecordData(List<GpxTrackPoint> gpxTrackPointList) {
        GPSCoordinate first = gpxTrackPointList.get(0);
        GPSCoordinate last = gpxTrackPointList.get(gpxTrackPointList.size() - 1);
        RecordData lapRecord = FitRecordDataFactory.create(new RecordDefinition(new RecordHeader((byte) 67), ByteOrder.BIG_ENDIAN, GlobalFITMessage.LAP, GlobalFITMessage.LAP.getFieldDefinitions(3, 4, 5, 6, 7, 8, 9, 21, 22, 253), null), new RecordHeader((byte) 3));
        lapRecord.setFieldByName("start_lat", Double.valueOf(first.getLatitude()));
        lapRecord.setFieldByName("start_long", Double.valueOf(first.getLongitude()));
        lapRecord.setFieldByName("end_lat", Double.valueOf(last.getLatitude()));
        lapRecord.setFieldByName("end_long", Double.valueOf(last.getLongitude()));
        lapRecord.setFieldByName("timestamp", Long.valueOf(this.timestamp));
        return lapRecord;
    }

    private RecordData getCourseRecordData() {
        RecordData courseRecord = FitRecordDataFactory.create(new RecordDefinition(new RecordHeader(LiveviewConstants.MSG_GETSCREENMODE), ByteOrder.BIG_ENDIAN, GlobalFITMessage.COURSE, GlobalFITMessage.COURSE.getFieldDefinitions(4, 5), null), new RecordHeader((byte) 2));
        courseRecord.setFieldByName("sport", Integer.valueOf(this.activity));
        courseRecord.setFieldByName("name", getName());
        return courseRecord;
    }

    private RecordData getFileIdRecordData() {
        RecordData fileIdRecord = FitRecordDataFactory.create(new RecordDefinition(new RecordHeader((byte) 64), ByteOrder.BIG_ENDIAN, GlobalFITMessage.FILE_ID, GlobalFITMessage.FILE_ID.getFieldDefinitions(0, 1, 2, 3, 4, 5), null), new RecordHeader((byte) 0));
        fileIdRecord.setFieldByName("type", Integer.valueOf(FileType.FILETYPE.COURSES.getSubType()));
        fileIdRecord.setFieldByName("manufacturer", 1);
        fileIdRecord.setFieldByName("product", 65534);
        fileIdRecord.setFieldByName("time_created", Long.valueOf(this.timestamp));
        fileIdRecord.setFieldByName("serial_number", 1);
        fileIdRecord.setFieldByName("number", 1);
        return fileIdRecord;
    }
}
