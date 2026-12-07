package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalAppStrings
import com.example.util.toEnglishDigits

/**
 * Splits a stored Jalali date like "1375/04/18" or partial input into (year, month, day) parts.
 * Uses "|" or "/" safely and keeps partial inputs intact while editing.
 */
fun parseBirthDateParts(raw: String): Triple<String, String, String> {
    val clean = toEnglishDigits(raw).trim()
    if (clean.isEmpty()) return Triple("", "", "")
    val parts = clean.split("/")
    return when (parts.size) {
        3 -> Triple(parts[0].take(4), parts[1].take(2), parts[2].take(2))
        2 -> Triple(parts[0].take(4), parts[1].take(2), "")
        else -> Triple(clean.take(4), "", "")
    }
}

fun formatBirthDateParts(year: String, month: String, day: String): String {
    val y = toEnglishDigits(year).filter { it.isDigit() }.take(4)
    val m = toEnglishDigits(month).filter { it.isDigit() }.take(2)
    val d = toEnglishDigits(day).filter { it.isDigit() }.take(2)
    if (y.isEmpty() && m.isEmpty() && d.isEmpty()) return ""
    return "$y/$m/$d"
}

@Composable
fun BirthDateBoxesInput(
    year: String,
    month: String,
    day: String,
    onDatePartsChange: (year: String, month: String, day: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val dayFocus = remember { FocusRequester() }
    val monthFocus = remember { FocusRequester() }
    val yearFocus = remember { FocusRequester() }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = strings.birthDate,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.SemiBold
        )

        // Display Day | Month | Year in consistent intuitive visual boxes (LTR order DD / MM / YYYY or Persian Day / Month / Year)
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DateSegmentBox(
                    value = day,
                    label = strings.dayLabel,
                    placeholder = "18",
                    maxLength = 2,
                    focusRequester = dayFocus,
                    onValueChange = { nextDay ->
                        val digits = toEnglishDigits(nextDay).filter { it.isDigit() }.take(2)
                        onDatePartsChange(year, month, digits)
                        if (digits.length == 2) {
                            runCatching { monthFocus.requestFocus() }
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("birth_day_box")
                )

                Text(
                    text = "/",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                DateSegmentBox(
                    value = month,
                    label = strings.monthLabel,
                    placeholder = "04",
                    maxLength = 2,
                    focusRequester = monthFocus,
                    onValueChange = { nextMonth ->
                        val digits = toEnglishDigits(nextMonth).filter { it.isDigit() }.take(2)
                        onDatePartsChange(year, digits, day)
                        if (digits.length == 2) {
                            runCatching { yearFocus.requestFocus() }
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("birth_month_box")
                )

                Text(
                    text = "/",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                DateSegmentBox(
                    value = year,
                    label = strings.yearLabel,
                    placeholder = "1375",
                    maxLength = 4,
                    focusRequester = yearFocus,
                    onValueChange = { nextYear ->
                        val digits = toEnglishDigits(nextYear).filter { it.isDigit() }.take(4)
                        onDatePartsChange(digits, month, day)
                    },
                    modifier = Modifier
                        .weight(1.45f)
                        .testTag("birth_year_box")
                )
            }
        }
    }
}

@Composable
private fun DateSegmentBox(
    value: String,
    label: String,
    placeholder: String,
    maxLength: Int,
    focusRequester: FocusRequester,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = modifier
            .height(64.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(colors.surfaceVariant.copy(alpha = 0.45f))
            .border(1.2.dp, colors.outlineVariant, RoundedCornerShape(14.dp))
            .padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = colors.onSurfaceVariant,
            fontSize = 10.sp
        )
        Spacer(modifier = Modifier.height(2.dp))
        BasicTextField(
            value = value,
            onValueChange = { raw ->
                if (raw.length <= maxLength) onValueChange(raw)
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            textStyle = TextStyle(
                color = colors.onSurface,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                fontFamily = MaterialTheme.typography.titleMedium.fontFamily
            ),
            cursorBrush = SolidColor(colors.primary),
            modifier = Modifier
                .fillMaxWidth()
                .focusRequester(focusRequester),
            decorationBox = { innerTextField ->
                Box(contentAlignment = Alignment.Center) {
                    if (value.isEmpty()) {
                        Text(
                            text = placeholder,
                            color = colors.onSurfaceVariant.copy(alpha = 0.45f),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Center
                        )
                    }
                    innerTextField()
                }
            }
        )
    }
}
