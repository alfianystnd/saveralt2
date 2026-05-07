package id.icapps.savera.entities;

import de.greenrobot.dao.DaoException;

/* loaded from: classes9.dex */
public class HuaweiWorkoutSummarySample {
    private short avgStrokeRate;
    private short avgSwolf;
    private int calories;
    private transient DaoSession daoSession;
    private Device device;
    private long deviceId;
    private Long device__resolvedKey;
    private int distance;
    private int duration;
    private Integer elevationGain;
    private Integer elevationLoss;
    private int endTimestamp;
    private String gpxFileLocation;
    private short laps;
    private Integer maxAltitude;
    private byte maxHeartRatePeak;
    private Integer minAltitude;
    private byte minHeartRatePeak;
    private transient HuaweiWorkoutSummarySampleDao myDao;
    private short poolLength;
    private byte[] rawData;
    private byte[] recoveryHeartRates;
    private short recoveryTime;
    private int startTimestamp;
    private byte status;
    private int stepCount;
    private short strokes;
    private int totalTime;
    private byte type;
    private User user;
    private long userId;
    private Long user__resolvedKey;
    private int workoutAerobicEffect;
    private byte workoutAnaerobicEffect;
    private Long workoutId;
    private int workoutLoad;
    private short workoutNumber;

    public HuaweiWorkoutSummarySample() {
    }

    public HuaweiWorkoutSummarySample(Long workoutId) {
        this.workoutId = workoutId;
    }

    public HuaweiWorkoutSummarySample(Long workoutId, long deviceId, long userId, short workoutNumber, byte status, int startTimestamp, int endTimestamp, int calories, int distance, int stepCount, int totalTime, int duration, byte type, short strokes, short avgStrokeRate, short poolLength, short laps, short avgSwolf, byte[] rawData, String gpxFileLocation, Integer maxAltitude, Integer minAltitude, Integer elevationGain, Integer elevationLoss, int workoutLoad, int workoutAerobicEffect, byte workoutAnaerobicEffect, short recoveryTime, byte minHeartRatePeak, byte maxHeartRatePeak, byte[] recoveryHeartRates) {
        this.workoutId = workoutId;
        this.deviceId = deviceId;
        this.userId = userId;
        this.workoutNumber = workoutNumber;
        this.status = status;
        this.startTimestamp = startTimestamp;
        this.endTimestamp = endTimestamp;
        this.calories = calories;
        this.distance = distance;
        this.stepCount = stepCount;
        this.totalTime = totalTime;
        this.duration = duration;
        this.type = type;
        this.strokes = strokes;
        this.avgStrokeRate = avgStrokeRate;
        this.poolLength = poolLength;
        this.laps = laps;
        this.avgSwolf = avgSwolf;
        this.rawData = rawData;
        this.gpxFileLocation = gpxFileLocation;
        this.maxAltitude = maxAltitude;
        this.minAltitude = minAltitude;
        this.elevationGain = elevationGain;
        this.elevationLoss = elevationLoss;
        this.workoutLoad = workoutLoad;
        this.workoutAerobicEffect = workoutAerobicEffect;
        this.workoutAnaerobicEffect = workoutAnaerobicEffect;
        this.recoveryTime = recoveryTime;
        this.minHeartRatePeak = minHeartRatePeak;
        this.maxHeartRatePeak = maxHeartRatePeak;
        this.recoveryHeartRates = recoveryHeartRates;
    }

    public void __setDaoSession(DaoSession daoSession) {
        this.daoSession = daoSession;
        this.myDao = daoSession != null ? daoSession.getHuaweiWorkoutSummarySampleDao() : null;
    }

    public Long getWorkoutId() {
        return this.workoutId;
    }

    public void setWorkoutId(Long workoutId) {
        this.workoutId = workoutId;
    }

    public long getDeviceId() {
        return this.deviceId;
    }

    public void setDeviceId(long deviceId) {
        this.deviceId = deviceId;
    }

