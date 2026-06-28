package com.tbv.totalrecovery.infrastructure.manager.implementation

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.tbv.totalrecovery.domain.exception.authentication.InvalidCredentialsException
import com.tbv.totalrecovery.domain.exception.authentication.InvalidUserException
import com.tbv.totalrecovery.domain.exception.authentication.ReauthenticateException
import com.tbv.totalrecovery.domain.exception.authentication.TokenNotFoundException
import com.tbv.totalrecovery.domain.exception.authentication.WeakPasswordException
import com.tbv.totalrecovery.domain.exception.networking.NetworkException
import com.tbv.totalrecovery.domain.exception.networking.TooManyRequestsException
import com.tbv.totalrecovery.infrastructure.manager.interfaces.AuthenticationManager
import io.reactivex.Completable
import io.reactivex.Single
import io.reactivex.SingleOnSubscribe
import io.reactivex.schedulers.Schedulers
import timber.log.Timber

class FirebaseAuthenticationManager(private val firebaseAuth: FirebaseAuth) : AuthenticationManager {

    override fun isLoggedIn(): Boolean = firebaseAuth.currentUser != null
    override fun getUserUid(): String? = firebaseAuth.currentUser?.uid
    override fun getUserEmail(): String? = firebaseAuth.currentUser?.email

    override fun logIn(email: String, password: String): Completable {
        return Completable.create { emitter ->
            firebaseAuth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener { emitter.onComplete() }
                .addOnFailureListener { exception ->
                    Timber.w(exception)
                    emitter.onError(
                        when (exception) {
                            is FirebaseAuthInvalidUserException -> InvalidUserException()
                            is FirebaseAuthInvalidCredentialsException -> InvalidCredentialsException()
                            is FirebaseNetworkException -> NetworkException()
                            is FirebaseTooManyRequestsException -> TooManyRequestsException()
                            else -> {
                                Timber.e(exception)
                                exception
                            }
                        }
                    )
                }
        }.subscribeOn(Schedulers.io())
    }

    override fun logOut(): Completable {
        return Completable.create { emitter ->
            firebaseAuth.signOut()
            emitter.onComplete()
        }.subscribeOn(Schedulers.io())
    }

    override fun getToken(): Single<String> {
        return Single.create(
            SingleOnSubscribe<String> { emitter ->
                if (!isLoggedIn()) {
                    Timber.w(TokenNotFoundException())
                    emitter.onError(TokenNotFoundException())
                    return@SingleOnSubscribe
                }

                firebaseAuth.currentUser
                    ?.getIdToken(false)
                    ?.addOnSuccessListener { result ->
                        val token = result.token
                        if (token != null) {
                            emitter.onSuccess(token)
                        } else {
                            Timber.w(TokenNotFoundException())
                            emitter.onError(TokenNotFoundException())
                        }
                    }
                    ?.addOnFailureListener { exception ->
                        Timber.e(exception)
                        emitter.onError(TokenNotFoundException())
                    }
            }
        ).subscribeOn(Schedulers.io())
    }

    override fun sendPasswordResetEmail(email: String): Completable {
        return Completable.create { emitter ->
            firebaseAuth.sendPasswordResetEmail(email)
                .addOnSuccessListener { emitter.onComplete() }
                .addOnFailureListener { exception ->
                    Timber.w(exception)
                    emitter.onError(
                        when (exception) {
                            is FirebaseAuthInvalidUserException -> InvalidUserException()
                            is FirebaseAuthInvalidCredentialsException -> InvalidCredentialsException()
                            is FirebaseNetworkException -> NetworkException()
                            is FirebaseTooManyRequestsException -> TooManyRequestsException()
                            else -> {
                                Timber.e(exception)
                                exception
                            }
                        }
                    )
                }
        }.subscribeOn(Schedulers.io())
    }

    override fun changeEmail(newEmail: String, password: String): Completable {
        return reauthenticateUser(password)
            .andThen(updateEmail(newEmail))
    }

    override fun changePassword(newPassword: String, oldPassword: String): Completable {
        return reauthenticateUser(oldPassword)
            .andThen(updatePassword(newPassword))
    }

    private fun reauthenticateUser(password: String): Completable {
        return Completable.create { emitter ->
            val email = firebaseAuth.currentUser?.email
            if (email == null) {
                Timber.e(Exception("Null email for user: ${firebaseAuth.currentUser}"))
                emitter.onError(InvalidUserException())
                return@create
            }

            val credential = EmailAuthProvider.getCredential(email, password)
            firebaseAuth.currentUser?.reauthenticate(credential)
                ?.addOnSuccessListener { emitter.onComplete() }
                ?.addOnFailureListener { exception ->
                    Timber.w(exception)
                    emitter.onError(
                        when (exception) {
                            is FirebaseAuthInvalidCredentialsException -> ReauthenticateException()
                            is FirebaseNetworkException -> NetworkException()
                            is FirebaseTooManyRequestsException -> TooManyRequestsException()
                            else -> {
                                Timber.e(exception)
                                exception
                            }
                        }
                    )
                }
        }.subscribeOn(Schedulers.io())
    }

    private fun updateEmail(newEmail: String): Completable {
        return Completable.create { emitter ->
            firebaseAuth.currentUser?.updateEmail(newEmail)
                ?.addOnSuccessListener { emitter.onComplete() }
                ?.addOnFailureListener { exception ->
                    Timber.w(exception)
                    emitter.onError(
                        when (exception) {
                            is FirebaseAuthInvalidCredentialsException -> InvalidCredentialsException()
                            is FirebaseNetworkException -> NetworkException()
                            is FirebaseTooManyRequestsException -> TooManyRequestsException()
                            else -> {
                                Timber.e(exception)
                                exception
                            }
                        }
                    )
                }
        }.subscribeOn(Schedulers.io())
    }

    private fun updatePassword(newPassword: String): Completable {
        return Completable.create { emitter ->
            firebaseAuth.currentUser?.updatePassword(newPassword)
                ?.addOnSuccessListener { emitter.onComplete() }
                ?.addOnFailureListener { exception ->
                    Timber.w(exception)
                    emitter.onError(
                        when (exception) {
                            is FirebaseAuthWeakPasswordException -> WeakPasswordException()
                            is FirebaseNetworkException -> NetworkException()
                            is FirebaseTooManyRequestsException -> TooManyRequestsException()
                            else -> {
                                Timber.e(exception)
                                exception
                            }
                        }
                    )
                }
        }.subscribeOn(Schedulers.io())
    }
}
