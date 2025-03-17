package com.cloud.paramedics.utils

import android.content.Context
import com.cloud.paramedics.customprogress.KProgressHUD

object CustomProgressDialog {

    private var progressDialog: KProgressHUD? = null

    fun showDialog(context: Context) {
        progressDialog = KProgressHUD.create(context)
            .setStyle(KProgressHUD.Style.SPIN_INDETERMINATE)
            .setCancellable(false)
        progressDialog?.show()
    }

    fun dismissDialog() {
        progressDialog?.dismiss()
    }
}