package com.tbv.totalrecovery.infrastructure.repository

import io.reactivex.Single

interface TaglineRepository {
    fun getTagline(): Single<String>
}
