package com.skillet.habitflowadaptive.domain

import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertTrue
import kotlinx.coroutines.test.runTest
import org.junit.Test

class ToggleHabitTest {

    @Test
    fun `marcar dos veces el mismo dia deja el habito sin completar`() = runTest {
        val today = 20000L
        val completedDays = mutableSetOf<Long>()

        fun toggle(day: Long){
            if(!completedDays.add(day)){
                completedDays.remove(day)
            }
        }

        toggle(today) // Primer toque: lo marca
        toggle(today) // Segundo toque: lo desmarca


        assertEquals(0, completedDays.size)
    }

    @Test
    fun `marcar tres veces el mismo dia deja el habito completo`() = runTest {
        val hoy = 30000L
        val completedDays = mutableSetOf<Long>()

        fun toggle(day: Long){
            if(!completedDays.add(day)){
                completedDays.remove(day)
            }
        }

        toggle(hoy) // Primer toque: lo marca
        toggle(hoy) // Segundo toque: lo desmarca
        toggle(hoy) // Tercer toque: lo marca nuevamente

        assertTrue(hoy in completedDays)

        //assertEquals(1, completedDays.size)
    }
}