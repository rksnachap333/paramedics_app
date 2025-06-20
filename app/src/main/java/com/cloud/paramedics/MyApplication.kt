package com.cloud.paramedics

import com.cloud.paramedics.iotdevices.mircroscope.utils.MMKVUtils
import com.cloud.paramedics.utils.Constants
import com.cloud.paramedics.utils.SessionHandler
import com.jiangdg.ausbc.base.BaseApplication
import com.kl.minttisdk.ble.BleManager

/**
 * Custom Application subclass that initializes BLE managers, session settings,
 * and persistent storage on app start.
 */
class MyApplication : BaseApplication() {
    companion object {

    val MODE_NONE = 0
    val MODE_FULL = 1
    val MODE_PIP = 2

    var mode = MODE_NONE
    var orgDensityDpi = 0
}
    override fun onCreate() {
        super.onCreate()
        BleManager.getInstance().init(this)
        com.mintti.visionsdk.ble.BleManager.getInstance().init(this, null)
        if (SessionHandler.get(this, Constants.SESSION_DOMAIN) == null) {
            Constants.DOMAIN_NAME = null
            Constants.TOKEN = null
        } else {
            Constants.DOMAIN_NAME = SessionHandler.get(this, Constants.SESSION_DOMAIN).toString()
            Constants.TOKEN = if (SessionHandler.get(this, Constants.USER_TOKEN)
                    .toString() == null
            ) "" else SessionHandler.get(this, Constants.USER_TOKEN).toString()

        }
        MMKVUtils.init(this)
    }

}