package com.android.geoattendance.presentation.format

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Locale

class FormattersTest {
    @Test
    fun `coordinates use a decimal point in every locale`() {
        val original = Locale.getDefault()
        try {
            Locale.setDefault(Locale.GERMANY)
            assertEquals("23.74979, 90.38422", formatCoordinates(23.74979, 90.38422))
        } finally {
            Locale.setDefault(original)
        }
    }
}
