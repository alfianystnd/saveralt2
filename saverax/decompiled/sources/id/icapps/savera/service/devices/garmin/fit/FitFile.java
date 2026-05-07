package id.icapps.savera.service.devices.garmin.fit;

import id.icapps.savera.service.devices.garmin.ChecksumCalculator;
import id.icapps.savera.service.devices.garmin.GarminByteBufferReader;
import id.icapps.savera.service.devices.garmin.fit.messages.FitRecordDataFactory;
import id.icapps.savera.service.devices.garmin.messages.MessageWriter;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.ToIntFunction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import p010j$.util.Collection;

/* loaded from: classes7.dex */
public class FitFile {
    protected static final Logger LOG = LoggerFactory.getLogger((Class<?>) FitFile.class);
    private final boolean canGenerateOutput;
    private final List<RecordData> dataRecords;
    private final Header header;

    public FitFile(Header header, List<RecordData> dataRecords) {
        this.header = header;
        this.dataRecords = dataRecords;
        this.canGenerateOutput = false;
    }

    public FitFile(List<RecordData> dataRecords) {
        this.dataRecords = dataRecords;
        this.header = new Header(true, 16, 21117);
        this.canGenerateOutput = true;
    }

    private static byte[] readFileToByteArray(File file) throws IOException {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        try {
            InputStream inputStream = new FileInputStream(file);
            try {
                byte[] buffer = new byte[1024];
                while (true) {
                    int length = inputStream.read(buffer);
                    if (length != -1) {
                        outputStream.write(buffer, 0, length);
                    } else {
                        byte[] byteArray = outputStream.toByteArray();
                        inputStream.close();
                        outputStream.close();
                        return byteArray;
                    }
                }
            } finally {
            }
        } catch (Throwable th) {
            try {
                outputStream.close();
            } catch (Throwable th2) {
                th.addSuppressed(th2);
            }
            throw th;
        }
    }

    public static FitFile parseIncoming(File file) throws IOException {
        return parseIncoming(readFileToByteArray(file));
    }

    public static FitFile parseIncoming(byte[] fileContents) {
        GarminByteBufferReader garminByteBufferReader = new GarminByteBufferReader(fileContents);
        garminByteBufferReader.setByteOrder(ByteOrder.LITTLE_ENDIAN);
        Header header = Header.parseIncomingHeader(garminByteBufferReader);
        Map<Integer, RecordDefinition> recordDefinitionMap = new HashMap<>();
        List<RecordData> dataRecords = new ArrayList<>();
        Long referenceTimestamp = null;
        while (garminByteBufferReader.getPosition() < header.getHeaderSize() + header.getDataSize()) {
            byte rawRecordHeader = (byte) garminByteBufferReader.readByte();
            RecordHeader recordHeader = new RecordHeader(rawRecordHeader);
            Integer timeOffset = recordHeader.getTimeOffset();
            if (timeOffset != null) {
                if (referenceTimestamp == null) {
                    throw new IllegalArgumentException("Got compressed timestamp without knowing current timestamp");
                }
                if (timeOffset.intValue() >= (referenceTimestamp.longValue() & 31)) {
                    referenceTimestamp = Long.valueOf((referenceTimestamp.longValue() & (-32)) + timeOffset.intValue());
                } else if (timeOffset.intValue() < (referenceTimestamp.longValue() & 31)) {
                    referenceTimestamp = Long.valueOf((referenceTimestamp.longValue() & (-32)) + timeOffset.intValue() + 32);
                }
            }
            if (recordHeader.isDefinition()) {
                RecordDefinition recordDefinition = RecordDefinition.parseIncoming(garminByteBufferReader, recordHeader);
                if (recordDefinition != null) {
                    if (recordHeader.isDeveloperData()) {
                        for (RecordData rd : dataRecords) {
                            if (GlobalFITMessage.FIELD_DESCRIPTION.equals(rd.getGlobalFITMessage())) {
                                recordDefinition.populateDevFields(rd);
                            }
                        }
                    }
                    recordDefinitionMap.put(Integer.valueOf(recordHeader.getLocalMessageType()), recordDefinition);
                }
            } else {
                RecordDefinition referenceRecordDefinition = recordDefinitionMap.get(Integer.valueOf(recordHeader.getLocalMessageType()));
                if (referenceRecordDefinition != null) {
                    RecordData runningData = FitRecordDataFactory.create(referenceRecordDefinition, recordHeader);
                    dataRecords.add(runningData);
                    Long newTimestamp = runningData.parseDataMessage(garminByteBufferReader, referenceTimestamp);
                    if (newTimestamp != null) {
                        referenceTimestamp = newTimestamp;
                    }
                }
            }
        }
        garminByteBufferReader.setByteOrder(ByteOrder.LITTLE_ENDIAN);
        int fileCrc = garminByteBufferReader.readShort();
        if (fileCrc != ChecksumCalculator.computeCrc(fileContents, header.getHeaderSize(), (fileContents.length - header.getHeaderSize()) - 2)) {
            throw new IllegalArgumentException("Wrong CRC for FIT file");
        }
        return new FitFile(header, dataRecords);
    }

