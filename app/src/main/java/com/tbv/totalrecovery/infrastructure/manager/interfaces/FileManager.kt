package com.tbv.totalrecovery.infrastructure.manager.interfaces

import android.content.Context
import android.net.Uri
import io.reactivex.Single

interface FileManager {
    fun createShareableFile(context: Context): Single<Uri>
}
