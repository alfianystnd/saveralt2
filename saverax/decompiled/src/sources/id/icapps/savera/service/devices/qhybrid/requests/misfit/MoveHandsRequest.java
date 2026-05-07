package id.icapps.savera.service.devices.qhybrid.requests.misfit;

import id.icapps.savera.service.devices.qhybrid.requests.Request;
import java.nio.ByteBuffer;

/* loaded from: classes9.dex */
public class MoveHandsRequest extends Request {
    public MoveHandsRequest(MovementConfiguration movement) {
        init(movement);
    }

    private void init(MovementConfiguration movement) {
        int count = movement.isHourSet() ? 0 + 1 : 0;
        if (movement.isMinuteSet()) {
            count++;
        }
        if (movement.isSubSet()) {
            count++;
        }
        ByteBuffer buffer = createBuffer((count * 5) + 5);
        buffer.put(movement.isRelativeMovement() ? (byte) 1 : (byte) 2);
        buffer.put((byte) count);
        if (movement.isHourSet()) {
            buffer.put((byte) 1);
            buffer.putShort((short) Math.abs(movement.getHourDegrees()));
            if (movement.isRelativeMovement()) {
                buffer.put(movement.getHourDegrees() >= 0 ? (byte) 1 : (byte) 2);
            } else {
                buffer.put((byte) 3);
            }
            buffer.put((byte) 1);
        }
        if (movement.isMinuteSet()) {
            buffer.put((byte) 2);
            buffer.putShort((short) Math.abs(movement.getMinuteDegrees()));
            if (movement.isRelativeMovement()) {
                buffer.put(movement.getMinuteDegrees() >= 0 ? (byte) 1 : (byte) 2);
            } else {
                buffer.put((byte) 3);
            }
            buffer.put((byte) 1);
        }
        if (movement.isSubSet()) {
            buffer.put((byte) 3);
            buffer.putShort((short) Math.abs(movement.getSubDegrees()));
            if (movement.isRelativeMovement()) {
                buffer.put(movement.getSubDegrees() >= 0 ? (byte) 1 : (byte) 2);
            } else {
                buffer.put((byte) 3);
            }
            buffer.put((byte) 1);
        }
        this.data = buffer.array();
    }

    @Override // id.icapps.savera.service.devices.qhybrid.requests.Request
    public byte[] getStartSequence() {
        return new byte[]{2, 21, 3};
    }

    /* loaded from: classes9.dex */
    public static class MovementConfiguration {
        private int hourDegrees;
        private int minuteDegrees;
        private boolean relativeMovement;
        private int subDegrees;
        private boolean hourSet = false;
        private boolean minuteSet = false;
        private boolean subSet = false;

        public MovementConfiguration(boolean relativeMovement) {
            this.relativeMovement = relativeMovement;
        }

        public boolean isRelativeMovement() {
            return this.relativeMovement;
        }

        public void setRelativeMovement(boolean relativeMovement) {
            this.relativeMovement = relativeMovement;
        }

        public int getHourDegrees() {
            return this.hourDegrees;
        }

        public void setHourDegrees(int hourDegrees) {
            this.hourDegrees = hourDegrees;
            this.hourSet = true;
        }

        public int getMinuteDegrees() {
            return this.minuteDegrees;
        }

        public void setMinuteDegrees(int minuteDegrees) {
            this.minuteDegrees = minuteDegrees;
            this.minuteSet = true;
        }

        public int getSubDegrees() {
            return this.subDegrees;
        }

        public void setSubDegrees(int subDegrees) {
            this.subDegrees = subDegrees;
            this.subSet = true;
        }

        public boolean isHourSet() {
            return this.hourSet;
        }

        public boolean isMinuteSet() {
            return this.minuteSet;
        }

        public boolean isSubSet() {
            return this.subSet;
        }
    }
}
