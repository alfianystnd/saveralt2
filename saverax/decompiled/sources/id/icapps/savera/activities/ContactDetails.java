package id.icapps.savera.activities;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import id.icapps.savera.C1661R;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.entities.Contact;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes5.dex */
public class ContactDetails extends AbstractGBActivity {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) ContactDetails.class);
    private Contact contact;
    EditText contactName;
    EditText contactNumber;
    private GBDevice device;

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.AbstractGBActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(C1661R.layout.activity_contact_details);
        this.contact = (Contact) getIntent().getSerializableExtra(id.icapps.savera.model.Contact.EXTRA_CONTACT);
        if (this.contact == null) {
            C2505GB.toast("No contact provided to ContactDetails Activity", 1, 3);
            finish();
            return;
        }
        this.contactName = (EditText) findViewById(C1661R.id.contact_name);
        this.contactNumber = (EditText) findViewById(C1661R.id.contact_number);
        this.device = (GBDevice) getIntent().getParcelableExtra(GBDevice.EXTRA_DEVICE);
        this.device.getDeviceCoordinator();
        this.contactName.addTextChangedListener(new TextWatcher() { // from class: id.icapps.savera.activities.ContactDetails.1
            @Override // android.text.TextWatcher
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override // android.text.TextWatcher
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override // android.text.TextWatcher
            public void afterTextChanged(Editable s) {
                ContactDetails.this.contact.setName(s.toString());
            }
        });
        this.contactNumber.addTextChangedListener(new TextWatcher() { // from class: id.icapps.savera.activities.ContactDetails.2
            @Override // android.text.TextWatcher
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override // android.text.TextWatcher
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override // android.text.TextWatcher
            public void afterTextChanged(Editable s) {
                ContactDetails.this.contact.setNumber(s.toString());
            }
        });
        FloatingActionButton fab = (FloatingActionButton) findViewById(C1661R.id.fab_save);
        fab.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.ContactDetails$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                ContactDetails.this.m1101lambda$onCreate$0$idicappssaveraactivitiesContactDetails(view);
            }
        });
        updateUiFromContact();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreate$0$id-icapps-savera-activities-ContactDetails, reason: not valid java name */
    public /* synthetic */ void m1101lambda$onCreate$0$idicappssaveraactivitiesContactDetails(View view) {
        if (StringUtils.isNullOrEmpty(this.contact.getName())) {
            C2505GB.toast(getBaseContext().getString(C1661R.string.contact_missing_name), 1, 2);
        } else {
            if (StringUtils.isNullOrEmpty(this.contact.getNumber())) {
                C2505GB.toast(getBaseContext().getString(C1661R.string.contact_missing_number), 1, 2);
                return;
            }
            updateContact();
            setResult(-1);
            finish();
        }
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

    private void updateContact() {
        DBHelper.store(this.contact);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        state.putSerializable(id.icapps.savera.model.Contact.EXTRA_CONTACT, this.contact);
    }

    @Override // android.app.Activity
    protected void onRestoreInstanceState(Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
        this.contact = (Contact) savedInstanceState.getSerializable(id.icapps.savera.model.Contact.EXTRA_CONTACT);
        updateUiFromContact();
    }

    public void updateUiFromContact() {
        this.contactName.setText(this.contact.getName());
        this.contactNumber.setText(this.contact.getNumber());
    }
}
