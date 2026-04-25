package com.example.compose1_11

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data object Catalog : NavKey

@Serializable
data class ProductDetail(val productId: Int) : NavKey
