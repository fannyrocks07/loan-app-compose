package com.example.loanapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.loanapp.data.model.PersonalData
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Código OTP fijo para el mockup. */
const val MOCK_OTP = "123456"

/** Número total de pasos del onboarding (lo usa el header de cada pantalla). */
const val ONBOARDING_STEPS = 5

enum class IneSide { FRONT, BACK }

/** Instrucciones de la prueba de vida, en orden. */
enum class LivenessPrompt(val instruction: String) {
    CENTER("Coloca tu rostro dentro del círculo"),
    BLINK("Parpadea dos veces"),
    TURN_LEFT("Gira lentamente la cabeza a la izquierda"),
    TURN_RIGHT("Ahora gira a la derecha"),
    SMILE("Sonríe")
}

/** Fases de la pantalla de biometría. */
enum class BiometricPhase {
    INTRO,          // explicación + botón "Comenzar"
    LIVENESS,       // cámara simulada con instrucciones
    MATCHING,       // comparando selfie vs. INE
    SUCCESS,        // coincide
    FAILED          // no coincide / reintentar
}

data class OnboardingUiState(
    // Paso 1: teléfono
    val phone: String = "",
    val isSendingCode: Boolean = false,
    val codeSent: Boolean = false,

    // Paso 2: OTP
    val otp: String = "",
    val isVerifyingOtp: Boolean = false,
    val otpVerified: Boolean = false,
    val resendSeconds: Int = 0,

    // Paso 3: INE
    val frontCaptured: Boolean = false,
    val backCaptured: Boolean = false,
    val isCapturing: IneSide? = null,
    val isProcessingIne: Boolean = false,
    val ineProcessed: Boolean = false,

    // Paso 4: biometría
    val biometricPhase: BiometricPhase = BiometricPhase.INTRO,
    val livenessPrompt: LivenessPrompt = LivenessPrompt.CENTER,
    val livenessProgress: Float = 0f,       // 0..1 avance total de la prueba de vida
    val matchScore: Int = 0,                // % de coincidencia simulado
    val biometricAttempts: Int = 0,
    val biometricVerified: Boolean = false,

    // Paso 5: datos personales (prellenados desde la "INE")
    val personalData: PersonalData = PersonalData(),
    val isSavingData: Boolean = false,
    val onboardingComplete: Boolean = false,

    val errorMessage: String? = null
)

class OnboardingViewModel : ViewModel() {

    private val _state = MutableStateFlow(OnboardingUiState())
    val state: StateFlow<OnboardingUiState> = _state.asStateFlow()

    // ---------- Paso 1: teléfono ----------

    fun onPhoneChange(value: String) {
        val digits = value.filter { it.isDigit() }.take(10)
        _state.update { it.copy(phone = digits, errorMessage = null) }
    }

