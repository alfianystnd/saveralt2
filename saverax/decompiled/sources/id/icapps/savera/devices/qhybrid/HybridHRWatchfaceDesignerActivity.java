package id.icapps.savera.devices.qhybrid;

import android.content.BroadcastReceiver;
import android.content.ContentResolver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.provider.MediaStore;
import android.util.DisplayMetrics;
import android.view.DragEvent;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.core.internal.view.SupportMenu;
import androidx.core.view.ViewCompat;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.AbstractGBActivity;
import id.icapps.savera.devices.DeviceCoordinator;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.impl.GBDeviceApp;
import id.icapps.savera.model.DeviceService;
import id.icapps.savera.service.devices.qhybrid.QHybridSupport;
import id.icapps.savera.util.AndroidUtils;
import id.icapps.savera.util.BitmapUtil;
import id.icapps.savera.util.C2505GB;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.UUID;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes13.dex */
public class HybridHRWatchfaceDesignerActivity extends AbstractGBActivity implements View.OnClickListener, View.OnLongClickListener, View.OnDragListener {
    private ImageView backgroundImageView;
    private DeviceCoordinator mCoordinator;
    private GBDevice mGBDevice;
    private Bitmap processedBackgroundImage;
    private Bitmap selectedBackgroundImage;
    private final Logger LOG = LoggerFactory.getLogger((Class<?>) HybridHRWatchfaceDesignerActivity.class);
    private int displayImageSize = 0;
    private float scaleFactor = 0.0f;
    private String watchfaceName = "NewWatchface";
    private final ArrayList<HybridHRWatchfaceWidget> widgets = new ArrayList<>();
    private HybridHRWatchfaceSettings watchfaceSettings = new HybridHRWatchfaceSettings();
    private int defaultWidgetColor = HybridHRWatchfaceWidget.COLOR_WHITE;
    private boolean readyToCloseActivity = false;
    private final int CHILD_ACTIVITY_IMAGE_CHOOSER = 0;
    private final int CHILD_ACTIVITY_SETTINGS = 1;
    private final int CHILD_ACTIVITY_WIDGET = 2;
    BroadcastReceiver fileUploadReceiver = new BroadcastReceiver() { // from class: id.icapps.savera.devices.qhybrid.HybridHRWatchfaceDesignerActivity.1
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            if (intent.getAction().equals(QHybridSupport.QHYBRID_ACTION_UPLOADED_FILE)) {
                boolean success = intent.getBooleanExtra("EXTRA_SUCCESS", false);
                HybridHRWatchfaceDesignerActivity.this.findViewById(C1661R.id.watchface_upload_progress_bar).setVisibility(8);
                if (success) {
                    if (HybridHRWatchfaceDesignerActivity.this.readyToCloseActivity) {
                        HybridHRWatchfaceDesignerActivity.this.finish();
                    }
                } else {
                    HybridHRWatchfaceDesignerActivity.this.readyToCloseActivity = false;
                    new MaterialAlertDialogBuilder(HybridHRWatchfaceDesignerActivity.this).setMessage(C1661R.string.watchface_upload_failed).setPositiveButton(C1661R.string.f362ok, (DialogInterface.OnClickListener) null).show();
                }
            }
        }
    };

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.AbstractGBActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(C1661R.layout.activity_hybridhr_watchface_designer);
        Intent intent = getIntent();
        Bundle bundle = intent.getExtras();
        if (bundle != null) {
            this.mGBDevice = (GBDevice) bundle.getParcelable(GBDevice.EXTRA_DEVICE);
            IntentFilter intentFilter = new IntentFilter();
            intentFilter.addAction(QHybridSupport.QHYBRID_ACTION_UPLOADED_FILE);
            LocalBroadcastManager.getInstance(this).registerReceiver(this.fileUploadReceiver, intentFilter);
            this.mCoordinator = this.mGBDevice.getDeviceCoordinator();
            calculateDisplayImageSize();
            this.backgroundImageView = (ImageView) findViewById(C1661R.id.hybridhr_background_image);
            if (bundle.containsKey(GBDevice.EXTRA_UUID)) {
                String appUUID = bundle.getString(GBDevice.EXTRA_UUID);
                loadConfigurationFromApp(appUUID);
            }
            renderWatchfacePreview();
            this.backgroundImageView.setOnDragListener(this);
            findViewById(C1661R.id.watchface_widget_delete_droparea).setOnDragListener(this);
            findViewById(C1661R.id.watchface_invert_colors).setOnClickListener(this);
            findViewById(C1661R.id.button_edit_name).setOnClickListener(this);
            findViewById(C1661R.id.button_set_background).setOnClickListener(this);
            findViewById(C1661R.id.button_add_widget).setOnClickListener(this);
            findViewById(C1661R.id.button_watchface_settings).setOnClickListener(this);
            findViewById(C1661R.id.watchface_rotate_left).setOnClickListener(this);
            findViewById(C1661R.id.watchface_rotate_right).setOnClickListener(this);
            findViewById(C1661R.id.watchface_remove_image).setOnClickListener(this);
            findViewById(C1661R.id.button_watchface_open_menu_companion).setOnClickListener(this);
            findViewById(C1661R.id.button_watchface_reset_menu_structure).setOnClickListener(this);
            return;
        }
        throw new IllegalArgumentException("Must provide a device when invoking this activity");
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.AbstractGBActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onResume() {
        super.onResume();
        reloadMenuStructureIndicator();
    }

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, android.app.Activity
    public void onActivityResult(int requestCode, int resultCode, Intent resultData) {
        super.onActivityResult(requestCode, resultCode, resultData);
        if (requestCode == 0 && resultCode == -1) {
            Uri imageUri = resultData.getData();
            if (imageUri == null) {
                this.LOG.warn("No image selected");
                return;
            }
            try {
                this.selectedBackgroundImage = createImageFromURI(imageUri);
                renderWatchfacePreview();
                return;
            } catch (IOException e) {
                this.LOG.warn("Error converting selected image to Bitmap", (Throwable) e);
                return;
            }
        }
        if (requestCode == 1 && resultCode == -1 && resultData != null) {
            this.watchfaceSettings = (HybridHRWatchfaceSettings) resultData.getSerializableExtra("watchfaceSettings");
            return;
        }
        if (requestCode == 2 && resultCode == -1 && resultData != null) {
            int widgetIndex = ((Integer) resultData.getSerializableExtra("widgetIndex")).intValue();
            HybridHRWatchfaceWidget editedWidget = (HybridHRWatchfaceWidget) resultData.getSerializableExtra("widgetSettings");
            if (widgetIndex >= 0) {
                this.widgets.set(widgetIndex, editedWidget);
            } else {
                this.widgets.add(editedWidget);
            }
            renderWatchfacePreview();
        }
    }

    @Override // android.app.Activity
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(C1661R.menu.activity_hybridhr_watchface_designer_actionbar, menu);
        return super.onCreateOptionsMenu(menu);
    }

    @Override // android.app.Activity
    public boolean onOptionsItemSelected(MenuItem item) {
        int id2 = item.getItemId();
        if (id2 == C1661R.id.button_save_watchface) {
            sendToWatch(false);
        } else if (id2 == C1661R.id.button_preview_watchface) {
            sendToWatch(true);
        }
        return super.onOptionsItemSelected(item);
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View v) {
        int buttonId = v.getId();
        if (buttonId == C1661R.id.button_edit_name) {
            final EditText input = new EditText(this);
            input.setText(this.watchfaceName);
            input.setId(0);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -1);
            input.setLayoutParams(lp);
            new MaterialAlertDialogBuilder(this).setView((View) input).setNegativeButton(C1661R.string.fossil_hr_new_action_cancel, (DialogInterface.OnClickListener) null).setPositiveButton(C1661R.string.f362ok, new DialogInterface.OnClickListener() { // from class: id.icapps.savera.devices.qhybrid.HybridHRWatchfaceDesignerActivity.2
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialog, int which) {
                    HybridHRWatchfaceDesignerActivity.this.setWatchfaceName(input.getText().toString());
                }
            }).setTitle(C1661R.string.watchface_dialog_title_set_name).show();
            return;
        }
        if (buttonId == C1661R.id.watchface_invert_colors) {
            if (this.selectedBackgroundImage != null) {
                this.selectedBackgroundImage = BitmapUtil.invertBitmapColors(this.selectedBackgroundImage);
                for (int i = 0; i < this.widgets.size(); i++) {
                    HybridHRWatchfaceWidget widget = this.widgets.get(i);
                    widget.setColor(widget.getColor() ^ 1);
                    this.widgets.set(i, widget);
                }
                renderWatchfacePreview();
                if (this.defaultWidgetColor == HybridHRWatchfaceWidget.COLOR_WHITE) {
                    this.defaultWidgetColor = HybridHRWatchfaceWidget.COLOR_BLACK;
                    return;
                } else {
                    this.defaultWidgetColor = HybridHRWatchfaceWidget.COLOR_WHITE;
                    return;
                }
            }
            return;
        }
        if (buttonId == C1661R.id.button_set_background) {
            Intent intent = new Intent("android.intent.action.OPEN_DOCUMENT");
            intent.addCategory("android.intent.category.OPENABLE");
            intent.setType("image/*");
            startActivityForResult(intent, 0);
            return;
        }
        if (buttonId == C1661R.id.button_add_widget) {
            showWidgetEditPopup(-1);
            return;
        }
        if (buttonId == C1661R.id.button_watchface_settings) {
            showWatchfaceSettingsPopup();
            return;
        }
        if (buttonId == C1661R.id.watchface_rotate_left) {
            if (this.selectedBackgroundImage != null) {
                this.selectedBackgroundImage = BitmapUtil.rotateImage(this.selectedBackgroundImage, -90);
                renderWatchfacePreview();
                return;
            }
            return;
        }
        if (buttonId == C1661R.id.watchface_rotate_right) {
            if (this.selectedBackgroundImage != null) {
                this.selectedBackgroundImage = BitmapUtil.rotateImage(this.selectedBackgroundImage, 90);
                renderWatchfacePreview();
                return;
            }
            return;
        }
        if (buttonId == C1661R.id.watchface_remove_image) {
            deleteWatchfaceBackground();
            renderWatchfacePreview();
            return;
        }
        if (buttonId == C1661R.id.button_watchface_open_menu_companion) {
            try {
                AndroidUtils.openApp("d.d.hrmenucompanion");
                return;
            } catch (Exception e) {
                C2505GB.toast(getString(C1661R.string.error_menu_companion_not_installed), 0, 1);
                AndroidUtils.openWebsite("https://github.com/dakhnod/Fossil-HR-Menu-Companion/releases/latest");
                return;
            }
        }
        if (buttonId == C1661R.id.button_watchface_reset_menu_structure) {
            SharedPreferences prefs = GBApplication.getDeviceSpecificSharedPrefs(this.mGBDevice.getAddress());
            prefs.edit().remove("MENU_STRUCTURE_JSON").apply();
            C2505GB.toast(getString(C1661R.string.info_menu_structure_removed), 0, 1);
            reloadMenuStructureIndicator();
        }
    }

    private void reloadMenuStructureIndicator() {
        SharedPreferences prefs = GBApplication.getDeviceSpecificSharedPrefs(this.mGBDevice.getAddress());
        String menuStructureJson = prefs.getString("MENU_STRUCTURE_JSON", "");
        boolean active = !menuStructureJson.isEmpty();
        ((Button) findViewById(C1661R.id.button_watchface_reset_menu_structure)).setEnabled(active);
        findViewById(C1661R.id.fossil_menu_structure_hint_container).setVisibility(active ? 0 : 8);
        if (active) {
            ((TextView) findViewById(C1661R.id.text_watchface_menu_structure)).setText(getString(C1661R.string.info_menu_structure_contents, new Object[]{menuStructureJson}));
        }
    }

    @Override // android.view.View.OnLongClickListener
    public boolean onLongClick(View view) {
        view.startDrag(null, new View.DragShadowBuilder(view), view, 0);
        view.setVisibility(4);
        return true;
    }

    @Override // android.view.View.OnDragListener
    public boolean onDrag(View targetView, DragEvent event) {
        View draggedWidget = (View) event.getLocalState();
        switch (event.getAction()) {
            case 1:
                findViewById(C1661R.id.watchface_widget_delete_layout).setVisibility(0);
                return true;
            case 2:
            default:
                return true;
            case 3:
                if (targetView.getId() == C1661R.id.watchface_widget_delete_droparea) {
                    this.widgets.remove(draggedWidget.getId());
                    renderWatchfacePreview();
                    return true;
                }
                if (targetView.getId() == C1661R.id.hybridhr_background_image) {
                    int posX = (int) (event.getX() / this.scaleFactor);
                    int posY = (int) (event.getY() / this.scaleFactor);
                    this.widgets.get(draggedWidget.getId()).setPosX(posX);
                    this.widgets.get(draggedWidget.getId()).setPosY(posY);
                    renderWatchfacePreview();
                    return true;
                }
                return true;
            case 4:
                if (!event.getResult()) {
                    draggedWidget.setVisibility(0);
                }
                findViewById(C1661R.id.watchface_widget_delete_droparea).setBackgroundColor(0);
                findViewById(C1661R.id.watchface_widget_delete_layout).setVisibility(8);
                return true;
            case 5:
                if (targetView.getId() == C1661R.id.watchface_widget_delete_droparea) {
                    findViewById(C1661R.id.watchface_widget_delete_droparea).setBackgroundColor(SupportMenu.CATEGORY_MASK);
                    return true;
                }
                return true;
            case 6:
                if (targetView.getId() == C1661R.id.watchface_widget_delete_droparea) {
                    findViewById(C1661R.id.watchface_widget_delete_droparea).setBackgroundColor(0);
                    return true;
                }
                return true;
        }
    }

    private void loadConfigurationFromApp(String appUUID) {
        String str;
        File backgroundFile;
        File appCacheDir;
        FossilFileReader fileReader;
        String str2;
        String key;
        String str3;
        String str4;
        String str5;
        JSONObject configJSON;
        String str6 = "move_hands_event";
        try {
            String str7 = "light_up_on_notification";
            String str8 = "powersave_hands";
            File appCacheDir2 = this.mCoordinator.getAppCacheDir();
            File backgroundFile2 = new File(appCacheDir2, appUUID + "_bg.png");
            if (backgroundFile2.exists()) {
                str = "powersave_display";
                backgroundFile = backgroundFile2;
            } else {
                str = "powersave_display";
                backgroundFile = new File(appCacheDir2, appUUID + ".png");
            }
            try {
                Bitmap cachedBackground = BitmapFactory.decodeStream(new FileInputStream(backgroundFile));
                this.selectedBackgroundImage = BitmapUtil.convertToGrayscale(BitmapUtil.getCircularBitmap(cachedBackground));
            } catch (IOException e) {
                this.LOG.warn("Error loading cached background image", (Throwable) e);
            }
            File cachedFile = new File(appCacheDir2, appUUID + this.mCoordinator.getAppFileExtension());
            try {
                FossilFileReader fileReader2 = new FossilFileReader(Uri.fromFile(cachedFile), this);
                setWatchfaceName(fileReader2.getName());
                try {
                    JSONObject configJSON2 = fileReader2.getConfigJSON("customWatchFace");
                    if (configJSON2 == null) {
                        return;
                    }
                    Iterator<String> it = configJSON2.keys();
                    while (it.hasNext()) {
                        File cachedFile2 = cachedFile;
                        String key2 = it.next();
                        if (key2.equals("layout")) {
                            try {
                                JSONArray layout = configJSON2.getJSONArray(key2);
                                appCacheDir = appCacheDir2;
                                int i = 0;
                                while (true) {
                                    fileReader = fileReader2;
                                    try {
                                        if (i >= layout.length()) {
                                            break;
                                        }
                                        JSONObject layoutItem = layout.getJSONObject(i);
                                        JSONArray layout2 = layout;
                                        str2 = str6;
                                        try {
                                            if (layoutItem.getString("type").equals("comp")) {
                                                this.widgets.add(HybridHRWatchfaceFactory.parseWidgetJSON(layoutItem));
                                            }
                                            i++;
                                            fileReader2 = fileReader;
                                            layout = layout2;
                                            str6 = str2;
                                        } catch (JSONException e2) {
                                            e = e2;
                                            this.LOG.warn("JSON parsing error", (Throwable) e);
                                            key = str7;
                                            str3 = str8;
                                            str4 = str;
                                            str5 = str2;
                                            configJSON = configJSON2;
                                            str6 = str5;
                                            str8 = str3;
                                            configJSON2 = configJSON;
                                            appCacheDir2 = appCacheDir;
                                            str7 = key;
                                            str = str4;
                                            cachedFile = cachedFile2;
                                            fileReader2 = fileReader;
                                        }
                                    } catch (JSONException e3) {
                                        e = e3;
                                        str2 = str6;
                                    }
                                }
                                str2 = str6;
                            } catch (JSONException e4) {
                                e = e4;
                                appCacheDir = appCacheDir2;
                                fileReader = fileReader2;
                                str2 = str6;
                            }
                            key = str7;
                            str3 = str8;
                            str4 = str;
                            str5 = str2;
                            configJSON = configJSON2;
                        } else {
                            appCacheDir = appCacheDir2;
                            fileReader = fileReader2;
                            String str9 = str6;
                            if (key2.equals(DeviceService.EXTRA_CONFIG)) {
                                try {
                                    JSONObject watchfaceConfig = configJSON2.getJSONObject(key2);
                                    if (watchfaceConfig.has("timeout_display_full")) {
                                        try {
                                            this.watchfaceSettings.setDisplayTimeoutFull((watchfaceConfig.getInt("timeout_display_full") / 60) / 1000);
                                        } catch (JSONException e5) {
                                            e = e5;
                                            str4 = str;
                                            str5 = str9;
                                            configJSON = configJSON2;
                                            key = str7;
                                            str3 = str8;
                                            this.LOG.warn("JSON parsing error", (Throwable) e);
                                            str6 = str5;
                                            str8 = str3;
                                            configJSON2 = configJSON;
                                            appCacheDir2 = appCacheDir;
                                            str7 = key;
                                            str = str4;
                                            cachedFile = cachedFile2;
                                            fileReader2 = fileReader;
                                        }
                                    }
                                    if (watchfaceConfig.has("timeout_display_partial")) {
                                        this.watchfaceSettings.setDisplayTimeoutPartial((watchfaceConfig.getInt("timeout_display_partial") / 60) / 1000);
                                    }
                                    if (watchfaceConfig.has("wrist_flick_hands_relative")) {
                                        this.watchfaceSettings.setWristFlickHandsMoveRelative(watchfaceConfig.getBoolean("wrist_flick_hands_relative"));
                                    }
                                    if (watchfaceConfig.has("wrist_flick_duration")) {
                                        this.watchfaceSettings.setWristFlickDuration(watchfaceConfig.getInt("wrist_flick_duration"));
                                    }
                                    if (watchfaceConfig.has("wrist_flick_move_hour")) {
                                        this.watchfaceSettings.setWristFlickMoveHour(watchfaceConfig.getInt("wrist_flick_move_hour"));
                                    }
                                    if (watchfaceConfig.has("wrist_flick_move_minute")) {
                                        this.watchfaceSettings.setWristFlickMoveMinute(watchfaceConfig.getInt("wrist_flick_move_minute"));
                                    }
                                    if (watchfaceConfig.has("toggle_widgets_event")) {
                                        this.watchfaceSettings.setToggleWidgetsEvent(watchfaceConfig.getString("toggle_widgets_event"));
                                    }
                                    if (watchfaceConfig.has("toggle_backlight_event")) {
                                        this.watchfaceSettings.setToggleBacklightEvent(watchfaceConfig.getString("toggle_backlight_event"));
                                    }
                                    str5 = str9;
                                    try {
                                        if (watchfaceConfig.has(str5)) {
                                            try {
                                                this.watchfaceSettings.setMoveHandsEvent(watchfaceConfig.getString(str5));
                                            } catch (JSONException e6) {
                                                e = e6;
                                                str4 = str;
                                                configJSON = configJSON2;
                                                key = str7;
                                                str3 = str8;
                                                this.LOG.warn("JSON parsing error", (Throwable) e);
                                                str6 = str5;
                                                str8 = str3;
                                                configJSON2 = configJSON;
                                                appCacheDir2 = appCacheDir;
                                                str7 = key;
                                                str = str4;
                                                cachedFile = cachedFile2;
                                                fileReader2 = fileReader;
                                            }
                                        }
                                        str4 = str;
                                        try {
                                            if (watchfaceConfig.has(str4)) {
                                                try {
                                                    configJSON = configJSON2;
                                                } catch (JSONException e7) {
                                                    e = e7;
                                                    configJSON = configJSON2;
                                                    key = str7;
                                                    str3 = str8;
                                                }
                                                try {
                                                    this.watchfaceSettings.setPowersaveDisplay(watchfaceConfig.getBoolean(str4));
                                                } catch (JSONException e8) {
                                                    e = e8;
                                                    key = str7;
                                                    str3 = str8;
                                                    this.LOG.warn("JSON parsing error", (Throwable) e);
                                                    str6 = str5;
                                                    str8 = str3;
                                                    configJSON2 = configJSON;
                                                    appCacheDir2 = appCacheDir;
                                                    str7 = key;
                                                    str = str4;
                                                    cachedFile = cachedFile2;
                                                    fileReader2 = fileReader;
                                                }
                                            } else {
                                                configJSON = configJSON2;
                                            }
                                            String str10 = str8;
                                            try {
                                                if (watchfaceConfig.has(str10)) {
                                                    try {
                                                        this.watchfaceSettings.setPowersaveHands(watchfaceConfig.getBoolean(str10));
                                                    } catch (JSONException e9) {
                                                        e = e9;
                                                        key = str7;
                                                        str3 = str10;
                                                        this.LOG.warn("JSON parsing error", (Throwable) e);
                                                        str6 = str5;
                                                        str8 = str3;
                                                        configJSON2 = configJSON;
                                                        appCacheDir2 = appCacheDir;
                                                        str7 = key;
                                                        str = str4;
                                                        cachedFile = cachedFile2;
                                                        fileReader2 = fileReader;
                                                    }
                                                }
                                                key = str7;
                                                try {
                                                    if (watchfaceConfig.has(key)) {
                                                        str3 = str10;
                                                        try {
                                                            this.watchfaceSettings.setLightUpOnNotification(watchfaceConfig.getBoolean(key));
                                                        } catch (JSONException e10) {
                                                            e = e10;
                                                            this.LOG.warn("JSON parsing error", (Throwable) e);
                                                            str6 = str5;
                                                            str8 = str3;
                                                            configJSON2 = configJSON;
                                                            appCacheDir2 = appCacheDir;
                                                            str7 = key;
                                                            str = str4;
                                                            cachedFile = cachedFile2;
                                                            fileReader2 = fileReader;
                                                        }
                                                    } else {
                                                        str3 = str10;
                                                    }
                                                } catch (JSONException e11) {
                                                    e = e11;
                                                    str3 = str10;
                                                    this.LOG.warn("JSON parsing error", (Throwable) e);
                                                    str6 = str5;
                                                    str8 = str3;
                                                    configJSON2 = configJSON;
                                                    appCacheDir2 = appCacheDir;
                                                    str7 = key;
                                                    str = str4;
                                                    cachedFile = cachedFile2;
                                                    fileReader2 = fileReader;
                                                }
                                            } catch (JSONException e12) {
                                                e = e12;
                                                key = str7;
                                                str3 = str10;
                                            }
                                        } catch (JSONException e13) {
                                            e = e13;
                                            configJSON = configJSON2;
                                            key = str7;
                                            str3 = str8;
                                            this.LOG.warn("JSON parsing error", (Throwable) e);
                                            str6 = str5;
                                            str8 = str3;
                                            configJSON2 = configJSON;
                                            appCacheDir2 = appCacheDir;
                                            str7 = key;
                                            str = str4;
                                            cachedFile = cachedFile2;
                                            fileReader2 = fileReader;
                                        }
                                    } catch (JSONException e14) {
                                        e = e14;
                                        str4 = str;
                                    }
                                } catch (JSONException e15) {
                                    e = e15;
                                    str4 = str;
                                    str5 = str9;
                                }
                            } else {
                                str4 = str;
                                str5 = str9;
                                configJSON = configJSON2;
                                key = str7;
                                str3 = str8;
                            }
                        }
                        str6 = str5;
                        str8 = str3;
                        configJSON2 = configJSON;
                        appCacheDir2 = appCacheDir;
                        str7 = key;
                        str = str4;
                        cachedFile = cachedFile2;
                        fileReader2 = fileReader;
                    }
                } catch (IOException e16) {
                    this.LOG.warn("Could not read config from cached app file", (Throwable) e16);
                } catch (JSONException e17) {
                    this.LOG.warn("JSON parsing error", (Throwable) e17);
                }
            } catch (IOException e18) {
                this.LOG.warn("Could not open cached app file", (Throwable) e18);
            }
        } catch (IOException e19) {
            this.LOG.warn("Could not get external dir while trying to access app cache.", (Throwable) e19);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setWatchfaceName(String name) {
        this.watchfaceName = name;
        TextView watchfaceNameView = (TextView) findViewById(C1661R.id.watchface_name);
        watchfaceNameView.setText(this.watchfaceName);
    }

    private void renderWatchfacePreview() {
        int widgetSize;
        int widgetSize2 = 76;
        if (this.selectedBackgroundImage == null) {
            try {
                this.selectedBackgroundImage = BitmapUtil.getCircularBitmap(BitmapFactory.decodeStream(getAssets().open("fossil_hr/default_background.png")));
            } catch (IOException e) {
                this.LOG.warn("Loading default watchface background failed", (Throwable) e);
            }
        }
        if (this.selectedBackgroundImage != null) {
            this.processedBackgroundImage = Bitmap.createScaledBitmap(this.selectedBackgroundImage, this.displayImageSize, this.displayImageSize, true);
        } else {
            deleteWatchfaceBackground();
        }
        RelativeLayout previewLayout = (RelativeLayout) findViewById(C1661R.id.watchface_preview_layout);
        boolean onlyPreviewIsRemaining = false;
        while (!onlyPreviewIsRemaining) {
            int childCount = previewLayout.getChildCount();
            int i = 0;
            while (true) {
                if (i >= childCount) {
                    break;
                }
                View currentChild = previewLayout.getChildAt(i);
                if (currentChild.getId() == C1661R.id.hybridhr_background_image) {
                    i++;
                } else {
                    previewLayout.removeView(currentChild);
                    break;
                }
            }
            if (i == childCount) {
                onlyPreviewIsRemaining = true;
            }
        }
        Canvas backgroundImageCanvas = new Canvas(this.processedBackgroundImage);
        Paint circlePaint = new Paint();
        circlePaint.setColor(-7829368);
        circlePaint.setAntiAlias(true);
        circlePaint.setStrokeWidth(3.0f);
        circlePaint.setStyle(Paint.Style.STROKE);
        backgroundImageCanvas.drawCircle(this.displayImageSize / 2.0f, this.displayImageSize / 2.0f, (this.displayImageSize / 2.0f) - 2.0f, circlePaint);
        Paint widgetPaint = new Paint();
        widgetPaint.setColor(SupportMenu.CATEGORY_MASK);
        widgetPaint.setStyle(Paint.Style.STROKE);
        widgetPaint.setStrokeWidth(5.0f);
        Bitmap widgetNoPreviewBitmap = Bitmap.createBitmap((int) (76 * this.scaleFactor), (int) (76 * this.scaleFactor), Bitmap.Config.ARGB_8888);
        Canvas widgetCanvas = new Canvas(widgetNoPreviewBitmap);
        widgetCanvas.drawRect(0.0f, 0.0f, 76 * this.scaleFactor, 76 * this.scaleFactor, widgetPaint);
        int i2 = 0;
        while (i2 < this.widgets.size()) {
            HybridHRWatchfaceWidget widget = this.widgets.get(i2);
            RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(-2, -2);
            layoutParams.addRule(5, this.backgroundImageView.getId());
            layoutParams.addRule(6, this.backgroundImageView.getId());
            layoutParams.setMargins((int) ((widget.getPosX() - (widgetSize2 / 2)) * this.scaleFactor), (int) ((widget.getPosY() - (widgetSize2 / 2)) * this.scaleFactor), 0, 0);
            ImageView widgetView = new ImageView(this);
            widgetView.setId(i2);
            try {
                widgetSize = widgetSize2;
            } catch (IOException e2) {
                widgetSize = widgetSize2;
            }
            try {
                widgetView.setImageBitmap(Bitmap.createScaledBitmap(widget.getPreviewImage(this), (int) (widgetSize2 * this.scaleFactor), (int) (widgetSize2 * this.scaleFactor), true));
            } catch (IOException e3) {
                widgetView.setImageBitmap(widgetNoPreviewBitmap);
                widgetView.setLayoutParams(layoutParams);
                widgetView.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.devices.qhybrid.HybridHRWatchfaceDesignerActivity.3
                    @Override // android.view.View.OnClickListener
                    public void onClick(View v) {
                        HybridHRWatchfaceDesignerActivity.this.showWidgetEditPopup(v.getId());
                    }
                });
                widgetView.setOnLongClickListener(this);
                previewLayout.addView(widgetView);
                i2++;
                widgetSize2 = widgetSize;
            }
            widgetView.setLayoutParams(layoutParams);
            widgetView.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.devices.qhybrid.HybridHRWatchfaceDesignerActivity.3
                @Override // android.view.View.OnClickListener
                public void onClick(View v) {
                    HybridHRWatchfaceDesignerActivity.this.showWidgetEditPopup(v.getId());
                }
            });
            widgetView.setOnLongClickListener(this);
            previewLayout.addView(widgetView);
            i2++;
            widgetSize2 = widgetSize;
        }
        this.backgroundImageView.setImageBitmap(this.processedBackgroundImage);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showWidgetEditPopup(int index) {
        HybridHRWatchfaceWidget widget;
        if (index >= 0) {
            widget = this.widgets.get(index);
        } else {
            int posX = 120;
            int posY = 120;
            int currentIndex = this.widgets.size();
            if (currentIndex < 4) {
                HybridHRWidgetPosition newPosition = HybridHRWatchfaceWidget.defaultPositions[currentIndex];
                posX = newPosition.posX;
                posY = newPosition.posY;
                C2505GB.toast(getString(C1661R.string.watchface_dialog_pre_setting_position, new Object[]{getString(newPosition.hintStringResource)}), 0, 1);
            }
            int color = this.defaultWidgetColor;
            if (this.widgets.size() > 0) {
                color = this.widgets.get(0).getColor();
            }
            widget = new HybridHRWatchfaceWidget("widgetDate", posX, posY, 76, 76, color, null);
        }
        Intent intent = new Intent(this, (Class<?>) HybridHRWatchfaceWidgetActivity.class);
        intent.putExtra("widgetIndex", index);
        intent.putExtra("widgetSettings", widget);
        startActivityForResult(intent, 2);
    }

    private void showWatchfaceSettingsPopup() {
        Intent intent = new Intent(this, (Class<?>) HybridHRWatchfaceSettingsActivity.class);
        intent.putExtra("watchfaceSettings", this.watchfaceSettings);
        startActivityForResult(intent, 1);
    }

    private void calculateDisplayImageSize() {
        DisplayMetrics displayMetrics = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);
        this.displayImageSize = (int) Math.round(displayMetrics.widthPixels * 0.75d);
        this.scaleFactor = this.displayImageSize / 240.0f;
    }

    private Bitmap createImageFromURI(Uri imageUri) throws IOException, RuntimeException {
        if (imageUri == null) {
            throw new RuntimeException("No image selected");
        }
        ContentResolver resolver = getContentResolver();
        Cursor c = resolver.query(imageUri, new String[]{"orientation"}, null, null, null);
        c.moveToFirst();
        int orientation = c.getInt(c.getColumnIndex("orientation"));
        c.close();
        Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), imageUri);
        if (orientation != 0) {
            Matrix matrix = new Matrix();
            matrix.postRotate(90.0f);
            bitmap = Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), matrix, true);
        }
        return BitmapUtil.convertToGrayscale(BitmapUtil.getCircularBitmap(bitmap));
    }

    private void deleteWatchfaceBackground() {
        this.selectedBackgroundImage = Bitmap.createBitmap(this.displayImageSize, this.displayImageSize, Bitmap.Config.ARGB_8888);
        this.selectedBackgroundImage.eraseColor(ViewCompat.MEASURED_STATE_MASK);
        this.selectedBackgroundImage = BitmapUtil.getCircularBitmap(this.selectedBackgroundImage);
    }

    private void sendToWatch(boolean preview) {
        HybridHRWatchfaceFactory wfFactory;
        if (preview) {
            wfFactory = new HybridHRWatchfaceFactory("previewWatchface");
        } else {
            wfFactory = new HybridHRWatchfaceFactory(this.watchfaceName);
        }
        wfFactory.setSettings(this.watchfaceSettings);
        wfFactory.setBackground(this.selectedBackgroundImage);
        wfFactory.addWidgets(this.widgets);
        SharedPreferences prefs = GBApplication.getDeviceSpecificSharedPrefs(this.mGBDevice.getAddress());
        String menuStructureJson = prefs.getString("MENU_STRUCTURE_JSON", "");
        if (!menuStructureJson.isEmpty()) {
            try {
                JSONObject menuStructure = new JSONObject(menuStructureJson);
                wfFactory.setMenuStructure(menuStructure);
            } catch (JSONException e) {
                this.LOG.error("Error loading menu structure", (Throwable) e);
            }
        }
        try {
            File tempFile = File.createTempFile("tmpWatchfaceFile", null);
            tempFile.deleteOnExit();
            FileOutputStream fos = new FileOutputStream(tempFile);
            BufferedOutputStream bos = new BufferedOutputStream(fos);
            bos.write(wfFactory.getWapp(this));
            bos.close();
            fos.close();
            final Uri tempAppFileUri = Uri.fromFile(tempFile);
            if (!preview) {
                this.readyToCloseActivity = true;
                final FossilFileReader fossilFile = new FossilFileReader(tempAppFileUri, this);
                GBDeviceApp app = fossilFile.getGBDeviceApp();
                File cacheDir = this.mCoordinator.getAppCacheDir();
                File destFile = new File(cacheDir, app.getUUID().toString() + this.mCoordinator.getAppFileExtension());
                try {
                    if (!destFile.exists()) {
                        findViewById(C1661R.id.watchface_upload_progress_bar).setVisibility(0);
                        GBApplication.deviceService(this.mGBDevice).onInstallApp(tempAppFileUri);
                        FossilHRInstallHandler.saveAppInCache(fossilFile, this.selectedBackgroundImage, wfFactory.getPreviewImage(this), this.mCoordinator, this);
                    } else {
                        final HybridHRWatchfaceFactory hybridHRWatchfaceFactory = wfFactory;
                        new MaterialAlertDialogBuilder(this).setMessage(C1661R.string.watchface_cache_confirm_overwrite).setNegativeButton(C1661R.string.f361no, (DialogInterface.OnClickListener) null).setPositiveButton(C1661R.string.yes, new DialogInterface.OnClickListener() { // from class: id.icapps.savera.devices.qhybrid.HybridHRWatchfaceDesignerActivity.5
                            @Override // android.content.DialogInterface.OnClickListener
                            public void onClick(DialogInterface dialog, int which) {
                                HybridHRWatchfaceDesignerActivity.this.findViewById(C1661R.id.watchface_upload_progress_bar).setVisibility(0);
                                GBApplication.deviceService(HybridHRWatchfaceDesignerActivity.this.mGBDevice).onInstallApp(tempAppFileUri);
                                FossilHRInstallHandler.saveAppInCache(fossilFile, HybridHRWatchfaceDesignerActivity.this.selectedBackgroundImage, hybridHRWatchfaceFactory.getPreviewImage(this), HybridHRWatchfaceDesignerActivity.this.mCoordinator, HybridHRWatchfaceDesignerActivity.this);
                            }
                        }).show();
                    }
                    return;
                } catch (IOException e2) {
                    e = e2;
                }
            } else {
                try {
                    findViewById(C1661R.id.watchface_upload_progress_bar).setVisibility(0);
                    GBApplication.deviceService(this.mGBDevice).onInstallApp(tempAppFileUri);
                    new Handler().postDelayed(new Runnable() { // from class: id.icapps.savera.devices.qhybrid.HybridHRWatchfaceDesignerActivity.4
                        @Override // java.lang.Runnable
                        public void run() {
                            GBApplication.deviceService(HybridHRWatchfaceDesignerActivity.this.mGBDevice).onAppDelete(UUID.nameUUIDFromBytes("previewWatchface".getBytes(StandardCharsets.UTF_8)));
                        }
                    }, 15000L);
                    return;
                } catch (IOException e3) {
                    e = e3;
                }
            }
        } catch (IOException e4) {
            e = e4;
        }
        this.LOG.warn("Error while creating and uploading watchface", (Throwable) e);
    }
}
