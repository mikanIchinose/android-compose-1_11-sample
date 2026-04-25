package com.example.compose1_11.ui.catalog

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.dropUnlessResumed
import com.example.compose1_11.data.Product
import com.example.compose1_11.data.sampleProducts

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun ProductCatalogScreen(
  sharedTransitionScope: SharedTransitionScope,
  animatedContentScope: AnimatedVisibilityScope,
  onProductClick: (Product) -> Unit,
  modifier: Modifier = Modifier,
  products: List<Product> = sampleProducts,
) {
  Column(modifier = modifier.fillMaxSize()) {
    Text(
      text = "Catalog",
      style = MaterialTheme.typography.headlineMedium,
      fontWeight = FontWeight.SemiBold,
      modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
    )
    LazyVerticalGrid(
      columns = GridCells.Fixed(2),
      contentPadding = PaddingValues(16.dp),
      horizontalArrangement = Arrangement.spacedBy(16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      items(items = products, key = { it.id }) { product ->
        ProductCard(
          product = product,
          sharedTransitionScope = sharedTransitionScope,
          animatedContentScope = animatedContentScope,
          onClick = dropUnlessResumed { onProductClick(product) },
        )
      }
    }
  }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
private fun ProductCard(
  product: Product,
  sharedTransitionScope: SharedTransitionScope,
  animatedContentScope: AnimatedVisibilityScope,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  with(sharedTransitionScope) {
    Surface(
      modifier = modifier.fillMaxWidth().clickable(onClick = onClick),
      shape = RoundedCornerShape(16.dp),
      tonalElevation = 1.dp,
    ) {
      Column {
        Box(
          modifier =
            Modifier.fillMaxWidth()
              .aspectRatio(1f)
              .sharedBounds(
                sharedContentState = rememberSharedContentState(key = "image-${product.id}"),
                animatedVisibilityScope = animatedContentScope,
                clipInOverlayDuringTransition = OverlayClip(RoundedCornerShape(16.dp)),
              )
              .clip(RoundedCornerShape(16.dp))
              .background(product.color),
          contentAlignment = Alignment.BottomStart,
        ) {
          Text(
            text = product.category,
            color = Color.White,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(12.dp),
          )
        }
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
          Text(
            text = product.name,
            style = MaterialTheme.typography.titleMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier =
              Modifier.sharedBounds(
                sharedContentState = rememberSharedContentState(key = "name-${product.id}"),
                animatedVisibilityScope = animatedContentScope,
              ),
          )
          Text(
            text = "¥${"%,d".format(product.price)}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }
  }
}