    fun sendCode() {
        val phone = _state.value.phone
        if (phone.length != 10) {
            _state.update { it.copy(errorMessage = "Ingresa un número de 10 dígitos") }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(isSendingCode = true, errorMessage = null) }
            delay(1200)
            _state.update { it.copy(isSendingCode = false, codeSent = true, otp = "") }
            startResendTimer()
        }
    }

    fun consumeCodeSent() {
        _state.update { it.copy(codeSent = false) }
    }

    private fun startResendTimer() {
        viewModelScope.launch {
            _state.update { it.copy(resendSeconds = 30) }
            while (_state.value.resendSeconds > 0) {
                delay(1000)
                _state.update { it.copy(resendSeconds = it.resendSeconds - 1) }
            }
        }
    }

    // ---------- Paso 2: OTP ----------

    fun onOtpChange(value: String) {
        val digits = value.filter { it.isDigit() }.take(6)
        _state.update { it.copy(otp = digits, errorMessage = null) }
        if (digits.length == 6) verifyOtp()
    }

    fun verifyOtp() {
        val otp = _state.value.otp
        if (otp.length != 6) return
        viewModelScope.launch {
            _state.update { it.copy(isVerifyingOtp = true, errorMessage = null) }
            delay(900)
            if (otp == MOCK_OTP) {
                _state.update { it.copy(isVerifyingOtp = false, otpVerified = true) }
            } else {
                _state.update {
                    it.copy(
                        isVerifyingOtp = false,
                        otp = "",
                        errorMessage = "Código incorrecto. Para el mockup usa $MOCK_OTP"
                    )
                }
            }
        }
    }

    fun resendCode() {
        if (_state.value.resendSeconds > 0) return
        sendCode()
    }

    fun consumeOtpVerified() {
        _state.update { it.copy(otpVerified = false) }
    }

    // ---------- Paso 3: INE ----------

    fun captureIne(side: IneSide) {
        viewModelScope.launch {
            _state.update { it.copy(isCapturing = side, errorMessage = null) }
            delay(1500)
            _state.update {
                when (side) {
                    IneSide.FRONT -> it.copy(isCapturing = null, frontCaptured = true)
                    IneSide.BACK -> it.copy(isCapturing = null, backCaptured = true)
                }
            }
        }
    }

    fun retakeIne(side: IneSide) {
        _state.update {
            when (side) {
                IneSide.FRONT -> it.copy(frontCaptured = false)
                IneSide.BACK -> it.copy(backCaptured = false)
            }
        }
    }

    fun processIne() {
        val s = _state.value
        if (!s.frontCaptured || !s.backCaptured) return
        viewModelScope.launch {
            _state.update { it.copy(isProcessingIne = true, errorMessage = null) }
            delay(2500)
            _state.update {
                it.copy(
                    isProcessingIne = false,
                    ineProcessed = true,
                    personalData = mockExtractedData()
                )
            }
        }
    }

    fun consumeIneProcessed() {
        _state.update { it.copy(ineProcessed = false) }
    }

    private fun mockExtractedData() = PersonalData(
        firstName = "María Fernanda",
        lastName = "Ramírez",
        secondLastName = "López",
        curp = "DEMO950312MDFXXX00",
        birthDate = "12/03/1995",
        street = "Calle Ficticia 123",
        neighborhood = "Colonia Demo",
        postalCode = "00000",
        city = "Ciudad Demo",
        state = "Ciudad de México"
    )

    // ---------- Paso 4: biometría ----------

    /**
     * Simula la prueba de vida: recorre las instrucciones una por una,
     * avanzando la barra de progreso, y al terminar compara contra la INE.
     */
    fun startLiveness() {
        viewModelScope.launch {
            _state.update {
                it.copy(
                    biometricPhase = BiometricPhase.LIVENESS,
                    livenessPrompt = LivenessPrompt.CENTER,
                    livenessProgress = 0f,
                    errorMessage = null
                )
            }

            val prompts = LivenessPrompt.values()
            prompts.forEachIndexed { index, prompt ->
                _state.update { it.copy(livenessPrompt = prompt) }
                // cada instrucción "tarda" ~1.8s en detectarse, animando el progreso
                val start = index.toFloat() / prompts.size
                val end = (index + 1).toFloat() / prompts.size
                val ticks = 18
                repeat(ticks) { t ->
                    delay(100)
                    val p = start + (end - start) * (t + 1) / ticks
                    _state.update { it.copy(livenessProgress = p) }
                }
            }

            matchAgainstIne()
        }
    }

    private suspend fun matchAgainstIne() {
        _state.update { it.copy(biometricPhase = BiometricPhase.MATCHING) }
        delay(2200)

        val attempts = _state.value.biometricAttempts + 1
        // Primer intento: 80% de éxito. Del segundo en adelante siempre pasa,
        // para que el mockup nunca se quede atorado.
        val passed = attempts > 1 || (1..10).random() <= 8
        val score = if (passed) (88..99).random() else (41..63).random()

        _state.update {
            it.copy(
                biometricAttempts = attempts,
                matchScore = score,
                biometricPhase = if (passed) BiometricPhase.SUCCESS else BiometricPhase.FAILED,
                biometricVerified = passed
            )
        }
    }

    fun retryBiometric() {
        _state.update {
            it.copy(
                biometricPhase = BiometricPhase.INTRO,
                livenessProgress = 0f,
                matchScore = 0,
                errorMessage = null
            )
        }
    }

    // ---------- Paso 5: datos personales ----------

    fun onPersonalDataChange(update: (PersonalData) -> PersonalData) {
        _state.update { it.copy(personalData = update(it.personalData), errorMessage = null) }
    }

    fun savePersonalData() {
        val data = _state.value.personalData
        if (!data.isComplete) {
            _state.update { it.copy(errorMessage = "Revisa que todos los campos estén completos") }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(isSavingData = true, errorMessage = null) }
            delay(1200)
            _state.update { it.copy(isSavingData = false, onboardingComplete = true) }
        }
    }

    fun reset() {
        _state.value = OnboardingUiState()
    }
}
