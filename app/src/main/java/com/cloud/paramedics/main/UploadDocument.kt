package com.cloud.paramedics.main

import android.app.Activity
import android.graphics.Color
import android.graphics.Rect
import android.graphics.drawable.ColorDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.Window
import android.widget.LinearLayout
import androidx.appcompat.app.AlertDialog
import com.cloud.paramedics.R
import com.cloud.paramedics.utils.AppUtils
import com.cloud.paramedics.utils.CustomButton
import com.cloud.paramedics.utils.CustomEditText

/**
 * Provides a dialog interface for uploading or capturing documents
 * related to a given appointment.
 *
 * Use the dialog() function to display a file/camera chooser
 * and handle user actions.
 */
object UploadDocument {


    fun dialog(context: Activity, appointmentId: String) {

        val displayRectangle = Rect()
        val window: Window = context.window

        window.decorView.getWindowVisibleDisplayFrame(displayRectangle)

        val dialogBuilder: AlertDialog.Builder =
            AlertDialog.Builder(context, R.style.RoundedCornersDialog)

        val inflater: LayoutInflater = context.layoutInflater
        val dialogView: View = inflater.inflate(R.layout.dialog_upload_doc, null)
        dialogBuilder.setView(dialogView)
        val alertDialog: AlertDialog = dialogBuilder.create()

        val btCancel = dialogView.findViewById<CustomButton>(R.id.btCancel)
        val uploadFileLayout = dialogView.findViewById<LinearLayout>(R.id.uploadFileLayout)
        val cameraLayout = dialogView.findViewById<LinearLayout>(R.id.cameraLayout)
        val btSubmit = dialogView.findViewById<CustomButton>(R.id.btSubmit)
        val fileName = dialogView.findViewById<CustomEditText>(R.id.fileName)
        val desc = dialogView.findViewById<CustomEditText>(R.id.desc)

        btCancel.setOnClickListener {
            alertDialog.dismiss()
        }

        uploadFileLayout.setOnClickListener(object : View.OnClickListener {
            override fun onClick(p0: View?) {
                (context as MainActivity).selectFile()
            }
        })

        cameraLayout.setOnClickListener(object : View.OnClickListener {
            override fun onClick(p0: View?) {
                (context as MainActivity).openCamera()
            }
        })

        btSubmit.setOnClickListener(object : View.OnClickListener {
            override fun onClick(p0: View?) {
                if (fileName.text.toString().isEmpty()) {
                    AppUtils.showToast(context, context.getString(R.string.enter_file_name))
                } else if (desc.text.toString().isEmpty()) {
                    AppUtils.showToast(context, context.getString(R.string.enter_description))
                } else {
                    (context as MainActivity).callUpload(
                        fileName.text.toString(), desc.text.toString(),
                        alertDialog, appointmentId
                    )
                }
            }
        })

        alertDialog.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        alertDialog.window!!.decorView.setBackgroundResource(R.drawable.dialog_bg)

        alertDialog.window!!.setLayout(
            (displayRectangle.width() * 0.7f).toInt(),
            (displayRectangle.height() * 0.8f).toInt()
        )

        alertDialog.setCancelable(false)

        alertDialog.show()
    }


}