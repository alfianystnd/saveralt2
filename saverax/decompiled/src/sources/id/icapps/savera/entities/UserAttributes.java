package id.icapps.savera.entities;

import id.icapps.savera.model.ValidByDate;
import java.util.Date;

/* loaded from: classes9.dex */
public class UserAttributes implements ValidByDate {
    private int heightCM;

    /* renamed from: id, reason: collision with root package name */
    private Long f191id;
    private Integer sleepGoalHPD;
    private Integer stepsGoalSPD;
    private long userId;
    private Date validFromUTC;
    private Date validToUTC;
    private int weightKG;

    public UserAttributes() {
    }

    public UserAttributes(Long id2) {
        this.f191id = id2;
    }

    public UserAttributes(Long id2, int heightCM, int weightKG, Integer sleepGoalHPD, Integer stepsGoalSPD, Date validFromUTC, Date validToUTC, long userId) {
        this.f191id = id2;
        this.heightCM = heightCM;
        this.weightKG = weightKG;
        this.sleepGoalHPD = sleepGoalHPD;
        this.stepsGoalSPD = stepsGoalSPD;
        this.validFromUTC = validFromUTC;
        this.validToUTC = validToUTC;
        this.userId = userId;
    }

    public Long getId() {
        return this.f191id;
    }

    public void setId(Long id2) {
        this.f191id = id2;
    }

    public int getHeightCM() {
        return this.heightCM;
    }

    public void setHeightCM(int heightCM) {
        this.heightCM = heightCM;
    }

    public int getWeightKG() {
        return this.weightKG;
    }

    public void setWeightKG(int weightKG) {
        this.weightKG = weightKG;
    }

    public Integer getSleepGoalHPD() {
        return this.sleepGoalHPD;
    }

    public void setSleepGoalHPD(Integer sleepGoalHPD) {
        this.sleepGoalHPD = sleepGoalHPD;
    }

    public Integer getStepsGoalSPD() {
        return this.stepsGoalSPD;
    }

    public void setStepsGoalSPD(Integer stepsGoalSPD) {
        this.stepsGoalSPD = stepsGoalSPD;
    }

    @Override // id.icapps.savera.model.ValidByDate
    public Date getValidFromUTC() {
        return this.validFromUTC;
    }

    public void setValidFromUTC(Date validFromUTC) {
        this.validFromUTC = validFromUTC;
    }

    @Override // id.icapps.savera.model.ValidByDate
    public Date getValidToUTC() {
        return this.validToUTC;
    }

    public void setValidToUTC(Date validToUTC) {
        this.validToUTC = validToUTC;
    }

    public long getUserId() {
        return this.userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }
}
