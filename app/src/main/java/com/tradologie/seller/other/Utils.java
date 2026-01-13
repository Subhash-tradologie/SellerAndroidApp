package com.tradologie.supplier.other;

import android.content.Context;
import android.graphics.Typeface;
import android.widget.TextView;

/**
 * Created by designer3 on 7/20/2017.
 */

public class Utils {
    private static Context mContext;

    public static void setApplicationContext(Context context) {
        if (mContext == null)
            mContext = context;
    }

    public static void setFonts(Context context, TextView textView){
        Typeface tf = Typeface.createFromAsset(context.getAssets(),"fonts/neuropol.ttf");
        textView.setTypeface(tf);
    }
}
