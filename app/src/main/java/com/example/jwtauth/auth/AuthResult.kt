package com.example.jwtauth.auth


sealed class AuthResult<out T> {
    object GoogleSuccess : AuthResult<Nothing>()
    object OtpSent : AuthResult<Nothing>()
    object OtpVerified : AuthResult<Nothing>()
    object Unauthorized : AuthResult<Nothing>()
    object Forbidden : AuthResult<Nothing>()
    data class Success<T>(val data: T) : AuthResult<T>()
    object UnknownError : AuthResult<Nothing>()
}