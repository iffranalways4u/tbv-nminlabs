package com.tbv.totalrecovery.infrastructure.networking.request

import com.tbv.totalrecovery.domain.model.SupportContact
import io.reactivex.Completable
import io.reactivex.Single

interface SupportContactService {
    fun getSupportContacts(): Single<List<SupportContact>>
    fun createSupportContact(firstName: String, lastName: String?, phone: String): Single<SupportContact>
    fun deleteSupportContact(supportContactId: String): Completable
}
