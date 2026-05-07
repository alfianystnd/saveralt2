package com.denzcoskun.imageslider;

import android.content.Context;
import android.content.res.TypedArray;
import android.os.Handler;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import androidx.constraintlayout.core.motion.utils.TypedValues;
import androidx.core.content.ContextCompat;
import androidx.viewpager.widget.ViewPager;
import ch.qos.logback.core.CoreConstants;
import com.denzcoskun.imageslider.adapters.ViewPagerAdapter;
import com.denzcoskun.imageslider.animations.BackgroundToForeground;
import com.denzcoskun.imageslider.animations.CubeIn;
import com.denzcoskun.imageslider.animations.CubeOut;
import com.denzcoskun.imageslider.animations.DepthSlide;
import com.denzcoskun.imageslider.animations.FidgetSpinner;
import com.denzcoskun.imageslider.animations.FlipHorizontal;
import com.denzcoskun.imageslider.animations.FlipVertical;
import com.denzcoskun.imageslider.animations.ForegroundToBackground;
import com.denzcoskun.imageslider.animations.Gate;
import com.denzcoskun.imageslider.animations.RotateDown;
import com.denzcoskun.imageslider.animations.RotateUp;
import com.denzcoskun.imageslider.animations.Toss;
import com.denzcoskun.imageslider.animations.ZoomIn;
import com.denzcoskun.imageslider.animations.ZoomOut;
import com.denzcoskun.imageslider.constants.AnimationTypes;
import com.denzcoskun.imageslider.constants.ScaleTypes;
import com.denzcoskun.imageslider.interfaces.ItemChangeListener;
import com.denzcoskun.imageslider.interfaces.ItemClickListener;
import com.denzcoskun.imageslider.interfaces.TouchListener;
import com.denzcoskun.imageslider.models.SlideModel;
import java.lang.reflect.Field;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* compiled from: ImageSlider.kt */
@Metadata(m857bv = {1, 0, 3}, m858d1 = {"\u0000\u009e\u0001\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0002\b\u0003\n\u0002\u0010\t\n\u0000\n\u0002\u0010\u0011\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\b\n\u0002\u0018\u0002\n\u0000\b\u0007\u0018\u00002\u00020\u0001B%\b\u0007\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\n\b\u0002\u0010\u0004\u001a\u0004\u0018\u00010\u0005\u0012\b\b\u0002\u0010\u0006\u001a\u00020\u0007¢\u0006\u0002\u0010\bJ\u000e\u0010+\u001a\u00020\u00072\u0006\u0010!\u001a\u00020\u0016J\u0010\u0010,\u001a\u00020-2\u0006\u0010\u001c\u001a\u00020\u000eH\u0002J\u0016\u0010.\u001a\u00020-2\f\u0010/\u001a\b\u0012\u0004\u0012\u00020100H\u0002J\u0014\u00102\u001a\u00020-2\f\u0010/\u001a\b\u0012\u0004\u0012\u00020100J \u00102\u001a\u00020-2\f\u0010/\u001a\b\u0012\u0004\u0012\u000201002\n\b\u0002\u00103\u001a\u0004\u0018\u000104J\u000e\u00105\u001a\u00020-2\u0006\u0010\u0017\u001a\u00020\u0018J\u000e\u00106\u001a\u00020-2\u0006\u00107\u001a\u000208J\u000e\u00109\u001a\u00020-2\u0006\u0010:\u001a\u00020;J\u000e\u0010<\u001a\u00020-2\u0006\u0010$\u001a\u00020%J\u0010\u0010=\u001a\u00020-2\u0006\u0010>\u001a\u00020\u0007H\u0002J\u0010\u0010?\u001a\u00020-2\b\b\u0002\u0010@\u001a\u00020\u000eJ\u0006\u0010A\u001a\u00020-J\u0012\u0010B\u001a\u00020-*\u00020(2\u0006\u0010C\u001a\u00020DR\u000e\u0010\t\u001a\u00020\nX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\u0007X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\u0007X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\r\u001a\u00020\u000eX\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u0010\u000f\u001a\f\u0012\u0006\u0012\u0004\u0018\u00010\u0011\u0018\u00010\u0010X\u0082\u000e¢\u0006\u0004\n\u0002\u0010\u0012R\u000e\u0010\u0013\u001a\u00020\u0007X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0014\u001a\u00020\u0007X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0015\u001a\u00020\u0016X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0017\u001a\u0004\u0018\u00010\u0018X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0019\u001a\u00020\nX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u001a\u001a\u0004\u0018\u00010\u001bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u001c\u001a\u00020\u000eX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u001d\u001a\u00020\u0007X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u001e\u001a\u00020\u0007X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u001f\u001a\u00020 X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010!\u001a\u00020\u0016X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\"\u001a\u00020\u0016X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010#\u001a\u00020\u0007X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010$\u001a\u0004\u0018\u00010%X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010&\u001a\u00020\u0007X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010'\u001a\u0004\u0018\u00010(X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010)\u001a\u0004\u0018\u00010*X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006E"}, m859d2 = {"Lcom/denzcoskun/imageslider/ImageSlider;", "Landroid/widget/RelativeLayout;", CoreConstants.CONTEXT_SCOPE_VALUE, "Landroid/content/Context;", "attrs", "Landroid/util/AttributeSet;", "defStyleAttr", "", "(Landroid/content/Context;Landroid/util/AttributeSet;I)V", "autoCycle", "", "cornerRadius", "currentPage", "delay", "", "dots", "", "Landroid/widget/ImageView;", "[Landroid/widget/ImageView;", "errorImage", "imageCount", "indicatorAlign", "", "itemChangeListener", "Lcom/denzcoskun/imageslider/interfaces/ItemChangeListener;", "noDots", "pagerDots", "Landroid/widget/LinearLayout;", TypedValues.CycleType.S_WAVE_PERIOD, "placeholder", "selectedDot", "swipeTimer", "Ljava/util/Timer;", "textAlign", "textColor", "titleBackground", "touchListener", "Lcom/denzcoskun/imageslider/interfaces/TouchListener;", "unselectedDot", "viewPager", "Landroidx/viewpager/widget/ViewPager;", "viewPagerAdapter", "Lcom/denzcoskun/imageslider/adapters/ViewPagerAdapter;", "getGravityFromAlign", "scheduleTimer", "", "setAdapter", "imageList", "", "Lcom/denzcoskun/imageslider/models/SlideModel;", "setImageList", "scaleType", "Lcom/denzcoskun/imageslider/constants/ScaleTypes;", "setItemChangeListener", "setItemClickListener", "itemClickListener", "Lcom/denzcoskun/imageslider/interfaces/ItemClickListener;", "setSlideAnimation", "animationType", "Lcom/denzcoskun/imageslider/constants/AnimationTypes;", "setTouchListener", "setupDots", "size", "startSliding", "changeablePeriod", "stopSliding", "setViewPageScroller", "viewPageScroller", "Lcom/denzcoskun/imageslider/ViewPagerScroller;", "imageslider_release"}, m860k = 1, m861mv = {1, 1, 16})
/* loaded from: classes.dex */
public final class ImageSlider extends RelativeLayout {
    private boolean autoCycle;
    private int cornerRadius;
    private int currentPage;
    private long delay;
    private ImageView[] dots;
    private int errorImage;
    private int imageCount;
    private String indicatorAlign;
    private ItemChangeListener itemChangeListener;
    private boolean noDots;
    private LinearLayout pagerDots;
    private long period;
    private int placeholder;
    private int selectedDot;
    private Timer swipeTimer;
    private String textAlign;
    private String textColor;
    private int titleBackground;
    private TouchListener touchListener;
    private int unselectedDot;
    private ViewPager viewPager;
    private ViewPagerAdapter viewPagerAdapter;

