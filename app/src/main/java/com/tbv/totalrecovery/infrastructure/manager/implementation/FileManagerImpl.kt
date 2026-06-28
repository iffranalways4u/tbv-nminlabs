package com.tbv.totalrecovery.infrastructure.manager.implementation

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import com.tbv.totalrecovery.infrastructure.manager.interfaces.FileManager
import io.reactivex.Single
import io.reactivex.schedulers.Schedulers
import java.io.File

class FileManagerImpl : FileManager {

    override fun createShareableFile(context: Context): Single<Uri> {
        return Single.fromCallable {
            // Use cacheDir because it doesn't need permission and files are deleted if the device needs space
            val dir = File(context.cacheDir, "images")
            if (!dir.exists()) {
                dir.mkdirs()
            }

            val file = File.createTempFile("profile", ".jpg", dir)
            FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        }.subscribeOn(Schedulers.io())
    }
}
