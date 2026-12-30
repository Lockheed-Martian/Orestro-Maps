package app.vela.ui.map

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.*
import app.vela.ui.place.MapCardShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionOnScreen
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import app.vela.R
import app.vela.ui.theme.atlasPanelShadow
import kotlin.math.roundToInt

/** Library and history keep the visible map as context in the same part of the window as search. */
@Composable
internal fun AtlasLibraryPanel(onDismiss: () -> Unit, content: @Composable () -> Unit) {
    val close = rememberUpdatedState(onDismiss)
    val host = LocalView.current.rootView
    val hostBottomInset = WindowInsets.safeDrawing.getBottom(LocalDensity.current)
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        // A full-height dialog can start below a cutout and report no navigation inset.
        val hostOrigin = remember { IntArray(2) }
        val overhang = remember { mutableIntStateOf(0) }
        val hostInsets = WindowInsets(bottom = (overhang.intValue + hostBottomInset).coerceAtLeast(0))
        BoxWithConstraints(Modifier.fillMaxSize()
            .onGloballyPositioned { layout ->
                val origin = layout.positionOnScreen()
                if (origin.isSpecified && host.isAttachedToWindow) {
                    host.getLocationOnScreen(hostOrigin)
                    overhang.intValue = origin.y.roundToInt() + layout.size.height - (hostOrigin[1] + host.height)
                }
            }
            .windowInsetsPadding(WindowInsets.safeDrawing.union(hostInsets))) {
            val wide = usesMapSidebar(androidx.compose.ui.platform.LocalConfiguration.current)
            Box(Modifier.matchParentSize().pointerInput(Unit) { detectTapGestures { close.value() } })
            val inset = if (wide) 14.dp else 8.dp
            val shape = MapCardShape
            Surface(
                modifier = Modifier.align(if (wide) Alignment.BottomStart else Alignment.BottomCenter)
                    .width(if (wide) sidePanelWidth() else maxWidth).padding(inset)
                    .heightIn(max = (maxHeight - inset * 2).coerceAtLeast(1.dp))
                    .atlasPanelShadow(shape),
                shape = shape, color = MaterialTheme.colorScheme.background,
            ) {
                Column {
                    AtlasSheetHandle(Modifier.fillMaxWidth().height(36.dp).pointerInput(Unit) {
                        var distance = 0f
                        detectVerticalDragGestures(
                            onDragStart = { distance = 0f },
                            onDragEnd = { if (distance > 24.dp.toPx()) close.value() }
                        ) { _, dy -> distance += dy }
                    }, label = stringResource(R.string.place_close), onClick = onDismiss)
                    content()
                }
            }
        }
    }
}
