package co.nstant.in.cbor.decoder;

import android.support.v4.media.session.PlaybackStateCompat;
import co.nstant.in.cbor.CborDecoder;
import co.nstant.in.cbor.CborException;
import co.nstant.in.cbor.model.AdditionalInformation;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigInteger;

/* loaded from: classes.dex */
public abstract class AbstractDecoder<T> {
    private static final int BUFFER_SIZE = 4096;
    protected static final int INFINITY = -1;
    protected final CborDecoder decoder;
    protected final InputStream inputStream;
    private int maxPreallocationSize;

    public abstract T decode(int i) throws CborException;

    public AbstractDecoder(CborDecoder decoder, InputStream inputStream) {
        this.decoder = decoder;
        this.inputStream = inputStream;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public int nextSymbol() throws CborException {
        try {
            int symbol = this.inputStream.read();
            if (symbol == -1) {
                throw new IOException("Unexpected end of stream");
            }
            return symbol;
        } catch (IOException ioException) {
            throw new CborException(ioException);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public byte[] nextSymbols(int amount) throws CborException {
        try {
            byte[] symbols = new byte[amount];
            int read = this.inputStream.read(symbols);
            if (read == amount) {
                return symbols;
            }
            if (read == -1) {
                throw new IOException("Unexpected end of stream");
            }
            int left = amount - read;
            while (left > 0) {
                int read2 = this.inputStream.read(symbols, amount - left, left);
                if (read2 == -1) {
                    throw new IOException("Unexpected end of stream");
                }
                left -= read2;
            }
            return symbols;
        } catch (IOException ioException) {
            throw new CborException(ioException);
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public byte[] decodeBytes(long length) throws CborException {
        if (length > 2147483647L) {
            throw new CborException("Decoding fixed size items is limited to INTMAX");
        }
        ByteArrayOutputStream bytes = new ByteArrayOutputStream(getPreallocationSize(length));
        long j = PlaybackStateCompat.ACTION_SKIP_TO_QUEUE_ITEM;
        if (length <= PlaybackStateCompat.ACTION_SKIP_TO_QUEUE_ITEM) {
            j = length;
        }
        int chunkSize = (int) j;
        int i = (int) length;
        byte[] buf = new byte[chunkSize];
        while (i > 0) {
            try {
                int read = this.inputStream.read(buf, 0, i > chunkSize ? chunkSize : i);
                if (read == -1) {
                    throw new IOException("Unexpected end of stream");
                }
                bytes.write(buf, 0, read);
                i -= read;
            } catch (IOException e) {
                throw new CborException(e);
            }
        }
        return bytes.toByteArray();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public long getLength(int initialByte) throws CborException {
        switch (AdditionalInformation.ofByte(initialByte)) {
            case DIRECT:
                return initialByte & 31;
            case ONE_BYTE:
                return nextSymbol();
            case TWO_BYTES:
                byte[] symbols = nextSymbols(2);
                long twoByteValue = 0 | ((symbols[0] & 255) << 8);
                return twoByteValue | ((symbols[1] & 255) << 0);
            case FOUR_BYTES:
                byte[] symbols2 = nextSymbols(4);
                long fourByteValue = ((symbols2[0] & 255) << 24) | 0;
                return fourByteValue | ((symbols2[1] & 255) << 16) | ((symbols2[2] & 255) << 8) | ((symbols2[3] & 255) << 0);
            case EIGHT_BYTES:
                byte[] symbols3 = nextSymbols(8);
                long eightByteValue = 0 | ((symbols3[0] & 255) << 56);
                return ((symbols3[5] & 255) << 16) | ((symbols3[4] & 255) << 24) | ((symbols3[2] & 255) << 40) | eightByteValue | ((symbols3[1] & 255) << 48) | ((symbols3[3] & 255) << 32) | ((symbols3[6] & 255) << 8) | ((symbols3[7] & 255) << 0);
            case INDEFINITE:
                return -1L;
            default:
                throw new CborException("Reserved additional information");
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public BigInteger getLengthAsBigInteger(int initialByte) throws CborException {
        switch (AdditionalInformation.ofByte(initialByte)) {
            case DIRECT:
                return BigInteger.valueOf(initialByte & 31);
            case ONE_BYTE:
                return BigInteger.valueOf(nextSymbol());
            case TWO_BYTES:
                byte[] symbols = nextSymbols(2);
                long twoByteValue = 0 | ((symbols[0] & 255) << 8);
                return BigInteger.valueOf(twoByteValue | ((symbols[1] & 255) << 0));
            case FOUR_BYTES:
                byte[] symbols2 = nextSymbols(4);
                long fourByteValue = ((symbols2[0] & 255) << 24) | 0;
                return BigInteger.valueOf(fourByteValue | ((symbols2[1] & 255) << 16) | ((symbols2[2] & 255) << 8) | ((symbols2[3] & 255) << 0));
            case EIGHT_BYTES:
                BigInteger eightByteValue = BigInteger.ZERO;
                byte[] symbols3 = nextSymbols(8);
                return eightByteValue.or(BigInteger.valueOf(symbols3[0] & 255).shiftLeft(56)).or(BigInteger.valueOf(symbols3[1] & 255).shiftLeft(48)).or(BigInteger.valueOf(symbols3[2] & 255).shiftLeft(40)).or(BigInteger.valueOf(symbols3[3] & 255).shiftLeft(32)).or(BigInteger.valueOf(symbols3[4] & 255).shiftLeft(24)).or(BigInteger.valueOf(symbols3[5] & 255).shiftLeft(16)).or(BigInteger.valueOf(symbols3[6] & 255).shiftLeft(8)).or(BigInteger.valueOf(symbols3[7] & 255).shiftLeft(0));
            case INDEFINITE:
                return BigInteger.valueOf(-1L);
            default:
                throw new CborException("Reserved additional information");
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public int getPreallocationSize(long length) {
        int len = Math.abs((int) length);
        return this.maxPreallocationSize > 0 ? Math.min(this.maxPreallocationSize, len) : len;
    }

    public void setMaxPreallocationSize(int maxPreallocationSize) {
        this.maxPreallocationSize = maxPreallocationSize;
    }
}
