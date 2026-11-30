package com.equilibra.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AuthValidationTest {
    @Test
    fun `empty email is the first problem`() {
        assertEquals(AuthProblem.EMPTY_EMAIL, AuthValidation.check("", ""))
        assertEquals(AuthProblem.EMPTY_EMAIL, AuthValidation.check("   ", "secret1"))
    }

    @Test
    fun `email without at sign or dot is not valid`() {
        assertEquals(AuthProblem.INVALID_EMAIL, AuthValidation.check("abc", "secret1"))
        assertEquals(AuthProblem.INVALID_EMAIL, AuthValidation.check("name@mail", "secret1"))
        assertEquals(AuthProblem.INVALID_EMAIL, AuthValidation.check("na me@mail.com", "secret1"))
    }

    @Test
    fun `spaces around a good email are allowed`() {
        assertNull(AuthValidation.check("  name@mail.com ", "secret1"))
    }

    @Test
    fun `empty password`() {
        assertEquals(AuthProblem.EMPTY_PASSWORD, AuthValidation.check("name@mail.com", ""))
    }

    @Test
    fun `password shorter than 6 characters`() {
        assertEquals(AuthProblem.SHORT_PASSWORD, AuthValidation.check("name@mail.com", "12345"))
    }

    @Test
    fun `good email and a password of exactly 6 characters pass`() {
        assertNull(AuthValidation.check("name@mail.com", "123456"))
    }
}
