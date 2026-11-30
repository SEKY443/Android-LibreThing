package io.github.seky443.librething.ui.dashboard

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import io.github.seky443.librething.util.reportsUserInteraction

// Building blocks shared by the dashboard's bottom sheets (search, playlists, play queue).

/** How much of the screen a list sheet takes -- fixed, so it doesn't resize as lists load. */
private const val LIST_SHEET_HEIGHT_FRACTION = 0.9f

private val CoverSize = 52.dp
private val CoverShape = RoundedCornerShape(8.dp)

/** A bottom sheet. In the screensaver, which can't open the window a [ModalBottomSheet] lives
 * in, it's drawn inside the screen instead, so it has to be composed last there. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AppSheet(
    onDismiss: () -> Unit,
    skipPartiallyExpanded: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    if (LocalScreensaverHost.current == null) {
        ModalBottomSheet(
            onDismissRequest = onDismiss,
            modifier = Modifier.reportsUserInteraction(),
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = skipPartiallyExpanded),
            content = content,
        )
    } else {
        Box(Modifier.fillMaxSize()) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(BottomSheetDefaults.ScrimColor)
                    .clickable(interactionSource = null, indication = null, onClick = onDismiss),
            )
            Surface(
                modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth(),
                shape = BottomSheetDefaults.ExpandedShape,
                color = BottomSheetDefaults.ContainerColor,
            ) {
                Column(Modifier.padding(top = 20.dp), content = content)
            }
        }
    }
}

/** A full-height bottom sheet for a list. */
@Composable
internal fun ListSheet(onDismiss: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    AppSheet(onDismiss) {
        Column(Modifier.fillMaxWidth().fillMaxHeight(LIST_SHEET_HEIGHT_FRACTION), content = content)
    }
}

@Composable
internal fun SheetTitle(@StringRes textRes: Int) {
    Text(
        stringResource(textRes),
        style = MaterialTheme.typography.titleLarge,
        modifier = Modifier.padding(start = 20.dp, end = 20.dp, bottom = 12.dp),
    )
}

/** One playable thing in a list: its cover, name and a second line. */
@Composable
internal fun MediaRow(
    title: String,
    subtitle: String?,
    imageUrl: String?,
    placeholder: ImageVector,
    modifier: Modifier = Modifier,
    imageShape: Shape = CoverShape,
    highlight: Boolean = false,
    onClick: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    ListItem(
        modifier = if (onClick != null) modifier.clickable(onClick = onClick) else modifier,
        leadingContent = { CoverThumbnail(imageUrl, placeholder, imageShape) },
        headlineContent = {
            Text(
                title,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                color = if (highlight) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                fontWeight = if (highlight) FontWeight.SemiBold else null,
            )
        },
        supportingContent = subtitle?.takeIf { it.isNotBlank() }?.let {
            { Text(it, maxLines = 1, overflow = TextOverflow.Ellipsis) }
        },
        trailingContent = trailing,
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
    )
}

/** The cover over its [placeholder] icon, which stays visible while loading, if there's no image,
 * or if it fails to load. */
@Composable
private fun CoverThumbnail(imageUrl: String?, placeholder: ImageVector, shape: Shape) {
    Box(
        modifier = Modifier.size(CoverSize).clip(shape).background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center,
    ) {
        Icon(placeholder, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        if (imageUrl != null) {
            AsyncImage(
                model = imageUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize(),
            )
        }
    }
}

/** Stands in for a list that has nothing to show, with the reason. */
@Composable
internal fun SheetMessage(icon: ImageVector, @StringRes textRes: Int, modifier: Modifier = Modifier.fillMaxSize()) {
    Column(
        modifier = modifier.padding(horizontal = 32.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(40.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            stringResource(textRes),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
internal fun SheetLoading() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
}
