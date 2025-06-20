package com.cloud.paramedics.iotdevices.mircroscope.utils.imageloader

import android.app.Activity
import android.content.Context
import android.view.View
import android.widget.ImageView
import androidx.fragment.app.Fragment
import com.cloud.paramedics.iotdevices.mircroscope.utils.imageloader.GlideLoader
import com.cloud.paramedics.iotdevices.mircroscope.utils.imageloader.ILoader

/**
 * Factory object for creating Glide-based image loader instances.
 *
 * Provides convenient overloads to obtain an [ILoader] for an ImageView tied to
 * a Fragment, Activity, Context, or View.
 *
 * Example usage:
 * ```kotlin
 * val loader = ImageLoaders.of(fragment)
 * loader.load(imageView, imageUrl, placeholderRes)
 * ```
 *
 * @author Created by jiangdg on 2022/3/16
 */
object ImageLoaders {
    /**
     * create a glide image loader
     *
     * @param fragment target is fragment
     * @return [GlideLoader]
     */
    fun of(fragment: Fragment): ILoader<ImageView> = GlideLoader(fragment)

    /**
     * create a glide image loader
     *
     * @param activity target is activity
     * @return [GlideLoader]
     */
    fun of(activity: Activity): ILoader<ImageView> = GlideLoader(activity)

    /**
     * create a glide image loader
     *
     * @param context target is context
     * @return [GlideLoader]
     */
    fun of(context: Context): ILoader<ImageView> = GlideLoader(context)

    /**
     * create a glide image loader
     *
     * @param view target is view
     * @return [GlideLoader]
     */
    fun of(view: View): ILoader<ImageView> = GlideLoader(view)
}