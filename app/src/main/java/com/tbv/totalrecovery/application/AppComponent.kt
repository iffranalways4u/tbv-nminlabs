package com.tbv.totalrecovery.application

import android.app.Application
import com.tbv.totalrecovery.domain.util.UtilsModule
import com.tbv.totalrecovery.infrastructure.manager.di.ManagersModule
import com.tbv.totalrecovery.infrastructure.networking.di.NetworkingModule
import com.tbv.totalrecovery.infrastructure.receiver.AlarmReceiver
import com.tbv.totalrecovery.infrastructure.repository.RepositoryModule
import com.tbv.totalrecovery.infrastructure.service.GeofenceTransitionsIntentService
import com.tbv.totalrecovery.ui.activity.checkIn.CheckInComponent
import com.tbv.totalrecovery.ui.activity.checkIn.CheckInModule
import com.tbv.totalrecovery.ui.activity.checkedIn.CheckedInComponent
import com.tbv.totalrecovery.ui.activity.checkedIn.CheckedInModule
import com.tbv.totalrecovery.ui.activity.createMeeting.CreateMeetingComponent
import com.tbv.totalrecovery.ui.activity.createMeeting.CreateMeetingModule
import com.tbv.totalrecovery.ui.activity.filters.FiltersComponent
import com.tbv.totalrecovery.ui.activity.filters.FiltersModule
import com.tbv.totalrecovery.ui.activity.inviteSupportTeam.InviteSupportTeamComponent
import com.tbv.totalrecovery.ui.activity.inviteSupportTeam.InviteSupportTeamModule
import com.tbv.totalrecovery.ui.activity.landing.LandingComponent
import com.tbv.totalrecovery.ui.activity.landing.LandingModule
import com.tbv.totalrecovery.ui.activity.main.MainComponent
import com.tbv.totalrecovery.ui.activity.main.MainModule
import com.tbv.totalrecovery.ui.activity.meetingDetails.MeetingDetailsComponent
import com.tbv.totalrecovery.ui.activity.meetingDetails.MeetingDetailsModule
import com.tbv.totalrecovery.ui.activity.onboarding.OnboardingComponent
import com.tbv.totalrecovery.ui.activity.onboarding.OnboardingModule
import com.tbv.totalrecovery.ui.activity.settings.SettingsComponent
import com.tbv.totalrecovery.ui.activity.settings.SettingsModule
import com.tbv.totalrecovery.ui.fragment.changeBasicInfo.ChangeBasicInfoComponent
import com.tbv.totalrecovery.ui.fragment.changeBasicInfo.ChangeBasicInfoModule
import com.tbv.totalrecovery.ui.fragment.changeEmail.ChangeEmailComponent
import com.tbv.totalrecovery.ui.fragment.changeEmail.ChangeEmailModule
import com.tbv.totalrecovery.ui.fragment.changePassword.ChangePasswordComponent
import com.tbv.totalrecovery.ui.fragment.changePassword.ChangePasswordModule
import com.tbv.totalrecovery.ui.fragment.dialog.PhotoAuthenticationDialog
import com.tbv.totalrecovery.ui.fragment.dialog.TbvDialogFragment
import com.tbv.totalrecovery.ui.fragment.editProfile.EditProfileComponent
import com.tbv.totalrecovery.ui.fragment.editProfile.EditProfileModule
import com.tbv.totalrecovery.ui.fragment.eula.EulaComponent
import com.tbv.totalrecovery.ui.fragment.eula.EulaModule
import com.tbv.totalrecovery.ui.fragment.forgotPassword.ForgotPasswordComponent
import com.tbv.totalrecovery.ui.fragment.forgotPassword.ForgotPasswordModule
import com.tbv.totalrecovery.ui.fragment.home.HomeComponent
import com.tbv.totalrecovery.ui.fragment.home.HomeModule
import com.tbv.totalrecovery.ui.fragment.locationPermissions.LocationPermissionsComponent
import com.tbv.totalrecovery.ui.fragment.locationPermissions.LocationPermissionsModule
import com.tbv.totalrecovery.ui.fragment.login.LoginComponent
import com.tbv.totalrecovery.ui.fragment.login.LoginModule
import com.tbv.totalrecovery.ui.fragment.meetings.MeetingsComponent
import com.tbv.totalrecovery.ui.fragment.meetings.MeetingsModule
import com.tbv.totalrecovery.ui.fragment.more.MoreComponent
import com.tbv.totalrecovery.ui.fragment.more.MoreModule
import com.tbv.totalrecovery.ui.fragment.nearbyMeetings.NearbyMeetingsComponent
import com.tbv.totalrecovery.ui.fragment.nearbyMeetings.NearbyMeetingsModule
import com.tbv.totalrecovery.ui.fragment.profilePhoto.ProfilePhotoComponent
import com.tbv.totalrecovery.ui.fragment.profilePhoto.ProfilePhotoModule
import com.tbv.totalrecovery.ui.fragment.sobrietyBirthday.SobrietyBirthdayComponent
import com.tbv.totalrecovery.ui.fragment.sobrietyBirthday.SobrietyBirthdayModule
import com.tbv.totalrecovery.ui.fragment.sos.SosComponent
import com.tbv.totalrecovery.ui.fragment.sos.SosModule
import com.tbv.totalrecovery.ui.fragment.supportTeam.SupportTeamComponent
import com.tbv.totalrecovery.ui.fragment.supportTeam.SupportTeamModule
import com.tbv.totalrecovery.ui.fragment.thankYou.ThankYouComponent
import com.tbv.totalrecovery.ui.fragment.thankYou.ThankYouModule
import com.tbv.totalrecovery.ui.fragment.verifiedAttendedMeetings.VerifiedAttendedMeetingsComponent
import com.tbv.totalrecovery.ui.fragment.verifiedAttendedMeetings.VerifiedAttendedMeetingsModule
import com.tbv.totalrecovery.ui.fragment.verifiedCheckOut.VerifiedCheckOutComponent
import com.tbv.totalrecovery.ui.fragment.verifiedCheckOut.VerifiedCheckOutModule
import dagger.Component
import javax.inject.Singleton

