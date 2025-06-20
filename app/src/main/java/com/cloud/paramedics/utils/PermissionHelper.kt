package com.cloud.paramedics.utils

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

/**
 * Helper class for checking and requesting runtime permissions for storage and camera.
 *
 * Provides methods to verify permission status and prompt the user when needed.
 *
 * @param context Activity instance used for permission dialogs and callbacks.
 */
class PermissionHelper<T : Activity>(private val context: T) {
    companion object {
        private const val REQUEST_STORAGE_PERMISSION = 100
    }

    fun checkStoragePermission(): Boolean {

        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val result1 =
                ContextCompat.checkSelfPermission(context, Manifest.permission.READ_MEDIA_IMAGES)
            val result2 =
                ContextCompat.checkSelfPermission(context, Manifest.permission.READ_MEDIA_AUDIO)
            val result3 =
                ContextCompat.checkSelfPermission(context, Manifest.permission.READ_MEDIA_VIDEO)
            result1 == PackageManager.PERMISSION_GRANTED && result2 == PackageManager.PERMISSION_GRANTED && result3 == PackageManager.PERMISSION_GRANTED
        } else {
            val result1 =
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.READ_EXTERNAL_STORAGE
                )
            val result2 =
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE
                )
            result1 == PackageManager.PERMISSION_GRANTED && result2 == PackageManager.PERMISSION_GRANTED
        }


    }

    fun requestStoragePermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ActivityCompat.shouldShowRequestPermissionRationale(
                    context,
                    Manifest.permission.READ_MEDIA_IMAGES
                )
            ) {
                Toast.makeText(
                    context, "Write External Storage permission allows us to do store images." +
                            " Please allow this permission in App Settings.", Toast.LENGTH_LONG
                ).show()
            } else {
                ActivityCompat.requestPermissions(
                    context, arrayOf(
                        Manifest.permission.READ_MEDIA_IMAGES,
                        Manifest.permission.READ_MEDIA_AUDIO,
                        Manifest.permission.READ_MEDIA_VIDEO
                    ), REQUEST_STORAGE_PERMISSION
                )
            }
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            if (ActivityCompat.shouldShowRequestPermissionRationale(
                    context, Manifest.permission.MANAGE_EXTERNAL_STORAGE
                )
            ) {
                Toast.makeText(
                    context,
                    "Write External Storage permission allows us to do s" +
                            "tore images. Please allow this permission in App Settings.",
                    Toast.LENGTH_LONG
                ).show()
            } else {
                ActivityCompat.requestPermissions(
                    context,
                    arrayOf(
                        Manifest.permission.READ_EXTERNAL_STORAGE,
                        Manifest.permission.WRITE_EXTERNAL_STORAGE,
                        Manifest.permission.MANAGE_EXTERNAL_STORAGE
                    ),
                    REQUEST_STORAGE_PERMISSION
                )
            }
        } else {
            if (ActivityCompat.shouldShowRequestPermissionRationale(
                    context,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE
                )
            ) {
                Toast.makeText(
                    context,
                    "Write External Storage permission allows us to do store images. Please allow this permission in App Settings.",
                    Toast.LENGTH_LONG
                ).show()
            } else {
                ActivityCompat.requestPermissions(
                    context,
                    arrayOf(
                        Manifest.permission.WRITE_EXTERNAL_STORAGE,
                        Manifest.permission.READ_EXTERNAL_STORAGE
                    ),
                    REQUEST_STORAGE_PERMISSION
                )
            }
        }
    }

    fun checkCameraPermission(): Boolean {
        val result1 = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA)
        return result1 == PackageManager.PERMISSION_GRANTED
    }

    fun requestCameraPermission() {
        if (ActivityCompat.shouldShowRequestPermissionRationale(
                context,
                Manifest.permission.CAMERA
            )
        ) {
            Toast.makeText(
                context, "Camera permission allows us to do capture images." +
                        " Please allow this permission in App Settings.", Toast.LENGTH_LONG
            ).show()
        } else {
            ActivityCompat.requestPermissions(
                context, arrayOf(
                    Manifest.permission.CAMERA,
                ), REQUEST_STORAGE_PERMISSION
            )
        }
    }

    // Can be called from the Activity's onRequestPermissionsResult to check result
    fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ): Boolean {
        return when (requestCode) {
            REQUEST_STORAGE_PERMISSION -> {
                grantResults.isNotEmpty() &&
                        grantResults[0] == PackageManager.PERMISSION_GRANTED
            }

            else -> false
        }
    }
}
