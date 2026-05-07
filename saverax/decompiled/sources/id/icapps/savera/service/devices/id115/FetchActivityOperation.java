package id.icapps.savera.service.devices.id115;

import id.icapps.savera.GBApplication;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.devices.id115.ID115SampleProvider;
import id.icapps.savera.entities.ID115ActivitySample;
import id.icapps.savera.model.ActivityKind;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.util.C2505GB;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.GregorianCalendar;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes5.dex */
public class FetchActivityOperation extends AbstractID115Operation {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) FetchActivityOperation.class);
    private byte expectedCmd;
    private byte expectedSeq;
    private ArrayList<byte[]> packets;

    /* JADX INFO: Access modifiers changed from: protected */
    public FetchActivityOperation(ID115Support support) {
        super(support);
    }

    @Override // id.icapps.savera.service.devices.id115.AbstractID115Operation
    boolean isHealthOperation() {
        return true;
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEOperation
    protected void doPerform() throws IOException {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        outputStream.write(8);
        outputStream.write(3);
        outputStream.write(1);
        outputStream.write(0);
        outputStream.write(0);
        byte[] cmd = outputStream.toByteArray();
        this.expectedCmd = (byte) 3;
        this.expectedSeq = (byte) 1;
        this.packets = new ArrayList<>();
        TransactionBuilder builder = performInitialized("send activity fetch request");
        builder.write(this.controlCharacteristic, cmd);
        builder.queue(getQueue());
    }

    @Override // id.icapps.savera.service.devices.id115.AbstractID115Operation
    void handleResponse(byte[] data) {
        if (!isOperationRunning()) {
            LOG.error("ignoring notification because operation is not running. Data length: {}", Integer.valueOf(data.length));
            getSupport().logMessageContent(data);
            return;
        }
        if (data.length < 4) {
            LOG.warn("short GATT response");
            return;
        }
        if (data[0] == 8) {
            if (data[1] == -18) {
                LOG.info("Activity data transfer has finished.");
                parseAndStore();
                operationFinished();
            } else if (data[1] != this.expectedCmd || data[2] != this.expectedSeq) {
                C2505GB.toast(getContext(), "Error fetching ID115 activity data, you may need to connect and disconnect", 1, 3);
                operationFinished();
            } else {
                this.expectedSeq = (byte) (this.expectedSeq + 1);
                byte[] payload = new byte[data.length - 4];
                System.arraycopy(data, 4, payload, 0, payload.length);
                this.packets.add(payload);
            }
        }
    }

    void parseAndStore() {
        DBHandler dbHandler;
        Throwable th;
        if (this.packets.size() <= 1) {
            return;
        }
        int i = 0;
        byte[] header = this.packets.get(0);
        int year = (header[0] & 255) | ((header[1] & 255) << 8);
        int month = header[2] & 255;
        int day = header[3] & 255;
        int sampleDurationMinutes = header[6] & 255;
        Calendar calendar = new GregorianCalendar(year, month - 1, day);
        int ts = (int) (calendar.getTimeInMillis() / 1000);
        int dt = sampleDurationMinutes * 60;
        ArrayList<ID115ActivitySample> samples = new ArrayList<>();
        int ts2 = ts;
        int ts3 = 2;
        while (ts3 < this.packets.size()) {
            byte[] packet = this.packets.get(ts3);
            int j = 0;
            while (j <= packet.length - 5) {
                byte[] sampleData = new byte[5];
                System.arraycopy(packet, j, sampleData, i, sampleData.length);
                ID115ActivitySample sample = parseSample(sampleData);
                if (sample != null) {
                    sample.setTimestamp(ts2);
                    sample.setRawKind(ActivityKind.ACTIVITY.getCode());
                    samples.add(sample);
                }
                ts2 += dt;
                j += 5;
                i = 0;
            }
            ts3++;
            i = 0;
        }
        try {
            dbHandler = GBApplication.acquireDB();
        } catch (Exception e) {
            ex = e;
        }
        try {
            try {
                ID115ActivitySample[] sampleArray = (ID115ActivitySample[]) samples.toArray(new ID115ActivitySample[0]);
                long userId = DBHelper.getUser(dbHandler.getDaoSession()).getId().longValue();
                long deviceId = DBHelper.getDevice(getDevice(), dbHandler.getDaoSession()).getId().longValue();
                int length = sampleArray.length;
                int i2 = 0;
                while (i2 < length) {
                    ID115ActivitySample sample2 = sampleArray[i2];
                    int i3 = length;
                    sample2.setUserId(userId);
                    byte[] header2 = header;
                    int year2 = year;
                    long deviceId2 = deviceId;
                    try {
                        sample2.setDeviceId(deviceId2);
                        i2++;
                        deviceId = deviceId2;
                        length = i3;
                        header = header2;
                        year = year2;
                    } catch (Throwable th2) {
                        th = th2;
                        if (dbHandler == null) {
                            throw th;
                        }
                        try {
                            dbHandler.close();
                            throw th;
                        } catch (Throwable th3) {
                            th.addSuppressed(th3);
                            throw th;
                        }
                    }
                }
                ID115SampleProvider provider = new ID115SampleProvider(getDevice(), dbHandler.getDaoSession());
                provider.addGBActivitySamples(sampleArray);
                if (dbHandler != null) {
                    dbHandler.close();
                }
            } catch (Throwable th4) {
                th = th4;
            }
        } catch (Exception e2) {
            ex = e2;
            C2505GB.toast(getContext(), "Error saving activity data: " + ex.getLocalizedMessage(), 1, 3);
        }
    }

    ID115ActivitySample parseSample(byte[] data) {
        int d01 = ((data[1] & 255) << 8) | (data[0] & 255);
        int d12 = (data[1] & 255) | ((data[2] & 255) << 8);
        int d23 = (data[2] & 255) | ((data[3] & 255) << 8);
        int d34 = (data[3] & 255) | ((data[4] & 255) << 8);
        int stepCount = (d01 >> 2) & 4095;
        int activeTime = (d12 >> 6) & 15;
        int calories = (d23 >> 2) & 1023;
        int distance = d34 >> 4;
        if (stepCount == 0) {
            return null;
        }
        ID115ActivitySample sample = new ID115ActivitySample();
        sample.setSteps(stepCount);
        sample.setActiveTimeMinutes(Integer.valueOf(activeTime));
        sample.setCaloriesBurnt(Integer.valueOf(calories));
        sample.setDistanceMeters(Integer.valueOf(distance));
        return sample;
    }
}
