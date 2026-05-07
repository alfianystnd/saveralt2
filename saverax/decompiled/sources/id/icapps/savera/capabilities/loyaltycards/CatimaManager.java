package id.icapps.savera.capabilities.loyaltycards;

import android.content.Context;
import android.content.pm.PackageManager;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.loyaltycards.LoyaltyCardsSettingsConst;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.Prefs;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes3.dex */
public class CatimaManager {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) CatimaManager.class);
    private final Context context;

    public CatimaManager(Context context) {
        this.context = context;
    }

    public void sync(GBDevice gbDevice) {
        List<CharSequence> installedCatimaPackages = findInstalledCatimaPackages();
        if (installedCatimaPackages.isEmpty()) {
            LOG.warn("Catima is not installed");
            return;
        }
        Prefs prefs = new Prefs(GBApplication.getDeviceSpecificSharedPrefs(gbDevice.getAddress()));
        boolean syncGroupsOnly = prefs.getBoolean(LoyaltyCardsSettingsConst.LOYALTY_CARDS_SYNC_GROUPS_ONLY, false);
        Set<String> syncGroups = prefs.getStringSet(LoyaltyCardsSettingsConst.LOYALTY_CARDS_SYNC_GROUPS, Collections.emptySet());
        boolean syncArchived = prefs.getBoolean(LoyaltyCardsSettingsConst.LOYALTY_CARDS_SYNC_ARCHIVED, false);
        boolean syncStarred = prefs.getBoolean(LoyaltyCardsSettingsConst.LOYALTY_CARDS_SYNC_STARRED, false);
        String catimaPackage = prefs.getString(LoyaltyCardsSettingsConst.LOYALTY_CARDS_CATIMA_PACKAGE, installedCatimaPackages.get(0).toString());
        CatimaContentProvider catima = new CatimaContentProvider(this.context, catimaPackage);
        if (!catima.isCatimaCompatible()) {
            LOG.warn("Catima is not compatible");
            return;
        }
        List<LoyaltyCard> cards = catima.getCards();
        Map<String, List<Integer>> groupCards = catima.getGroupCards();
        Set<Integer> cardsInGroupsToSync = new HashSet<>();
        if (syncGroupsOnly) {
            for (Map.Entry<String, List<Integer>> groupCardsEntry : groupCards.entrySet()) {
                if (syncGroups.contains(groupCardsEntry.getKey())) {
                    cardsInGroupsToSync.addAll(groupCardsEntry.getValue());
                }
            }
        }
        ArrayList<LoyaltyCard> cardsToSync = new ArrayList<>();
        for (LoyaltyCard card : cards) {
            if (!syncGroupsOnly || cardsInGroupsToSync.contains(Integer.valueOf(card.getId()))) {
                if (syncArchived || !card.isArchived()) {
                    if (!syncStarred || card.isStarred()) {
                        cardsToSync.add(card);
                    }
                }
            }
        }
        Collections.sort(cardsToSync);
        LOG.debug("Will sync cards: {}", cardsToSync);
        C2505GB.toast(this.context, this.context.getString(C1661R.string.loyalty_cards_syncing, Integer.valueOf(cardsToSync.size())), 1, 1);
        GBApplication.deviceService(gbDevice).onSetLoyaltyCards(cardsToSync);
    }

    public List<CharSequence> findInstalledCatimaPackages() {
        List<CharSequence> installedCatimaPackages = new ArrayList<>();
        for (String knownPackage : CatimaContentProvider.KNOWN_PACKAGES) {
            if (isPackageInstalled(knownPackage)) {
                installedCatimaPackages.add(knownPackage);
            }
        }
        return installedCatimaPackages;
    }

    private boolean isPackageInstalled(String packageName) {
        try {
            return this.context.getPackageManager().getApplicationInfo(packageName, 0).enabled;
        } catch (PackageManager.NameNotFoundException e) {
            return false;
        }
    }
}
