package id.icapps.savera.activities;

import android.R;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.timepicker.TimeModel;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.adapter.GBContactListAdapter;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.devices.DeviceCoordinator;
import id.icapps.savera.entities.Contact;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.Device;
import id.icapps.savera.entities.User;
import id.icapps.savera.impl.GBDevice;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes5.dex */
public class ConfigureContacts extends AbstractGBActivity {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) ConfigureContacts.class);
    private final ActivityResultCallback<ActivityResult> configureContactCallback = new ActivityResultCallback() { // from class: id.icapps.savera.activities.ConfigureContacts$$ExternalSyntheticLambda1
        @Override // androidx.activity.result.ActivityResultCallback
        public final void onActivityResult(Object obj) {
            ConfigureContacts.this.m1099lambda$new$0$idicappssaveraactivitiesConfigureContacts((ActivityResult) obj);
        }
    };
    private ActivityResultLauncher<Intent> configureContactLauncher;
    private GBDevice gbDevice;
    private GBContactListAdapter mGBContactListAdapter;

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$new$0$id-icapps-savera-activities-ConfigureContacts, reason: not valid java name */
    public /* synthetic */ void m1099lambda$new$0$idicappssaveraactivitiesConfigureContacts(ActivityResult result) {
        if (result.getResultCode() == -1) {
            updateContactsFromDB();
            sendContactsToDevice();
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.AbstractGBActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(C1661R.layout.activity_configure_contacts);
        this.gbDevice = (GBDevice) getIntent().getParcelableExtra(GBDevice.EXTRA_DEVICE);
        this.configureContactLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), this.configureContactCallback);
        this.mGBContactListAdapter = new GBContactListAdapter(this);
        RecyclerView contactsRecyclerView = (RecyclerView) findViewById(C1661R.id.contact_list);
        contactsRecyclerView.setHasFixedSize(true);
        contactsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        contactsRecyclerView.setAdapter(this.mGBContactListAdapter);
        updateContactsFromDB();
        FloatingActionButton fab = (FloatingActionButton) findViewById(C1661R.id.fab);
        fab.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.ConfigureContacts$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                ConfigureContacts.this.m1100lambda$onCreate$2$idicappssaveraactivitiesConfigureContacts(view);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreate$2$id-icapps-savera-activities-ConfigureContacts, reason: not valid java name */
    public /* synthetic */ void m1100lambda$onCreate$2$idicappssaveraactivitiesConfigureContacts(View v) {
        DeviceCoordinator coordinator = this.gbDevice.getDeviceCoordinator();
        int deviceSlots = coordinator.getContactsSlotCount(this.gbDevice);
        if (this.mGBContactListAdapter.getItemCount() >= deviceSlots) {
            new MaterialAlertDialogBuilder(v.getContext()).setTitle(C1661R.string.reminder_no_free_slots_title).setMessage((CharSequence) getBaseContext().getString(C1661R.string.contact_no_free_slots_description, String.format(Locale.getDefault(), TimeModel.NUMBER_FORMAT, Integer.valueOf(deviceSlots)))).setIcon(C1661R.drawable.ic_warning).setPositiveButton(R.string.ok, new DialogInterface.OnClickListener() { // from class: id.icapps.savera.activities.ConfigureContacts$$ExternalSyntheticLambda2
                @Override // android.content.DialogInterface.OnClickListener
                public final void onClick(DialogInterface dialogInterface, int i) {
                    ConfigureContacts.lambda$onCreate$1(dialogInterface, i);
                }
            }).show();
            return;
        }
        try {
            DBHandler db = GBApplication.acquireDB();
            try {
                DaoSession daoSession = db.getDaoSession();
                Device device = DBHelper.getDevice(this.gbDevice, daoSession);
                User user = DBHelper.getUser(daoSession);
                Contact contact = createDefaultContact(device, user);
                if (db != null) {
                    db.close();
                }
                configureContact(contact);
            } finally {
            }
        } catch (Exception e) {
            LOG.error("Error accessing database", (Throwable) e);
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ void lambda$onCreate$1(DialogInterface dialog, int whichButton) {
    }

    private Contact createDefaultContact(Device device, User user) {
        Contact contact = new Contact();
        contact.setName("");
        contact.setNumber("");
        contact.setDeviceId(device.getId().longValue());
        contact.setUserId(user.getId().longValue());
        contact.setContactId(UUID.randomUUID().toString());
        return contact;
    }

    private void updateContactsFromDB() {
        List<Contact> contacts = DBHelper.getContacts(this.gbDevice);
        this.mGBContactListAdapter.setContactList(contacts);
        this.mGBContactListAdapter.notifyDataSetChanged();
    }

    @Override // android.app.Activity
    public boolean onOptionsItemSelected(MenuItem item) {
        int itemId = item.getItemId();
        if (itemId == 16908332) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    public void configureContact(Contact contact) {
        Intent startIntent = new Intent(getApplicationContext(), (Class<?>) ContactDetails.class);
        startIntent.putExtra(GBDevice.EXTRA_DEVICE, this.gbDevice);
        startIntent.putExtra(id.icapps.savera.model.Contact.EXTRA_CONTACT, contact);
        this.configureContactLauncher.launch(startIntent);
    }

    public void deleteContact(Contact contact) {
        DBHelper.delete(contact);
        updateContactsFromDB();
        sendContactsToDevice();
    }

    private void sendContactsToDevice() {
        if (this.gbDevice.isInitialized()) {
            GBApplication.deviceService(this.gbDevice).onSetContacts(this.mGBContactListAdapter.getContactList());
        }
    }
}
