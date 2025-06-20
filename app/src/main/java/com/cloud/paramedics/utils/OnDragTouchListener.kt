package com.cloud.paramedics.utils

import android.content.Context
import android.view.MotionEvent
import android.view.View

/**
 * Touch listener that enables dragging of a view within its parent bounds.
 *
 * Supports start/end drag callbacks via OnDragActionListener.
 *
 * @constructor Initializes listener for moving the given view within the specified parent.
 * @param context The Context the view is running in.
 */
class OnDragTouchListener(private val context: Context) : View.OnTouchListener {

    interface OnDragActionListener {
        fun onDragStart(view: View)
        fun onDragEnd(view: View)
    }

    private var mView: View? = null
    private var mParent: View? = null
    private var isDragging = false
    private var isInitialized = false

    private var width = 0
    private var xWhenAttached = 0f
    private var maxLeft = 0f
    private var maxRight = 0f
    private var dX = 0f

    private var height = 0
    private var yWhenAttached = 0f
    private var maxTop = 0f
    private var maxBottom = 0f
    private var dY = 0f

    private var mOnDragActionListener: OnDragActionListener? = null

    constructor(context: Context, view: View) : this(context) {
        initListener(view, view.parent as View)
    }

    constructor(context: Context, view: View, parent: View) : this(context) {
        initListener(view, parent)
    }

    constructor(context: Context, view: View, onDragActionListener: OnDragActionListener) : this(
        context
    ) {
        initListener(view, view.parent as View)
        setOnDragActionListener(onDragActionListener)
    }

    constructor(
        context: Context,
        view: View,
        parent: View,
        onDragActionListener: OnDragActionListener
    ) : this(context) {
        initListener(view, parent)
        setOnDragActionListener(onDragActionListener)
    }

    fun setOnDragActionListener(onDragActionListener: OnDragActionListener?) {
        mOnDragActionListener = onDragActionListener
    }

    fun initListener(view: View, parent: View) {
        mView = view
        mParent = parent
        isDragging = false
        isInitialized = false
    }

    fun updateBounds() {
        updateViewBounds()
        updateParentBounds()
        isInitialized = true
    }

    fun updateViewBounds() {
        width = mView?.width ?: 0
        xWhenAttached = mView?.x ?: 0f
        dX = 0f

        height = mView?.height ?: 0
        yWhenAttached = mView?.y ?: 0f
        dY = 0f
    }

    fun updateParentBounds() {
        maxLeft = 0f
        maxRight = maxLeft + (mParent?.width ?: 0)

        maxTop = 0f
        maxBottom = maxTop + (mParent?.height ?: 0)
    }

    override fun onTouch(v: View, event: MotionEvent): Boolean {
        if (isDragging) {
            val bounds = FloatArray(4)
            bounds[0] = event.rawX + dX
            if (bounds[0] < maxLeft) {
                bounds[0] = maxLeft
            }

            bounds[2] = bounds[0] + width
            if (bounds[2] > maxRight) {
                bounds[2] = maxRight
                bounds[0] = bounds[2] - width
            }

            bounds[1] = event.rawY + dY
            if (bounds[1] < maxTop) {
                bounds[1] = maxTop
            }

            bounds[3] = bounds[1] + height
            if (bounds[3] > maxBottom) {
                bounds[3] = maxBottom
                bounds[1] = bounds[3] - height
            }

            when (event.action) {
                MotionEvent.ACTION_CANCEL, MotionEvent.ACTION_UP -> onDragFinish()
                MotionEvent.ACTION_MOVE -> mView?.animate()?.x(bounds[0])?.y(bounds[1])
                    ?.setDuration(0)?.start()
            }

            return true
        } else {
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    isDragging = true
                    if (!isInitialized) {
                        updateBounds()
                    }
                    dX = v.x - event.rawX
                    dY = v.y - event.rawY
                    mOnDragActionListener?.onDragStart(mView!!)
                    return true
                }
            }
        }

        return false
    }

    private fun onDragFinish() {
        mOnDragActionListener?.onDragEnd(mView!!)

        dX = 0f
        dY = 0f
        isDragging = false
    }
}