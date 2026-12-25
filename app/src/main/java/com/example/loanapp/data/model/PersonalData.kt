package com.example.loanapp.data.model

/**
 * Datos personales que (en la app real) se extraerían de la INE vía OCR.
 * En el mockup se generan de forma simulada.
 */
data class PersonalData(
    val firstName: String = "",
    val lastName: String = "",
    val secondLastName: String = "",
    val curp: String = "",
    val birthDate: String = "",      // dd/MM/yyyy
    val street: String = "",
    val neighborhood: String = "",   // colonia
    val postalCode: String = "",
    val city: String = "",
    val state: String = ""
) {
    val fullName: String
        get() = listOf(firstName, lastName, secondLastName)
            .filter { it.isNotBlank() }
            .joinToString(" ")

    val fullAddress: String
        get() = "$street, $neighborhood, C.P. $postalCode, $city, $state"

    val isComplete: Boolean
        get() = firstName.isNotBlank() && lastName.isNotBlank() &&
                curp.length == 18 && birthDate.isNotBlank() &&
                street.isNotBlank() && postalCode.length == 5
}
