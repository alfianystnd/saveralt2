package id.icapps.savera.activities.discovery;

import android.os.ParcelUuid;
import id.icapps.savera.impl.GBDeviceCandidate;
import id.icapps.savera.model.DeviceType;
import id.icapps.savera.util.DeviceHelper;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import p010j$.util.Objects;

/* loaded from: classes9.dex */
public final class GBScanEventProcessor implements Runnable {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) GBScanEventProcessor.class);
    private static final ParcelUuid ZERO_UUID = ParcelUuid.fromString("00000000-0000-0000-0000-000000000000");
    private final Callback callback;
    private final Map<String, GBDeviceCandidate> candidatesByAddress = new LinkedHashMap();
    private final BlockingQueue<String> eventsToProcessQueue = new LinkedBlockingQueue();
    private final Map<String, List<GBScanEvent>> eventsToProcessMap = new HashMap();
    private boolean discoverUnsupported = false;
    private volatile boolean running = false;
    private Thread thread = null;

    /* loaded from: classes9.dex */
    public interface Callback {
        void onDeviceChanged();
    }

    public GBScanEventProcessor(Callback callback) {
        this.callback = callback;
    }

    @Override // java.lang.Runnable
    public void run() {
        LOG.info("Device Found Processor Thread started.");
        while (this.running) {
            try {
                LOG.debug("Polling found devices queue, current size = {}", Integer.valueOf(this.eventsToProcessQueue.size()));
                String candidateAddress = this.eventsToProcessQueue.take();
                if (candidateAddress != null && processAllScanEvents(candidateAddress)) {
                    this.callback.onDeviceChanged();
                }
            } catch (InterruptedException e) {
                LOG.warn("Processing thread interrupted");
                Thread.currentThread().interrupt();
                return;
            }
        }
    }

    public void start() {
        if (this.running) {
            LOG.warn("Already running!");
            return;
        }
        this.running = true;
        this.thread = new Thread("Gadgetbridge Device Found Processor Thread") { // from class: id.icapps.savera.activities.discovery.GBScanEventProcessor.1
            @Override // java.lang.Thread, java.lang.Runnable
            public void run() {
                GBScanEventProcessor.this.run();
            }
        };
        this.thread.start();
    }

    public void stop() {
        this.running = false;
        if (this.thread != null) {
            this.thread.interrupt();
            this.thread = null;
        }
    }

    public void clear() {
        this.candidatesByAddress.clear();
        this.eventsToProcessMap.clear();
        this.eventsToProcessQueue.clear();
    }

    public void setDiscoverUnsupported(boolean discoverUnsupported) {
        this.discoverUnsupported = discoverUnsupported;
    }

    public List<GBDeviceCandidate> getDevices() {
        List<GBDeviceCandidate> ret = new ArrayList<>();
        synchronized (this.candidatesByAddress) {
            for (Map.Entry<String, GBDeviceCandidate> entry : this.candidatesByAddress.entrySet()) {
                ret.add(entry.getValue().m1174clone());
            }
        }
        return ret;
    }

    public void scheduleProcessing(GBScanEvent event) {
        LOG.debug("Scheduling {} for processing ({})", event.getDevice().getAddress(), event.getServiceUuids());
        String address = event.getDevice().getAddress();
        synchronized (this.eventsToProcessMap) {
            if (!this.eventsToProcessMap.containsKey(address)) {
                this.eventsToProcessMap.put(address, new LinkedList());
            }
            ((List) Objects.requireNonNull(this.eventsToProcessMap.get(address))).add(event);
        }
        try {
            this.eventsToProcessQueue.put(address);
        } catch (InterruptedException e) {
            LOG.error("Failed to put device on processing queue", (Throwable) e);
        }
    }

    private boolean processCandidate(GBDeviceCandidate candidate) {
        ParcelUuid[] uuids;
        LOG.debug("found device: {}, {}", candidate.getName(), candidate.getMacAddress());
        if (LOG.isDebugEnabled() && (uuids = candidate.getServiceUuids()) != null && uuids.length > 0) {
            for (ParcelUuid uuid : uuids) {
                LOG.debug("  supports uuid: " + uuid.toString());
            }
        }
        DeviceType deviceType = DeviceHelper.getInstance().resolveDeviceType(candidate, false);
        if (deviceType.isSupported() || this.discoverUnsupported) {
            synchronized (this.candidatesByAddress) {
                this.candidatesByAddress.put(candidate.getMacAddress(), candidate);
            }
        }
        return deviceType.isSupported();
    }

    private boolean processAllScanEvents(String address) {
        List<GBScanEvent> events;
        synchronized (this.eventsToProcessMap) {
            events = this.eventsToProcessMap.remove(address);
        }
        if (events == null || events.isEmpty()) {
            LOG.warn("Attempted to process {}, but found no events", address);
            return false;
        }
        LOG.debug("Processing {} events for {}", Integer.valueOf(events.size()), address);
        GBDeviceCandidate candidate = this.candidatesByAddress.get(address);
        String previousName = null;
        ParcelUuid[] previousUuids = null;
        boolean firstTime = false;
        if (candidate == null) {
            LOG.debug("Found {} for the first time", address);
            firstTime = true;
            GBScanEvent firstEvent = events.get(0);
            events.remove(0);
            candidate = new GBDeviceCandidate(firstEvent.getDevice(), firstEvent.getRssi(), firstEvent.getServiceUuids());
        } else {
            previousName = candidate.getName();
            previousUuids = candidate.getServiceUuids();
        }
        for (GBScanEvent event : events) {
            candidate.setRssi(event.getRssi());
            candidate.addUuids(event.getServiceUuids());
        }
        candidate.refreshNameIfUnknown();
        try {
            candidate.addUuids(candidate.getDevice().getUuids());
        } catch (SecurityException e) {
            LOG.error("SecurityException on candidate.getDevice().getUuids()");
        }
        if (!firstTime && Objects.equals(candidate.getName(), previousName) && Arrays.equals(candidate.getServiceUuids(), previousUuids)) {
            LOG.trace("Not reprocessing {} due to no changes", address);
            return false;
        }
        if (processCandidate(candidate)) {
            LOG.info("Device {} ({}) is supported as '{}' without scanning services", candidate.getDevice(), candidate.getName(), DeviceHelper.getInstance().resolveDeviceType(candidate, false));
            return true;
        }
        if (candidate.getServiceUuids().length == 0 || (candidate.getServiceUuids().length == 1 && candidate.getServiceUuids()[0].equals(ZERO_UUID))) {
            LOG.debug("Fetching uuids for {} with sdp", candidate.getDevice().getAddress());
            try {
                candidate.getDevice().fetchUuidsWithSdp();
            } catch (SecurityException e2) {
                LOG.error("SecurityException on candidate.getDevice().fetchUuidsWithSdp()");
            }
        }
        return true;
    }
}
