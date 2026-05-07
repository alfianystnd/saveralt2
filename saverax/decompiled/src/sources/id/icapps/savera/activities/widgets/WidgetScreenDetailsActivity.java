package id.icapps.savera.activities.widgets;

import android.content.DialogInterface;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ListAdapter;
import android.widget.TextView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import id.icapps.savera.R;
import id.icapps.savera.activities.AbstractGBActivity;
import id.icapps.savera.capabilities.widgets.WidgetLayout;
import id.icapps.savera.capabilities.widgets.WidgetManager;
import id.icapps.savera.capabilities.widgets.WidgetPart;
import id.icapps.savera.capabilities.widgets.WidgetPartSubtype;
import id.icapps.savera.capabilities.widgets.WidgetScreen;
import id.icapps.savera.capabilities.widgets.WidgetType;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.util.GB;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes4.dex */
public class WidgetScreenDetailsActivity extends AbstractGBActivity {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) WidgetScreenDetailsActivity.class);
    private View cardWidgetBotLeft;
    private View cardWidgetBotRight;
    private View cardWidgetCenter;
    private View cardWidgetTopLeft;
    private View cardWidgetTopRight;
    private TextView labelWidgetBotLeft;
    private TextView labelWidgetBotRight;
    private TextView labelWidgetCenter;
    private TextView labelWidgetScreenLayout;
    private TextView labelWidgetTopLeft;
    private TextView labelWidgetTopRight;
    private WidgetManager widgetManager;
    private WidgetScreen widgetScreen;

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.AbstractGBActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_widget_screen_details);
        GBDevice device = (GBDevice) getIntent().getParcelableExtra(GBDevice.EXTRA_DEVICE);
        if (device == null) {
            LOG.error("device must not be null");
            finish();
            return;
        }
        this.widgetScreen = (WidgetScreen) getIntent().getSerializableExtra(WidgetScreen.EXTRA_WIDGET_SCREEN);
        if (this.widgetScreen == null) {
            GB.toast("No widget screen provided to WidgetScreenDetailsActivity", 1, 3);
            finish();
            return;
        }
        this.widgetManager = device.getDeviceCoordinator().getWidgetManager(device);
        FloatingActionButton fab = (FloatingActionButton) findViewById(R.id.fab_save);
        fab.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.widgets.WidgetScreenDetailsActivity$$ExternalSyntheticLambda4
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                WidgetScreenDetailsActivity.this.m631x72e6b5b5(view);
            }
        });
        final List<WidgetLayout> supportedLayouts = this.widgetManager.getSupportedWidgetLayouts();
        String[] layoutStrings = new String[supportedLayouts.size()];
        for (int i = 0; i < supportedLayouts.size(); i++) {
            layoutStrings[i] = getBaseContext().getString(supportedLayouts.get(i).getName());
        }
        final ArrayAdapter<String> layoutAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, layoutStrings);
        View cardLayout = findViewById(R.id.card_layout);
        cardLayout.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.widgets.WidgetScreenDetailsActivity$$ExternalSyntheticLambda5
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                WidgetScreenDetailsActivity.this.m633xe65a5b7(layoutAdapter, supportedLayouts, view);
            }
        });
        this.cardWidgetTopLeft = findViewById(R.id.card_widget_top_left);
        this.cardWidgetTopRight = findViewById(R.id.card_widget_top_right);
        this.cardWidgetCenter = findViewById(R.id.card_widget_center);
        this.cardWidgetBotLeft = findViewById(R.id.card_widget_bottom_left);
        this.cardWidgetBotRight = findViewById(R.id.card_widget_bottom_right);
        this.labelWidgetScreenLayout = (TextView) findViewById(R.id.widget_screen_layout);
        this.labelWidgetTopLeft = (TextView) findViewById(R.id.widget_top_left);
        this.labelWidgetTopRight = (TextView) findViewById(R.id.widget_top_right);
        this.labelWidgetCenter = (TextView) findViewById(R.id.widget_center);
        this.labelWidgetBotLeft = (TextView) findViewById(R.id.widget_bottom_left);
        this.labelWidgetBotRight = (TextView) findViewById(R.id.widget_bottom_right);
        updateUiFromWidget();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreate$0$id-icapps-savera-activities-widgets-WidgetScreenDetailsActivity, reason: not valid java name */
    public /* synthetic */ void m631x72e6b5b5(View view) {
        for (WidgetPart part : this.widgetScreen.getParts()) {
            if (part.getId() == null) {
                GB.toast(getBaseContext().getString(R.string.widget_missing_parts), 1, 2);
                return;
            }
        }
        updateWidgetScreen();
        setResult(-1);
        finish();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreate$2$id-icapps-savera-activities-widgets-WidgetScreenDetailsActivity, reason: not valid java name */
    public /* synthetic */ void m633xe65a5b7(ArrayAdapter layoutAdapter, final List supportedLayouts, View view) {
        new MaterialAlertDialogBuilder(this).setAdapter((ListAdapter) layoutAdapter, new DialogInterface.OnClickListener() { // from class: id.icapps.savera.activities.widgets.WidgetScreenDetailsActivity$$ExternalSyntheticLambda3
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                WidgetScreenDetailsActivity.this.m632xc0a62db6(supportedLayouts, dialogInterface, i);
            }
        }).setTitle(R.string.widget_layout).create().show();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreate$1$id-icapps-savera-activities-widgets-WidgetScreenDetailsActivity, reason: not valid java name */
    public /* synthetic */ void m632xc0a62db6(List supportedLayouts, DialogInterface dialogInterface, int i) {
        if (this.widgetScreen.getLayout() != supportedLayouts.get(i)) {
            ArrayList<WidgetPart> defaultParts = new ArrayList<>();
            for (WidgetType widgetType : ((WidgetLayout) supportedLayouts.get(i)).getWidgetTypes()) {
                defaultParts.add(new WidgetPart(null, "", widgetType));
            }
            this.widgetScreen.setParts(defaultParts);
        }
        this.widgetScreen.setLayout((WidgetLayout) supportedLayouts.get(i));
        updateUiFromWidget();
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

    private void updateWidgetScreen() {
        this.widgetManager.saveScreen(this.widgetScreen);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        state.putSerializable("widgetScreen", this.widgetScreen);
    }

    @Override // android.app.Activity
    protected void onRestoreInstanceState(Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
        this.widgetScreen = (WidgetScreen) savedInstanceState.getSerializable("widgetScreen");
        updateUiFromWidget();
    }

    private void updateUiFromWidget() {
        this.labelWidgetScreenLayout.setText(this.widgetScreen.getLayout().getName());
        switch (this.widgetScreen.getLayout()) {
            case TOP_1_BOT_2:
            case TOP_2X2_BOT_2:
                updateWidget(this.cardWidgetTopLeft, this.labelWidgetTopLeft, -1);
                updateWidget(this.cardWidgetTopRight, this.labelWidgetTopRight, -1);
                updateWidget(this.cardWidgetCenter, this.labelWidgetCenter, 0);
                updateWidget(this.cardWidgetBotLeft, this.labelWidgetBotLeft, 1);
                updateWidget(this.cardWidgetBotRight, this.labelWidgetBotRight, 2);
                return;
            case TOP_2_BOT_1:
            case TOP_2_BOT_2X2:
                updateWidget(this.cardWidgetTopLeft, this.labelWidgetTopLeft, 0);
                updateWidget(this.cardWidgetTopRight, this.labelWidgetTopRight, 1);
                updateWidget(this.cardWidgetCenter, this.labelWidgetCenter, 2);
                updateWidget(this.cardWidgetBotLeft, this.labelWidgetBotLeft, -1);
                updateWidget(this.cardWidgetBotRight, this.labelWidgetBotRight, -1);
                return;
            case TOP_2_BOT_2:
                updateWidget(this.cardWidgetTopLeft, this.labelWidgetTopLeft, 0);
                updateWidget(this.cardWidgetTopRight, this.labelWidgetTopRight, 1);
                updateWidget(this.cardWidgetCenter, this.labelWidgetCenter, -1);
                updateWidget(this.cardWidgetBotLeft, this.labelWidgetBotLeft, 2);
                updateWidget(this.cardWidgetBotRight, this.labelWidgetBotRight, 3);
                return;
            case ONE_BY_TWO_SINGLE:
            case TWO_BY_TWO_SINGLE:
            case TWO_BY_THREE_SINGLE:
                updateWidget(this.cardWidgetTopLeft, this.labelWidgetTopLeft, -1);
                updateWidget(this.cardWidgetTopRight, this.labelWidgetTopRight, -1);
                updateWidget(this.cardWidgetCenter, this.labelWidgetCenter, 0);
                updateWidget(this.cardWidgetBotLeft, this.labelWidgetBotLeft, -1);
                updateWidget(this.cardWidgetBotRight, this.labelWidgetBotRight, -1);
                return;
            case TWO:
            case TOP_1_BOT_2X2:
            case TOP_2X2_BOT_1:
                updateWidget(this.cardWidgetTopLeft, this.labelWidgetTopLeft, -1);
                updateWidget(this.cardWidgetTopRight, this.labelWidgetTopRight, 0);
                updateWidget(this.cardWidgetCenter, this.labelWidgetCenter, 1);
                updateWidget(this.cardWidgetBotLeft, this.labelWidgetBotLeft, -1);
                updateWidget(this.cardWidgetBotRight, this.labelWidgetBotRight, -1);
                return;
            default:
                throw new IllegalStateException("Unknown layout " + this.widgetScreen.getLayout());
        }
    }

    private void updateWidget(View card, TextView label, final int partIdx) {
        boolean validPart = partIdx >= 0 && partIdx < this.widgetScreen.getParts().size();
        card.setVisibility(validPart ? 0 : 8);
        if (!validPart) {
            card.setOnClickListener(null);
            label.setText(R.string.not_set);
            return;
        }
        WidgetPart widgetPart = this.widgetScreen.getParts().get(partIdx);
        if (widgetPart.getId() == null) {
            label.setText(R.string.not_set);
        } else {
            label.setText(widgetPart.getFullName());
        }
        final List<WidgetPart> supportedParts = this.widgetManager.getSupportedWidgetParts(widgetPart.getType());
        String[] layoutStrings = new String[supportedParts.size()];
        for (int i = 0; i < supportedParts.size(); i++) {
            layoutStrings[i] = supportedParts.get(i).getName();
        }
        final ArrayAdapter<String> partAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, layoutStrings);
        card.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.widgets.WidgetScreenDetailsActivity$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                WidgetScreenDetailsActivity.this.m636xcee8df6c(partAdapter, supportedParts, partIdx, view);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$updateWidget$5$id-icapps-savera-activities-widgets-WidgetScreenDetailsActivity, reason: not valid java name */
    public /* synthetic */ void m636xcee8df6c(ArrayAdapter partAdapter, final List supportedParts, final int partIdx, View view) {
        new MaterialAlertDialogBuilder(this).setAdapter((ListAdapter) partAdapter, new DialogInterface.OnClickListener() { // from class: id.icapps.savera.activities.widgets.WidgetScreenDetailsActivity$$ExternalSyntheticLambda1
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                WidgetScreenDetailsActivity.this.m635x8129676b(supportedParts, partIdx, dialogInterface, i);
            }
        }).setTitle(R.string.widget).create().show();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$updateWidget$4$id-icapps-savera-activities-widgets-WidgetScreenDetailsActivity, reason: not valid java name */
    public /* synthetic */ void m635x8129676b(List supportedParts, final int partIdx, DialogInterface dialogInterface, int i) {
        final WidgetPart selectedPart = (WidgetPart) supportedParts.get(i);
        final List<WidgetPartSubtype> supportedSubtypes = selectedPart.getSupportedSubtypes();
        if (supportedSubtypes.isEmpty()) {
            this.widgetScreen.getParts().set(partIdx, selectedPart);
            updateUiFromWidget();
            return;
        }
        String[] subtypeStrings = new String[supportedSubtypes.size()];
        for (int j = 0; j < supportedSubtypes.size(); j++) {
            subtypeStrings[j] = supportedSubtypes.get(j).getName();
        }
        ArrayAdapter<String> subtypesAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, subtypeStrings);
        new MaterialAlertDialogBuilder(this).setAdapter((ListAdapter) subtypesAdapter, new DialogInterface.OnClickListener() { // from class: id.icapps.savera.activities.widgets.WidgetScreenDetailsActivity$$ExternalSyntheticLambda2
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface2, int i2) {
                WidgetScreenDetailsActivity.this.m634x3369ef6a(supportedSubtypes, selectedPart, partIdx, dialogInterface2, i2);
            }
        }).setTitle(R.string.widget_subtype).create().show();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$updateWidget$3$id-icapps-savera-activities-widgets-WidgetScreenDetailsActivity, reason: not valid java name */
    public /* synthetic */ void m634x3369ef6a(List supportedSubtypes, WidgetPart selectedPart, int partIdx, DialogInterface dialogInterface1, int j) {
        WidgetPartSubtype selectedSubtype = (WidgetPartSubtype) supportedSubtypes.get(j);
        selectedPart.setSubtype(selectedSubtype);
        this.widgetScreen.getParts().set(partIdx, selectedPart);
        updateUiFromWidget();
    }
}
