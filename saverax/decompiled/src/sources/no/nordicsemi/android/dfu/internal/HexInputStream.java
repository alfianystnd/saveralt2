package no.nordicsemi.android.dfu.internal;

import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;
import no.nordicsemi.android.dfu.internal.exception.HexFileValidationException;

/* loaded from: classes19.dex */
public class HexInputStream extends FilterInputStream {
    private final int LINE_LENGTH;
    private final int MBRSize;
    private final int available;
    private int bytesRead;
    private int lastAddress;
    private final byte[] localBuf;
    private int localPos;
    private int pos;
    private int size;

    public HexInputStream(InputStream in, int mbrSize) throws HexFileValidationException, IOException {
        super(new BufferedInputStream(in));
        this.LINE_LENGTH = 128;
        this.localBuf = new byte[128];
        this.localPos = 128;
        this.size = this.localBuf.length;
        this.lastAddress = 0;
        this.MBRSize = mbrSize;
        this.available = calculateBinSize(mbrSize);
    }

    public HexInputStream(byte[] data, int mbrSize) throws HexFileValidationException, IOException {
        super(new ByteArrayInputStream(data));
        this.LINE_LENGTH = 128;
        this.localBuf = new byte[128];
        this.localPos = 128;
        this.size = this.localBuf.length;
        this.lastAddress = 0;
        this.MBRSize = mbrSize;
        this.available = calculateBinSize(mbrSize);
    }

