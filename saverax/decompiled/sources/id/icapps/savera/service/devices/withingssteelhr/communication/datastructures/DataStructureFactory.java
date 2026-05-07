package id.icapps.savera.service.devices.withingssteelhr.communication.datastructures;

import id.icapps.savera.service.btle.BLETypeConversions;
import id.icapps.savera.util.C2505GB;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes6.dex */
public class DataStructureFactory {
    private static final int HEADER_SIZE = 4;
    private static final Logger logger = LoggerFactory.getLogger(DataStructureFactory.class.getSimpleName());

    public List<WithingsStructure> createStructuresFromRawData(byte[] rawData) {
        WithingsStructure structure;
        List<WithingsStructure> structures = new ArrayList<>();
        if (rawData == null) {
            return structures;
        }
        List<byte[]> rawDataStructures = splitRawData(rawData);
        for (byte[] rawDataStructure : rawDataStructures) {
            short structureTypeFromResponse = (short) BLETypeConversions.toInt16(rawDataStructure[1], rawDataStructure[0]);
            switch (structureTypeFromResponse) {
                case 256:
                    structure = new EndOfTransmission();
                    break;
                case 257:
                    structure = new ProbeReply();
                    break;
                case 290:
                    structure = new Challenge();
                    break;
                case 291:
                    structure = new ChallengeResponse();
                    break;
                case 316:
                    structure = new WorkoutScreenList();
                    break;
                case 1284:
                    structure = new BatteryValues();
                    break;
                case 1302:
                    structure = new ScreenSettings();
                    break;
                case 1537:
                    structure = new ActivitySampleTime();
                    break;
                case 1538:
                    structure = new ActivitySampleDuration();
                    break;
                case 1539:
                    structure = new ActivitySampleMovement();
                    break;
                case 1540:
                    structure = new ActivitySampleWalk();
                    break;
                case 1541:
                    structure = new ActivitySampleRun();
                    break;
                case 1543:
                    structure = new ActivitySampleSleep();
                    break;
                case 1544:
                    structure = new ActivitySampleCalories();
                    break;
                case 1546:
                    structure = new ActivitySampleCalories2();
                    break;
                case 1547:
                    structure = new ActivitySampleUnknown();
                    break;
                case 1549:
                    structure = new ActivitySampleSwim();
                    break;
                case 2343:
                    structure = new HeartRate();
                    break;
                case 2345:
                    structure = new ActivityHeartrate();
                    break;
                case 2346:
                    structure = new AncsStatus();
                    break;
                case 2369:
                    structure = new LiveHeartRate();
                    break;
                case 2396:
                    structure = new GlyphId();
                    break;
                case 2397:
                    structure = new ImageMetaData();
                    break;
                case 2404:
                    structure = new GlyphId();
                    break;
                case 2409:
                    structure = new WorkoutType();
                    break;
                case 2418:
                    structure = new LiveWorkoutStart();
                    break;
                case 2419:
                    structure = new LiveWorkoutEnd();
                    break;
                case 2439:
                    structure = new LiveWorkoutPauseState();
                    break;
                default:
                    structure = null;
                    logger.info("Received yet unknown structure type: " + ((int) structureTypeFromResponse));
                    break;
            }
            if (structure != null) {
                structure.fillFromRawData(removeHeaderBytes(rawDataStructure));
                structures.add(structure);
            }
        }
        return structures;
    }

    private List<byte[]> splitRawData(byte[] rawData) {
        int remainingBytes = rawData.length;
        List<byte[]> result = new ArrayList<>();
        while (remainingBytes > 3) {
            short structureLength = (short) BLETypeConversions.toInt16(rawData[3], rawData[2]);
            remainingBytes -= structureLength + 4;
            try {
                result.add(Arrays.copyOfRange(rawData, 0, structureLength + 4));
                if (remainingBytes > 0) {
                    rawData = Arrays.copyOfRange(rawData, structureLength + 4, rawData.length);
                }
            } catch (Exception e) {
                logger.warn("Splitting of data failed: " + C2505GB.hexdump(rawData));
            }
        }
        return result;
    }

    private byte[] removeHeaderBytes(byte[] data) {
        return Arrays.copyOfRange(data, 4, data.length);
    }
}
