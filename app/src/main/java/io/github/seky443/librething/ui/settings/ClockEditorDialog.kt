package io.github.seky443.librething.ui.settings

import android.content.res.Configuration
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.Typeface
import androidx.compose.ui.text.style.TextGeometricTransform
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import io.github.seky443.librething.R
import io.github.seky443.librething.data.ClockElement
import io.github.seky443.librething.data.ClockElementType
import io.github.seky443.librething.data.ClockLayout
import io.github.seky443.librething.ui.dashboard.clockWidgetText
import io.github.seky443.librething.util.GoogleFonts
import io.github.seky443.librething.util.UserInteraction
import io.github.seky443.librething.util.reportsUserInteraction
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

/** Offered as one-tap choices; any other Google Fonts family can be typed in. */
private val SuggestedFonts = listOf(
    "Roboto", "Orbitron", "Bebas Neue", "Oswald", "Share Tech Mono", "Major Mono Display", "Dancing Script", "Press Start 2P",
)

/**
 * The fake sleep clock's customization page: a miniature of the screen with a grid, on which each
 * part of the clock is dragged to its place, plus its size, which parts show, and the font.
 * Every change is handed to [onChange] as it's made.
 */
@Composable
internal fun ClockEditorDialog(initial: ClockLayout, onChange: (ClockLayout) -> Unit, onDismiss: () -> Unit) {
    val screen = LocalConfiguration.current
    val deviceLandscape = screen.orientation == Configuration.ORIENTATION_LANDSCAPE
    var layout by remember { mutableStateOf(initial) }
    var selected by remember { mutableStateOf(ClockElementType.HOUR) }
    // Which of the two arrangements is being edited; starts with how the phone is held.
    var landscape by remember { mutableStateOf(deviceLandscape) }
    fun apply(changed: ClockLayout) {
        layout = changed
        onChange(changed)
    }

    val header: @Composable () -> Unit = {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.clock_editor_title), style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
            TextButton(onClick = { apply(layout.reset(landscape)) }) { Text(stringResource(R.string.clock_editor_reset)) }
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.clock_editor_done)) }
        }
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            listOf(false to R.string.clock_editor_portrait, true to R.string.clock_editor_landscape)
                .forEachIndexed { index, (value, label) ->
                    SegmentedButton(
                        selected = landscape == value,
                        onClick = { landscape = value },
                        shape = SegmentedButtonDefaults.itemShape(index, 2),
                    ) { Text(stringResource(label)) }
                }
        }
    }
    val preview: @Composable (Modifier) -> Unit = { modifier ->
        Box(modifier, contentAlignment = Alignment.Center) {
            ClockPreview(layout, landscape, selected, onSelect = { selected = it }, onMove = { apply(layout.with(it, landscape)) })
        }
    }
    val controls: @Composable () -> Unit = {
        // A chip shows or hides its part; the part tapped last is the one the slider sizes.
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ClockElementType.entries.forEach { type ->
                val element = layout.element(type, landscape)
                FilterChip(
                    selected = element.visible,
                    onClick = {
                        selected = type
                        apply(layout.with(element.copy(visible = !element.visible), landscape))
                    },
                    label = { Text(stringResource(type.labelRes)) },
                )
            }
        }
        if (selected == ClockElementType.TEXT) {
            OutlinedTextField(
                value = layout.text,
                onValueChange = {
                    apply(layout.copy(text = it.take(ClockLayout.MAX_TEXT_LENGTH)))
                    UserInteraction.happened()
                },
                label = { Text(stringResource(R.string.clock_element_text)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        Text(
            stringResource(R.string.clock_editor_hint),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        FontPicker(layout.fontFamily, onPicked = { apply(layout.copy(fontFamily = it)) })
    }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(Modifier.fillMaxSize().reportsUserInteraction()) {
            val page = Modifier.fillMaxSize().safeDrawingPadding().padding(16.dp)
            if (deviceLandscape) {
                // Too short to stack: the preview beside the scrolling controls.
                Row(page, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    preview(Modifier.weight(1f).fillMaxHeight())
                    Column(Modifier.width(320.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        header()
                        controls()
                    }
                }
            } else {
                Column(page, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    header()
                    preview(Modifier.fillMaxWidth().weight(1f))
                    controls()
                }
            }
        }
    }
}

@Composable
private fun ClockPreview(
    layout: ClockLayout,
    landscape: Boolean,
    selected: ClockElementType,
    onSelect: (ClockElementType) -> Unit,
    onMove: (ClockElement) -> Unit,
) {
    val context = LocalContext.current
    val screen = LocalConfiguration.current
    val face = remember(layout.fontFamily) { layout.fontFamily?.let { GoogleFonts.typeface(context, it) } }
    val fontFamily = remember(face) { face?.let { FontFamily(Typeface(it)) } }

    // The screen as it would be in the orientation being edited.
    val short = minOf(screen.screenWidthDp, screen.screenHeightDp)
    val long = maxOf(screen.screenWidthDp, screen.screenHeightDp)
    val screenWidth = if (landscape) long else short
    val screenHeight = if (landscape) short else long
    val columns = ClockLayout.columns(landscape)
    val rows = ClockLayout.rows(landscape)

    BoxWithConstraints(
        Modifier
            .aspectRatio(screenWidth.toFloat() / screenHeight)
            .background(Color.Black, RoundedCornerShape(16.dp))
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp)),
    ) {
        val width = constraints.maxWidth
        val height = constraints.maxHeight
        // Text shrinks with the screen it stands for.
        val scale = maxWidth.value / screenWidth

        Canvas(Modifier.fillMaxSize()) {
            // The middle lines stand out, for centring things.
            fun line(step: Int, steps: Int) = Color.White.copy(alpha = if (step * 2 == steps) 0.45f else 0.16f)
            for (column in 1 until columns) {
                val x = size.width * column / columns
                drawLine(line(column, columns), Offset(x, 0f), Offset(x, size.height))
            }
            for (row in 1 until rows) {
                val y = size.height * row / rows
                drawLine(line(row, rows), Offset(0f, y), Offset(size.width, y))
            }
        }

        // Measured sizes, for placing the elements and the stretch handle.
        val sizes = remember(landscape) { mutableStateMapOf<ClockElementType, IntSize>() }

        layout.elements(landscape).filter { it.visible }.forEach { element -> key(landscape, element.type) {
            val latest by rememberUpdatedState(element)
            val textSize = sizes[element.type] ?: IntSize.Zero
            val pattern = element.type.pattern24Hour
            val shown = if (pattern != null) {
                remember(element.type) { SimpleDateFormat(pattern, Locale.getDefault()).format(Date()) }
            } else {
                clockWidgetText(context, element.type, layout)
            }
            // A part with nothing to say right now still needs something to drag.
            val sample = shown.ifEmpty { stringResource(element.type.labelRes) }
            Text(
                sample,
                color = Color(0xFF969696),
                // Stretched the same way as on the real screen.
                style = TextStyle(textGeometricTransform = TextGeometricTransform(scaleX = element.stretchX / element.stretchY)),
                fontSize = (element.sizeSp * element.stretchY * scale).sp,
                fontFamily = fontFamily,
                fontWeight = if (fontFamily == null) FontWeight.Thin else null,
                softWrap = false,
                modifier = Modifier
                    // Same placement rule as on the real screen: centred on the point, kept inside.
                    .offset {
                        IntOffset(
                            (width * element.column / columns - textSize.width / 2)
                                .coerceIn(0, maxOf(0, width - textSize.width)),
                            (height * element.row / rows - textSize.height / 2)
                                .coerceIn(0, maxOf(0, height - textSize.height)),
                        )
                    }
                    .wrapContentSize(unbounded = true)
                    .onSizeChanged { sizes[element.type] = it }
                    .border(1.dp, if (selected == element.type) MaterialTheme.colorScheme.primary else Color.Transparent)
                    .pointerInput(element.type) { detectTapGestures { onSelect(element.type) } }
                    .pointerInput(element.type, width, height) {
                        // Follows the finger in pixels and snaps the element to the nearest point.
                        var finger = Offset.Zero
                        detectDragGestures(
                            onDragStart = {
                                onSelect(element.type)
                                finger = Offset(
                                    width * latest.column.toFloat() / columns,
                                    height * latest.row.toFloat() / rows,
                                )
                            },
                        ) { change, drag ->
                            change.consume()
                            finger = Offset((finger.x + drag.x).coerceIn(0f, width.toFloat()), (finger.y + drag.y).coerceIn(0f, height.toFloat()))
                            val column = (finger.x / width * columns).roundToInt()
                            val row = (finger.y / height * rows).roundToInt()
                            if (column != latest.column || row != latest.row) onMove(latest.copy(column = column, row = row))
                        }
                    },
            )
        } }

        // After all the elements, so none of them can lie over it and take the touch.
        val target = layout.element(selected, landscape)
        val targetSize = sizes[selected]
        if (target.visible && targetSize != null) {
            key(landscape, selected) {
                StretchHandle(
                    // On the element's bottom right corner, wherever the clamping put that.
                    corner = {
                        IntOffset(
                            (width * target.column / columns - targetSize.width / 2)
                                .coerceIn(0, maxOf(0, width - targetSize.width)) + targetSize.width,
                            (height * target.row / rows - targetSize.height / 2)
                                .coerceIn(0, maxOf(0, height - targetSize.height)) + targetSize.height,
                        )
                    },
                    element = target,
                    elementSize = targetSize,
                    screen = IntSize(width, height),
                    grid = IntSize(columns, rows),
                    onStretch = onMove,
                )
            }
        }
    }
}

/** A dot to drag for pulling the selected element's characters wider or taller, each on its own.
 * The element stays centred on its point, so it grows both ways and no bigger than the screen. */
@Composable
private fun StretchHandle(
    corner: () -> IntOffset,
    element: ClockElement,
    elementSize: IntSize,
    screen: IntSize,
    grid: IntSize,
    onStretch: (ClockElement) -> Unit,
) {
    val latestElement by rememberUpdatedState(element)
    val latestSize by rememberUpdatedState(elementSize)
    val touch = 48.dp
    Box(
        Modifier
            .offset {
                val half = touch.roundToPx() / 2
                val at = corner()
                // Kept within reach even when the element fills the preview.
                IntOffset((at.x - half).coerceAtMost(screen.width - half), (at.y - half).coerceAtMost(screen.height - half))
            }
            .size(touch)
            .pointerInput(element.type, screen) {
                var start = latestElement
                var startSize = latestSize
                var dragged = Offset.Zero
                detectDragGestures(
                    onDragStart = {
                        start = latestElement
                        startSize = latestSize
                        dragged = Offset.Zero
                    },
                ) { change, drag ->
                    change.consume()
                    if (startSize.width == 0 || startSize.height == 0) return@detectDragGestures
                    dragged += drag
                    // Both edges move, so the size changes by twice what the finger does.
                    // The corner sticks to grid points: with the centre on one too, that is two
                    // cells of size per step, and every edge lands on a grid line.
                    fun snapped(size: Float, full: Int, steps: Int): Float {
                        val twoCells = 2f * full / steps
                        return (size / twoCells).roundToInt().coerceIn(1, steps / 2) * twoCells
                    }
                    val wide = snapped(startSize.width + 2 * dragged.x, screen.width, grid.width)
                    val tall = snapped(startSize.height + 2 * dragged.y, screen.height, grid.height)
                    onStretch(
                        start.copy(
                            column = latestElement.column,
                            row = latestElement.row,
                            stretchX = start.stretchX * wide / startSize.width,
                            stretchY = start.stretchY * tall / startSize.height,
                        ),
                    )
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.size(20.dp).background(MaterialTheme.colorScheme.primary, CircleShape))
    }
}

@Composable
private fun FontPicker(current: String?, onPicked: (String?) -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var typed by remember { mutableStateOf("") }
    var status by remember { mutableStateOf<Int?>(null) }
    var loading by remember { mutableStateOf(false) }

    fun fetch(family: String) {
        if (loading) return
        loading = true
        status = R.string.clock_font_downloading
        scope.launch {
            val result = withContext(Dispatchers.IO) { GoogleFonts.download(context.applicationContext, family) }
            loading = false
            status = when (result) {
                GoogleFonts.Result.OK -> null
                GoogleFonts.Result.NOT_FOUND -> R.string.clock_font_not_found
                GoogleFonts.Result.FAILED -> R.string.clock_font_failed
            }
            if (result == GoogleFonts.Result.OK) onPicked(family)
        }
    }

    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(
            selected = current == null,
            onClick = { onPicked(null) },
            label = { Text(stringResource(R.string.clock_font_system)) },
        )
        // A typed-in family gets a chip too, so the choice in effect is always visible.
        (SuggestedFonts + listOfNotNull(current)).distinct().forEach { family ->
            FilterChip(selected = current == family, onClick = { fetch(family) }, label = { Text(family) })
        }
    }
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = typed,
            onValueChange = {
                typed = it.take(64)
                UserInteraction.happened()
            },
            label = { Text(stringResource(R.string.clock_font_name_label)) },
            singleLine = true,
            modifier = Modifier.weight(1f),
        )
        TextButton(
            enabled = !loading && GoogleFonts.isValidName(typed.trim()),
            onClick = { fetch(typed.trim()) },
        ) { Text(stringResource(R.string.clock_font_use)) }
    }
    Text(
        stringResource(status ?: R.string.clock_font_note),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}
