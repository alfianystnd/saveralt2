package id.icapps.savera.devices;

import de.greenrobot.dao.query.QueryBuilder;
import de.greenrobot.dao.query.WhereCondition;
import id.icapps.savera.GBApplication;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.devices.WorkoutVo2MaxSampleProvider;
import id.icapps.savera.entities.BaseActivitySummary;
import id.icapps.savera.entities.BaseActivitySummaryDao;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.Device;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.ActivityKind;
import id.icapps.savera.model.ActivitySummaryData;
import id.icapps.savera.model.ActivitySummaryEntries;
import id.icapps.savera.model.ActivitySummaryParser;
import id.icapps.savera.model.Vo2MaxSample;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import p010j$.util.Collection;
import p010j$.util.Objects;
import p010j$.util.function.Function$CC;
import p010j$.util.function.Predicate$CC;
import p010j$.util.stream.Collectors;

/* loaded from: classes3.dex */
public class WorkoutVo2MaxSampleProvider implements Vo2MaxSampleProvider<Vo2MaxSample> {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) WorkoutVo2MaxSampleProvider.class);
    private final GBDevice device;
    private final DaoSession session;

    public WorkoutVo2MaxSampleProvider(GBDevice device, DaoSession session) {
        this.device = device;
        this.session = session;
    }

    @Override // id.icapps.savera.devices.TimeSampleProvider
    public List<Vo2MaxSample> getAllSamples(long timestampFrom, long timestampTo) {
        BaseActivitySummaryDao summaryDao = this.session.getBaseActivitySummaryDao();
        Device dbDevice = DBHelper.findDevice(this.device, this.session);
        if (dbDevice == null) {
            return Collections.emptyList();
        }
        DeviceCoordinator coordinator = this.device.getDeviceCoordinator();
        QueryBuilder<BaseActivitySummary> qb = summaryDao.queryBuilder();
        qb.where(BaseActivitySummaryDao.Properties.DeviceId.m411eq(dbDevice.getId()), new WhereCondition[0]).where(BaseActivitySummaryDao.Properties.StartTime.m413gt(new Date(timestampFrom)), new WhereCondition[0]).where(BaseActivitySummaryDao.Properties.StartTime.m417lt(new Date(timestampTo)), new WhereCondition[0]).orderAsc(BaseActivitySummaryDao.Properties.StartTime);
        List<BaseActivitySummary> samples = qb.build().list();
        summaryDao.detachAll();
        fillSummaryData(coordinator, samples);
        return (List) Collection.EL.stream(samples).map(new Function() { // from class: id.icapps.savera.devices.WorkoutVo2MaxSampleProvider$$ExternalSyntheticLambda0
            @Override // java.util.function.Function
            public /* synthetic */ Function andThen(Function function) {
                return Function$CC.$default$andThen(this, function);
            }

            @Override // java.util.function.Function
            public final Object apply(Object obj) {
                return WorkoutVo2MaxSampleProvider.GarminVo2maxSample.fromActivitySummary((BaseActivitySummary) obj);
            }

            @Override // java.util.function.Function
            public /* synthetic */ Function compose(Function function) {
                return Function$CC.$default$compose(this, function);
            }
        }).filter(new Predicate() { // from class: id.icapps.savera.devices.WorkoutVo2MaxSampleProvider$$ExternalSyntheticLambda1
            @Override // java.util.function.Predicate
            public /* synthetic */ Predicate and(Predicate predicate) {
                return Predicate$CC.$default$and(this, predicate);
            }

            @Override // java.util.function.Predicate
            public /* synthetic */ Predicate negate() {
                return Predicate$CC.$default$negate(this);
            }

            @Override // java.util.function.Predicate
            /* renamed from: or */
            public /* synthetic */ Predicate mo298or(Predicate predicate) {
                return Predicate$CC.$default$or(this, predicate);
            }

            @Override // java.util.function.Predicate
            public final boolean test(Object obj) {
                return Objects.nonNull((WorkoutVo2MaxSampleProvider.GarminVo2maxSample) obj);
            }
        }).collect(Collectors.toList());
    }

    @Override // id.icapps.savera.devices.TimeSampleProvider
    public void addSample(Vo2MaxSample timeSample) {
        throw new UnsupportedOperationException("Read-only sample provider");
    }

    @Override // id.icapps.savera.devices.TimeSampleProvider
    public void addSamples(List<Vo2MaxSample> timeSamples) {
        throw new UnsupportedOperationException("Read-only sample provider");
    }

    @Override // id.icapps.savera.devices.TimeSampleProvider
    public Vo2MaxSample createSample() {
        throw new UnsupportedOperationException("Read-only sample provider");
    }

    @Override // id.icapps.savera.devices.Vo2MaxSampleProvider
    public Vo2MaxSample getLatestSample(Vo2MaxSample.Type type, long until) {
        BaseActivitySummaryDao summaryDao = this.session.getBaseActivitySummaryDao();
        Device dbDevice = DBHelper.findDevice(this.device, this.session);
        if (dbDevice == null) {
            return null;
        }
        DeviceCoordinator coordinator = this.device.getDeviceCoordinator();
        QueryBuilder<BaseActivitySummary> qb = summaryDao.queryBuilder();
        addWhereFilter(coordinator, qb, type);
        if (until != 0) {
            qb.where(BaseActivitySummaryDao.Properties.StartTime.m416le(new Date(until)), new WhereCondition[0]);
        }
        qb.where(BaseActivitySummaryDao.Properties.DeviceId.m411eq(dbDevice.getId()), new WhereCondition[0]).orderDesc(BaseActivitySummaryDao.Properties.StartTime).limit(1);
        List<BaseActivitySummary> samples = qb.build().list();
        summaryDao.detachAll();
        fillSummaryData(coordinator, samples);
        if (samples.isEmpty()) {
            return null;
        }
        return GarminVo2maxSample.fromActivitySummary(samples.get(0));
    }

    private static void addWhereFilter(DeviceCoordinator coordinator, QueryBuilder<BaseActivitySummary> qb, Vo2MaxSample.Type type) {
        List<Integer> codes = new ArrayList<>();
        if (coordinator.supportsVO2MaxRunning() && (type == Vo2MaxSample.Type.ANY || type == Vo2MaxSample.Type.RUNNING)) {
            codes.addAll(Arrays.asList(Integer.valueOf(ActivityKind.INDOOR_RUNNING.getCode()), Integer.valueOf(ActivityKind.OUTDOOR_RUNNING.getCode()), Integer.valueOf(ActivityKind.CROSS_COUNTRY_RUNNING.getCode()), Integer.valueOf(ActivityKind.RUNNING.getCode())));
        }
        if (coordinator.supportsVO2MaxCycling() && (type == Vo2MaxSample.Type.ANY || type == Vo2MaxSample.Type.CYCLING)) {
            codes.addAll(Arrays.asList(Integer.valueOf(ActivityKind.CYCLING.getCode()), Integer.valueOf(ActivityKind.INDOOR_CYCLING.getCode()), Integer.valueOf(ActivityKind.HANDCYCLING.getCode()), Integer.valueOf(ActivityKind.HANDCYCLING_INDOOR.getCode()), Integer.valueOf(ActivityKind.OUTDOOR_CYCLING.getCode())));
        }
        qb.where(BaseActivitySummaryDao.Properties.ActivityKind.m414in(codes), new WhereCondition[0]);
    }

    private void fillSummaryData(DeviceCoordinator coordinator, java.util.Collection<BaseActivitySummary> summaries) {
        ActivitySummaryParser activitySummaryParser = coordinator.getActivitySummaryParser(this.device, GBApplication.getContext());
        for (BaseActivitySummary summary : summaries) {
            if (summary.getSummaryData() == null) {
                activitySummaryParser.parseBinaryData(summary, true);
            }
        }
    }

    @Override // id.icapps.savera.devices.TimeSampleProvider
    public Vo2MaxSample getLatestSample() {
        return getLatestSample(Vo2MaxSample.Type.ANY, 0L);
    }

    @Override // id.icapps.savera.devices.TimeSampleProvider
    public Vo2MaxSample getFirstSample() {
        BaseActivitySummaryDao summaryDao = this.session.getBaseActivitySummaryDao();
        Device dbDevice = DBHelper.findDevice(this.device, this.session);
        if (dbDevice == null) {
            return null;
        }
        QueryBuilder<BaseActivitySummary> qb = summaryDao.queryBuilder();
        qb.where(BaseActivitySummaryDao.Properties.DeviceId.m411eq(dbDevice.getId()), new WhereCondition[0]).orderAsc(BaseActivitySummaryDao.Properties.StartTime).limit(1);
        List<BaseActivitySummary> samples = qb.build().list();
        summaryDao.detachAll();
        if (samples.isEmpty()) {
            return null;
        }
        return GarminVo2maxSample.fromActivitySummary(samples.get(0));
    }

    /* loaded from: classes3.dex */
    public static class GarminVo2maxSample implements Vo2MaxSample {
        private final long timestamp;
        private final Vo2MaxSample.Type type;
        private final float value;

        public GarminVo2maxSample(long timestamp, Vo2MaxSample.Type type, float value) {
            this.timestamp = timestamp;
            this.type = type;
            this.value = value;
        }

        @Override // id.icapps.savera.model.TimeSample
        public long getTimestamp() {
            return this.timestamp;
        }

        @Override // id.icapps.savera.model.Vo2MaxSample
        public Vo2MaxSample.Type getType() {
            return this.type;
        }

        @Override // id.icapps.savera.model.Vo2MaxSample
        public float getValue() {
            return this.value;
        }

        public static GarminVo2maxSample fromActivitySummary(BaseActivitySummary summary) {
            ActivitySummaryData summaryData;
            Vo2MaxSample.Type type;
            String summaryDataJson = summary.getSummaryData();
            if (summaryDataJson == null || !summaryDataJson.contains(ActivitySummaryEntries.MAXIMUM_OXYGEN_UPTAKE) || (summaryData = ActivitySummaryData.fromJson(summaryDataJson)) == null) {
                return null;
            }
            double value = summaryData.getNumber(ActivitySummaryEntries.MAXIMUM_OXYGEN_UPTAKE, 0).doubleValue();
            if (value == 0.0d) {
                return null;
            }
            switch (ActivityKind.fromCode(summary.getActivityKind())) {
                case INDOOR_RUNNING:
                case OUTDOOR_RUNNING:
                case CROSS_COUNTRY_RUNNING:
                case RUNNING:
                    type = Vo2MaxSample.Type.RUNNING;
                    break;
                case CYCLING:
                case INDOOR_CYCLING:
                case HANDCYCLING:
                case HANDCYCLING_INDOOR:
                case MOTORCYCLING:
                case OUTDOOR_CYCLING:
                    type = Vo2MaxSample.Type.CYCLING;
                    break;
                default:
                    type = Vo2MaxSample.Type.ANY;
                    break;
            }
            return new GarminVo2maxSample(summary.getStartTime().getTime(), type, (float) value);
        }
    }
}
