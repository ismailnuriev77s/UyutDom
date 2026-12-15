package com.example

import com.example.domain.ApartmentFormInput
import com.example.domain.ListingValidator
import com.example.domain.ViewingFormInput
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ListingValidatorTest {

    private fun validForm() = ApartmentFormInput(
        title = "Светлая квартира у парка",
        city = "Москва",
        district = "Сокол",
        address = "Ленинградский проспект, 74",
        priceRubText = "65000",
        depositRubText = "65000",
        rooms = 2,
        areaText = "54.5",
        floorText = "5",
        totalFloorsText = "12",
        description = "Уютная квартира с новым ремонтом, техникой и мебелью.",
        ownerName = "Иван",
        ownerPhone = "+7 (999) 123-45-67"
    )

    @Test
    fun `valid listing passes validation`() {
        val result = ListingValidator.validateListing(validForm())
        assertTrue(result.isValid)
    }

    @Test
    fun `floor greater than totalFloors fails validation`() {
        val result = ListingValidator.validateListing(
            validForm().copy(floorText = "15", totalFloorsText = "12")
        )
        assertFalse(result.isValid)
        assertNotNull(result.floorError)
    }

    @Test
    fun `too low price fails validation`() {
        val result = ListingValidator.validateListing(
            validForm().copy(priceRubText = "1500")
        )
        assertFalse(result.isValid)
        assertNotNull(result.priceError)
    }

    @Test
    fun `short phone number fails viewing validation`() {
        val result = ListingValidator.validateViewing(
            ViewingFormInput(
                visitorName = "Анна",
                visitorPhone = "12345",
                preferredDate = "15.12.2026",
                preferredTime = "18:00"
            )
        )
        assertFalse(result.isValid)
        assertNotNull(result.phoneError)
    }

    @Test
    fun `price range validation detects inverted bounds`() {
        assertNotNull(ListingValidator.validatePriceRange(90_000, 50_000))
        assertNull(ListingValidator.validatePriceRange(50_000, 90_000))
    }

    @Test
    fun `invalid viewing date and time fail validation`() {
        val result = ListingValidator.validateViewing(
            ViewingFormInput(
                visitorName = "Анна",
                visitorPhone = "+7 (999) 123-45-67",
                preferredDate = "hello",
                preferredTime = "soon"
            )
        )
        assertFalse(result.isValid)
        assertNotNull(result.dateError)
        assertNotNull(result.timeError)
    }

    @Test
    fun `valid viewing form passes validation`() {
        val result = ListingValidator.validateViewing(
            ViewingFormInput(
                visitorName = "Анна",
                visitorPhone = "+7 (999) 123-45-67",
                preferredDate = "15.12.2026",
                preferredTime = "18:00"
            )
        )
        assertTrue(result.isValid)
    }
}
