package com.cloud.paramedics.video.listener

import android.os.Environment
import android.os.FileObserver
import android.util.Log


object DownloadFolderListener {

    fun listener(){
        val downloadsFolder =
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)

        val fileObserver: FileObserver = object : FileObserver(downloadsFolder.path, CREATE) {
            override fun onEvent(event: Int, path: String?) {
                if (event == CREATE && path != null) {
                    Log.d("FileObserver", "New file downloaded: $path")
                }
            }
        }

        fileObserver.startWatching()
    }
}