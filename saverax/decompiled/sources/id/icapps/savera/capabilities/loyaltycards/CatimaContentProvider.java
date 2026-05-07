package id.icapps.savera.capabilities.loyaltycards;

import android.content.ContentResolver;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes3.dex */
public class CatimaContentProvider {
    private final Uri cardGroupsUri;
    private final Uri cardsUri;
    private final Uri groupsUri;
    private final Context mContext;
    private final String readPermission;
    private final Uri versionUri;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) CatimaContentProvider.class);
    public static final List<String> KNOWN_PACKAGES = new ArrayList<String>() { // from class: id.icapps.savera.capabilities.loyaltycards.CatimaContentProvider.1
        {
            add("me.hackerchick.catima");
            add("me.hackerchick.catima.debug");
        }
    };

    /* loaded from: classes3.dex */
    public static class LoyaltyCardDbGroups {

        /* renamed from: ID */
        public static final String f394ID = "_id";
        public static final String ORDER = "orderId";
        public static final String TABLE = "groups";
    }

    /* loaded from: classes3.dex */
    public static class LoyaltyCardDbIds {
        public static final String ARCHIVE_STATUS = "archive";
        public static final String BALANCE = "balance";
        public static final String BALANCE_TYPE = "balancetype";
        public static final String BARCODE_ID = "barcodeid";
        public static final String BARCODE_TYPE = "barcodetype";
        public static final String CARD_ID = "cardid";
        public static final String EXPIRY = "expiry";
        public static final String HEADER_COLOR = "headercolor";
        public static final String HEADER_TEXT_COLOR = "headertextcolor";

        /* renamed from: ID */
        public static final String f395ID = "_id";
        public static final String LAST_USED = "lastused";
        public static final String NOTE = "note";
        public static final String STAR_STATUS = "starstatus";
        public static final String STORE = "store";
        public static final String TABLE = "cards";
        public static final String ZOOM_LEVEL = "zoomlevel";
    }

    /* loaded from: classes3.dex */
    public static class LoyaltyCardDbIdsGroups {
        public static final String TABLE = "cardsGroups";
        public static final String cardID = "cardId";
        public static final String groupID = "groupId";
    }

    public CatimaContentProvider(Context context, String catimaPackageName) {
        this.mContext = context;
        String catimaAuthority = catimaPackageName + ".contentprovider.cards";
        this.versionUri = Uri.parse(String.format(Locale.ROOT, "content://%s/version", catimaAuthority));
        this.cardsUri = Uri.parse(String.format(Locale.ROOT, "content://%s/cards", catimaAuthority));
        this.groupsUri = Uri.parse(String.format(Locale.ROOT, "content://%s/groups", catimaAuthority));
        this.cardGroupsUri = Uri.parse(String.format(Locale.ROOT, "content://%s/card_groups", catimaAuthority));
        this.readPermission = String.format(Locale.ROOT, "%s.READ_CARDS", catimaPackageName);
    }

    public String getReadPermission() {
        return this.readPermission;
    }

    public boolean isCatimaCompatible() {
        ContentResolver contentResolver = this.mContext.getContentResolver();
        try {
            Cursor cursor = contentResolver.query(this.versionUri, null, null, null, null);
            if (cursor != null) {
                try {
                    if (cursor.getCount() != 0) {
                        cursor.moveToNext();
                        int major = cursor.getInt(cursor.getColumnIndexOrThrow("major"));
                        int minor = cursor.getInt(cursor.getColumnIndexOrThrow("minor"));
                        LOG.info("Got catima content provider version: {}.{}", Integer.valueOf(major), Integer.valueOf(minor));
                        boolean z = major == 1;
                        if (cursor != null) {
                            cursor.close();
                        }
                        return z;
                    }
                } finally {
                }
            }
            LOG.warn("Catima content provider version not found");
            if (cursor != null) {
                cursor.close();
            }
            return false;
        } catch (Exception e) {
            LOG.error("Failed to get content provider version from Catima", (Throwable) e);
            return false;
        }
    }

    public List<LoyaltyCard> getCards() {
        List<LoyaltyCard> cards = new ArrayList<>();
        ContentResolver contentResolver = this.mContext.getContentResolver();
        try {
            Cursor cursor = contentResolver.query(this.cardsUri, null, null, null, null);
            if (cursor != null) {
                try {
                    if (cursor.getCount() != 0) {
                        while (cursor.moveToNext()) {
                            LoyaltyCard loyaltyCard = toLoyaltyCard(cursor);
                            cards.add(loyaltyCard);
                        }
                        if (cursor != null) {
                            cursor.close();
                        }
                        return cards;
                    }
                } finally {
                }
            }
            LOG.debug("No cards found");
            if (cursor != null) {
                cursor.close();
            }
            return cards;
        } catch (Exception e) {
            LOG.error("Failed to list cards from Catima", (Throwable) e);
            return cards;
        }
    }

    public List<String> getGroups() {
        List<String> groups = new ArrayList<>();
        ContentResolver contentResolver = this.mContext.getContentResolver();
        try {
            Cursor cursor = contentResolver.query(this.groupsUri, null, null, null, null);
            if (cursor != null) {
                try {
                    if (cursor.getCount() != 0) {
                        while (cursor.moveToNext()) {
                            String groupId = cursor.getString(cursor.getColumnIndexOrThrow("_id"));
                            groups.add(groupId);
                        }
                        if (cursor != null) {
                            cursor.close();
                        }
                        return groups;
                    }
                } finally {
                }
            }
            LOG.debug("No groups found");
            if (cursor != null) {
                cursor.close();
            }
            return groups;
        } catch (Exception e) {
            LOG.error("Failed to list groups from Catima", (Throwable) e);
            return groups;
        }
    }

    public Map<String, List<Integer>> getGroupCards() {
        List<Integer> group;
        Map<String, List<Integer>> groupCards = new HashMap<>();
        ContentResolver contentResolver = this.mContext.getContentResolver();
        try {
            Cursor cursor = contentResolver.query(this.cardGroupsUri, null, null, null, null);
            if (cursor != null) {
                try {
                    if (cursor.getCount() != 0) {
                        while (cursor.moveToNext()) {
                            int cardId = cursor.getInt(cursor.getColumnIndexOrThrow(LoyaltyCardDbIdsGroups.cardID));
                            String groupId = cursor.getString(cursor.getColumnIndexOrThrow(LoyaltyCardDbIdsGroups.groupID));
                            if (groupCards.containsKey(groupId)) {
                                group = groupCards.get(groupId);
                            } else {
                                group = new ArrayList<>();
                                groupCards.put(groupId, group);
                            }
                            group.add(Integer.valueOf(cardId));
                        }
                        if (cursor != null) {
                            cursor.close();
                        }
                        return groupCards;
                    }
                } finally {
                }
            }
            LOG.debug("No card groups found");
            if (cursor != null) {
                cursor.close();
            }
            return groupCards;
        } catch (Exception e) {
            LOG.error("Failed to get group cards from Catima", (Throwable) e);
            return groupCards;
        }
    }

    /* JADX WARN: Removed duplicated region for block: B:12:0x00c8  */
    /* JADX WARN: Removed duplicated region for block: B:15:0x00db  */
    /* JADX WARN: Removed duplicated region for block: B:17:0x00e2  */
    /* JADX WARN: Removed duplicated region for block: B:21:0x00e5  */
    /* JADX WARN: Removed duplicated region for block: B:22:0x00de  */
    /* JADX WARN: Removed duplicated region for block: B:23:0x00d3  */
    /* JADX WARN: Removed duplicated region for block: B:24:0x00c0  */
    /* JADX WARN: Removed duplicated region for block: B:25:0x00af  */
    /* JADX WARN: Removed duplicated region for block: B:6:0x00a4  */
    /* JADX WARN: Removed duplicated region for block: B:9:0x00b7  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public static id.icapps.savera.capabilities.loyaltycards.LoyaltyCard toLoyaltyCard(android.database.Cursor r36) {
        /*
            Method dump skipped, instructions count: 268
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: id.icapps.savera.capabilities.loyaltycards.CatimaContentProvider.toLoyaltyCard(android.database.Cursor):id.icapps.savera.capabilities.loyaltycards.LoyaltyCard");
    }
}
