package com.cloud.paramedics.customprogress;

import android.content.Context;

/**
 * Helper class class.
 */
public class Helper {

    private static float scale;

    public static int dpToPixel(float dp, Context context) {
        if (scale == 0) {
            scale = context.getResources().getDisplayMetrics().density;
        }
        return (int) (dp * scale);
    }
}