    public List<RecordData> getRecordsByGlobalMessage(GlobalFITMessage globalFITMessage) {
        List<RecordData> filtered = new ArrayList<>();
        for (RecordData rd : this.dataRecords) {
            if (globalFITMessage.equals(rd.getGlobalFITMessage())) {
                filtered.add(rd);
            }
        }
        return filtered;
    }

    public List<RecordData> getRecords() {
        return this.dataRecords;
    }

    public void generateOutgoingDataPayload(MessageWriter writer) {
        if (!this.canGenerateOutput) {
            throw new IllegalArgumentException("Generation of previously parsed FIT file not supported.");
        }
        MessageWriter temporary = new MessageWriter(writer.getLimit());
        temporary.setByteOrder(ByteOrder.LITTLE_ENDIAN);
        RecordDefinition prevDefinition = null;
        for (RecordData rd : this.dataRecords) {
            if (!rd.getRecordDefinition().equals(prevDefinition)) {
                rd.getRecordDefinition().generateOutgoingPayload(temporary);
                prevDefinition = rd.getRecordDefinition();
            }
            rd.generateOutgoingDataPayload(temporary);
        }
        this.header.setDataSize(temporary.getSize());
        this.header.generateOutgoingDataPayload(writer);
        writer.writeBytes(temporary.getBytes());
        writer.writeShort(ChecksumCalculator.computeCrc(writer.getBytes(), this.header.getHeaderSize(), writer.getBytes().length - this.header.getHeaderSize()));
    }

    public byte[] getOutgoingMessage() {
        int dataRecordsSize = Collection.EL.stream(this.dataRecords).mapToInt(new ToIntFunction() { // from class: id.icapps.savera.service.devices.garmin.fit.FitFile$$ExternalSyntheticLambda0
            @Override // java.util.function.ToIntFunction
            public final int applyAsInt(Object obj) {
                return FitFile.lambda$getOutgoingMessage$0((RecordData) obj);
            }
        }).sum();
        MessageWriter writer = new MessageWriter(dataRecordsSize + 14 + 2);
        generateOutgoingDataPayload(writer);
        return writer.getBytes();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ int lambda$getOutgoingMessage$0(RecordData r) {
        List<FieldDefinition> definitions = r.getRecordDefinition().getFieldDefinitions();
        int recordDefinitionOverhead = (definitions != null ? (definitions.size() * 3) + 1 : 0) + 5;
        int dataRecordOverhead = r.valueHolder.limit() + 1;
        return recordDefinitionOverhead + dataRecordOverhead;
    }

    public String toString() {
        return this.dataRecords.toString();
    }

    /* loaded from: classes7.dex */
    public static class Header {
        public static final int MAGIC = 1414088238;
        private int dataSize;
        private final boolean hasCRC;
        private final int headerSize;
        private final int profileVersion;
        private final int protocolVersion;

        public Header(boolean hasCRC, int protocolVersion, int profileVersion) {
            this(hasCRC, protocolVersion, profileVersion, 0);
        }

        public Header(boolean hasCRC, int protocolVersion, int profileVersion, int dataSize) {
            this.hasCRC = hasCRC;
            this.headerSize = hasCRC ? 14 : 12;
            this.protocolVersion = protocolVersion;
            this.profileVersion = profileVersion;
            this.dataSize = dataSize;
        }

        static Header parseIncomingHeader(GarminByteBufferReader garminByteBufferReader) {
            int incomingCrc;
            int headerSize = garminByteBufferReader.readByte();
            if (headerSize < 12) {
                throw new IllegalArgumentException("Too short header in FIT file.");
            }
            boolean hasCRC = headerSize == 14;
            int protocolVersion = garminByteBufferReader.readByte();
            int profileVersion = garminByteBufferReader.readShort();
            int dataSize = garminByteBufferReader.readInt();
            int magic = garminByteBufferReader.readInt();
            if (magic != 1414088238) {
                throw new IllegalArgumentException("Wrong magic header in FIT file");
            }
            if (hasCRC && (incomingCrc = garminByteBufferReader.readShort()) != 0 && incomingCrc != ChecksumCalculator.computeCrc(garminByteBufferReader.asReadOnlyBuffer(), 0, headerSize - 2)) {
                throw new IllegalArgumentException("Wrong CRC for header in FIT file");
            }
            return new Header(hasCRC, protocolVersion, profileVersion, dataSize);
        }

        public int getHeaderSize() {
            return this.headerSize;
        }

        public int getDataSize() {
            return this.dataSize;
        }

        public void setDataSize(int dataSize) {
            this.dataSize = dataSize;
        }

        public void generateOutgoingDataPayload(MessageWriter writer) {
            writer.setByteOrder(ByteOrder.LITTLE_ENDIAN);
            writer.writeByte(this.headerSize);
            writer.writeByte(this.protocolVersion);
            writer.writeShort(this.profileVersion);
            writer.writeInt(this.dataSize);
            writer.writeInt(MAGIC);
            if (this.hasCRC) {
                writer.writeShort(ChecksumCalculator.computeCrc(writer.getBytes(), 0, writer.getBytes().length));
            }
        }
    }
}
