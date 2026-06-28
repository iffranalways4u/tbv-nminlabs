package com.tbv.totalrecovery.infrastructure.networking.graphql.request

import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.exception.ApolloException
import com.apollographql.apollo.rx2.Rx2Apollo
import com.tbv.totalrecovery.domain.model.SupportContact
import com.tbv.totalrecovery.infrastructure.networking.graphql.request.type.SupportContactAddInput
import com.tbv.totalrecovery.infrastructure.networking.graphql.request.type.SupportContactRemoveInput
import com.tbv.totalrecovery.infrastructure.networking.request.SupportContactService
import io.reactivex.Completable
import io.reactivex.Single
import io.reactivex.schedulers.Schedulers
import timber.log.Timber

class ApolloSupportContactService(private val apolloClient: ApolloClient) : SupportContactService {

    override fun getSupportContacts(): Single<List<SupportContact>> {
        val query = SupportContactsQuery.builder().build()
        return Rx2Apollo.from(apolloClient.query(query))
            .singleOrError()
            .flatMap { response ->
                // TODO This code is repeated in all the apollo calls (refactor)
                if (response.errors()?.isNotEmpty() == true) {
                    val message = response.errors()?.first()?.customAttributes()!!["code"].toString()
                    Timber.w(message)
                    return@flatMap Single.error<List<SupportContact>>(ApolloException(message))
                }

                val user = response.data()?.me()
                val supportContacts = user?.supportContacts()
                    ?.map { SupportContact(it.id(), it.firstName(), it.lastName(), it.phone(), it.isEditable) }
                Single.just(supportContacts ?: emptyList())
            }
            .subscribeOn(Schedulers.io())
    }

    override fun createSupportContact(
        firstName: String,
        lastName: String?,
        phone: String
    ): Single<SupportContact> {
        val input = listOf(
            SupportContactAddInput.builder().apply {
                firstName(firstName)
                lastName?.let { lastName(it) }
                phone(phone)
            }.build()
        )

        val mutation = CreateSupportContactsMutation(input)
        return Rx2Apollo.from(apolloClient.mutate(mutation))
            .singleOrError()
            .flatMap { response ->
                if (response.errors()?.isNotEmpty() == true) {
                    val message = response.errors()?.first()?.customAttributes()!!["code"].toString()
                    Timber.w(message)
                    return@flatMap Single.error<SupportContact>(ApolloException(message))
                }

                val contact = response.data()?.createSupportContacts()?.first()
                Single.just(
                    SupportContact(
                        contact?.id() ?: "",
                        contact?.firstName() ?: "",
                        contact?.lastName() ?: "",
                        contact?.phone() ?: "", contact?.isEditable() ?: true
                    )
                )
            }
            .subscribeOn(Schedulers.io())
    }

    override fun deleteSupportContact(supportContactId: String): Completable {
        val mutation = DeleteSupportContactMutation(
            SupportContactRemoveInput.builder()
                .supportContactId(supportContactId)
                .build()
        )
        return Rx2Apollo.from(apolloClient.mutate(mutation))
            .flatMapCompletable { response ->
                if (response.hasErrors()) {
                    Completable.error(ApolloException(response.errors()?.first()?.message() ?: ""))
                } else {
                    Completable.complete()
                }
            }
            .subscribeOn(Schedulers.io())
    }
}
