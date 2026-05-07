package org.bouncycastle.shaded.crypto.modes;

import org.bouncycastle.shaded.crypto.BlockCipher;
import org.bouncycastle.shaded.crypto.CipherParameters;
import org.bouncycastle.shaded.crypto.DataLengthException;
import org.bouncycastle.shaded.crypto.OutputLengthException;
import org.bouncycastle.shaded.crypto.StreamBlockCipher;
import org.bouncycastle.shaded.crypto.params.ParametersWithIV;
import org.bouncycastle.shaded.util.Arrays;
import org.bouncycastle.shaded.util.Pack;

/* loaded from: classes4.dex */
public class SICBlockCipher extends StreamBlockCipher implements CTRModeCipher {

    /* renamed from: IV */
    private byte[] f905IV;
    private final int blockSize;
    private int byteCount;
    private final BlockCipher cipher;
    private byte[] counter;
    private byte[] counterOut;

    public static CTRModeCipher newInstance(BlockCipher cipher) {
        return new SICBlockCipher(cipher);
    }

    public SICBlockCipher(BlockCipher c) {
        super(c);
        this.cipher = c;
        this.blockSize = this.cipher.getBlockSize();
        this.f905IV = new byte[this.blockSize];
        this.counter = new byte[this.blockSize];
        this.counterOut = new byte[this.blockSize];
        this.byteCount = 0;
    }

    @Override // org.bouncycastle.shaded.crypto.BlockCipher
    public void init(boolean forEncryption, CipherParameters params) throws IllegalArgumentException {
        if (params instanceof ParametersWithIV) {
            ParametersWithIV ivParam = (ParametersWithIV) params;
            this.f905IV = Arrays.clone(ivParam.getIV());
            if (this.blockSize < this.f905IV.length) {
                throw new IllegalArgumentException("CTR/SIC mode requires IV no greater than: " + this.blockSize + " bytes.");
            }
            int maxCounterSize = 8 > this.blockSize / 2 ? this.blockSize / 2 : 8;
            if (this.blockSize - this.f905IV.length > maxCounterSize) {
                throw new IllegalArgumentException("CTR/SIC mode requires IV of at least: " + (this.blockSize - maxCounterSize) + " bytes.");
            }
            if (ivParam.getParameters() != null) {
                this.cipher.init(true, ivParam.getParameters());
            }
            reset();
            return;
        }
        throw new IllegalArgumentException("CTR/SIC mode requires ParametersWithIV");
    }

    @Override // org.bouncycastle.shaded.crypto.BlockCipher
    public String getAlgorithmName() {
        return this.cipher.getAlgorithmName() + "/SIC";
    }

    @Override // org.bouncycastle.shaded.crypto.BlockCipher
    public int getBlockSize() {
        return this.cipher.getBlockSize();
    }

    @Override // org.bouncycastle.shaded.crypto.BlockCipher
    public int processBlock(byte[] in, int inOff, byte[] out, int outOff) throws DataLengthException, IllegalStateException {
        if (this.byteCount != 0) {
            processBytes(in, inOff, this.blockSize, out, outOff);
            return this.blockSize;
        }
        if (this.blockSize + inOff > in.length) {
            throw new DataLengthException("input buffer too small");
        }
        if (this.blockSize + outOff > out.length) {
            throw new OutputLengthException("output buffer too short");
        }
        this.cipher.processBlock(this.counter, 0, this.counterOut, 0);
        for (int i = 0; i < this.blockSize; i++) {
            out[outOff + i] = (byte) (in[inOff + i] ^ this.counterOut[i]);
        }
        incrementCounter();
        return this.blockSize;
    }

    @Override // org.bouncycastle.shaded.crypto.StreamBlockCipher, org.bouncycastle.shaded.crypto.StreamCipher
    public int processBytes(byte[] in, int inOff, int len, byte[] out, int outOff) throws DataLengthException {
        byte next;
        if (inOff + len > in.length) {
            throw new DataLengthException("input buffer too small");
        }
        if (outOff + len > out.length) {
            throw new OutputLengthException("output buffer too short");
        }
        for (int i = 0; i < len; i++) {
            if (this.byteCount == 0) {
                checkLastIncrement();
                this.cipher.processBlock(this.counter, 0, this.counterOut, 0);
                byte b = in[inOff + i];
                byte[] bArr = this.counterOut;
                int i2 = this.byteCount;
                this.byteCount = i2 + 1;
                next = (byte) (b ^ bArr[i2]);
            } else {
                byte b2 = in[inOff + i];
                byte[] bArr2 = this.counterOut;
                int i3 = this.byteCount;
                this.byteCount = i3 + 1;
                next = (byte) (b2 ^ bArr2[i3]);
                if (this.byteCount == this.counter.length) {
                    this.byteCount = 0;
                    incrementCounter();
                }
            }
            out[outOff + i] = next;
        }
        return len;
    }

