package id.icapps.savera.service.btle.profiles.alertnotification;

import id.icapps.savera.service.btle.BLETypeConversions;

/* loaded from: classes4.dex */
public class AlertNotificationControl {
    private AlertCategory category;
    private Command command;

    public void setCategory(AlertCategory category) {
        this.category = category;
    }

    public void setCommand(Command command) {
        this.command = command;
    }

    public AlertCategory getCategory() {
        return this.category;
    }

    public Command getCommand() {
        return this.command;
    }

    public byte[] getControlMessage() {
        return new byte[]{BLETypeConversions.fromUint8(this.command.getId()), BLETypeConversions.fromUint8(this.category.getId())};
    }
}
