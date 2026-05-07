package id.icapps.savera.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import de.greenrobot.dao.query.Query;
import de.greenrobot.dao.query.WhereCondition;
import id.icapps.savera.BuildConfig;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.entities.NotificationFilter;
import id.icapps.savera.entities.NotificationFilterDao;
import id.icapps.savera.entities.NotificationFilterEntry;
import id.icapps.savera.entities.NotificationFilterEntryDao;
import id.icapps.savera.util.C2505GB;
import java.util.ArrayList;
import java.util.List;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes5.dex */
public class NotificationFilterActivity extends AbstractGBActivity {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) NotificationFilterActivity.class);
    public static final int NOTIFICATION_FILTER_MODE_BLACKLIST = 2;
    public static final int NOTIFICATION_FILTER_MODE_NONE = 0;
    public static final int NOTIFICATION_FILTER_MODE_WHITELIST = 1;
    public static final int NOTIFICATION_FILTER_SUBMODE_ALL = 1;
    public static final int NOTIFICATION_FILTER_SUBMODE_ANY = 0;
    private Button mButtonSave;
    private EditText mEditTextWords;
    private NotificationFilter mNotificationFilter;
    private Spinner mSpinnerFilterMode;
    private Spinner mSpinnerFilterSubMode;
    private List<String> mWordsList = new ArrayList();
    private List<Long> mFilterEntryIds = new ArrayList();

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.AbstractGBActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(C1661R.layout.activity_notification_filter);
        String packageName = getIntent().getStringExtra("packageName");
        if (StringUtils.isBlank(packageName)) {
            finish();
        }
        String packageName2 = packageName.toLowerCase();
        try {
            DBHandler db = GBApplication.acquireDB();
            try {
                NotificationFilterDao notificationFilterDao = db.getDaoSession().getNotificationFilterDao();
                NotificationFilterEntryDao notificationFilterEntryDao = db.getDaoSession().getNotificationFilterEntryDao();
                Query<NotificationFilter> query = notificationFilterDao.queryBuilder().where(NotificationFilterDao.Properties.AppIdentifier.m411eq(packageName2), new WhereCondition[0]).build();
                this.mNotificationFilter = query.unique();
                if (this.mNotificationFilter == null) {
                    this.mNotificationFilter = new NotificationFilter();
                    this.mNotificationFilter.setAppIdentifier(packageName2);
                    LOG.debug("New Notification Filter");
                } else {
                    LOG.debug("Loaded existing notification filter");
                    Query<NotificationFilterEntry> queryEntries = notificationFilterEntryDao.queryBuilder().where(NotificationFilterEntryDao.Properties.NotificationFilterId.m411eq(this.mNotificationFilter.getId()), new WhereCondition[0]).build();
                    List<NotificationFilterEntry> filterEntries = queryEntries.list();
                    for (NotificationFilterEntry temp : filterEntries) {
                        this.mWordsList.add(temp.getNotificationFilterContent());
                        this.mFilterEntryIds.add(temp.getId());
                        LOG.debug("Loaded filter word: " + temp.getNotificationFilterContent());
                    }
                }
                setupView(db);
                if (db != null) {
                    db.close();
                }
            } finally {
            }
        } catch (Exception e) {
            C2505GB.toast(this, "Error accessing the database: " + e.getLocalizedMessage(), 1, 3);
            finish();
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.AbstractGBActivity, androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onDestroy() {
        super.onDestroy();
    }

    private void setupView(DBHandler db) {
        this.mSpinnerFilterMode = (Spinner) findViewById(C1661R.id.spinnerFilterMode);
        this.mSpinnerFilterMode.setSelection(this.mNotificationFilter.getNotificationFilterMode());
        this.mSpinnerFilterSubMode = (Spinner) findViewById(C1661R.id.spinnerSubMode);
        this.mSpinnerFilterMode.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() { // from class: id.icapps.savera.activities.NotificationFilterActivity.1
            @Override // android.widget.AdapterView.OnItemSelectedListener
            public void onItemSelected(AdapterView<?> adapterView, View view, int pos, long id2) {
                switch (pos) {
                    case 0:
                        NotificationFilterActivity.this.mEditTextWords.setEnabled(false);
                        NotificationFilterActivity.this.mSpinnerFilterSubMode.setEnabled(false);
                        return;
                    case 1:
                    case 2:
                        NotificationFilterActivity.this.mEditTextWords.setEnabled(true);
                        NotificationFilterActivity.this.mSpinnerFilterSubMode.setEnabled(true);
                        return;
                    default:
                        return;
                }
            }

            @Override // android.widget.AdapterView.OnItemSelectedListener
            public void onNothingSelected(AdapterView<?> adapterView) {
            }
        });
        this.mSpinnerFilterSubMode.setSelection(this.mNotificationFilter.getNotificationFilterSubMode());
        this.mEditTextWords = (EditText) findViewById(C1661R.id.editTextWords);
        if (!this.mWordsList.isEmpty()) {
            StringBuilder builder = new StringBuilder();
            for (String temp : this.mWordsList) {
                builder.append(temp);
                builder.append(StringUtils.f882LF);
            }
            this.mEditTextWords.setText(builder.toString());
        }
        this.mEditTextWords.setEnabled(this.mSpinnerFilterMode.getSelectedItemPosition() == 0);
        this.mButtonSave = (Button) findViewById(C1661R.id.buttonSaveFilter);
        this.mButtonSave.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.NotificationFilterActivity.2
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                NotificationFilterActivity.this.saveFilter();
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void saveFilter() {
        String words = this.mEditTextWords.getText().toString();
        if (StringUtils.isBlank(words) && this.mSpinnerFilterMode.getSelectedItemPosition() != 0) {
            Toast.makeText(this, C1661R.string.toast_notification_filter_words_empty_hint, 0).show();
            return;
        }
        try {
            DBHandler db = GBApplication.acquireDB();
            try {
                NotificationFilterDao notificationFilterDao = db.getDaoSession().getNotificationFilterDao();
                NotificationFilterEntryDao notificationFilterEntryDao = db.getDaoSession().getNotificationFilterEntryDao();
                debugOutput(notificationFilterDao);
                this.mNotificationFilter.setNotificationFilterMode(this.mSpinnerFilterMode.getSelectedItemPosition());
                this.mNotificationFilter.setNotificationFilterSubMode(this.mSpinnerFilterSubMode.getSelectedItemPosition());
                notificationFilterEntryDao.deleteByKeyInTx(this.mFilterEntryIds);
                long filterId = notificationFilterDao.insertOrReplace(this.mNotificationFilter);
                if (this.mNotificationFilter.getNotificationFilterMode() != 0) {
                    String[] wordsSplitted = words.split(StringUtils.f882LF);
                    for (String temp : wordsSplitted) {
                        if (!StringUtils.isBlank(temp)) {
                            String temp2 = temp.trim();
                            NotificationFilterEntry notificationFilterEntry = new NotificationFilterEntry();
                            notificationFilterEntry.setNotificationFilterContent(temp2);
                            notificationFilterEntry.setNotificationFilterId(filterId);
                            notificationFilterEntryDao.insert(notificationFilterEntry);
                        }
                    }
                }
                Toast.makeText(this, C1661R.string.toast_notification_filter_saved_successfully, 0).show();
                finish();
                if (db != null) {
                    db.close();
                }
            } finally {
            }
        } catch (Exception e) {
            C2505GB.toast(this, "Error accessing the database: " + e.getLocalizedMessage(), 1, 3);
        }
    }

    private void debugOutput(NotificationFilterDao notificationFilterDao) {
        if (BuildConfig.DEBUG) {
            List<NotificationFilter> filters = notificationFilterDao.loadAll();
            LOG.info("Saved filters");
            for (NotificationFilter temp : filters) {
                LOG.info("Filter: " + temp.getId() + StringUtils.SPACE + temp.getAppIdentifier());
            }
        }
    }
}