    public ImageSlider(Context context) {
        this(context, null, 0, 6, null);
    }

    public ImageSlider(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0, 4, null);
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public ImageSlider(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        Intrinsics.checkParameterIsNotNull(context, "context");
        this.textAlign = "LEFT";
        this.indicatorAlign = "CENTER";
        this.swipeTimer = new Timer();
        this.textColor = "#FFFFFF";
        LayoutInflater.from(getContext()).inflate(C0956R.layout.image_slider, (ViewGroup) this, true);
        this.viewPager = (ViewPager) findViewById(C0956R.id.view_pager);
        this.pagerDots = (LinearLayout) findViewById(C0956R.id.pager_dots);
        TypedArray typedArray = context.getTheme().obtainStyledAttributes(attrs, C0956R.styleable.ImageSlider, defStyleAttr, defStyleAttr);
        this.cornerRadius = typedArray.getInt(C0956R.styleable.ImageSlider_iss_corner_radius, 1);
        this.period = typedArray.getInt(C0956R.styleable.ImageSlider_iss_period, 1000);
        this.delay = typedArray.getInt(C0956R.styleable.ImageSlider_iss_delay, 1000);
        this.autoCycle = typedArray.getBoolean(C0956R.styleable.ImageSlider_iss_auto_cycle, false);
        this.placeholder = typedArray.getResourceId(C0956R.styleable.ImageSlider_iss_placeholder, C0956R.drawable.default_loading);
        this.errorImage = typedArray.getResourceId(C0956R.styleable.ImageSlider_iss_error_image, C0956R.drawable.default_error);
        this.selectedDot = typedArray.getResourceId(C0956R.styleable.ImageSlider_iss_selected_dot, C0956R.drawable.default_selected_dot);
        this.unselectedDot = typedArray.getResourceId(C0956R.styleable.ImageSlider_iss_unselected_dot, C0956R.drawable.default_unselected_dot);
        this.titleBackground = typedArray.getResourceId(C0956R.styleable.ImageSlider_iss_title_background, C0956R.drawable.default_gradient);
        this.noDots = typedArray.getBoolean(C0956R.styleable.ImageSlider_iss_no_dots, false);
        if (typedArray.getString(C0956R.styleable.ImageSlider_iss_text_align) != null) {
            String string = typedArray.getString(C0956R.styleable.ImageSlider_iss_text_align);
            if (string == null) {
                Intrinsics.throwNpe();
            }
            this.textAlign = string;
        }
        if (typedArray.getString(C0956R.styleable.ImageSlider_iss_indicator_align) != null) {
            String string2 = typedArray.getString(C0956R.styleable.ImageSlider_iss_indicator_align);
            if (string2 == null) {
                Intrinsics.throwNpe();
            }
            this.indicatorAlign = string2;
        }
        if (typedArray.getString(C0956R.styleable.ImageSlider_iss_text_color) != null) {
            String string3 = typedArray.getString(C0956R.styleable.ImageSlider_iss_text_color);
            if (string3 == null) {
                Intrinsics.throwNpe();
            }
            this.textColor = string3;
        }
    }

