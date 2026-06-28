package com.tbv.totalrecovery.infrastructure.repository

import android.app.Application
import com.tbv.totalrecovery.R
import com.tbv.totalrecovery.domain.util.DateUtils
import com.tbv.totalrecovery.infrastructure.networking.graphql.request.type.SobrietyDateType
import com.tbv.totalrecovery.infrastructure.networking.request.UserService
import io.reactivex.Single
import org.threeten.bp.LocalDateTime
import java.util.Random

class TaglineRepositoryImpl(
    private val application: Application,
    private val dateUtils: DateUtils,
    private val userService: UserService
) : TaglineRepository {

    private val taglines = application.resources.getStringArray(R.array.taglines)
    private val randomGenerator = Random()

    private var lastUpdate: LocalDateTime = LocalDateTime.MIN
    private var lastTagline = taglines[0]

    override fun getTagline(): Single<String> {
        return userService.getUser()
            .map { user ->
                if (user.daysSober > 0) {
                    // If user has a sober date show it as tagline

                    when (user.sobrietyDateType) {
                        SobrietyDateType.SOBER ->
                            application
                                .getString(R.string.home_sober_date_tagline, user.daysSober)
                        SobrietyDateType.CLEAN ->
                            application
                                .getString(R.string.home_clean_date_tagline, user.daysSober)
                        SobrietyDateType.CLEAN_AND_SOBER ->
                            application
                                .getString(R.string.home_clean_and_sober_date_tagline, user.daysSober)
                        else -> application.getString(R.string.home_sober_date_tagline, user.daysSober)
                    }
                } else {
                    // If user skipped sober date show a random tagline
                    if (dateUtils.timeDifference(lastUpdate).negated().toDays() > 0) {
                        // Update once per day
                        val index = randomGenerator.nextInt(taglines.size)
                        lastTagline = taglines[index]
                        lastUpdate = dateUtils.getCurrentDateTime()
                    }

                    lastTagline
                }
            }
    }
}