    public long getUserId() {
        return this.userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public short getWorkoutNumber() {
        return this.workoutNumber;
    }

    public void setWorkoutNumber(short workoutNumber) {
        this.workoutNumber = workoutNumber;
    }

    public byte getStatus() {
        return this.status;
    }

    public void setStatus(byte status) {
        this.status = status;
    }

    public int getStartTimestamp() {
        return this.startTimestamp;
    }

    public void setStartTimestamp(int startTimestamp) {
        this.startTimestamp = startTimestamp;
    }

    public int getEndTimestamp() {
        return this.endTimestamp;
    }

    public void setEndTimestamp(int endTimestamp) {
        this.endTimestamp = endTimestamp;
    }

    public int getCalories() {
        return this.calories;
    }

    public void setCalories(int calories) {
        this.calories = calories;
    }

    public int getDistance() {
        return this.distance;
    }

    public void setDistance(int distance) {
        this.distance = distance;
    }

    public int getStepCount() {
        return this.stepCount;
    }

    public void setStepCount(int stepCount) {
        this.stepCount = stepCount;
    }

    public int getTotalTime() {
        return this.totalTime;
    }

    public void setTotalTime(int totalTime) {
        this.totalTime = totalTime;
    }

    public int getDuration() {
        return this.duration;
    }

    public void setDuration(int duration) {
        this.duration = duration;
    }

    public byte getType() {
        return this.type;
    }

    public void setType(byte type) {
        this.type = type;
    }

    public short getStrokes() {
        return this.strokes;
    }

    public void setStrokes(short strokes) {
        this.strokes = strokes;
    }

    public short getAvgStrokeRate() {
        return this.avgStrokeRate;
    }

    public void setAvgStrokeRate(short avgStrokeRate) {
        this.avgStrokeRate = avgStrokeRate;
    }

    public short getPoolLength() {
        return this.poolLength;
    }

    public void setPoolLength(short poolLength) {
        this.poolLength = poolLength;
    }

    public short getLaps() {
        return this.laps;
    }

    public void setLaps(short laps) {
        this.laps = laps;
    }

    public short getAvgSwolf() {
        return this.avgSwolf;
    }

    public void setAvgSwolf(short avgSwolf) {
        this.avgSwolf = avgSwolf;
    }

    public byte[] getRawData() {
        return this.rawData;
    }

    public void setRawData(byte[] rawData) {
        this.rawData = rawData;
    }

    public String getGpxFileLocation() {
        return this.gpxFileLocation;
    }

    public void setGpxFileLocation(String gpxFileLocation) {
        this.gpxFileLocation = gpxFileLocation;
    }

    public Integer getMaxAltitude() {
        return this.maxAltitude;
    }

    public void setMaxAltitude(Integer maxAltitude) {
        this.maxAltitude = maxAltitude;
    }

    public Integer getMinAltitude() {
        return this.minAltitude;
    }

    public void setMinAltitude(Integer minAltitude) {
        this.minAltitude = minAltitude;
    }

    public Integer getElevationGain() {
        return this.elevationGain;
    }

    public void setElevationGain(Integer elevationGain) {
        this.elevationGain = elevationGain;
    }

    public Integer getElevationLoss() {
        return this.elevationLoss;
    }

    public void setElevationLoss(Integer elevationLoss) {
        this.elevationLoss = elevationLoss;
    }

    public int getWorkoutLoad() {
        return this.workoutLoad;
    }

    public void setWorkoutLoad(int workoutLoad) {
        this.workoutLoad = workoutLoad;
    }

    public int getWorkoutAerobicEffect() {
        return this.workoutAerobicEffect;
    }

    public void setWorkoutAerobicEffect(int workoutAerobicEffect) {
        this.workoutAerobicEffect = workoutAerobicEffect;
    }

    public byte getWorkoutAnaerobicEffect() {
        return this.workoutAnaerobicEffect;
    }

    public void setWorkoutAnaerobicEffect(byte workoutAnaerobicEffect) {
        this.workoutAnaerobicEffect = workoutAnaerobicEffect;
    }

    public short getRecoveryTime() {
        return this.recoveryTime;
    }

    public void setRecoveryTime(short recoveryTime) {
        this.recoveryTime = recoveryTime;
    }

    public byte getMinHeartRatePeak() {
        return this.minHeartRatePeak;
    }

    public void setMinHeartRatePeak(byte minHeartRatePeak) {
        this.minHeartRatePeak = minHeartRatePeak;
    }

    public byte getMaxHeartRatePeak() {
        return this.maxHeartRatePeak;
    }

    public void setMaxHeartRatePeak(byte maxHeartRatePeak) {
        this.maxHeartRatePeak = maxHeartRatePeak;
    }

    public byte[] getRecoveryHeartRates() {
        return this.recoveryHeartRates;
    }

    public void setRecoveryHeartRates(byte[] recoveryHeartRates) {
        this.recoveryHeartRates = recoveryHeartRates;
    }

    public Device getDevice() {
        long __key = this.deviceId;
        if (this.device__resolvedKey == null || !this.device__resolvedKey.equals(Long.valueOf(__key))) {
            if (this.daoSession == null) {
                throw new DaoException("Entity is detached from DAO context");
            }
            DeviceDao targetDao = this.daoSession.getDeviceDao();
            Device deviceNew = targetDao.load(Long.valueOf(__key));
            synchronized (this) {
                this.device = deviceNew;
                this.device__resolvedKey = Long.valueOf(__key);
            }
        }
        return this.device;
    }

    public void setDevice(Device device) {
        if (device == null) {
            throw new DaoException("To-one property 'deviceId' has not-null constraint; cannot set to-one to null");
        }
        synchronized (this) {
            this.device = device;
            this.deviceId = device.getId().longValue();
            this.device__resolvedKey = Long.valueOf(this.deviceId);
        }
    }

    public User getUser() {
        long __key = this.userId;
        if (this.user__resolvedKey == null || !this.user__resolvedKey.equals(Long.valueOf(__key))) {
            if (this.daoSession == null) {
                throw new DaoException("Entity is detached from DAO context");
            }
            UserDao targetDao = this.daoSession.getUserDao();
            User userNew = targetDao.load(Long.valueOf(__key));
            synchronized (this) {
                this.user = userNew;
                this.user__resolvedKey = Long.valueOf(__key);
            }
        }
        return this.user;
    }

    public void setUser(User user) {
        if (user == null) {
            throw new DaoException("To-one property 'userId' has not-null constraint; cannot set to-one to null");
        }
        synchronized (this) {
            this.user = user;
            this.userId = user.getId().longValue();
            this.user__resolvedKey = Long.valueOf(this.userId);
        }
    }

    public void delete() {
        if (this.myDao == null) {
            throw new DaoException("Entity is detached from DAO context");
        }
        this.myDao.delete(this);
    }

    public void update() {
        if (this.myDao == null) {
            throw new DaoException("Entity is detached from DAO context");
        }
        this.myDao.update(this);
    }

    public void refresh() {
        if (this.myDao == null) {
            throw new DaoException("Entity is detached from DAO context");
        }
        this.myDao.refresh(this);
    }
}