    /* JADX WARN: Illegal instructions before constructor call */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public /* synthetic */ ImageSlider(android.content.Context r1, android.util.AttributeSet r2, int r3, int r4, kotlin.jvm.internal.DefaultConstructorMarker r5) {
        /*
            r0 = this;
            r5 = r4 & 2
            if (r5 == 0) goto L8
            r2 = 0
            r5 = r2
            android.util.AttributeSet r5 = (android.util.AttributeSet) r5
        L8:
            r4 = r4 & 4
            if (r4 == 0) goto Ld
            r3 = 0
        Ld:
            r0.<init>(r1, r2, r3)
            return
        */
        throw new UnsupportedOperationException("Method not decompiled: com.denzcoskun.imageslider.ImageSlider.<init>(android.content.Context, android.util.AttributeSet, int, int, kotlin.jvm.internal.DefaultConstructorMarker):void");
    }

    public final void setImageList(List<SlideModel> imageList) {
        Intrinsics.checkParameterIsNotNull(imageList, "imageList");
        Context context = getContext();
        Intrinsics.checkExpressionValueIsNotNull(context, "context");
        this.viewPagerAdapter = new ViewPagerAdapter(context, imageList, this.cornerRadius, this.errorImage, this.placeholder, this.titleBackground, this.textAlign, this.textColor);
        setAdapter(imageList);
    }

    public static /* synthetic */ void setImageList$default(ImageSlider imageSlider, List list, ScaleTypes scaleTypes, int i, Object obj) {
        if ((i & 2) != 0) {
            scaleTypes = null;
        }
        imageSlider.setImageList(list, scaleTypes);
    }

    public final void setImageList(List<SlideModel> imageList, ScaleTypes scaleType) {
        Intrinsics.checkParameterIsNotNull(imageList, "imageList");
        this.viewPagerAdapter = new ViewPagerAdapter(getContext(), imageList, this.cornerRadius, this.errorImage, this.placeholder, this.titleBackground, scaleType, this.textAlign, this.textColor);
        setAdapter(imageList);
    }

