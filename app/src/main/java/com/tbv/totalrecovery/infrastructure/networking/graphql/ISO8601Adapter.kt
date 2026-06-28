package com.tbv.totalrecovery.infrastructure.networking.graphql

import com.apollographql.apollo.api.CustomTypeAdapter
import com.apollographql.apollo.api.CustomTypeValue
import org.threeten.bp.Instant
import org.threeten.bp.LocalDateTime
import org.threeten.bp.ZoneId
import org.threeten.bp.format.DateTimeFormatter

class ISO8601Adapter : CustomTypeAdapter<LocalDateTime> {

    override fun encode(value: LocalDateTime): CustomTypeValue<*> {
        val instant = value.atZone(ZoneId.systemDefault()).toInstant()
        return CustomTypeValue.GraphQLString(DateTimeFormatter.ISO_INSTANT.format(instant))
    }

    override fun decode(value: CustomTypeValue<*>): LocalDateTime {
        val instant = Instant.from(DateTimeFormatter.ISO_INSTANT.parse(value.value.toString()))
        return LocalDateTime.ofInstant(instant, ZoneId.systemDefault())
    }
}
