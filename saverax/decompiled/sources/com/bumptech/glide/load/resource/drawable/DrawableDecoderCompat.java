package com.bumptech.glide.load.resource.drawable;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.drawable.Drawable;
import androidx.appcompat.content.res.AppCompatResources;
import androidx.appcompat.view.ContextThemeWrapper;
import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;

/* loaded from: classes.dex */
public final class DrawableDecoderCompat {
    private static volatile boolean shouldCallAppCompatResources = true;

    private DrawableDecoderCompat() {
    }

    public static Drawable getDrawable(Context ourContext, Context targetContext, int id2) {
        return getDrawable(ourContext, targetContext, id2, null);
    }

    public static Drawable getDrawable(Context ourContext, int id2, Resources.Theme theme) {
        return getDrawable(ourContext, ourContext, id2, theme);
    }

    private static Drawable getDrawable(Context ourContext, Context targetContext, int id2, Resources.Theme theme) {
        try {
            if (shouldCallAppCompatResources) {
                return loadDrawableV7(targetContext, id2, theme);
            }
        } catch (Resources.NotFoundException e) {
        } catch (IllegalStateException e2) {
            if (ourContext.getPackageName().equals(targetContext.getPackageName())) {
                throw e2;
            }
            return ContextCompat.getDrawable(targetContext, id2);
        } catch (NoClassDefFoundError e3) {
            shouldCallAppCompatResources = false;
        }
        return loadDrawableV4(targetContext, id2, theme != null ? theme : targetContext.getTheme());
    }

    private static Drawable loadDrawableV7(Context context, int i, Resources.Theme theme) {
        Context context2;
        if (theme != null) {
            ContextThemeWrapper contextThemeWrapper = new ContextThemeWrapper(context, theme);
            contextThemeWrapper.applyOverrideConfiguration(theme.getResources().getConfiguration());
            context2 = contextThemeWrapper;
        } else {
            context2 = context;
        }
        return AppCompatResources.getDrawable(context2, i);
    }

    private static Drawable loadDrawableV4(Context context, int id2, Resources.Theme theme) {
        return ResourcesCompat.getDrawable(context.getResources(), id2, theme);
    }
}
