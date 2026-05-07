package id.icapps.savera.util.gpx;

import com.google.gson.internal.bind.util.ISO8601Utils;
import cyanogenmod.providers.ThemesContract;
import id.icapps.savera.devices.makibeshr3.MakibesHR3Constants;
import id.icapps.savera.devices.zetime.ZeTimeConstants;
import id.icapps.savera.service.devices.sony.headphones.protocol.Message;
import id.icapps.savera.util.ArrayUtils;
import id.icapps.savera.util.gpx.model.GpxFile;
import id.icapps.savera.util.gpx.model.GpxTrackPoint;
import id.icapps.savera.util.gpx.model.GpxTrackSegment;
import id.icapps.savera.util.gpx.model.GpxWaypoint;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.ParsePosition;
import java.util.Date;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;
import org.xmlpull.v1.XmlPullParserFactory;

/* loaded from: classes4.dex */
public class GpxParser {
    private int eventType;
    private final GpxFile.Builder fileBuilder = new GpxFile.Builder();
    private final XmlPullParser parser;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) GpxParser.class);
    public static final byte[] XML_HEADER = {Message.MESSAGE_TRAILER, 63, MakibesHR3Constants.CMD_78, 109, 108};
    public static final byte[] GPX_START = {Message.MESSAGE_TRAILER, 103, ZeTimeConstants.CMD_REQUEST, MakibesHR3Constants.CMD_78};

    public static GpxFile parseGpx(byte[] xmlBytes) {
        if (!isGpxFile(xmlBytes)) {
            return null;
        }
        try {
            ByteArrayInputStream bais = new ByteArrayInputStream(xmlBytes);
            try {
                GpxParser gpxParser = new GpxParser(bais);
                GpxFile gpxFile = gpxParser.getGpxFile();
                bais.close();
                return gpxFile;
            } catch (Throwable th) {
                try {
                    bais.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
                throw th;
            }
        } catch (GpxParseException e) {
            LOG.error("Failed to parse gpx", (Throwable) e);
            return null;
        } catch (IOException e2) {
            LOG.error("Failed to read xml", (Throwable) e2);
            return null;
        }
    }

    public static boolean isGpxFile(byte[] data) {
        return ArrayUtils.equals(data, XML_HEADER, 0) || ArrayUtils.equals(data, GPX_START, 0);
    }

    public GpxParser(InputStream stream) throws GpxParseException {
        try {
            this.parser = createXmlParser(stream);
            parseGpx();
        } catch (Exception e) {
            throw new GpxParseException("Failed to parse gpx", e);
        }
    }

    public GpxFile getGpxFile() {
        return this.fileBuilder.build();
    }

    private static XmlPullParser createXmlParser(InputStream stream) throws XmlPullParserException {
        XmlPullParserFactory factory = XmlPullParserFactory.newInstance();
        factory.setNamespaceAware(true);
        XmlPullParser parser = factory.newPullParser();
        parser.setInput(stream, null);
        return parser;
    }

    /* JADX WARN: Code restructure failed: missing block: B:9:0x0026, code lost:
    
        if (r0.equals("wpt") != false) goto L20;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    private void parseGpx() throws java.lang.Exception {
        /*
            r4 = this;
            org.xmlpull.v1.XmlPullParser r0 = r4.parser
            int r0 = r0.getEventType()
            r4.eventType = r0
        L8:
            int r0 = r4.eventType
            r1 = 1
            if (r0 == r1) goto L69
            int r0 = r4.eventType
            r2 = 2
            if (r0 != r2) goto L60
            org.xmlpull.v1.XmlPullParser r0 = r4.parser
            java.lang.String r0 = r0.getName()
            int r3 = r0.hashCode()
            switch(r3) {
                case -450004177: goto L33;
                case 115117: goto L29;
                case 117947: goto L20;
                default: goto L1f;
            }
        L1f:
            goto L3d
        L20:
            java.lang.String r2 = "wpt"
            boolean r0 = r0.equals(r2)
            if (r0 == 0) goto L1f
            goto L3e
        L29:
            java.lang.String r1 = "trk"
            boolean r0 = r0.equals(r1)
            if (r0 == 0) goto L1f
            r1 = 0
            goto L3e
        L33:
            java.lang.String r1 = "metadata"
            boolean r0 = r0.equals(r1)
            if (r0 == 0) goto L1f
            r1 = 2
            goto L3e
        L3d:
            r1 = -1
        L3e:
            switch(r1) {
                case 0: goto L50;
                case 1: goto L46;
                case 2: goto L42;
                default: goto L41;
            }
        L41:
            goto L60
        L42:
            r4.parseMetadata()
            goto L8
        L46:
            id.icapps.savera.util.gpx.model.GpxFile$Builder r0 = r4.fileBuilder
            id.icapps.savera.util.gpx.model.GpxWaypoint r1 = r4.parseWaypoint()
            r0.withWaypoints(r1)
            goto L8
        L50:
            id.icapps.savera.util.gpx.model.GpxTrack r0 = r4.parseTrack()
            boolean r1 = r0.isEmpty()
            if (r1 != 0) goto L8
            id.icapps.savera.util.gpx.model.GpxFile$Builder r1 = r4.fileBuilder
            r1.withTrack(r0)
            goto L8
        L60:
            org.xmlpull.v1.XmlPullParser r0 = r4.parser
            int r0 = r0.next()
            r4.eventType = r0
            goto L8
        L69:
            return
        */
        throw new UnsupportedOperationException("Method not decompiled: id.icapps.savera.util.gpx.GpxParser.parseGpx():void");
    }

    /* JADX WARN: Code restructure failed: missing block: B:39:0x004b, code lost:
    
        if (r1.equals("trkseg") != false) goto L25;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    private id.icapps.savera.util.gpx.model.GpxTrack parseTrack() throws java.lang.Exception {
        /*
            r6 = this;
            id.icapps.savera.util.gpx.model.GpxTrack$Builder r0 = new id.icapps.savera.util.gpx.model.GpxTrack$Builder
            r0.<init>()
        L5:
            int r1 = r6.eventType
            r2 = 3
            if (r1 != r2) goto L1e
            org.xmlpull.v1.XmlPullParser r1 = r6.parser
            java.lang.String r1 = r1.getName()
            java.lang.String r2 = "trk"
            boolean r1 = r1.equals(r2)
            if (r1 != 0) goto L19
            goto L1e
        L19:
            id.icapps.savera.util.gpx.model.GpxTrack r1 = r0.build()
            return r1
        L1e:
            int r1 = r6.eventType
            r2 = 2
            if (r1 != r2) goto L75
            org.xmlpull.v1.XmlPullParser r1 = r6.parser
            java.lang.String r1 = r1.getName()
            int r3 = r1.hashCode()
            java.lang.String r4 = "type"
            java.lang.String r5 = "name"
            switch(r3) {
                case -865403000: goto L45;
                case 3373707: goto L3d;
                case 3575610: goto L35;
                default: goto L34;
            }
        L34:
            goto L4e
        L35:
            boolean r1 = r1.equals(r4)
            if (r1 == 0) goto L34
            r2 = 1
            goto L4f
        L3d:
            boolean r1 = r1.equals(r5)
            if (r1 == 0) goto L34
            r2 = 0
            goto L4f
        L45:
            java.lang.String r3 = "trkseg"
            boolean r1 = r1.equals(r3)
            if (r1 == 0) goto L34
            goto L4f
        L4e:
            r2 = -1
        L4f:
            switch(r2) {
                case 0: goto L6d;
                case 1: goto L65;
                case 2: goto L53;
                default: goto L52;
            }
        L52:
            goto L75
        L53:
            id.icapps.savera.util.gpx.model.GpxTrackSegment r1 = r6.parseTrackSegment()
            java.util.List r2 = r1.getTrackPoints()
            boolean r2 = r2.isEmpty()
            if (r2 != 0) goto L5
            r0.withTrackSegment(r1)
            goto L5
        L65:
            java.lang.String r1 = r6.parseStringContent(r4)
            r0.withType(r1)
            goto L5
        L6d:
            java.lang.String r1 = r6.parseStringContent(r5)
            r0.withName(r1)
            goto L5
        L75:
            org.xmlpull.v1.XmlPullParser r1 = r6.parser
            int r1 = r1.next()
            r6.eventType = r1
            goto L5
        */
        throw new UnsupportedOperationException("Method not decompiled: id.icapps.savera.util.gpx.GpxParser.parseTrack():id.icapps.savera.util.gpx.model.GpxTrack");
    }

    private GpxTrackSegment parseTrackSegment() throws Exception {
        char c;
        GpxTrackSegment.Builder segmentBuilder = new GpxTrackSegment.Builder();
        while (true) {
            if (this.eventType != 3 || !this.parser.getName().equals("trkseg")) {
                if (this.eventType == 2) {
                    String name = this.parser.getName();
                    switch (name.hashCode()) {
                        case 110631025:
                            if (name.equals("trkpt")) {
                                c = 0;
                                break;
                            }
                            break;
                    }
                    c = 65535;
                    switch (c) {
                        case 0:
                            GpxTrackPoint trackPoint = parseTrackPoint();
                            segmentBuilder.withTrackPoint(trackPoint);
                            continue;
                    }
                }
                this.eventType = this.parser.next();
            } else {
                return segmentBuilder.build();
            }
        }
    }

    private String parseStringContent(String tag) throws Exception {
        String retString = "";
        while (true) {
            if (this.eventType != 3 || !this.parser.getName().equals(tag)) {
                if (this.eventType == 4) {
                    retString = this.parser.getText();
                }
                this.eventType = this.parser.next();
            } else {
                return retString;
            }
        }
    }

    private double parseElevation() throws Exception {
        return Double.parseDouble(parseStringContent("ele"));
    }

    private Date parseTime() throws Exception {
        return ISO8601Utils.parse(parseStringContent("time"), new ParsePosition(0));
    }

    /* JADX WARN: Code restructure failed: missing block: B:41:0x0076, code lost:
    
        if (r3.equals("extensions") != false) goto L32;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    private id.icapps.savera.util.gpx.model.GpxTrackPoint parseTrackPoint() throws java.lang.Exception {
        /*
            r7 = this;
            id.icapps.savera.util.gpx.model.GpxTrackPoint$Builder r0 = new id.icapps.savera.util.gpx.model.GpxTrackPoint$Builder
            r0.<init>()
            org.xmlpull.v1.XmlPullParser r1 = r7.parser
            java.lang.String r2 = "lat"
            r3 = 0
            java.lang.String r1 = r1.getAttributeValue(r3, r2)
            org.xmlpull.v1.XmlPullParser r2 = r7.parser
            java.lang.String r4 = "lon"
            java.lang.String r2 = r2.getAttributeValue(r3, r4)
            r3 = 0
            if (r1 == 0) goto L1f
            double r5 = java.lang.Double.parseDouble(r1)
            goto L20
        L1f:
            r5 = r3
        L20:
            r0.withLatitude(r5)
            if (r2 == 0) goto L29
            double r3 = java.lang.Double.parseDouble(r2)
        L29:
            r0.withLongitude(r3)
        L2c:
            int r3 = r7.eventType
            r4 = 3
            if (r3 != r4) goto L45
            org.xmlpull.v1.XmlPullParser r3 = r7.parser
            java.lang.String r3 = r3.getName()
            java.lang.String r4 = "trkpt"
            boolean r3 = r3.equals(r4)
            if (r3 != 0) goto L40
            goto L45
        L40:
            id.icapps.savera.util.gpx.model.GpxTrackPoint r3 = r0.build()
            return r3
        L45:
            org.xmlpull.v1.XmlPullParser r3 = r7.parser
            int r3 = r3.getEventType()
            r4 = 2
            if (r3 != r4) goto L92
            org.xmlpull.v1.XmlPullParser r3 = r7.parser
            java.lang.String r3 = r3.getName()
            int r5 = r3.hashCode()
            switch(r5) {
                case -1809421292: goto L70;
                case 100510: goto L66;
                case 3560141: goto L5c;
                default: goto L5b;
            }
        L5b:
            goto L79
        L5c:
            java.lang.String r4 = "time"
            boolean r3 = r3.equals(r4)
            if (r3 == 0) goto L5b
            r4 = 1
            goto L7a
        L66:
            java.lang.String r4 = "ele"
            boolean r3 = r3.equals(r4)
            if (r3 == 0) goto L5b
            r4 = 0
            goto L7a
        L70:
            java.lang.String r5 = "extensions"
            boolean r3 = r3.equals(r5)
            if (r3 == 0) goto L5b
            goto L7a
        L79:
            r4 = -1
        L7a:
            switch(r4) {
                case 0: goto L8a;
                case 1: goto L82;
                case 2: goto L7e;
                default: goto L7d;
            }
        L7d:
            goto L92
        L7e:
            r7.parseExtensions(r0)
            goto L2c
        L82:
            java.util.Date r3 = r7.parseTime()
            r0.withTime(r3)
            goto L2c
        L8a:
            double r3 = r7.parseElevation()
            r0.withAltitude(r3)
            goto L2c
        L92:
            org.xmlpull.v1.XmlPullParser r3 = r7.parser
            int r3 = r3.next()
            r7.eventType = r3
            goto L2c
        */
        throw new UnsupportedOperationException("Method not decompiled: id.icapps.savera.util.gpx.GpxParser.parseTrackPoint():id.icapps.savera.util.gpx.model.GpxTrackPoint");
    }

    private void parseExtensions(GpxTrackPoint.Builder trackPointBuilder) throws Exception {
        char c;
        while (true) {
            if (this.eventType != 3 || !this.parser.getName().equals("extensions")) {
                if (this.parser.getEventType() == 2) {
                    String name = this.parser.getName();
                    switch (name.hashCode()) {
                        case -2049896806:
                            if (name.equals("TrackPointExtension")) {
                                c = 0;
                                break;
                            }
                            break;
                    }
                    c = 65535;
                    switch (c) {
                        case 0:
                            parseTrackPointExtensions(trackPointBuilder);
                            continue;
                    }
                }
                this.eventType = this.parser.next();
            } else {
                return;
            }
        }
    }

    private void parseTrackPointExtensions(GpxTrackPoint.Builder trackPointBuilder) throws Exception {
        char c;
        while (true) {
            if (this.eventType != 3 || !this.parser.getName().equals("TrackPointExtension")) {
                if (this.parser.getEventType() == 2) {
                    String name = this.parser.getName();
                    switch (name.hashCode()) {
                        case 3338:
                            if (name.equals("hr")) {
                                c = 0;
                                break;
                            }
                            break;
                    }
                    c = 65535;
                    switch (c) {
                        case 0:
                            trackPointBuilder.withHeartRate(Integer.parseInt(parseStringContent("hr")));
                            continue;
                    }
                }
                this.eventType = this.parser.next();
            } else {
                return;
            }
        }
    }

    private GpxWaypoint parseWaypoint() throws Exception {
        char c;
        GpxWaypoint.Builder waypointBuilder = new GpxWaypoint.Builder();
        String latString = this.parser.getAttributeValue(null, "lat");
        String lonString = this.parser.getAttributeValue(null, "lon");
        waypointBuilder.withLatitude(latString != null ? Double.parseDouble(latString) : 0.0d);
        waypointBuilder.withLongitude(lonString != null ? Double.parseDouble(lonString) : 0.0d);
        while (true) {
            if (this.eventType != 3 || !this.parser.getName().equals("wpt")) {
                if (this.parser.getEventType() == 2) {
                    String name = this.parser.getName();
                    switch (name.hashCode()) {
                        case 100510:
                            if (name.equals("ele")) {
                                c = 0;
                                break;
                            }
                            break;
                        case 3373707:
                            if (name.equals("name")) {
                                c = 1;
                                break;
                            }
                            break;
                    }
                    c = 65535;
                    switch (c) {
                        case 0:
                            waypointBuilder.withAltitude(parseElevation());
                            continue;
                        case 1:
                            waypointBuilder.withName(parseStringContent("name"));
                            continue;
                    }
                }
                this.eventType = this.parser.next();
            } else {
                return waypointBuilder.build();
            }
        }
    }

    private void parseMetadata() throws Exception {
        char c;
        while (true) {
            if (this.eventType != 3 || !this.parser.getName().equals("metadata")) {
                if (this.parser.getEventType() == 2) {
                    String name = this.parser.getName();
                    switch (name.hashCode()) {
                        case -1406328437:
                            if (name.equals(ThemesContract.ThemesColumns.AUTHOR)) {
                                c = 1;
                                break;
                            }
                            break;
                        case 3373707:
                            if (name.equals("name")) {
                                c = 0;
                                break;
                            }
                            break;
                    }
                    c = 65535;
                    switch (c) {
                        case 0:
                            this.fileBuilder.withName(parseStringContent("name"));
                            continue;
                    }
                }
                this.eventType = this.parser.next();
            } else {
                return;
            }
        }
    }
}
