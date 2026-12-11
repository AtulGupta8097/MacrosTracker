package app.macrivo.nutrition.presentation.home.componet.nutrition

import android.annotation.SuppressLint
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import app.macrivo.nutrition.presentation.home.model.MacroProgressUiModel
import app.macrivo.nutrition.presentation.home.model.MacroTargetField
import app.macrivo.nutrition.presentation.ui.theme.spacing
import kotlinx.coroutines.launch
import kotlin.math.abs

private const val NutrientsPerPage = 4

@SuppressLint("FrequentlyChangingValue")
@Composable
fun MacroProgressGrid(
    macros: List<MacroProgressUiModel>,
    modifier: Modifier = Modifier,
    onEditTarget: ((String) -> Unit)? = null,
) {
    val pages = remember(macros) { macros.chunked(NutrientsPerPage) }
    if (pages.isEmpty()) return

    val spacing = MaterialTheme.spacing
    val pagerState = rememberPagerState { pages.size }
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current

    // Keeps every page the same height so the carousel does not jump when the
    // last page has fewer tiles or a tile has longer text.
    var tallestPagePx by remember { mutableIntStateOf(0) }
    val minPageHeight = with(density) { tallestPagePx.toDp() }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(spacing.sm),
    ) {

        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxWidth(),
            pageSpacing = spacing.md,
            verticalAlignment = Alignment.Top,
            beyondViewportPageCount = (pages.size - 1).coerceAtLeast(0),
        ) { pageIndex ->

            val distance = abs(
                (pagerState.currentPage - pageIndex) + pagerState.currentPageOffsetFraction
            ).coerceIn(0f, 1f)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = minPageHeight)
                    .onSizeChanged { if (it.height > tallestPagePx) tallestPagePx = it.height }
                    .graphicsLayer {
                        val scale = 1f - 0.08f * distance
                        scaleX = scale
                        scaleY = scale
                        alpha = 1f - 0.5f * distance
                    },
                verticalArrangement = Arrangement.spacedBy(spacing.sm),
            ) {
                pages[pageIndex].chunked(2).forEach { rowItems ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                    ) {
                        rowItems.forEach { nutrient ->
                            val editable = onEditTarget != null &&
                                    MacroTargetField.fromKey(nutrient.key) != null
                            MacroProgressCard(
                                macro = nutrient,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                                onEditClick = if (editable) {
                                    { onEditTarget.invoke(nutrient.key) }
                                } else null,
                            )
                        }
                        // Keeps a lone tile at half width.
                        if (rowItems.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // CHANGED: page dots now sit centered below the carousel; the "Macros" title was removed
        if (pages.size > 1) {
            Row(
                modifier = Modifier.align(Alignment.CenterHorizontally),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                repeat(pages.size) { index ->
                    val selected = pagerState.currentPage == index
                    val width by animateDpAsState(
                        targetValue = if (selected) 20.dp else 6.dp,
                        animationSpec = spring(),
                        label = "dotWidth",
                    )
                    val color by animateColorAsState(
                        targetValue = if (selected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f)
                        },
                        label = "dotColor",
                    )
                    Box(
                        modifier = Modifier
                            .width(width)
                            .height(6.dp)
                            .clip(CircleShape)
                            .background(color)
                            .clickable {
                                scope.launch { pagerState.animateScrollToPage(index) }
                            },
                    )
                }
            }
        }
    }
}
