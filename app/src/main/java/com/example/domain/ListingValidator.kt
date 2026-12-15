package com.example.domain

data class ListingValidationResult(
    val titleError: String? = null,
    val cityError: String? = null,
    val districtError: String? = null,
    val addressError: String? = null,
    val priceError: String? = null,
    val depositError: String? = null,
    val areaError: String? = null,
    val floorError: String? = null,
    val descriptionError: String? = null,
    val ownerNameError: String? = null,
    val ownerPhoneError: String? = null
) {
    val isValid: Boolean
        get() = listOf(
            titleError,
            cityError,
            districtError,
            addressError,
            priceError,
            depositError,
            areaError,
            floorError,
            descriptionError,
            ownerNameError,
            ownerPhoneError
        ).all { it == null }
}

data class ViewingValidationResult(
    val nameError: String? = null,
    val phoneError: String? = null,
    val dateError: String? = null,
    val timeError: String? = null
) {
    val isValid: Boolean
        get() = nameError == null && phoneError == null && dateError == null && timeError == null
}

object ListingValidator {

    fun validateListing(input: ApartmentFormInput): ListingValidationResult {
        val titleError = when {
            input.title.trim().length < 5 -> "Минимум 5 символов в заголовке"
            input.title.trim().length > 80 -> "Максимум 80 символов"
            else -> null
        }

        val cityError = if (input.city.trim().length < 2) "Укажите город" else null
        val districtError = if (input.district.trim().length < 2) "Укажите район" else null
        val addressError = if (input.address.trim().length < 4) "Укажите улицу и дом" else null

        val price = input.priceRubText.trim().toIntOrNull()
        val priceError = when {
            price == null -> "Введите цену числом"
            price < 5_000 -> "Минимальная цена — 5 000 ₽"
            price > 5_000_000 -> "Слишком высокая цена"
            else -> null
        }

        val deposit = input.depositRubText.trim().let {
            if (it.isEmpty()) 0 else it.toIntOrNull()
        }
        val depositError = when {
            deposit == null -> "Залог должен быть числом"
            deposit < 0 -> "Залог не может быть отрицательным"
            else -> null
        }

        val area = input.areaText.trim().replace(',', '.').toDoubleOrNull()
        val areaError = when {
            area == null -> "Укажите площадь числом"
            area < 10.0 || area > 500.0 -> "Площадь от 10 до 500 м²"
            else -> null
        }

        val floor = input.floorText.trim().toIntOrNull()
        val totalFloors = input.totalFloorsText.trim().toIntOrNull()
        val floorError = when {
            floor == null || totalFloors == null -> "Укажите этаж и этажность"
            floor < 1 || totalFloors < 1 -> "Этаж должен быть больше 0"
            floor > totalFloors -> "Этаж не может превышать этажность дома"
            else -> null
        }

        val descriptionError = if (input.description.trim().length < 15) {
            "Опишите квартиру подробнее (от 15 символов)"
        } else null

        val ownerNameError = if (input.ownerName.trim().length < 2) "Введите имя" else null

        val phoneDigits = input.ownerPhone.filter { it.isDigit() }
        val ownerPhoneError = if (phoneDigits.length < 10) {
            "Введите корректный номер (от 10 цифр)"
        } else null

        return ListingValidationResult(
            titleError = titleError,
            cityError = cityError,
            districtError = districtError,
            addressError = addressError,
            priceError = priceError,
            depositError = depositError,
            areaError = areaError,
            floorError = floorError,
            descriptionError = descriptionError,
            ownerNameError = ownerNameError,
            ownerPhoneError = ownerPhoneError
        )
    }

    fun validateViewing(input: ViewingFormInput): ViewingValidationResult {
        val nameError = if (input.visitorName.trim().length < 2) "Введите ваше имя" else null
        val phoneDigits = input.visitorPhone.filter { it.isDigit() }
        val phoneError = if (phoneDigits.length < 10) "Введите телефон (от 10 цифр)" else null
        val dateError = if (!ViewingDates.isValidDate(input.preferredDate)) {
            "Укажите дату в формате ДД.ММ.ГГГГ"
        } else null
        val timeError = if (!ViewingDates.isValidTime(input.preferredTime)) {
            "Укажите время в формате ЧЧ:ММ"
        } else null

        return ViewingValidationResult(
            nameError = nameError,
            phoneError = phoneError,
            dateError = dateError,
            timeError = timeError
        )
    }

    fun validatePriceRange(minPrice: Int?, maxPrice: Int?): String? {
        if (minPrice != null && maxPrice != null && minPrice > maxPrice) {
            return "Минимальная цена не может быть больше максимальной"
        }
        return null
    }
}
