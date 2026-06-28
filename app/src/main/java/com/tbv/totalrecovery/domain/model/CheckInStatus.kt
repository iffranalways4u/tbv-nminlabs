package com.tbv.totalrecovery.domain.model

sealed class CheckInStatus
object AlreadyCheckedIn : CheckInStatus()
object TooFarAway : CheckInStatus()
data class TooEarly(val timeRemaining: String) : CheckInStatus()
object TooLate : CheckInStatus()
object Ok : CheckInStatus()
object Unknown : CheckInStatus()
