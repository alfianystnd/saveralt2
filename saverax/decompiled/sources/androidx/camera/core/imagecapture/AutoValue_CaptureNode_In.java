package androidx.camera.core.imagecapture;

import android.util.Size;
import androidx.camera.core.ImageCaptureException;
import androidx.camera.core.ImageReaderProxyProvider;
import androidx.camera.core.imagecapture.CaptureNode;
import androidx.camera.core.processing.Edge;

/* JADX INFO: Access modifiers changed from: package-private */
/* loaded from: classes.dex */
public final class AutoValue_CaptureNode_In extends CaptureNode.AbstractC0232In {
    private final Edge<ImageCaptureException> errorEdge;
    private final ImageReaderProxyProvider imageReaderProxyProvider;
    private final int inputFormat;
    private final int outputFormat;
    private final Edge<ProcessingRequest> requestEdge;
    private final Size size;
    private final boolean virtualCamera;

    /* JADX INFO: Access modifiers changed from: package-private */
    public AutoValue_CaptureNode_In(Size size, int inputFormat, int outputFormat, boolean virtualCamera, ImageReaderProxyProvider imageReaderProxyProvider, Edge<ProcessingRequest> requestEdge, Edge<ImageCaptureException> errorEdge) {
        if (size == null) {
            throw new NullPointerException("Null size");
        }
        this.size = size;
        this.inputFormat = inputFormat;
        this.outputFormat = outputFormat;
        this.virtualCamera = virtualCamera;
        this.imageReaderProxyProvider = imageReaderProxyProvider;
        if (requestEdge == null) {
            throw new NullPointerException("Null requestEdge");
        }
        this.requestEdge = requestEdge;
        if (errorEdge == null) {
            throw new NullPointerException("Null errorEdge");
        }
        this.errorEdge = errorEdge;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    @Override // androidx.camera.core.imagecapture.CaptureNode.AbstractC0232In
    public Size getSize() {
        return this.size;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    @Override // androidx.camera.core.imagecapture.CaptureNode.AbstractC0232In
    public int getInputFormat() {
        return this.inputFormat;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    @Override // androidx.camera.core.imagecapture.CaptureNode.AbstractC0232In
    public int getOutputFormat() {
        return this.outputFormat;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    @Override // androidx.camera.core.imagecapture.CaptureNode.AbstractC0232In
    public boolean isVirtualCamera() {
        return this.virtualCamera;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    @Override // androidx.camera.core.imagecapture.CaptureNode.AbstractC0232In
    public ImageReaderProxyProvider getImageReaderProxyProvider() {
        return this.imageReaderProxyProvider;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    @Override // androidx.camera.core.imagecapture.CaptureNode.AbstractC0232In
    public Edge<ProcessingRequest> getRequestEdge() {
        return this.requestEdge;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    @Override // androidx.camera.core.imagecapture.CaptureNode.AbstractC0232In
    public Edge<ImageCaptureException> getErrorEdge() {
        return this.errorEdge;
    }

    public String toString() {
        return "In{size=" + this.size + ", inputFormat=" + this.inputFormat + ", outputFormat=" + this.outputFormat + ", virtualCamera=" + this.virtualCamera + ", imageReaderProxyProvider=" + this.imageReaderProxyProvider + ", requestEdge=" + this.requestEdge + ", errorEdge=" + this.errorEdge + "}";
    }

    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof CaptureNode.AbstractC0232In)) {
            return false;
        }
        CaptureNode.AbstractC0232In that = (CaptureNode.AbstractC0232In) o;
        return this.size.equals(that.getSize()) && this.inputFormat == that.getInputFormat() && this.outputFormat == that.getOutputFormat() && this.virtualCamera == that.isVirtualCamera() && (this.imageReaderProxyProvider != null ? this.imageReaderProxyProvider.equals(that.getImageReaderProxyProvider()) : that.getImageReaderProxyProvider() == null) && this.requestEdge.equals(that.getRequestEdge()) && this.errorEdge.equals(that.getErrorEdge());
    }

    public int hashCode() {
        int h$ = 1 * 1000003;
        return ((((((((((((h$ ^ this.size.hashCode()) * 1000003) ^ this.inputFormat) * 1000003) ^ this.outputFormat) * 1000003) ^ (this.virtualCamera ? 1231 : 1237)) * 1000003) ^ (this.imageReaderProxyProvider == null ? 0 : this.imageReaderProxyProvider.hashCode())) * 1000003) ^ this.requestEdge.hashCode()) * 1000003) ^ this.errorEdge.hashCode();
    }
}
