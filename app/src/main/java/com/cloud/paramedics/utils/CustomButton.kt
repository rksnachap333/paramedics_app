package com.cloud.paramedics.utils

import android.content.Context
import android.content.res.TypedArray
import android.graphics.Typeface
import android.util.AttributeSet
import androidx.appcompat.widget.AppCompatButton
import com.cloud.paramedics.R

/**
 * A Button that applies a custom font from the assets folder based on the 'fontName' XML attribute.
 *
 * @constructor Initializes the view and applies the custom font if provided in the layout attributes.
 * @param context The Context the view is running in.
 * @param attrs The attribute set containing custom attributes.
 * @param defStyle The default style to apply to the view.
 */
class CustomButton : AppCompatButton {
    constructor(context: Context, attrs: AttributeSet?, defStyle: Int) : super(
        context,
        attrs,
        defStyle
    ) {
        init(attrs)
    }

    constructor(context: Context, attrs: AttributeSet?) : super(context, attrs) {
        init(attrs)
    }

    constructor(context: Context) : super(context) {
        init(null)
    }

    private fun init(attrs: AttributeSet?) {
        if (attrs != null) {
            val a: TypedArray = context.obtainStyledAttributes(attrs, R.styleable.CustomTextView)
            val fontName: String? = a.getString(R.styleable.CustomTextView_fontName)
            if (fontName != null) {
                val myTypeface = Typeface.createFromAsset(context.assets, "fonts/$fontName.ttf")
                typeface = myTypeface
            }
            a.recycle()
        }
    }

}