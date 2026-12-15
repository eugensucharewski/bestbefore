package de.eugens.bestbefore.products.domain.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

@Serializable
@Parcelize
data class ExpirationInfo(
    val item_index: Int? = null,
    val productName: String? = null,
    val date_found: Boolean = false,
    val expiration_date: String? = null,
    val production_date: String? = null,
    val confidence: String? = null,
    val raw_text_detected: String? = null,
    val analyzer: String? = null
): Parcelable
