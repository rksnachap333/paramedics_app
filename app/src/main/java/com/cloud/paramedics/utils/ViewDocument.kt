package com.cloud.paramedics.utils

import android.graphics.Color
import android.graphics.Rect
import android.graphics.drawable.ColorDrawable
import android.os.AsyncTask
import android.view.LayoutInflater
import android.view.View
import android.view.Window
import android.widget.ImageView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.cloud.paramedics.R
import com.github.barteksc.pdfviewer.PDFView
import java.io.BufferedInputStream
import java.io.IOException
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL
import javax.net.ssl.HttpsURLConnection

/**
 * Provides a dialog to preview PDF documents fetched from a URL.
 *
 * Use loadPdf(context, pdfLink) to display the PDF in a custom-styled AlertDialog.
 */
object ViewDocument {
    private lateinit var pdfView: PDFView
    fun loadPdf(context: AppCompatActivity, pdfLink: String) {

        val displayRectangle = Rect()
        val window: Window = context.window

        window.decorView.getWindowVisibleDisplayFrame(displayRectangle)

        val dialogBuilder: AlertDialog.Builder =
            AlertDialog.Builder(context, R.style.RoundedCornersDialog)

        val inflater: LayoutInflater = context.layoutInflater
        val dialogView: View = inflater.inflate(R.layout.dialog_pdf_viewer, null)


        dialogBuilder.setView(dialogView)
        val alertDialog: AlertDialog = dialogBuilder.create()
        pdfView = dialogView.findViewById<PDFView>(R.id.pdfView)
        val ivClose = dialogView.findViewById<ImageView>(R.id.ivClose)

        RetrievePDFFromUrl().execute(pdfLink)
//        RetrievePDFFromUrl().execute("https://dreamscrm.s3.eu-west-1.amazonaws.com/cloud-connect/attachments/1724655980498.pdf?AWSAccessKeyId=AKIATCKAOBVM5SMWHGVA&Expires=1725087980&Signature=UW7YGrEPXBOk%2F3VFcKvza%2Bk3by8%3D")

        ivClose.setOnClickListener {
            alertDialog.dismiss()
        }

        alertDialog.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        alertDialog.window!!.decorView.setBackgroundResource(R.drawable.dialog_bg)

        alertDialog.window!!.setLayout(
            (displayRectangle.width() * 0.9f).toInt(), (displayRectangle.height() * 0.8f).toInt()
        )
        alertDialog.show()

    }

    internal class RetrievePDFFromUrl : AsyncTask<String?, Void?, InputStream?>() {


        override fun onPostExecute(inputStream: InputStream?) {
            pdfView.fromStream(inputStream).load()
        }

        override fun doInBackground(vararg strings: String?): InputStream? {

            var inputStream: InputStream? = null
            try {
                val url = URL(strings[0])
                val urlConnection: HttpURLConnection = url.openConnection() as HttpsURLConnection
                if (urlConnection.responseCode == 200) {
                    inputStream = BufferedInputStream(urlConnection.inputStream)
                }
            } catch (e: IOException) {
                e.printStackTrace()
                return null
            }
            return inputStream
        }

    }
}
