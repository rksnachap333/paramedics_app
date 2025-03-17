package com.cloud.paramedics.iotdevices.mircroscope

import android.widget.FrameLayout
import com.cloud.paramedics.video.VideoCallActivity
import com.jiangdg.ausbc.base.CameraFragment
import com.opentok.android.Session


object MicroscopeDialog {

    private lateinit var fragment: DermaScopeFragment


    fun openMicroscope(context: VideoCallActivity, remoteVideo: FrameLayout,
                       mSession: Session?) {
        CameraFragment.ctx = context
        val transaction = context.supportFragmentManager.beginTransaction()
        val fragment = DermaScopeFragment(context, remoteVideo, mSession)

//        fragment.show(transaction, "dialog")

        transaction.replace(remoteVideo.id, fragment)
        transaction.commitAllowingStateLoss()
    }

    fun openAutoScope(context: VideoCallActivity, remoteVideo: FrameLayout) {
        CameraFragment.ctx = context
        val transaction = context.supportFragmentManager.beginTransaction()
        val fragment = AutoScopeFragment(context)
//        fragment.show(transaction, "dialog")

        transaction.replace(remoteVideo.id, fragment)
        transaction.commitAllowingStateLoss()
    }

    /*fun dismissDialog() {
        val fragment = getFragmentContext()
        fragment.dismiss()
    }*/

    private fun getFragmentContext(): DermaScopeFragment {
        if (!this::fragment.isInitialized) {
         //   fragment = DermaScopeFragment(context)
            return fragment
        } else {
            return fragment
        }
    }

}