    private final void setAdapter(List<SlideModel> imageList) {
        ViewPager viewPager = this.viewPager;
        if (viewPager == null) {
            Intrinsics.throwNpe();
        }
        viewPager.setAdapter(this.viewPagerAdapter);
        this.imageCount = imageList.size();
        if (!imageList.isEmpty()) {
            if (!this.noDots) {
                setupDots(imageList.size());
            }
            if (this.autoCycle) {
                startSliding$default(this, 0L, 1, null);
            }
        }
    }

    public final void setSlideAnimation(AnimationTypes animationType) {
        Intrinsics.checkParameterIsNotNull(animationType, "animationType");
        switch (animationType) {
            case ZOOM_IN:
                ViewPager viewPager = this.viewPager;
                if (viewPager == null) {
                    Intrinsics.throwNpe();
                }
                viewPager.setPageTransformer(true, new ZoomIn());
                return;
            case ZOOM_OUT:
                ViewPager viewPager2 = this.viewPager;
                if (viewPager2 == null) {
                    Intrinsics.throwNpe();
                }
                viewPager2.setPageTransformer(true, new ZoomOut());
                return;
            case DEPTH_SLIDE:
                ViewPager viewPager3 = this.viewPager;
                if (viewPager3 == null) {
                    Intrinsics.throwNpe();
                }
                viewPager3.setPageTransformer(true, new DepthSlide());
                return;
            case CUBE_IN:
                ViewPager viewPager4 = this.viewPager;
                if (viewPager4 == null) {
                    Intrinsics.throwNpe();
                }
                viewPager4.setPageTransformer(true, new CubeIn());
                return;
            case CUBE_OUT:
                ViewPager viewPager5 = this.viewPager;
                if (viewPager5 == null) {
                    Intrinsics.throwNpe();
                }
                viewPager5.setPageTransformer(true, new CubeOut());
                return;
            case FLIP_HORIZONTAL:
                ViewPager viewPager6 = this.viewPager;
                if (viewPager6 == null) {
                    Intrinsics.throwNpe();
                }
                viewPager6.setPageTransformer(true, new FlipHorizontal());
                return;
            case FLIP_VERTICAL:
                ViewPager viewPager7 = this.viewPager;
                if (viewPager7 == null) {
                    Intrinsics.throwNpe();
                }
                viewPager7.setPageTransformer(true, new FlipVertical());
                return;
            case ROTATE_UP:
                ViewPager viewPager8 = this.viewPager;
                if (viewPager8 == null) {
                    Intrinsics.throwNpe();
                }
                viewPager8.setPageTransformer(true, new RotateUp());
                return;
            case ROTATE_DOWN:
                ViewPager viewPager9 = this.viewPager;
                if (viewPager9 == null) {
                    Intrinsics.throwNpe();
                }
                viewPager9.setPageTransformer(true, new RotateDown());
                return;
            case FOREGROUND_TO_BACKGROUND:
                ViewPager viewPager10 = this.viewPager;
                if (viewPager10 == null) {
                    Intrinsics.throwNpe();
                }
                viewPager10.setPageTransformer(true, new ForegroundToBackground());
                return;
            case BACKGROUND_TO_FOREGROUND:
                ViewPager viewPager11 = this.viewPager;
                if (viewPager11 == null) {
                    Intrinsics.throwNpe();
                }
                viewPager11.setPageTransformer(true, new BackgroundToForeground());
                return;
            case TOSS:
                ViewPager viewPager12 = this.viewPager;
                if (viewPager12 == null) {
                    Intrinsics.throwNpe();
                }
                viewPager12.setPageTransformer(true, new Toss());
                return;
            case GATE:
                ViewPager viewPager13 = this.viewPager;
                if (viewPager13 == null) {
                    Intrinsics.throwNpe();
                }
                viewPager13.setPageTransformer(true, new Gate());
                return;
            default:
                ViewPager viewPager14 = this.viewPager;
                if (viewPager14 == null) {
                    Intrinsics.throwNpe();
                }
                viewPager14.setPageTransformer(true, new FidgetSpinner());
                return;
        }
    }

