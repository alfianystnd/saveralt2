package id.icapps.savera.adapter;

import android.content.Context;
import android.graphics.Color;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import id.icapps.savera.C1661R;
import id.icapps.savera.LocalStorage;
import id.icapps.savera.devices.DeviceCoordinator;
import id.icapps.savera.impl.GBDeviceCandidate;
import id.icapps.savera.model.DeviceType;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.DeviceHelper;
import java.util.ArrayList;
import java.util.List;
import org.apache.commons.lang3.StringUtils;
import p010j$.util.Objects;

/* loaded from: classes17.dex */
public class ScanBluetoothAdapter extends ArrayAdapter<GBDeviceCandidate> {
    private final Context context;
    private LocalStorage localStorage;

    public ScanBluetoothAdapter(Context context, List<GBDeviceCandidate> deviceCandidates) {
        super(context, 0, deviceCandidates);
        this.context = context;
    }

    @Override // android.widget.ArrayAdapter, android.widget.Adapter
    public View getView(int position, View view, ViewGroup parent) {
        GBDeviceCandidate device = getItem(position);
        if (view == null) {
            LayoutInflater inflater = (LayoutInflater) this.context.getSystemService("layout_inflater");
            view = inflater.inflate(C1661R.layout.scan_bluetooth_item, parent, false);
        }
        ImageView deviceImageView = (ImageView) view.findViewById(C1661R.id.item_image);
        TextView deviceNameLabel = (TextView) view.findViewById(C1661R.id.item_name);
        TextView deviceAddressLabel = (TextView) view.findViewById(C1661R.id.item_details);
        TextView deviceStatus = (TextView) view.findViewById(C1661R.id.item_status);
        LinearLayout deviceLayout = (LinearLayout) view.findViewById(C1661R.id.item_layout);
        DeviceType deviceType = DeviceHelper.getInstance().resolveDeviceType(device);
        DeviceCoordinator coordinator = deviceType.getDeviceCoordinator();
        String name = formatDeviceCandidate(device);
        deviceNameLabel.setText(name);
        deviceAddressLabel.setText(device.getMacAddress());
        deviceImageView.setImageResource(coordinator.getDefaultIconResource());
        List<String> statusLines = new ArrayList<>();
        if (device.isBonded()) {
            statusLines.add(getContext().getString(C1661R.string.device_is_currently_bonded));
        }
        if (!deviceType.isSupported()) {
            statusLines.add(getContext().getString(C1661R.string.device_unsupported));
        }
        if (coordinator.isExperimental()) {
            statusLines.add(getContext().getString(C1661R.string.device_experimental));
        }
        if (coordinator.getBondingStyle() == 3) {
            statusLines.add(getContext().getString(C1661R.string.device_requires_key));
        }
        deviceStatus.setText(TextUtils.join(StringUtils.f882LF, statusLines));
        deviceLayout.setBackgroundColor(Color.parseColor("#00000000"));
        this.localStorage = new LocalStorage(this.context);
        if (Objects.equals(device.getMacAddress(), this.localStorage.getDevice())) {
            deviceLayout.setBackgroundColor(Color.parseColor("#7Fffff00"));
        }
        return view;
    }

    private String formatDeviceCandidate(GBDeviceCandidate device) {
        return device.getRssi() > 0 ? this.context.getString(C1661R.string.device_with_rssi, device.getName(), C2505GB.formatRssi(device.getRssi())) : device.getName();
    }
}
