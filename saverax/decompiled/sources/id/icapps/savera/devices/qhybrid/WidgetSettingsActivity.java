package id.icapps.savera.devices.qhybrid;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import id.icapps.savera.C1661R;
import id.icapps.savera.activities.AbstractGBActivity;
import id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.widget.CustomBackgroundWidgetElement;
import id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.widget.CustomTextWidgetElement;
import id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.widget.CustomWidget;
import id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.widget.CustomWidgetElement;
import java.util.List;

/* loaded from: classes13.dex */
public class WidgetSettingsActivity extends AbstractGBActivity {
    public static final int RESULT_CODE_CANCELED = 3;
    public static final int RESULT_CODE_WIDGET_CREATED = 0;
    public static final int RESULT_CODE_WIDGET_DELETED = 2;
    public static final int RESULT_CODE_WIDGET_UPDATED = 1;
    private int resultCode;
    private CustomWidget subject;
    private WidgetElementAdapter widgetElementAdapter;

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.AbstractGBActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(C1661R.layout.qhybrid_activity_widget_settings);
        setResult(3);
        if (getIntent().hasExtra("EXTRA_WIDGET")) {
            this.subject = (CustomWidget) getIntent().getExtras().get("EXTRA_WIDGET");
            ((EditText) findViewById(C1661R.id.qhybrid_widget_name)).setText(this.subject.getName());
            this.resultCode = 1;
        } else {
            this.subject = new CustomWidget("", 0, 63, "default");
            this.resultCode = 0;
            findViewById(C1661R.id.qhybrid_widget_delete).setEnabled(false);
        }
        findViewById(C1661R.id.qhybrid_widget_save).setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.devices.qhybrid.WidgetSettingsActivity.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                WidgetSettingsActivity.this.subject.setName(((EditText) WidgetSettingsActivity.this.findViewById(C1661R.id.qhybrid_widget_name)).getText().toString());
                Intent resultIntent = WidgetSettingsActivity.this.getIntent();
                resultIntent.putExtra("EXTRA_WIDGET", WidgetSettingsActivity.this.subject);
                WidgetSettingsActivity.this.setResult(WidgetSettingsActivity.this.resultCode, resultIntent);
                WidgetSettingsActivity.this.finish();
            }
        });
        findViewById(C1661R.id.qhybrid_widget_delete).setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.devices.qhybrid.WidgetSettingsActivity.2
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                WidgetSettingsActivity.this.setResult(2, WidgetSettingsActivity.this.getIntent());
                WidgetSettingsActivity.this.finish();
            }
        });
        this.widgetElementAdapter = new WidgetElementAdapter(this.subject.getElements());
        ListView elementList = (ListView) findViewById(C1661R.id.qhybrid_widget_elements_list);
        elementList.setAdapter((ListAdapter) this.widgetElementAdapter);
        elementList.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: id.icapps.savera.devices.qhybrid.WidgetSettingsActivity.3
            @Override // android.widget.AdapterView.OnItemClickListener
            public void onItemClick(AdapterView<?> parent, View view, int position, long id2) {
                WidgetSettingsActivity.this.showElementDialog(WidgetSettingsActivity.this.widgetElementAdapter.getItem(position));
            }
        });
        findViewById(C1661R.id.qhybrid_widget_elements_add).setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.devices.qhybrid.WidgetSettingsActivity.4
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                WidgetSettingsActivity.this.showElementDialog(null);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showElementDialog(final CustomWidgetElement element) {
        MaterialAlertDialogBuilder dialogBuilder = new MaterialAlertDialogBuilder(this).setView(C1661R.layout.qhybrid_element_popup_view);
        if (element == null) {
            dialogBuilder.setTitle((CharSequence) "create element").setNegativeButton((CharSequence) "cancel", (DialogInterface.OnClickListener) null).setPositiveButton((CharSequence) "ok", new DialogInterface.OnClickListener() { // from class: id.icapps.savera.devices.qhybrid.WidgetSettingsActivity.5
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialog, int which) {
                    if (((RadioButton) ((AlertDialog) dialog).findViewById(C1661R.id.qhybrid_widget_elements_type_text)).isChecked()) {
                        WidgetSettingsActivity.this.subject.addElement(new CustomTextWidgetElement(((EditText) ((AlertDialog) dialog).findViewById(C1661R.id.qhybrid_widget_element_id)).getText().toString(), ((EditText) ((AlertDialog) dialog).findViewById(C1661R.id.qhybrid_widget_element_value)).getText().toString(), 38, ((RadioButton) ((AlertDialog) dialog).findViewById(C1661R.id.qhybrid_widget_elements_position_uppper)).isChecked() ? 25 : 50));
                    } else {
                        WidgetSettingsActivity.this.subject.addElement(new CustomBackgroundWidgetElement(((EditText) ((AlertDialog) dialog).findViewById(C1661R.id.qhybrid_widget_element_id)).getText().toString(), ((EditText) ((AlertDialog) dialog).findViewById(C1661R.id.qhybrid_widget_element_value)).getText().toString()));
                    }
                    WidgetSettingsActivity.this.refreshElementsList();
                }
            });
        } else {
            dialogBuilder.setTitle((CharSequence) "edit element").setNegativeButton((CharSequence) "delete", new DialogInterface.OnClickListener() { // from class: id.icapps.savera.devices.qhybrid.WidgetSettingsActivity.7
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialog, int which) {
                    WidgetSettingsActivity.this.subject.getElements().remove(element);
                    WidgetSettingsActivity.this.refreshElementsList();
                }
            }).setPositiveButton((CharSequence) "ok", new DialogInterface.OnClickListener() { // from class: id.icapps.savera.devices.qhybrid.WidgetSettingsActivity.6
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialog, int which) {
                    element.setId(((EditText) ((AlertDialog) dialog).findViewById(C1661R.id.qhybrid_widget_element_id)).getText().toString());
                    element.setValue(((EditText) ((AlertDialog) dialog).findViewById(C1661R.id.qhybrid_widget_element_value)).getText().toString());
                    element.setY(((RadioButton) ((AlertDialog) dialog).findViewById(C1661R.id.qhybrid_widget_elements_position_uppper)).isChecked() ? 25 : 50);
                    element.setWidgetElementType(CustomWidgetElement.WidgetElementType.fromRadioButtonRessource(((RadioGroup) ((AlertDialog) dialog).findViewById(C1661R.id.qhybrid_widget_element_type)).getCheckedRadioButtonId()));
                    WidgetSettingsActivity.this.refreshElementsList();
                }
            });
        }
        AlertDialog dialog = dialogBuilder.show();
        if (element != null) {
            String elementId = element.getId();
            String elementValue = element.getValue();
            CustomWidgetElement.WidgetElementType type = element.getWidgetElementType();
            ((EditText) dialog.findViewById(C1661R.id.qhybrid_widget_element_id)).setText(elementId);
            ((EditText) dialog.findViewById(C1661R.id.qhybrid_widget_element_value)).setText(elementValue);
            ((RadioGroup) dialog.findViewById(C1661R.id.qhybrid_widget_element_type)).check(type.getRadioButtonResource());
            ((RadioGroup) dialog.findViewById(C1661R.id.qhybrid_widget_element_position)).check(element.getY() == 25 ? C1661R.id.qhybrid_widget_elements_position_uppper : C1661R.id.qhybrid_widget_elements_position_lower);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void refreshElementsList() {
        this.widgetElementAdapter.notifyDataSetChanged();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* loaded from: classes13.dex */
    public class WidgetElementAdapter extends ArrayAdapter<CustomWidgetElement> {
        public WidgetElementAdapter(List<CustomWidgetElement> objects) {
            super(WidgetSettingsActivity.this, 0, objects);
        }

        @Override // android.widget.ArrayAdapter, android.widget.Adapter
        public View getView(int position, View convertView, ViewGroup parent) {
            RelativeLayout relativeLayout = new RelativeLayout(WidgetSettingsActivity.this);
            relativeLayout.setLayoutParams(new RelativeLayout.LayoutParams(-1, -2));
            TextView idView = new TextView(WidgetSettingsActivity.this);
            idView.setText(getItem(position).getId());
            idView.setTextSize(25.0f);
            RelativeLayout.LayoutParams params = new RelativeLayout.LayoutParams(-2, -2);
            params.addRule(20, -1);
            idView.setLayoutParams(params);
            TextView contentView = new TextView(WidgetSettingsActivity.this);
            contentView.setText(getItem(position).getValue());
            contentView.setTextSize(25.0f);
            RelativeLayout.LayoutParams params2 = new RelativeLayout.LayoutParams(-2, -2);
            params2.addRule(21, -1);
            contentView.setLayoutParams(params2);
            relativeLayout.addView(idView);
            relativeLayout.addView(contentView);
            return relativeLayout;
        }
    }
}
