/*  Copyright (C) 2026

    This file is part of System Integration Department (Savera Mobile).

    Savera is free software: you can redistribute it and/or modify
    it under the terms of the GNU Affero General Public License as published
    by the Free Software Foundation, either version 3 of the License, or
    (at your option) any later version.

    Savera is distributed in the hope that it will be useful,
    but WITHOUT ANY WARRANTY; without even the implied warranty of
    MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
    GNU Affero General Public License for more details.

    You should have received a copy of the GNU Affero General Public License
    along with this program.  If not, see <http://www.gnu.org/licenses/>. */
package id.icapps.savera.devices.xiaomi.miband9active;

import java.util.regex.Pattern;

import id.icapps.savera.R;
import id.icapps.savera.devices.xiaomi.XiaomiCoordinator;

public class MiBand9ActiveCoordinator extends XiaomiCoordinator {
    @Override
    public int getDeviceNameResource() {
        return R.string.devicetype_miband9active;
    }

    @Override
    protected Pattern getSupportedDeviceName() {
        return Pattern.compile("^(Xiaomi( Smart)? Band 9 Active|Redmi Band 9 Active)( [A-Z0-9]{4})?$");
    }

    @Override
    public int getDefaultIconResource() {
        return R.drawable.ic_device_default;
    }

    @Override
    public int getDisabledIconResource() {
        return R.drawable.ic_device_default_disabled;
    }

    @Override
    public ConnectionType getConnectionType() {
        // Mi Band 9 Active uses BLE v2 protocol. Forcing BLE avoids accidental SPP path.
        return ConnectionType.BLE;
    }

    @Override
    public boolean isExperimental() {
        return true;
    }
}
