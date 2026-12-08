package com.ghostgram.app.auth

/**
 * UI-safe representation of TDLib authorization updates.
 * This reducer does not authenticate by itself; a TDLib client must supply real updates.
 */
enum class TelegramAuthStep {
    NEED_PHONE,
    WAITING_FOR_CODE,
    WAITING_FOR_PASSWORD,
    WAITING_FOR_QR_CONFIRMATION,
    AUTHORIZED,
    LOGGING_OUT,
    CLOSED,
    ERROR
}

data class TelegramAuthStatus(
    val step: TelegramAuthStep,
    val message: String,
    val canSubmitPhone: Boolean = false,
    val canSubmitCode: Boolean = false,
    val canSubmitPassword: Boolean = false
)

object TelegramAuthStateReducer {
    fun fromTdlibState(state: String): TelegramAuthStatus = when (state) {
        "authorizationStateWaitTdlibParameters" -> TelegramAuthStatus(
            TelegramAuthStep.NEED_PHONE,
            "Подготовка безопасного подключения"
        )
        "authorizationStateWaitPhoneNumber" -> TelegramAuthStatus(
            TelegramAuthStep.NEED_PHONE,
            "Введите номер телефона",
            canSubmitPhone = true
        )
        "authorizationStateWaitCode" -> TelegramAuthStatus(
            TelegramAuthStep.WAITING_FOR_CODE,
            "Введите код, полученный от Telegram",
            canSubmitCode = true
        )
        "authorizationStateWaitPassword" -> TelegramAuthStatus(
            TelegramAuthStep.WAITING_FOR_PASSWORD,
            "Введите пароль двухэтапной проверки",
            canSubmitPassword = true
        )
        "authorizationStateWaitOtherDeviceConfirmation" -> TelegramAuthStatus(
            TelegramAuthStep.WAITING_FOR_QR_CONFIRMATION,
            "Подтвердите вход через Telegram на другом устройстве"
        )
        "authorizationStateReady" -> TelegramAuthStatus(
            TelegramAuthStep.AUTHORIZED,
            "Аккаунт подключён"
        )
        "authorizationStateLoggingOut" -> TelegramAuthStatus(
            TelegramAuthStep.LOGGING_OUT,
            "Выполняется выход"
        )
        "authorizationStateClosing" , "authorizationStateClosed" -> TelegramAuthStatus(
            TelegramAuthStep.CLOSED,
            "Подключение закрыто"
        )
        else -> TelegramAuthStatus(
            TelegramAuthStep.ERROR,
            "Неизвестное состояние авторизации: $state"
        )
    }

    fun isValidPhone(phone: String): Boolean {
        val normalized = phone.filter(Char::isDigit)
        return normalized.length in 7..15
    }

    fun isValidCode(code: String): Boolean =
        code.isNotBlank() && code.all(Char::isDigit) && code.length in 3..10
}
