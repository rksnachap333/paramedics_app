package com.cloud.paramedics.iotdevices.mircroscope

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.cloud.paramedics.R
import com.cloud.paramedics.databinding.DialogMultiCamerasBinding
import com.cloud.paramedics.iotdevices.mircroscope.DemoMultiCameraFragment
import com.jiangdg.ausbc.base.BaseBottomDialog

/**
 * Bottom sheet dialog for displaying multiple microscope camera streams.
 *
 * Uses DemoMultiCameraFragment to host previews for each connected microscope camera.
 */
class MultiCameraDialog : BaseBottomDialog() {
    private lateinit var mViewBinding: DialogMultiCamerasBinding

    override fun initView() {
        mViewBinding.multiCameraDialogHide.setOnClickListener {
            hide()
        }
        childFragmentManager.beginTransaction()
            .add(R.id.multi_camera_dialog_container, DemoMultiCameraFragment())
            .commitAllowingStateLoss()
    }

    override fun initData() {
        setTopOffset(200)
    }

    override fun getRootView(inflater: LayoutInflater, container: ViewGroup?): View? {
        mViewBinding = DialogMultiCamerasBinding.inflate(inflater, container, false)
        return mViewBinding.root
    }

}