    @Override // org.bouncycastle.shaded.crypto.StreamBlockCipher
    protected byte calculateByte(byte in) throws DataLengthException, IllegalStateException {
        if (this.byteCount == 0) {
            checkLastIncrement();
            this.cipher.processBlock(this.counter, 0, this.counterOut, 0);
            byte[] bArr = this.counterOut;
            int i = this.byteCount;
            this.byteCount = i + 1;
            return (byte) (bArr[i] ^ in);
        }
        byte[] bArr2 = this.counterOut;
        int i2 = this.byteCount;
        this.byteCount = i2 + 1;
        byte rv = (byte) (bArr2[i2] ^ in);
        if (this.byteCount == this.counter.length) {
            this.byteCount = 0;
            incrementCounter();
        }
        return rv;
    }

    private void checkCounter() {
        if (this.f905IV.length < this.blockSize) {
            for (int i = this.f905IV.length - 1; i >= 0; i--) {
                if (this.counter[i] != this.f905IV[i]) {
                    throw new IllegalStateException("Counter in CTR/SIC mode out of range.");
                }
            }
        }
    }

    private void checkLastIncrement() {
        if (this.f905IV.length < this.blockSize && this.counter[this.f905IV.length - 1] != this.f905IV[this.f905IV.length - 1]) {
            throw new IllegalStateException("Counter in CTR/SIC mode out of range.");
        }
    }

    private void incrementCounter() {
        byte b;
        int i = this.counter.length;
        do {
            i--;
            if (i >= 0) {
                byte[] bArr = this.counter;
                b = (byte) (bArr[i] + 1);
                bArr[i] = b;
            } else {
                return;
            }
        } while (b == 0);
    }

    private void incrementCounterAt(int pos) {
        byte b;
        int i = this.counter.length - pos;
        do {
            i--;
            if (i >= 0) {
                byte[] bArr = this.counter;
                b = (byte) (bArr[i] + 1);
                bArr[i] = b;
            } else {
                return;
            }
        } while (b == 0);
    }

    private void incrementCounter(int offSet) {
        byte old = this.counter[this.counter.length - 1];
        byte[] bArr = this.counter;
        int length = this.counter.length - 1;
        bArr[length] = (byte) (bArr[length] + offSet);
        if (old != 0 && this.counter[this.counter.length - 1] < old) {
            incrementCounterAt(1);
        }
    }

    private void decrementCounterAt(int pos) {
        byte b;
        int i = this.counter.length - pos;
        do {
            i--;
            if (i >= 0) {
                b = (byte) (r2[i] - 1);
                this.counter[i] = b;
            } else {
                return;
            }
        } while (b == -1);
    }

    private void adjustCounter(long n) {
        if (n >= 0) {
            long numBlocks = (this.byteCount + n) / this.blockSize;
            long rem = numBlocks;
            if (rem > 255) {
                for (int i = 5; i >= 1; i--) {
                    long diff = 1 << (i * 8);
                    while (rem >= diff) {
                        incrementCounterAt(i);
                        rem -= diff;
                    }
                }
            }
            incrementCounter((int) rem);
            this.byteCount = (int) ((this.byteCount + n) - (this.blockSize * numBlocks));
            return;
        }
        long numBlocks2 = ((-n) - this.byteCount) / this.blockSize;
        long rem2 = numBlocks2;
        if (rem2 > 255) {
            for (int i2 = 5; i2 >= 1; i2--) {
                long diff2 = 1 << (i2 * 8);
                while (rem2 > diff2) {
                    decrementCounterAt(i2);
                    rem2 -= diff2;
                }
            }
        }
        for (long i3 = 0; i3 != rem2; i3++) {
            decrementCounterAt(0);
        }
        int gap = (int) (this.byteCount + n + (this.blockSize * numBlocks2));
        if (gap >= 0) {
            this.byteCount = 0;
        } else {
            decrementCounterAt(0);
            this.byteCount = this.blockSize + gap;
        }
    }

    @Override // org.bouncycastle.shaded.crypto.BlockCipher
    public void reset() {
        Arrays.fill(this.counter, (byte) 0);
        System.arraycopy(this.f905IV, 0, this.counter, 0, this.f905IV.length);
        this.cipher.reset();
        this.byteCount = 0;
    }

    @Override // org.bouncycastle.shaded.crypto.SkippingCipher
    public long skip(long numberOfBytes) {
        adjustCounter(numberOfBytes);
        checkCounter();
        this.cipher.processBlock(this.counter, 0, this.counterOut, 0);
        return numberOfBytes;
    }

    @Override // org.bouncycastle.shaded.crypto.SkippingCipher
    public long seekTo(long position) {
        reset();
        return skip(position);
    }

    @Override // org.bouncycastle.shaded.crypto.SkippingCipher
    public long getPosition() {
        int v;
        byte[] res = new byte[this.counter.length];
        System.arraycopy(this.counter, 0, res, 0, res.length);
        for (int i = res.length - 1; i >= 1; i--) {
            if (i < this.f905IV.length) {
                v = (res[i] & 255) - (this.f905IV[i] & 255);
            } else {
                int v2 = res[i];
                v = v2 & 255;
            }
            if (v < 0) {
                int i2 = i - 1;
                res[i2] = (byte) (res[i2] - 1);
                v += 256;
            }
            res[i] = (byte) v;
        }
        int i3 = res.length;
        return (Pack.bigEndianToLong(res, i3 - 8) * this.blockSize) + this.byteCount;
    }
}