    /* JADX WARN: Failed to find 'out' block for switch in B:5:0x0020. Please report as an issue. */
    /* JADX WARN: Removed duplicated region for block: B:13:0x006f A[SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:19:0x0066 A[ADDED_TO_REGION, SYNTHETIC] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    private int calculateBinSize(int r13) throws no.nordicsemi.android.dfu.internal.exception.HexFileValidationException, java.io.IOException {
        /*
            r12 = this;
            r0 = 0
            java.io.InputStream r1 = r12.in
            int r2 = r1.available()
            r1.mark(r2)
            r2 = 0
            int r3 = r1.read()     // Catch: java.lang.Throwable -> L74
        Lf:
            r12.checkComma(r3)     // Catch: java.lang.Throwable -> L74
            int r4 = r12.readByte(r1)     // Catch: java.lang.Throwable -> L74
            int r5 = r12.readAddress(r1)     // Catch: java.lang.Throwable -> L74
            int r6 = r12.readByte(r1)     // Catch: java.lang.Throwable -> L74
            r7 = 2
            switch(r6) {
                case 0: goto L5a;
                case 1: goto L55;
                case 2: goto L3b;
                case 3: goto L23;
                case 4: goto L24;
                default: goto L23;
            }     // Catch: java.lang.Throwable -> L74
        L23:
            goto L5f
        L24:
            int r9 = r12.readAddress(r1)     // Catch: java.lang.Throwable -> L74
            if (r0 <= 0) goto L35
            int r10 = r2 >> 16
            int r10 = r10 + 1
            if (r9 == r10) goto L35
        L31:
            r1.reset()
            return r0
        L35:
            int r2 = r9 << 16
            r12.skip(r1, r7)     // Catch: java.lang.Throwable -> L74
            goto L66
        L3b:
            int r9 = r12.readAddress(r1)     // Catch: java.lang.Throwable -> L74
            int r9 = r9 << 4
            if (r0 <= 0) goto L50
            int r10 = r9 >> 16
            int r11 = r2 >> 16
            int r11 = r11 + 1
            if (r10 == r11) goto L50
        L4c:
            r1.reset()
            return r0
        L50:
            r2 = r9
            r12.skip(r1, r7)     // Catch: java.lang.Throwable -> L74
            goto L66
        L55:
            r1.reset()
            return r0
        L5a:
            int r9 = r2 + r5
            if (r9 < r13) goto L5f
            int r0 = r0 + r4
        L5f:
            long r9 = (long) r4
            long r9 = r9 * r7
            long r9 = r9 + r7
            r12.skip(r1, r9)     // Catch: java.lang.Throwable -> L74
        L66:
            int r7 = r1.read()     // Catch: java.lang.Throwable -> L74
            r3 = r7
            r7 = 10
            if (r3 == r7) goto L66
            r7 = 13
            if (r3 == r7) goto L66
            goto Lf
        L74:
            r3 = move-exception
            r1.reset()
            throw r3
        */
        throw new UnsupportedOperationException("Method not decompiled: no.nordicsemi.android.dfu.internal.HexInputStream.calculateBinSize(int):int");
    }

    @Override // java.io.FilterInputStream, java.io.InputStream
    public int available() {
        return this.available - this.bytesRead;
    }

    public int readPacket(byte[] buffer) throws IOException {
        int i = 0;
        while (i < buffer.length) {
            if (this.localPos < this.size) {
                byte[] bArr = this.localBuf;
                int i2 = this.localPos;
                this.localPos = i2 + 1;
                buffer[i] = bArr[i2];
                i++;
            } else {
                int i3 = this.bytesRead;
                int readLine = readLine();
                this.size = readLine;
                this.bytesRead = i3 + readLine;
                if (this.size == 0) {
                    break;
                }
            }
        }
        return i;
    }

    @Override // java.io.FilterInputStream, java.io.InputStream
    public int read() {
        throw new UnsupportedOperationException("Please, use readPacket() method instead");
    }

    @Override // java.io.FilterInputStream, java.io.InputStream
    public int read(byte[] buffer) throws IOException {
        return readPacket(buffer);
    }

    @Override // java.io.FilterInputStream, java.io.InputStream
    public int read(byte[] buffer, int offset, int count) {
        throw new UnsupportedOperationException("Please, use readPacket() method instead");
    }

    public int sizeInBytes() {
        return this.available;
    }

    public int sizeInPackets(int packetSize) {
        int sizeInBytes = sizeInBytes();
        return (sizeInBytes / packetSize) + (sizeInBytes % packetSize > 0 ? 1 : 0);
    }

    private int readLine() throws IOException {
        if (this.pos == -1) {
            return 0;
        }
        InputStream in = this.in;
        while (true) {
            int b = in.read();
            this.pos++;
            if (b != 10 && b != 13) {
                checkComma(b);
                int lineSize = readByte(in);
                this.pos += 2;
                int offset = readAddress(in);
                this.pos += 4;
                int type = readByte(in);
                this.pos += 2;
                switch (type) {
                    case 0:
                        if (this.lastAddress + offset < this.MBRSize) {
                            type = -1;
                            this.pos = (int) (this.pos + skip(in, (lineSize * 2) + 2));
                            break;
                        }
                        break;
                    case 1:
                        this.pos = -1;
                        return 0;
                    case 2:
                        int address = readAddress(in) << 4;
                        this.pos += 4;
                        if (this.bytesRead > 0 && (address >> 16) != (this.lastAddress >> 16) + 1) {
                            return 0;
                        }
                        this.lastAddress = address;
                        this.pos = (int) (this.pos + skip(in, 2L));
                        break;
                    case 3:
                    default:
                        long toBeSkipped = (lineSize * 2) + 2;
                        this.pos = (int) (this.pos + skip(in, toBeSkipped));
                        break;
                    case 4:
                        int address2 = readAddress(in);
                        this.pos += 4;
                        if (this.bytesRead > 0 && address2 != (this.lastAddress >> 16) + 1) {
                            return 0;
                        }
                        this.lastAddress = address2 << 16;
                        this.pos = (int) (this.pos + skip(in, 2L));
                        break;
                }
                if (type == 0) {
                    for (int i = 0; i < this.localBuf.length && i < lineSize; i++) {
                        int b2 = readByte(in);
                        this.pos += 2;
                        this.localBuf[i] = (byte) b2;
                    }
                    int i2 = this.pos;
                    this.pos = (int) (i2 + skip(in, 2L));
                    this.localPos = 0;
                    return lineSize;
                }
            }
        }
    }

    @Override // java.io.FilterInputStream, java.io.InputStream
    public synchronized void mark(int readlimit) {
        try {
            super.mark(this.in.available());
        } catch (IOException e) {
        }
    }

    @Override // java.io.FilterInputStream, java.io.InputStream
    public synchronized void reset() throws IOException {
        super.reset();
        this.pos = 0;
        this.bytesRead = 0;
        this.localPos = 128;
    }

    private void checkComma(int comma) throws HexFileValidationException {
        if (comma != 58) {
            throw new HexFileValidationException("Not a HEX file");
        }
    }

    private long skip(InputStream in, long offset) throws IOException {
        long skipped = in.skip(offset);
        if (skipped < offset) {
            return skipped + in.skip(offset - skipped);
        }
        return skipped;
    }

    private int readByte(InputStream in) throws IOException {
        int first = asciiToInt(in.read());
        int second = asciiToInt(in.read());
        return (first << 4) | second;
    }

    private int readAddress(InputStream in) throws IOException {
        return (readByte(in) << 8) | readByte(in);
    }

    private int asciiToInt(int ascii) {
        if (ascii >= 65) {
            return ascii - 55;
        }
        if (ascii >= 48) {
            return ascii - 48;
        }
        return -1;
    }
}
