package id.icapps.savera.capabilities.loyaltycards;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Currency;
import java.util.Date;
import java.util.Locale;
import org.apache.commons.lang3.builder.CompareToBuilder;

/* loaded from: classes3.dex */
public class LoyaltyCard implements Serializable, Comparable<LoyaltyCard> {
    private final boolean archived;
    private final BigDecimal balance;
    private final Currency balanceType;
    private final BarcodeFormat barcodeFormat;
    private final String barcodeId;
    private final String cardId;
    private final Integer color;
    private final Date expiry;

    /* renamed from: id, reason: collision with root package name */
    private final int f24id;
    private final long lastUsed;
    private final String name;
    private final String note;
    private final boolean starred;

    public LoyaltyCard(int id2, String name, String note, Date expiry, BigDecimal balance, Currency balanceType, String cardId, String barcodeId, BarcodeFormat barcodeFormat, Integer color, boolean starred, boolean archived, long lastUsed) {
        this.f24id = id2;
        this.name = name;
        this.note = note;
        this.expiry = expiry;
        this.balance = balance;
        this.balanceType = balanceType;
        this.cardId = cardId;
        this.barcodeId = barcodeId;
        this.barcodeFormat = barcodeFormat;
        this.color = color;
        this.starred = starred;
        this.archived = archived;
        this.lastUsed = lastUsed;
    }

    public int getId() {
        return this.f24id;
    }

    public String getName() {
        return this.name;
    }

    public String getNote() {
        return this.note;
    }

    public Date getExpiry() {
        return this.expiry;
    }

    public BigDecimal getBalance() {
        return this.balance;
    }

    public Currency getBalanceType() {
        return this.balanceType;
    }

    public String getCardId() {
        return this.cardId;
    }

    public String getBarcodeId() {
        return this.barcodeId;
    }

    public BarcodeFormat getBarcodeFormat() {
        return this.barcodeFormat;
    }

    public Integer getColor() {
        return this.color;
    }

    public boolean isStarred() {
        return this.starred;
    }

    public boolean isArchived() {
        return this.archived;
    }

    public long getLastUsed() {
        return this.lastUsed;
    }

    public String toString() {
        return String.format(Locale.ROOT, "LoyaltyCard{id=%s, name=%s, cardId=%s}", Integer.valueOf(this.f24id), this.name, this.cardId);
    }

    @Override // java.lang.Comparable
    public int compareTo(LoyaltyCard o) {
        return new CompareToBuilder().append(isStarred(), o.isStarred()).append(isArchived(), o.isArchived()).append(getName(), o.getName()).append(getCardId(), o.getCardId()).build().intValue();
    }
}