    private final void setupDots(int size) {
        LinearLayout linearLayout = this.pagerDots;
        if (linearLayout == null) {
            Intrinsics.throwNpe();
        }
        linearLayout.setGravity(getGravityFromAlign(this.indicatorAlign));
        LinearLayout linearLayout2 = this.pagerDots;
        if (linearLayout2 == null) {
            Intrinsics.throwNpe();
        }
        linearLayout2.removeAllViews();
        this.dots = new ImageView[size];
        for (int i = 0; i < size; i++) {
            ImageView[] imageViewArr = this.dots;
            if (imageViewArr == null) {
                Intrinsics.throwNpe();
            }
            imageViewArr[i] = new ImageView(getContext());
            ImageView[] imageViewArr2 = this.dots;
            if (imageViewArr2 == null) {
                Intrinsics.throwNpe();
            }
            ImageView imageView = imageViewArr2[i];
            if (imageView == null) {
                Intrinsics.throwNpe();
            }
            imageView.setImageDrawable(ContextCompat.getDrawable(getContext(), this.unselectedDot));
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-2, -2);
            params.setMargins(8, 0, 8, 0);
            LinearLayout linearLayout3 = this.pagerDots;
            if (linearLayout3 == null) {
                Intrinsics.throwNpe();
            }
            ImageView[] imageViewArr3 = this.dots;
            if (imageViewArr3 == null) {
                Intrinsics.throwNpe();
            }
            linearLayout3.addView(imageViewArr3[i], params);
        }
        ImageView[] imageViewArr4 = this.dots;
        if (imageViewArr4 == null) {
            Intrinsics.throwNpe();
        }
        ImageView imageView2 = imageViewArr4[0];
        if (imageView2 == null) {
            Intrinsics.throwNpe();
        }
        imageView2.setImageDrawable(ContextCompat.getDrawable(getContext(), this.selectedDot));
        ViewPager viewPager = this.viewPager;
        if (viewPager == null) {
            Intrinsics.throwNpe();
        }
        viewPager.addOnPageChangeListener(new ViewPager.OnPageChangeListener() { // from class: com.denzcoskun.imageslider.ImageSlider$setupDots$1
            @Override // androidx.viewpager.widget.ViewPager.OnPageChangeListener
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {
            }

            @Override // androidx.viewpager.widget.ViewPager.OnPageChangeListener
            public void onPageSelected(int position) {
                ImageView[] imageViewArr5;
                ImageView[] imageViewArr6;
                int i2;
                ItemChangeListener itemChangeListener;
                ItemChangeListener itemChangeListener2;
                int i3;
                ImageSlider.this.currentPage = position;
                imageViewArr5 = ImageSlider.this.dots;
                if (imageViewArr5 == null) {
                    Intrinsics.throwNpe();
                }
                for (ImageView dot : imageViewArr5) {
                    if (dot == null) {
                        Intrinsics.throwNpe();
                    }
                    Context context = ImageSlider.this.getContext();
                    i3 = ImageSlider.this.unselectedDot;
                    dot.setImageDrawable(ContextCompat.getDrawable(context, i3));
                }
                imageViewArr6 = ImageSlider.this.dots;
                if (imageViewArr6 == null) {
                    Intrinsics.throwNpe();
                }
                ImageView imageView3 = imageViewArr6[position];
                if (imageView3 == null) {
                    Intrinsics.throwNpe();
                }
                Context context2 = ImageSlider.this.getContext();
                i2 = ImageSlider.this.selectedDot;
                imageView3.setImageDrawable(ContextCompat.getDrawable(context2, i2));
                itemChangeListener = ImageSlider.this.itemChangeListener;
                if (itemChangeListener != null) {
                    itemChangeListener2 = ImageSlider.this.itemChangeListener;
                    if (itemChangeListener2 == null) {
                        Intrinsics.throwNpe();
                    }
                    itemChangeListener2.onItemChanged(position);
                }
            }

            @Override // androidx.viewpager.widget.ViewPager.OnPageChangeListener
            public void onPageScrollStateChanged(int state) {
            }
        });
    }

    public static /* synthetic */ void startSliding$default(ImageSlider imageSlider, long j, int i, Object obj) {
        if ((i & 1) != 0) {
            j = imageSlider.period;
        }
        imageSlider.startSliding(j);
    }

    public final void startSliding(long changeablePeriod) {
        stopSliding();
        scheduleTimer(changeablePeriod);
    }

    public final void stopSliding() {
        this.swipeTimer.cancel();
        this.swipeTimer.purge();
    }

    private final void scheduleTimer(long period) {
        ViewPager viewPager = this.viewPager;
        if (viewPager == null) {
            Intrinsics.throwNpe();
        }
        Context context = getContext();
        Intrinsics.checkExpressionValueIsNotNull(context, "context");
        setViewPageScroller(viewPager, new ViewPagerScroller(context));
        final Handler handler = new Handler();
        final Runnable update = new Runnable() { // from class: com.denzcoskun.imageslider.ImageSlider$scheduleTimer$update$1
            @Override // java.lang.Runnable
            public final void run() {
                int i;
                int i2;
                ViewPager viewPager2;
                int i3;
                i = ImageSlider.this.currentPage;
                i2 = ImageSlider.this.imageCount;
                if (i == i2) {
                    ImageSlider.this.currentPage = 0;
                }
                viewPager2 = ImageSlider.this.viewPager;
                if (viewPager2 == null) {
                    Intrinsics.throwNpe();
                }
                ImageSlider imageSlider = ImageSlider.this;
                i3 = imageSlider.currentPage;
                imageSlider.currentPage = i3 + 1;
                viewPager2.setCurrentItem(i3, true);
            }
        };
        this.swipeTimer = new Timer();
        this.swipeTimer.schedule(new TimerTask() { // from class: com.denzcoskun.imageslider.ImageSlider$scheduleTimer$1
            @Override // java.util.TimerTask, java.lang.Runnable
            public void run() {
                handler.post(update);
            }
        }, this.delay, period);
    }

    public final void setViewPageScroller(ViewPager setViewPageScroller, ViewPagerScroller viewPageScroller) {
        Intrinsics.checkParameterIsNotNull(setViewPageScroller, "$this$setViewPageScroller");
        Intrinsics.checkParameterIsNotNull(viewPageScroller, "viewPageScroller");
        try {
            Field mScroller = ViewPager.class.getDeclaredField("mScroller");
            Intrinsics.checkExpressionValueIsNotNull(mScroller, "ViewPager::class.java.ge…eclaredField(\"mScroller\")");
            mScroller.setAccessible(true);
            mScroller.set(setViewPageScroller, viewPageScroller);
        } catch (IllegalAccessException e) {
        } catch (IllegalArgumentException e2) {
        } catch (NoSuchFieldException e3) {
        }
    }

    public final void setItemClickListener(ItemClickListener itemClickListener) {
        Intrinsics.checkParameterIsNotNull(itemClickListener, "itemClickListener");
        ViewPagerAdapter viewPagerAdapter = this.viewPagerAdapter;
        if (viewPagerAdapter != null) {
            viewPagerAdapter.setItemClickListener(itemClickListener);
        }
    }

    public final void setItemChangeListener(ItemChangeListener itemChangeListener) {
        Intrinsics.checkParameterIsNotNull(itemChangeListener, "itemChangeListener");
        this.itemChangeListener = itemChangeListener;
    }

    public final void setTouchListener(TouchListener touchListener) {
        Intrinsics.checkParameterIsNotNull(touchListener, "touchListener");
        this.touchListener = touchListener;
        ViewPagerAdapter viewPagerAdapter = this.viewPagerAdapter;
        if (viewPagerAdapter == null) {
            Intrinsics.throwNpe();
        }
        viewPagerAdapter.setTouchListener(touchListener);
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Failed to find 'out' block for switch in B:2:0x000a. Please report as an issue. */
    /* JADX WARN: Removed duplicated region for block: B:10:0x0022 A[ORIG_RETURN, RETURN] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public final int getGravityFromAlign(java.lang.String r2) {
        /*
            r1 = this;
            java.lang.String r0 = "textAlign"
            kotlin.jvm.internal.Intrinsics.checkParameterIsNotNull(r2, r0)
            int r0 = r2.hashCode()
            switch(r0) {
                case 2332679: goto L18;
                case 77974012: goto Le;
                default: goto Ld;
            }
        Ld:
            goto L22
        Le:
            java.lang.String r0 = "RIGHT"
            boolean r0 = r2.equals(r0)
            if (r0 == 0) goto L22
            r0 = 5
            goto L24
        L18:
            java.lang.String r0 = "LEFT"
            boolean r0 = r2.equals(r0)
            if (r0 == 0) goto L22
            r0 = 3
            goto L24
        L22:
            r0 = 17
        L24:
            return r0
        */
        throw new UnsupportedOperationException("Method not decompiled: com.denzcoskun.imageslider.ImageSlider.getGravityFromAlign(java.lang.String):int");
    }
}
