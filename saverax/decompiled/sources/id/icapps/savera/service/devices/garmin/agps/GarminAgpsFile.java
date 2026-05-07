package id.icapps.savera.service.devices.garmin.agps;

import id.icapps.savera.util.ArrayUtils;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.GBTarFile;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Arrays;
import java.util.zip.GZIPInputStream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes10.dex */
public class GarminAgpsFile {
    private final byte[] bytes;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) GarminAgpsFile.class);
    public static final byte[] GZ_HEADER = {31, -117};
    public static final byte[] CPE_RXNETWORKS_HEADER = {1, 0};
    public static final byte[] CPE_SONY_HEADER = {42, 18, -96, 2};

    public GarminAgpsFile(byte[] bytes) {
        this.bytes = bytes;
    }

    public boolean isValidTar(String[] constellations) {
        if (!GBTarFile.isTarFile(this.bytes)) {
            return false;
        }
        GBTarFile tarFile = new GBTarFile(this.bytes);
        for (String constellation : constellations) {
            try {
                GarminAgpsDataType garminAgpsDataType = GarminAgpsDataType.valueOf(constellation);
                if (!tarFile.containsFile(garminAgpsDataType.getFileName())) {
                    LOG.error("AGPS archive is missing requested file: {}", garminAgpsDataType.getFileName());
                    return false;
                }
            } catch (IllegalArgumentException e) {
                LOG.error("Device requested unsupported AGPS data type: {}", constellation);
                return false;
            }
        }
        return true;
    }

    public boolean isValidRxNetworks() {
        if (!ArrayUtils.startsWith(this.bytes, GZ_HEADER)) {
            return false;
        }
        try {
            GZIPInputStream gzis = new GZIPInputStream(new ByteArrayInputStream(this.bytes));
            try {
                byte[] header = new byte[CPE_RXNETWORKS_HEADER.length];
                int read = gzis.read(header);
                if (read == CPE_RXNETWORKS_HEADER.length && Arrays.equals(header, CPE_RXNETWORKS_HEADER)) {
                    byte[] timestampBytes = new byte[4];
                    int read2 = gzis.read(timestampBytes);
                    if (read2 != timestampBytes.length) {
                        LOG.error("Failed to read rxnetworks timestamp");
                        gzis.close();
                        return false;
                    }
                    int agpsTimestamp = ByteBuffer.wrap(timestampBytes).order(ByteOrder.BIG_ENDIAN).getInt();
                    int currentTimestamp = (int) (System.currentTimeMillis() / 1000);
                    int agpsAge = currentTimestamp - agpsTimestamp;
                    if (agpsAge < 0) {
                        LOG.error("rxnetworks AGPS timestamp {} is in the future", Integer.valueOf(agpsTimestamp));
                        gzis.close();
                        return false;
                    }
                    if (agpsAge > 604800) {
                        LOG.error("rxnetworks AGPS timestamp {} is older than 7 days", Integer.valueOf(agpsTimestamp));
                        gzis.close();
                        return false;
                    }
                    LOG.debug("rx networks AGPS age: {}", Integer.valueOf(agpsAge));
                    gzis.close();
                    return true;
                }
                LOG.error("Header in gz file is not agps rxnetworks: {}", C2505GB.hexdump(header));
                gzis.close();
                return false;
            } finally {
            }
        } catch (IOException e) {
            LOG.error("Failed to decompress file as gzip", (Throwable) e);
            return false;
        }
    }

    public boolean isValidSonyCpe() {
        return ArrayUtils.startsWith(this.bytes, CPE_SONY_HEADER);
    }

    public byte[] getBytes() {
        return (byte[]) this.bytes.clone();
    }
}
