package com.amirzregat.countrypicker

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

/**
 * Colours for [CountryPicker]. Build one via [CountryPickerDefaults.colors], which derives
 * everything from the host's [MaterialTheme] so the picker blends in without configuration.
 */
data class CountryPickerColors(
    val background: Color,
    val text: Color,
    val fieldFill: Color,
    val fieldStroke: Color,
    val placeholder: Color,
    val cursor: Color,
    val action: Color,
    val onAction: Color,
    val actionDisabled: Color,
    val onActionDisabled: Color,
)

object CountryPickerDefaults {

    @Composable
    fun colors(
        background: Color = MaterialTheme.colorScheme.background,
        text: Color = MaterialTheme.colorScheme.onBackground,
        fieldFill: Color = MaterialTheme.colorScheme.surfaceVariant,
        fieldStroke: Color = MaterialTheme.colorScheme.outline,
        placeholder: Color = MaterialTheme.colorScheme.onSurfaceVariant,
        cursor: Color = MaterialTheme.colorScheme.primary,
        action: Color = MaterialTheme.colorScheme.primary,
        onAction: Color = MaterialTheme.colorScheme.onPrimary,
        actionDisabled: Color = MaterialTheme.colorScheme.surfaceVariant,
        onActionDisabled: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    ) = CountryPickerColors(
        background = background,
        text = text,
        fieldFill = fieldFill,
        fieldStroke = fieldStroke,
        placeholder = placeholder,
        cursor = cursor,
        action = action,
        onAction = onAction,
        actionDisabled = actionDisabled,
        onActionDisabled = onActionDisabled,
    )
}

/**
 * A searchable dialling-country picker: search box, flag + name list with single selection,
 * and a confirm button that is disabled until something is selected.
 *
 * Layout-agnostic: place it inside a `ModalBottomSheet`, a dialog, or a plain screen. The
 * content is a fixed-header column whose list scrolls within [listMaxHeight].
 *
 * @param onDone called with the confirmed selection. Confirming is impossible while nothing
 *   is selected, so the value is never ambiguous.
 * @param countries the catalogue to offer; defaults to the full built-in list.
 * @param showArabicNames when true the list shows [Country.nameAr]; defaults to following the
 *   device locale.
 */
@Composable
fun CountryPicker(
    onDone: (Country) -> Unit,
    modifier: Modifier = Modifier,
    countries: List<Country> = CountryCatalogue.all,
    title: String = stringResource(R.string.ccp_select_country),
    searchPlaceholder: String = stringResource(R.string.ccp_search_for_country),
    doneLabel: String = stringResource(R.string.ccp_done),
    showArabicNames: Boolean = Locale.getDefault().language == "ar",
    showGrabHandle: Boolean = true,
    listMaxHeight: androidx.compose.ui.unit.Dp = 420.dp,
    colors: CountryPickerColors = CountryPickerDefaults.colors(),
) {
    var query by rememberSaveable { mutableStateOf("") }
    var selectedIso by rememberSaveable { mutableStateOf<String?>(null) }

    val results = remember(query, countries) { CountryCatalogue.search(query, countries) }
    val selected = remember(selectedIso, countries) {
        countries.firstOrNull { it.isoCode == selectedIso }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.background)
            .padding(horizontal = SIDE_PADDING),
    ) {
        if (showGrabHandle) {
            Spacer(Modifier.height(SPACING_SM))
            GrabHandle(colors.fieldStroke)
        }
        Spacer(Modifier.height(SPACING_MD))

        Text(
            text = title,
            style = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Bold),
            color = colors.text,
        )

        Spacer(Modifier.height(SPACING_MD))
        SearchField(query, searchPlaceholder, colors) { query = it }
        Spacer(Modifier.height(SPACING_MD))

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = listMaxHeight),
        ) {
            items(results, key = { it.isoCode }) { country ->
                CountryRow(
                    country = country,
                    label = if (showArabicNames) country.nameAr else country.name,
                    selected = country.isoCode == selectedIso,
                    textColor = colors.text,
                    onClick = { selectedIso = country.isoCode },
                )
            }
        }

        Spacer(Modifier.height(SPACING_MD))
        ActionButton(
            label = doneLabel,
            enabled = selected != null,
            colors = colors,
            onClick = { selected?.let(onDone) },
        )
        Spacer(Modifier.height(SPACING_LG))
    }
}

@Composable
private fun GrabHandle(color: Color) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Box(
            modifier = Modifier
                .size(width = 40.dp, height = 4.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(color),
        )
    }
}

@Composable
private fun SearchField(
    query: String,
    placeholder: String,
    colors: CountryPickerColors,
    onQueryChange: (String) -> Unit,
) {
    val shape = RoundedCornerShape(FIELD_RADIUS)
    val textStyle = TextStyle(fontSize = 16.sp, color = colors.text)

    Box(
        contentAlignment = Alignment.CenterStart,
        modifier = Modifier
            .fillMaxWidth()
            .height(SEARCH_HEIGHT)
            .clip(shape)
            .background(colors.fieldFill)
            .border(1.dp, colors.fieldStroke, shape)
            .padding(horizontal = SIDE_PADDING),
    ) {
        BasicTextField(
            value = query,
            onValueChange = onQueryChange,
            singleLine = true,
            textStyle = textStyle,
            cursorBrush = SolidColor(colors.cursor),
            modifier = Modifier.fillMaxWidth(),
            decorationBox = { field ->
                if (query.isEmpty()) {
                    Text(text = placeholder, style = textStyle, color = colors.placeholder)
                }
                field()
            },
        )
    }
}

@Composable
private fun CountryRow(
    country: Country,
    label: String,
    selected: Boolean,
    textColor: Color,
    onClick: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = ROW_PADDING),
    ) {
        Image(
            painter = painterResource(country.flagResId),
            contentDescription = null,
            modifier = Modifier.size(FLAG_SIZE),
        )
        Spacer(Modifier.width(SPACING_MD))
        Text(
            text = label,
            style = TextStyle(fontSize = 16.sp),
            color = textColor,
            modifier = Modifier.weight(1f),
        )
        RadioButton(selected = selected, onClick = onClick)
    }
}

@Composable
private fun ActionButton(
    label: String,
    enabled: Boolean,
    colors: CountryPickerColors,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(FIELD_RADIUS)
    Row(
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .height(BUTTON_HEIGHT)
            .clip(shape)
            .background(if (enabled) colors.action else colors.actionDisabled)
            .clickable(enabled = enabled, onClick = onClick),
    ) {
        Text(
            text = label,
            style = TextStyle(fontSize = 17.sp, fontWeight = FontWeight.SemiBold),
            color = if (enabled) colors.onAction else colors.onActionDisabled,
        )
    }
}

private val SIDE_PADDING = 20.dp
private val SPACING_SM = 8.dp
private val SPACING_MD = 16.dp
private val SPACING_LG = 24.dp
private val ROW_PADDING = 12.dp
private val FIELD_RADIUS = 14.dp
private val SEARCH_HEIGHT = 52.dp
private val BUTTON_HEIGHT = 50.dp
private val FLAG_SIZE = 32.dp
