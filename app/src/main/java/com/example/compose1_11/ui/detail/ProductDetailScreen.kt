package com.example.compose1_11.ui.detail

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.dropUnlessResumed
import com.example.compose1_11.data.Product

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun ProductDetailScreen(
  product: Product,
  sharedTransitionScope: SharedTransitionScope,
  animatedContentScope: AnimatedVisibilityScope,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  with(sharedTransitionScope) {
    Column(
      modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()),
    ) {
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .aspectRatio(1f)
            .sharedBounds(
              sharedContentState = rememberSharedContentState(key = "image-${product.id}"),
              animatedVisibilityScope = animatedContentScope,
              clipInOverlayDuringTransition = OverlayClip(RoundedCornerShape(0.dp)),
            )
            .clip(RoundedCornerShape(0.dp))
            .background(product.color),
        contentAlignment = Alignment.BottomStart,
      ) {
        FilledTonalIconButton(
          onClick = dropUnlessResumed(block = onBack),
          modifier = Modifier.align(Alignment.TopStart).statusBarsPadding().padding(12.dp),
        ) {
          Text(text = "←", style = MaterialTheme.typography.titleLarge)
        }
        Text(
          text = product.category,
          color = Color.White,
          style = MaterialTheme.typography.labelLarge,
          modifier = Modifier.padding(20.dp),
        )
      }
      Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)) {
        Text(
          text = product.name,
          style = MaterialTheme.typography.headlineMedium,
          fontWeight = FontWeight.SemiBold,
          modifier =
            Modifier.sharedBounds(
              sharedContentState = rememberSharedContentState(key = "name-${product.id}"),
              animatedVisibilityScope = animatedContentScope,
            ),
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
          text = "¥${"%,d".format(product.price)}",
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.primary,
        )
        Spacer(modifier = Modifier.height(20.dp))
        Text(
          text = product.description,
          style = MaterialTheme.typography.bodyLarge,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(24.dp))
      }
    }
  }
}
