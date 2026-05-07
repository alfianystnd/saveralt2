/*  Copyright (C) 2023 José Rebelo, Yoran Vulker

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
package id.icapps.savera.service.devices.xiaomi;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import android.content.Context;
import android.widget.Toast;

import androidx.annotation.Nullable;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Arrays;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.service.devices.xiaomi.XiaomiChannelHandler.Channel;
import id.icapps.savera.proto.xiaomi.XiaomiProto;
import id.icapps.savera.service.btle.AbstractBTLEDeviceSupport;
import id.icapps.savera.service.btle.BtLEQueue;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.btle.actions.PlainAction;
import id.icapps.savera.service.btle.actions.SetDeviceStateAction;
import id.icapps.savera.service.btle.actions.SetProgressAction;
import id.icapps.savera.util.GB;

public class XiaomiBleSupport extends XiaomiConnectionSupport {
    private static final Logger LOG = LoggerFactory.getLogger(XiaomiBleSupport.class);

    private XiaomiCharacteristic characteristicCommandRead;
    private XiaomiCharacteristic characteristicCommandWrite;
    private XiaomiCharacteristic characteristicActivityData;
    private XiaomiCharacteristic characteristicDataUpload;
    private boolean bleV2Mode = false;
    private BluetoothGattCharacteristic bleV2CharacteristicRead;
    private BluetoothGattCharacteristic bleV2CharacteristicWrite;
    private final AtomicInteger bleV2PacketSequenceCounter = new AtomicInteger(0);
    private int bleV2MaxWriteSize = 244; // ATT payload, updated on MTU changed
    private final ByteArrayOutputStream bleV2Buffer = new ByteArrayOutputStream();

    private final XiaomiSupport mXiaomiSupport;

    final AbstractBTLEDeviceSupport commsSupport = new AbstractBTLEDeviceSupport(LOG) {
        @Override
        public boolean useAutoConnect() {
            return mXiaomiSupport.useAutoConnect();
        }

        @Override
        protected Set<UUID> getSupportedServices() {
            return XiaomiUuids.BLE_UUIDS.keySet();
        }

        @Override
        public boolean getAutoReconnect() {
            return mXiaomiSupport.getAutoReconnect();
        }

        @Override
        protected TransactionBuilder initializeDevice(final TransactionBuilder builder) {
            bleV2Mode = false;
            bleV2CharacteristicRead = null;
            bleV2CharacteristicWrite = null;
            bleV2PacketSequenceCounter.set(0);
            bleV2Buffer.reset();

            XiaomiUuids.XiaomiBleUuidSet uuidSet = null;
            BluetoothGattCharacteristic btCharacteristicCommandRead = null;
            BluetoothGattCharacteristic btCharacteristicCommandWrite = null;
            BluetoothGattCharacteristic btCharacteristicActivityData = null;
            BluetoothGattCharacteristic btCharacteristicDataUpload = null;

            // Attempt to find a known xiaomi service
            for (Map.Entry<UUID, XiaomiUuids.XiaomiBleUuidSet> xiaomiUuid : XiaomiUuids.BLE_UUIDS.entrySet()) {
                final XiaomiUuids.XiaomiBleUuidSet currentUuidSet = xiaomiUuid.getValue();
                UUID currentChar;

                if ((currentChar = currentUuidSet.getCharacteristicCommandRead()) == null ||
                        (btCharacteristicCommandRead = getCharacteristic(currentChar)) == null) {
                    continue;
                }

                if ((currentChar = currentUuidSet.getCharacteristicCommandWrite()) == null ||
                        (btCharacteristicCommandWrite = getCharacteristic(currentChar)) == null) {
                    continue;
                }

                if ((currentChar = currentUuidSet.getCharacteristicActivityData()) == null ||
                        (btCharacteristicActivityData = getCharacteristic(currentChar)) == null) {
                    continue;
                }

                if ((currentChar = currentUuidSet.getCharacteristicDataUpload()) == null ||
                        (btCharacteristicDataUpload = getCharacteristic(currentChar)) == null) {
                    LOG.warn("btCharacteristicDataUpload characteristic is null");
                    // this characteristic may not be supported by all models
                }

                LOG.debug("Found Xiaomi service: {}", xiaomiUuid.getKey());
                uuidSet = xiaomiUuid.getValue();

                break;
            }

            if (uuidSet == null) {
                // Fallback for Xiaomi BLE v2 protocol (Mi Band 9 Active and newer)
                bleV2CharacteristicRead = getCharacteristic(XiaomiUuids.BLE_V2_CHARACTERISTIC_RX_UUID);
                bleV2CharacteristicWrite = getCharacteristic(XiaomiUuids.BLE_V2_CHARACTERISTIC_TX_UUID);
                if (bleV2CharacteristicRead != null && bleV2CharacteristicWrite != null) {
                    bleV2Mode = true;
                } else {
                    GB.toast(getContext(), "Failed to find known Xiaomi service", Toast.LENGTH_LONG, GB.ERROR);
                    LOG.warn("Failed to find known Xiaomi service");
                    builder.add(new SetDeviceStateAction(getDevice(), GBDevice.State.NOT_CONNECTED, getContext()));
                    return builder;
                }
            }

            // FIXME unsetDynamicState unsets the fw version, which causes problems..
            if (getDevice().getFirmwareVersion() == null) {
                getDevice().setFirmwareVersion(mXiaomiSupport.getCachedFirmwareVersion() != null ?
                        mXiaomiSupport.getCachedFirmwareVersion() :
                        "N/A");
            }

            if (!bleV2Mode && (btCharacteristicCommandRead == null || btCharacteristicCommandWrite == null)) {
                LOG.warn("Characteristics are null, will attempt to reconnect");
                builder.add(new SetDeviceStateAction(getDevice(), GBDevice.State.WAITING_FOR_RECONNECT, getContext()));
                return builder;
            }

            if (bleV2Mode) {
                builder.requestMtu(512);
                builder.add(new SetDeviceStateAction(getDevice(), GBDevice.State.INITIALIZING, getContext()));
                builder.notify(bleV2CharacteristicRead, true);
                builder.add(new SetDeviceStateAction(getDevice(), GBDevice.State.AUTHENTICATING, getContext()));
                builder.writeChunkedData(bleV2CharacteristicWrite, XiaomiSppPacketV2.newSessionConfigPacketBuilder()
                        .setOpCode(XiaomiSppPacketV2.SessionConfigPacket.OPCODE_START_SESSION_REQUEST)
                        .setSequenceNumber(0)
                        .build()
                        .encode(null), bleV2MaxWriteSize);
                return builder;
            }

            // FIXME:
            // Because the first handshake packet is sent before the actions in the builder are run,
            // the maximum message size is not properly initialized if the device itself does not request
            // the MTU to be upgraded. However, since we will upgrade the MTU ourselves to the highest
            // possible (512) and the device will (likely) respond with something higher than 247,
            // we will initialize the characteristics with that MTU.
            final int expectedMtu = 247;
            characteristicCommandRead = new XiaomiCharacteristic(XiaomiBleSupport.this, btCharacteristicCommandRead, mXiaomiSupport.getAuthService());
            characteristicCommandRead.setEncrypted(uuidSet.isEncrypted());
            characteristicCommandRead.setChannelHandler(mXiaomiSupport::handleCommandBytes);
            characteristicCommandRead.setMtu(expectedMtu);
            characteristicCommandWrite = new XiaomiCharacteristic(XiaomiBleSupport.this, btCharacteristicCommandWrite, mXiaomiSupport.getAuthService());
            characteristicCommandWrite.setEncrypted(uuidSet.isEncrypted());
            characteristicCommandWrite.setMtu(expectedMtu);
            characteristicActivityData = new XiaomiCharacteristic(XiaomiBleSupport.this, btCharacteristicActivityData, mXiaomiSupport.getAuthService());
            characteristicActivityData.setChannelHandler(mXiaomiSupport.getHealthService().getActivityFetcher()::addChunk);
            characteristicActivityData.setEncrypted(uuidSet.isEncrypted());
            characteristicActivityData.setMtu(expectedMtu);
            characteristicDataUpload = new XiaomiCharacteristic(XiaomiBleSupport.this, btCharacteristicDataUpload, mXiaomiSupport.getAuthService());
            characteristicDataUpload.setEncrypted(uuidSet.isEncrypted());
            characteristicDataUpload.setIncrementNonce(false);
            characteristicDataUpload.setMtu(expectedMtu);

            // request highest possible MTU; device should response with the highest supported MTU anyway
            builder.requestMtu(512);
            builder.add(new SetDeviceStateAction(getDevice(), GBDevice.State.INITIALIZING, getContext()));
            builder.notify(btCharacteristicCommandWrite, true);
            builder.notify(btCharacteristicCommandRead, true);
            builder.notify(btCharacteristicActivityData, true);
            builder.notify(btCharacteristicDataUpload, true);
            builder.add(new SetDeviceStateAction(getDevice(), GBDevice.State.AUTHENTICATING, getContext()));

            if (uuidSet.isEncrypted()) {
                builder.add(new PlainAction() {
                    @Override
                    public boolean run(BluetoothGatt gatt) {
                        mXiaomiSupport.getAuthService().startEncryptedHandshake();
                        return true;
                    }
                });
            } else {
                builder.add(new PlainAction() {
                    @Override
                    public boolean run(BluetoothGatt gatt) {
                        mXiaomiSupport.getAuthService().startClearTextHandshake();
                        return true;
                    }
                });
            }

            return builder;
        }

        @Override
        public boolean onCharacteristicChanged(final BluetoothGatt gatt, final BluetoothGattCharacteristic characteristic) {
            if (super.onCharacteristicChanged(gatt, characteristic)) {
                return true;
            }

            final UUID characteristicUUID = characteristic.getUuid();
            final byte[] value = characteristic.getValue();

            if (bleV2Mode) {
                if (bleV2CharacteristicRead != null && bleV2CharacteristicRead.getUuid().equals(characteristicUUID)) {
                    handleBleV2Read(value);
                    return true;
                }
                LOG.warn("Unhandled BLE v2 characteristic changed: {} {}", characteristicUUID, GB.hexdump(value));
                return false;
            }

            if (characteristicCommandRead != null && characteristicCommandRead.getCharacteristicUUID().equals(characteristicUUID)) {
                characteristicCommandRead.onCharacteristicChanged(value);
                return true;
            } else if (characteristicCommandWrite != null && characteristicCommandWrite.getCharacteristicUUID().equals(characteristicUUID)) {
                characteristicCommandWrite.onCharacteristicChanged(value);
                return true;
            } else if (characteristicActivityData != null && characteristicActivityData.getCharacteristicUUID().equals(characteristicUUID)) {
                characteristicActivityData.onCharacteristicChanged(value);
                return true;
            } else if (characteristicDataUpload != null && characteristicDataUpload.getCharacteristicUUID().equals(characteristicUUID)) {
                characteristicDataUpload.onCharacteristicChanged(value);
                return true;
            }

            LOG.warn("Unhandled characteristic changed: {} {}", characteristicUUID, GB.hexdump(value));
            return false;
        }

        @Override
        public void onMtuChanged(BluetoothGatt gatt, int mtu, int status) {
            super.onMtuChanged(gatt, mtu, status);

            if (status == BluetoothGatt.GATT_SUCCESS) {
                bleV2MaxWriteSize = Math.max(20, mtu - 3);
            }
            if (characteristicCommandRead != null)
                characteristicCommandRead.setMtu(mtu);
            if (characteristicCommandWrite != null)
                characteristicCommandWrite.setMtu(mtu);
            if (characteristicDataUpload != null)
                characteristicDataUpload.setMtu(mtu);
            if (characteristicActivityData != null)
                characteristicActivityData.setMtu(mtu);
        }

        @Override
        public void disconnect() {
            mXiaomiSupport.onDisconnect();
            super.disconnect();
        }
    };

    public XiaomiBleSupport(final XiaomiSupport xiaomiSupport) {
        this.mXiaomiSupport = xiaomiSupport;
    }

    private void skipBleV2Buffer(int newStart) {
        final byte[] bufferState = bleV2Buffer.toByteArray();
        bleV2Buffer.reset();

        if (newStart < 0) {
            newStart = bufferState.length;
        }
        if (newStart >= bufferState.length) {
            return;
        }

        bleV2Buffer.write(bufferState, newStart, bufferState.length - newStart);
    }

    private int findNextBleV2PacketOffset(final byte[] buffer) {
        for (int i = 1; i < buffer.length; i++) {
            if (buffer[i] == XiaomiSppPacketV2.PACKET_PREAMBLE[0]) {
                return i;
            }
        }
        return -1;
    }

    private void handleBleV2Read(final byte[] value) {
        try {
            bleV2Buffer.write(value);
        } catch (final IOException e) {
            LOG.error("Failed to append BLE v2 buffer", e);
            return;
        }

        processBleV2Buffer();
    }

    private void processBleV2Buffer() {
        boolean shouldProcess = true;
        while (shouldProcess) {
            final byte[] bufferState = bleV2Buffer.toByteArray();
            if (bufferState.length < 8) {
                return;
            }

            final ByteBuffer buffer = ByteBuffer.wrap(bufferState).order(ByteOrder.LITTLE_ENDIAN);
            final byte[] headerMagic = new byte[XiaomiSppPacketV2.PACKET_PREAMBLE.length];
            buffer.get(headerMagic);

            if (!Arrays.equals(XiaomiSppPacketV2.PACKET_PREAMBLE, headerMagic)) {
                final int skipOffset = findNextBleV2PacketOffset(bufferState);
                final int skipBytes = skipOffset < 0 ? bufferState.length : skipOffset;
                LOG.warn("Invalid BLE v2 packet preamble, skipping {} bytes", skipBytes);
                skipBleV2Buffer(skipBytes);
                continue;
            }

            buffer.get(); // flags and packet type
            buffer.get(); // sequence number
            final int packetSize = 8 + (buffer.getShort() & 0xffff);
            buffer.getShort(); // checksum

            if (bufferState.length < packetSize) {
                shouldProcess = false;
            } else {
                processBleV2Packet(Arrays.copyOfRange(bufferState, 0, packetSize));
                skipBleV2Buffer(packetSize);
            }
        }
    }

    private void processBleV2Packet(final byte[] rxBuf) {
        final XiaomiSppPacketV2 decodedPacket = XiaomiSppPacketV2.decode(rxBuf);
        if (decodedPacket == null) {
            LOG.warn("Failed to decode BLE v2 packet: {}", GB.hexdump(rxBuf));
            return;
        }

        switch (decodedPacket.getPacketType()) {
            case XiaomiSppPacketV2.PACKET_TYPE_SESSION_CONFIG: {
                final XiaomiSppPacketV2.SessionConfigPacket sessionConfigPacket =
                        (XiaomiSppPacketV2.SessionConfigPacket) decodedPacket;
                LOG.info("Received BLE v2 session config, opcode={}", sessionConfigPacket.getOpCode());
                if (sessionConfigPacket.getOpCode() == XiaomiSppPacketV2.SessionConfigPacket.OPCODE_START_SESSION_RESPONSE ||
                        sessionConfigPacket.getOpCode() == XiaomiSppPacketV2.SessionConfigPacket.OPCODE_START_SESSION_REQUEST) {
                    mXiaomiSupport.getAuthService().startEncryptedHandshake();
                }
                break;
            }
            case XiaomiSppPacketV2.PACKET_TYPE_DATA: {
                final XiaomiSppPacketV2.DataPacket dataPacket = (XiaomiSppPacketV2.DataPacket) decodedPacket;
                onBleV2PacketReceived(dataPacket.getChannel(), dataPacket.getPayloadBytes(mXiaomiSupport.getAuthService()));
                sendBleV2Ack(decodedPacket.getSequenceNumber());
                break;
            }
            case XiaomiSppPacketV2.PACKET_TYPE_ACK:
                LOG.debug("Received BLE v2 ack for seq {}", decodedPacket.getSequenceNumber());
                break;
            default:
                LOG.warn("Unhandled BLE v2 packet type {}", decodedPacket.getPacketType());
                break;
        }
    }

    private void sendBleV2Ack(final int sequenceNumber) {
        if (!bleV2Mode || bleV2CharacteristicWrite == null) {
            return;
        }

        try {
            final TransactionBuilder builder = commsSupport.createTransactionBuilder(
                    String.format(Locale.ROOT, "send BLE v2 ack %d", sequenceNumber));
            final byte[] ackPacket = new XiaomiSppPacketV2.AckPacket.Builder()
                    .setSequenceNumber(sequenceNumber)
                    .build()
                    .encode(null);
            writeBleV2Chunks(builder, ackPacket);
            builder.queue(commsSupport.getQueue());
        } catch (final Exception e) {
            LOG.error("Failed to send BLE v2 ack for {}", sequenceNumber, e);
        }
    }

    private byte[] encodeBleV2Packet(final Channel channel, final byte[] payloadBytes) {
        return XiaomiSppPacketV2.newDataPacketBuilder()
                .setChannel(channel)
                .setSequenceNumber(bleV2PacketSequenceCounter.getAndIncrement())
                .setOpCode(XiaomiSppPacketV2.DataPacket.getOpCodeForChannel(channel))
                .setPayload(payloadBytes)
                .build()
                .encode(mXiaomiSupport.getAuthService());
    }

    private void writeBleV2Chunks(final TransactionBuilder builder, final byte[] value) {
        builder.writeChunkedData(bleV2CharacteristicWrite, value, bleV2MaxWriteSize);
    }

    private void onBleV2PacketReceived(final Channel channel, final byte[] payload) {
        switch (channel) {
            case ProtobufCommand:
            case Authentication:
                mXiaomiSupport.handleCommandBytes(payload);
                break;
            case Activity:
                mXiaomiSupport.getHealthService().getActivityFetcher().addChunk(payload);
                break;
            case Data:
            case Version:
            case Unknown:
            default:
                LOG.debug("Unhandled BLE v2 channel {} payload {}", channel, GB.hexdump(payload));
                break;
        }
    }

    public void onAuthSuccess() {
        if (bleV2Mode) {
            bleV2Buffer.reset();
            bleV2PacketSequenceCounter.set(0);
            return;
        }
        characteristicCommandRead.reset();
        characteristicCommandWrite.reset();
        characteristicActivityData.reset();
        characteristicDataUpload.reset();
    }

    @Override
    public void setContext(GBDevice device, BluetoothAdapter adapter, Context context) {
        this.commsSupport.setContext(device, adapter, context);
    }

    public void sendCommand(final String taskName, final XiaomiProto.Command command) {
        if (bleV2Mode) {
            if (bleV2CharacteristicWrite == null) {
                LOG.warn("bleV2CharacteristicWrite is null!");
                return;
            }

            try {
                final TransactionBuilder builder = commsSupport.createTransactionBuilder("send " + taskName);
                final Channel channel = command.getType() == XiaomiAuthService.COMMAND_TYPE ?
                        Channel.Authentication :
                        Channel.ProtobufCommand;
                writeBleV2Chunks(builder, encodeBleV2Packet(channel, command.toByteArray()));
                builder.queue(commsSupport.getQueue());
            } catch (final Exception e) {
                LOG.error("Failed to send BLE v2 command {}", taskName, e);
            }
            return;
        }

        if (this.characteristicCommandWrite == null) {
            // Can sometimes happen in race conditions when connecting + receiving calendar event or weather updates
            LOG.warn("characteristicCommandWrite is null!");
            return;
        }

        this.characteristicCommandWrite.write(taskName, command.toByteArray());
    }

    @Override
    public void sendDataChunk(String taskName, byte[] chunk, @Nullable XiaomiCharacteristic.SendCallback callback) {
        if (bleV2Mode) {
            if (bleV2CharacteristicWrite == null) {
                LOG.warn("bleV2CharacteristicWrite is null!");
                return;
            }

            try {
                final TransactionBuilder builder = commsSupport.createTransactionBuilder("send " + taskName);
                writeBleV2Chunks(builder, encodeBleV2Packet(Channel.Data, chunk));
                builder.queue(commsSupport.getQueue());
                if (callback != null) {
                    callback.onSend();
                }
            } catch (final Exception e) {
                LOG.error("Failed to send BLE v2 data chunk {}", taskName, e);
            }
            return;
        }

        if (this.characteristicDataUpload == null) {
            LOG.warn("characteristicDataUpload is null!");
            return;
        }

        this.characteristicDataUpload.write(taskName, chunk, callback);
    }

    @Override
    public void setAutoReconnect(boolean enabled) {
        this.commsSupport.setAutoReconnect(enabled);
    }

    /**
     * Realistically, this function should only be used during auth, as we must schedule the command after
     * notifications were enabled on the characteristics, and for that we need the builder to guarantee the
     * order.
     */
    public void sendCommand(final TransactionBuilder builder, final XiaomiProto.Command command) {
        if (bleV2Mode) {
            if (bleV2CharacteristicWrite == null) {
                LOG.warn("bleV2CharacteristicWrite is null!");
                return;
            }
            final Channel channel = command.getType() == XiaomiAuthService.COMMAND_TYPE ?
                    Channel.Authentication :
                    Channel.ProtobufCommand;
            writeBleV2Chunks(builder, encodeBleV2Packet(channel, command.toByteArray()));
            return;
        }

        if (this.characteristicCommandWrite == null) {
            // Can sometimes happen in race conditions when connecting + receiving calendar event or weather updates
            LOG.warn("characteristicCommandWrite is null!");
            return;
        }

        this.characteristicCommandWrite.write(builder, command.toByteArray());
    }

    public TransactionBuilder createTransactionBuilder(String taskName) {
        return commsSupport.createTransactionBuilder(taskName);
    }

    public BtLEQueue getQueue() {
        return commsSupport.getQueue();
    }

    @Override
    public void onUploadProgress(int textRsrc, int progressPercent, boolean ongoing) {
        try {
            final TransactionBuilder builder = commsSupport.createTransactionBuilder("send data upload progress");
            builder.add(new SetProgressAction(
                    commsSupport.getContext().getString(textRsrc),
                    ongoing,
                    progressPercent,
                    commsSupport.getContext()
            ));
            builder.queue(commsSupport.getQueue());
        } catch (final Exception e) {
            LOG.error("Failed to update progress notification", e);
        }
    }

    @Override
    public boolean connect() {
        return commsSupport.connect();
    }

    @Override
    public void runOnQueue(String taskName, Runnable runnable) {
        final TransactionBuilder b = commsSupport.createTransactionBuilder("run task " + taskName + " on queue");
        b.add(new PlainAction() {
            @Override
            public boolean run(BluetoothGatt gatt) {
                runnable.run();
                return true;
            }
        });
        b.queue(commsSupport.getQueue());
    }

    @Override
    public void dispose() {
        commsSupport.dispose();
    }
}
