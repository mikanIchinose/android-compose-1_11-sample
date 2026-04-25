package com.example.compose1_11

import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.LocalNavAnimatedContentScope
import androidx.navigation3.ui.NavDisplay
import com.example.compose1_11.data.sampleProducts
import com.example.compose1_11.ui.catalog.ProductCatalogScreen
import com.example.compose1_11.ui.detail.ProductDetailScreen

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun MainNavigation() {
  val backStack = rememberNavBackStack(Catalog)

  SharedTransitionLayout {
    NavDisplay(
      backStack = backStack,
      onBack = { backStack.removeLastOrNull() },
      sharedTransitionScope = this,
      entryProvider =
        entryProvider {
          entry<Catalog> {
            ProductCatalogScreen(
              sharedTransitionScope = this@SharedTransitionLayout,
              animatedContentScope = LocalNavAnimatedContentScope.current,
              onProductClick = { product -> backStack.add(ProductDetail(product.id)) },
            )
          }
          entry<ProductDetail> { key ->
            val product = sampleProducts.first { it.id == key.productId }
            ProductDetailScreen(
              product = product,
              sharedTransitionScope = this@SharedTransitionLayout,
              animatedContentScope = LocalNavAnimatedContentScope.current,
              onBack = { backStack.removeLastOrNull() },
            )
          }
        },
    )
  }
}
