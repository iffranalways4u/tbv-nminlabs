package com.tbv.totalrecovery.infrastructure.manager.interfaces

import io.reactivex.Completable
import io.reactivex.Single

interface AuthenticationManager {
    fun isLoggedIn(): Boolean
    fun logIn(email: String, password: String): Completable
    fun logOut(): Completable
    fun getToken(): Single<String>
    fun getUserUid(): String?
    fun sendPasswordResetEmail(email: String): Completable
    fun getUserEmail(): String?
    fun changeEmail(newEmail: String, password: String): Completable
    fun changePassword(newPassword: String, oldPassword: String): Completable
}
