package id.icapps.savera.devices.qhybrid;

import android.content.ContentResolver;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import androidx.core.view.ViewCompat;
import id.icapps.savera.C1661R;
import id.icapps.savera.activities.AbstractGBActivity;
import id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.image.AssetImage;
import id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.image.AssetImageFactory;
import id.icapps.savera.util.C2505GB;
import java.io.IOException;

/* loaded from: classes13.dex */
public class ImageEditActivity extends AbstractGBActivity implements View.OnTouchListener {
    public static final int RESULT_CODE_EDIT_SUCCESS = 0;
    int imageHeight;
    int imageWidth;
    float leftUpperDeltaX;
    float leftUpperDeltaY;
    Bitmap mainBitmap;
    float movementStartDiameter;
    float movementStartFrameX;
    float movementStartFrameY;
    float movementStartX;
    float movementStartY;
    private MovementState movementState;
    ImageView overlay;
    Bitmap overlayBitmap;
    Canvas overlayCanvas;
    Paint overlayPaint;

    /* renamed from: x */
    float f571x = 0.0f;

    /* renamed from: y */
    float f572y = 0.0f;
    float diameter = 0.0f;
    float imageDimension = 0.0f;

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes13.dex */
    public enum MovementState {
        MOVE_UPPER_LEFT,
        MOVE_LOWER_RIGHT,
        MOVE_FRAME
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.AbstractGBActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(C1661R.layout.activity_qhybrid_image_edit);
        final RelativeLayout mainLayout = (RelativeLayout) findViewById(C1661R.id.qhybrid_image_edit_container);
        this.overlay = (ImageView) findViewById(C1661R.id.qhybrid_image_edit_image_overlay);
        this.overlay.setOnTouchListener(this);
        findViewById(C1661R.id.qhybrid_image_edit_okay).setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.devices.qhybrid.ImageEditActivity.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                ImageEditActivity.this.finalizeImage();
            }
        });
        mainLayout.post(new Runnable() { // from class: id.icapps.savera.devices.qhybrid.ImageEditActivity.2
            @Override // java.lang.Runnable
            public void run() {
                try {
                    ImageEditActivity.this.fitImageToLayout(mainLayout);
                } catch (IOException | RuntimeException e) {
                    C2505GB.log("Error formatting image", 3, e);
                    C2505GB.toast("Error formatting image", 1, 3);
                    ImageEditActivity.this.finish();
                }
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void finalizeImage() {
        Bitmap cropped = Bitmap.createBitmap(this.mainBitmap, (int) this.f571x, (int) this.f572y, (int) this.diameter, (int) this.diameter);
        Bitmap scaled = Bitmap.createScaledBitmap(cropped, 400, 400, false);
        cropped.recycle();
        try {
            try {
                AssetImage image = AssetImageFactory.createAssetImage(scaled, false, 0, 0, 0);
                Intent resultIntent = new Intent();
                resultIntent.putExtra("EXTRA_PIXELS_ENCODED", image.getFileData());
                setResult(0, resultIntent);
                finish();
            } catch (IOException e) {
                e.printStackTrace();
            }
        } finally {
            scaled.recycle();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void fitImageToLayout(RelativeLayout mainLayout) throws IOException, RuntimeException {
        float scaleRatio;
        float containerHeight = mainLayout.getHeight();
        float containerWidth = mainLayout.getWidth();
        float containerRelation = containerHeight / containerWidth;
        Bitmap bitmap = createImageFromURI();
        float imageHeight = bitmap.getHeight();
        float imageWidth = bitmap.getWidth();
        float imageRelation = imageHeight / imageWidth;
        if (imageRelation > containerRelation) {
            scaleRatio = containerHeight / imageHeight;
        } else {
            scaleRatio = containerWidth / imageWidth;
        }
        int scaledHeight = (int) (imageHeight * scaleRatio);
        int scaledWidth = (int) (imageWidth * scaleRatio);
        this.imageHeight = scaledHeight;
        this.imageWidth = scaledWidth;
        float min = Math.min(scaledHeight, scaledWidth);
        this.diameter = min;
        this.imageDimension = min;
        this.mainBitmap = Bitmap.createScaledBitmap(bitmap, scaledWidth, scaledHeight, false);
        ImageView mainImageView = (ImageView) findViewById(C1661R.id.qhybrid_image_edit_image);
        mainImageView.setImageBitmap(this.mainBitmap);
        createOverlay(scaledWidth, scaledHeight);
    }

    private void createOverlay(int width, int height) {
        this.overlayBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_4444);
        this.overlayCanvas = new Canvas(this.overlayBitmap);
        this.overlayPaint = new Paint();
        this.overlayPaint.setColor(ViewCompat.MEASURED_STATE_MASK);
        this.overlayPaint.setStyle(Paint.Style.STROKE);
        this.overlayPaint.setStrokeWidth(this.imageDimension / 100.0f);
        renderOverlay();
    }

    private Bitmap createImageFromURI() throws IOException, RuntimeException {
        Uri imageURI = getIntent().getData();
        if (imageURI == null) {
            throw new RuntimeException("no image attached");
        }
        ContentResolver resolver = getContentResolver();
        Cursor c = resolver.query(imageURI, new String[]{"orientation"}, null, null, null);
        c.moveToFirst();
        int orientation = c.getInt(c.getColumnIndex("orientation"));
        c.close();
        Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), imageURI);
        if (orientation != 0) {
            Matrix matrix = new Matrix();
            matrix.postRotate(90.0f);
            return Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), matrix, true);
        }
        return bitmap;
    }

    private void renderOverlay() {
        this.overlayCanvas.drawColor(0, PorterDuff.Mode.CLEAR);
        this.overlayCanvas.drawCircle(this.f571x, this.f572y, this.imageDimension / 15.0f, this.overlayPaint);
        this.overlayCanvas.drawCircle(this.f571x + this.diameter, this.f572y + this.diameter, this.imageDimension / 15.0f, this.overlayPaint);
        this.overlayCanvas.drawCircle(this.f571x + (this.diameter / 2.0f), this.f572y + (this.diameter / 2.0f), this.diameter / 2.0f, this.overlayPaint);
        this.overlay.setImageBitmap(this.overlayBitmap);
    }

    private void forceImageBoundaries() {
        this.f571x = Math.max(this.f571x, 0.0f);
        this.f572y = Math.max(this.f572y, 0.0f);
        this.f571x = Math.min(this.f571x, this.imageWidth - this.diameter);
        this.f572y = Math.min(this.f572y, this.imageHeight - this.diameter);
    }

    @Override // android.view.View.OnTouchListener
    public boolean onTouch(View view, MotionEvent motionEvent) {
        if (motionEvent.getAction() == 0) {
            handleTouchDown(motionEvent);
            return true;
        }
        if (motionEvent.getAction() == 2) {
            handleTouchMove(motionEvent);
            return true;
        }
        return true;
    }

    private void handleTouchMove(MotionEvent motionEvent) {
        if (this.movementState == MovementState.MOVE_UPPER_LEFT) {
            float moveDeltaX = motionEvent.getX() - this.movementStartX;
            float moveDeltaY = motionEvent.getY() - this.movementStartY;
            float mid = (moveDeltaX + moveDeltaY) / 2.0f;
            this.diameter = this.movementStartDiameter - mid;
            this.f571x = this.movementStartX + mid + this.leftUpperDeltaX;
            this.f572y = this.movementStartY + mid + this.leftUpperDeltaY;
        } else if (this.movementState == MovementState.MOVE_LOWER_RIGHT) {
            float moveDeltaX2 = motionEvent.getX() - this.movementStartX;
            float moveDeltaY2 = motionEvent.getY() - this.movementStartY;
            this.diameter = this.movementStartDiameter + ((moveDeltaX2 + moveDeltaY2) / 2.0f);
        } else if (this.movementState == MovementState.MOVE_FRAME) {
            this.f571x = this.movementStartFrameX + (motionEvent.getX() - this.movementStartX);
            this.f572y = this.movementStartFrameY + (motionEvent.getY() - this.movementStartY);
        }
        forceImageBoundaries();
        renderOverlay();
    }

    private void handleTouchDown(MotionEvent motionEvent) {
        this.movementStartX = motionEvent.getX();
        this.movementStartY = motionEvent.getY();
        this.movementStartFrameX = this.f571x;
        this.movementStartFrameY = this.f572y;
        this.movementStartDiameter = this.diameter;
        float threshold = this.imageDimension / 15.0f;
        float upperLeftDeltaX = this.f571x - motionEvent.getX();
        float upperLeftDeltaY = this.f572y - motionEvent.getY();
        float upperLeftDistance = (float) Math.sqrt((upperLeftDeltaX * upperLeftDeltaX) + (upperLeftDeltaY * upperLeftDeltaY));
        if (upperLeftDistance < threshold) {
            this.leftUpperDeltaX = upperLeftDeltaX;
            this.leftUpperDeltaY = upperLeftDeltaY;
            this.movementState = MovementState.MOVE_UPPER_LEFT;
            return;
        }
        float lowerLeftX = this.f571x + this.diameter;
        float lowerLeftY = this.f572y + this.diameter;
        float lowerRightDeltaX = lowerLeftX - motionEvent.getX();
        float lowerRightDeltaY = lowerLeftY - motionEvent.getY();
        float lowerRightDistance = (float) Math.sqrt((lowerRightDeltaX * lowerRightDeltaX) + (lowerRightDeltaY * lowerRightDeltaY));
        if (lowerRightDistance < threshold) {
            this.movementState = MovementState.MOVE_LOWER_RIGHT;
        } else {
            this.movementState = MovementState.MOVE_FRAME;
        }
    }
}
