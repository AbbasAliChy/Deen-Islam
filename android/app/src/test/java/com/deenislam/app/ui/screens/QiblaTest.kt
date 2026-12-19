package com.deenislam.app.ui.screens

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class QiblaTest {
    @Test
    fun qiblaFromLondon_pointsSouthEast() {
        assertEquals(118.99, qiblaAngle(51.508, -0.125), 0.5)
    }

    @Test
    fun qiblaFromNewYork_pointsNorthEast() {
        assertEquals(58.48, qiblaAngle(40.7128, -74.006), 0.5)
    }

    @Test
    fun qiblaFromJakarta_pointsWest() {
        assertEquals(295.15, qiblaAngle(-6.2088, 106.8456), 0.5)
    }

    @Test
    fun qiblaFromChattogram_pointsWest() {
        assertEquals(279.26, qiblaAngle(22.3569, 91.7832), 0.5)
    }

    @Test
    fun qiblaIsAlwaysInZeroTo360Range() {
        var lat = -60.0
        while (lat <= 60.0) {
            var lng = -180.0
            while (lng <= 180.0) {
                val angle = qiblaAngle(lat, lng)
                assertTrue("lat=$lat lng=$lng angle=$angle", angle >= 0.0 && angle < 360.0)
                lng += 15.0
            }
            lat += 15.0
        }
    }
}
