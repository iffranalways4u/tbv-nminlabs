package com.tbv.totalrecovery

import com.google.android.gms.maps.model.LatLng
import com.tbv.totalrecovery.domain.model.Address
import com.tbv.totalrecovery.domain.model.Attendance
import com.tbv.totalrecovery.domain.model.Location
import com.tbv.totalrecovery.domain.model.Meeting
import com.tbv.totalrecovery.domain.model.Program
import com.tbv.totalrecovery.domain.model.User
import com.tbv.totalrecovery.domain.model.Validation
import com.tbv.totalrecovery.domain.model.ValidationInvalidReason
import com.tbv.totalrecovery.domain.model.ValidationStatus
import com.tbv.totalrecovery.infrastructure.networking.graphql.request.type.SobrietyDateType
import org.threeten.bp.Duration
import org.threeten.bp.LocalDate
import org.threeten.bp.LocalDateTime

object TestFactory {

    val user = User(
        "firstName",
        "lastName",
        "phone",
        "photoUrl",
        Address("street", "city", "state", "postalCode"),
        LocalDate.of(2018, 7, 25),
        SobrietyDateType.SOBER,
        10,
        1,
        20,
        30,
        emptyList(),
        null,
        null
    )

    val date = LocalDateTime.of(2018, 7, 25, 23, 15)
    val checkInDate = LocalDateTime.of(2018, 7, 25, 23, 0)
    private val address = Address("street", "city", "state", "postalCode")
    val meeting = Meeting(
        "id",
        "name",
        address,
        date,
        "America/New_York",
        Duration.ofHours(1),
        Location(1.0, 2.0, 3.0),
        Program.AA,
        false,
        null,
        null,
        false
    )
    val meetings = listOf(meeting)
    val validation =
        Validation(ValidationStatus.UNVERIFIED, listOf(ValidationInvalidReason.LEFT_EARLY))
    val attendance = Attendance("attendanceId", checkInDate, meeting, "notes", 2, validation)
    val attendanceList = listOf(attendance)

    val lastLocation = LatLng(1.0, 2.0)
    const val offset = -10800 // 3 Hours
}
