package com.cloud.paramedics.devices

import android.graphics.Color
import android.graphics.Rect
import android.graphics.drawable.ColorDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.Window
import android.widget.ImageView
import androidx.appcompat.app.AlertDialog
import com.cloud.paramedics.R
import com.cloud.paramedics.utils.CustomButton
import com.cloud.paramedics.utils.CustomTextView
import com.cloud.paramedics.video.VideoCallActivity

/**
 * Dialog utility for displaying reading results of a selected medical device.
 *
 * @method dialog Shows the dialog with device name, icon, and confirm action.
 * @param context The VideoCallActivity context for dialog display.
 * @param name Label for the device shown in the dialog.
 * @param imageId Resource ID of the device image to display.
 * @param position Index position of the device in the list.
 */
object DeviceReadingDialog {

    fun dialog(context: VideoCallActivity, name: String, imageId: Int, position: Int) {

        val displayRectangle = Rect()
        val window: Window = context.window

        window.decorView.getWindowVisibleDisplayFrame(displayRectangle)

        val dialogBuilder: AlertDialog.Builder =
            AlertDialog.Builder(context, R.style.RoundedCornersDialog)

        val inflater: LayoutInflater = context.layoutInflater
        val dialogView: View = inflater.inflate(R.layout.dialog_device_reading, null)
        dialogBuilder.setView(dialogView)
        val alertDialog: AlertDialog = dialogBuilder.create()

        val ivClose = dialogView.findViewById<ImageView>(R.id.ivClose)
        val title = dialogView.findViewById<CustomTextView>(R.id.title)
        val value = dialogView.findViewById<CustomTextView>(R.id.value)
        val deviceImage = dialogView.findViewById<ImageView>(R.id.deviceImage)
        val btConfirm = dialogView.findViewById<CustomButton>(R.id.btConfirm)

        title.text = name
        deviceImage.setImageResource(imageId)

        ivClose.setOnClickListener {
            alertDialog.dismiss()
        }

        btConfirm.setOnClickListener {
            alertDialog.dismiss()
          //  context.showLayouts( value.text.toString(), null)
        }


        alertDialog.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        alertDialog.setCancelable(false)

        alertDialog.show()
    }
}