@Singleton
@Component(
    modules = [
        AppModule::class,
        ManagersModule::class,
        NetworkingModule::class,
        UtilsModule::class,
        RepositoryModule::class
    ]
)
interface AppComponent {
    fun inject(application: Application)
    fun plus(landingModule: LandingModule): LandingComponent
    fun plus(loginModule: LoginModule): LoginComponent
    fun plus(EulaModule: EulaModule): EulaComponent
    fun plus(onboardingModule: OnboardingModule): OnboardingComponent
    fun plus(sobrietyBirthdayModule: SobrietyBirthdayModule): SobrietyBirthdayComponent
    fun plus(supportTeamModule: SupportTeamModule): SupportTeamComponent
    fun plus(inviteSupportTeamModule: InviteSupportTeamModule): InviteSupportTeamComponent
    fun plus(locationPermissionsModule: LocationPermissionsModule): LocationPermissionsComponent
    fun plus(profilePhotoModule: ProfilePhotoModule): ProfilePhotoComponent
    fun plus(thankYouModule: ThankYouModule): ThankYouComponent
    fun plus(mainModule: MainModule): MainComponent
    fun plus(homeModule: HomeModule): HomeComponent
    fun plus(meetingsModule: MeetingsModule): MeetingsComponent
    fun plus(meetingDetailsModule: MeetingDetailsModule): MeetingDetailsComponent
    fun plus(checkInModule: CheckInModule): CheckInComponent
    fun plus(checkedInModule: CheckedInModule): CheckedInComponent
    fun plus(verifiedCheckOutModule: VerifiedCheckOutModule): VerifiedCheckOutComponent
    fun plus(nearbyMeetingsModule: NearbyMeetingsModule): NearbyMeetingsComponent
    fun plus(filtersModule: FiltersModule): FiltersComponent
    fun plus(sosModule: SosModule): SosComponent
    fun plus(moreModule: MoreModule): MoreComponent
    fun plus(forgotPasswordModule: ForgotPasswordModule): ForgotPasswordComponent
    fun plus(settingsModule: SettingsModule): SettingsComponent
    fun plus(editProfileModule: EditProfileModule): EditProfileComponent
    fun plus(changePasswordModule: ChangePasswordModule): ChangePasswordComponent
    fun plus(changeEmailModule: ChangeEmailModule): ChangeEmailComponent
    fun plus(changeBasicInfoModule: ChangeBasicInfoModule): ChangeBasicInfoComponent
    fun plus(verifiedAttendedMeetingsModule: VerifiedAttendedMeetingsModule): VerifiedAttendedMeetingsComponent
    fun plus(createMeetingModule: CreateMeetingModule): CreateMeetingComponent
    fun inject(tbvDialogFragment: TbvDialogFragment)
    fun inject(geofenceTransitionsIntentService: GeofenceTransitionsIntentService)
    fun inject(alarmReceiver: AlarmReceiver)
    fun inject(photoAuthenticationDialog: PhotoAuthenticationDialog)
}
