package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
import com.example.ui.theme.VazirmatnFontFamily
import com.example.util.toPersianDigits

val IRANIAN_PLATE_LETTERS = listOf(
    "الف", "ب", "پ", "ت", "ث", "ج", "د", "ز", "س", "ش",
    "ص", "ط", "ع", "ف", "ق", "ک", "گ", "ل", "م", "ن",
    "و", "ه", "ی", "معلولین"
)

@Composable
fun CarPlateEditorBox(
    part1: String,
    letter: String,
    part2: String,
    cityCode: String,
    onPart1Change: (String) -> Unit,
    onLetterChange: (String) -> Unit,
    onPart2Change: (String) -> Unit,
    onCityCodeChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var letterExpanded by remember { mutableStateOf(false) }

    // Iranian license plates always read left-to-right physically
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .height(68.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color.White)
                .border(2.dp, Color(0xFF1E293B), RoundedCornerShape(12.dp)),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Blue IR strip
            Column(
                modifier = Modifier
                    .width(42.dp)
                    .fillMaxHeight()
                    .background(Color(0xFF1D4ED8)),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "IR",
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "ایران",
                    color = Color(0xFFDBEAFE),
                    fontSize = 9.sp,
                    fontFamily = VazirmatnFontFamily
                )
            }

            // 2-digit part 1
            PlateDigitInput(
                value = part1,
                placeholder = "۱۲",
                maxLength = 2,
                onValueChange = { onPart1Change(it.filter { c -> c.isDigit() }.take(2)) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("car_plate_part1")
            )

            // Letter selector
            Box(
                modifier = Modifier
                    .weight(1.1f)
                    .fillMaxHeight()
                    .clickable { letterExpanded = true }
                    .testTag("car_plate_letter"),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = letter.ifBlank { "حرف" },
                        color = if (letter.isBlank()) Color(0xFF94A3B8) else Color(0xFF0F172A),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = VazirmatnFontFamily
                    )
                    Icon(
                        imageVector = Icons.Default.ArrowDropDown,
                        contentDescription = "انتخاب حرف پلاک",
                        tint = Color(0xFF475569)
                    )
                }
                DropdownMenu(
                    expanded = letterExpanded,
                    onDismissRequest = { letterExpanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("خالی (پاک کردن)") },
                        onClick = {
                            onLetterChange("")
                            letterExpanded = false
                        }
                    )
                    IRANIAN_PLATE_LETTERS.forEach { item ->
                        DropdownMenuItem(
                            text = { Text(item, fontWeight = FontWeight.Bold) },
                            onClick = {
                                onLetterChange(item)
                                letterExpanded = false
                            }
                        )
                    }
                }
            }

            // 3-digit part 2
            PlateDigitInput(
                value = part2,
                placeholder = "۳۴۵",
                maxLength = 3,
                onValueChange = { onPart2Change(it.filter { c -> c.isDigit() }.take(3)) },
                modifier = Modifier
                    .weight(1.3f)
                    .testTag("car_plate_part2")
            )

            // Divider
            Box(
                modifier = Modifier
                    .width(2.dp)
                    .fillMaxHeight()
                    .background(Color(0xFF1E293B))
            )

            // City code column
            Column(
                modifier = Modifier
                    .width(68.dp)
                    .fillMaxHeight()
                    .padding(vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "ایران",
                    color = Color(0xFF1E293B),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = VazirmatnFontFamily
                )
                PlateDigitInput(
                    value = cityCode,
                    placeholder = "۱۱",
                    maxLength = 2,
                    onValueChange = { onCityCodeChange(it.filter { c -> c.isDigit() }.take(2)) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("car_plate_city")
                )
            }
        }
    }
}

@Composable
fun MotoPlateEditorBox(
    top: String,
    bottom: String,
    onTopChange: (String) -> Unit,
    onBottomChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Row(
            modifier = modifier
                .width(220.dp)
                .height(92.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color.White)
                .border(2.dp, Color(0xFF1E293B), RoundedCornerShape(12.dp)),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .width(34.dp)
                    .fillMaxHeight()
                    .background(Color(0xFF1D4ED8)),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "IR",
                    color = Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceEvenly
            ) {
                PlateDigitInput(
                    value = top,
                    placeholder = "۱۲۳",
                    maxLength = 3,
                    onValueChange = { onTopChange(it.filter { c -> c.isDigit() }.take(3)) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("moto_plate_top")
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.85f)
                        .height(1.dp)
                        .background(Color(0xFFCBD5E1))
                )
                PlateDigitInput(
                    value = bottom,
                    placeholder = "۴۵۶۷۸",
                    maxLength = 5,
                    onValueChange = { onBottomChange(it.filter { c -> c.isDigit() }.take(5)) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("moto_plate_bottom")
                )
            }
        }
    }
}

@Composable
private fun PlateDigitInput(
    value: String,
    placeholder: String,
    maxLength: Int,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.padding(horizontal = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        BasicTextField(
            value = value,
            onValueChange = { raw ->
                if (raw.length <= maxLength) onValueChange(raw)
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            textStyle = TextStyle(
                color = Color(0xFF0F172A),
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
                fontFamily = VazirmatnFontFamily
            ),
            cursorBrush = SolidColor(Color(0xFF1D4ED8)),
            decorationBox = { innerTextField ->
                Box(contentAlignment = Alignment.Center) {
                    if (value.isEmpty()) {
                        Text(
                            text = placeholder,
                            color = Color(0xFF94A3B8),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            fontFamily = VazirmatnFontFamily
                        )
                    }
                    innerTextField()
                }
            }
        )
    }
}

@Composable
fun MiniPlateBadge(
    label: String,
    isMoto: Boolean,
    modifier: Modifier = Modifier
) {
    val bg = if (isMoto) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.secondaryContainer
    val fg = if (isMoto) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onSecondaryContainer
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .border(1.dp, fg.copy(alpha = 0.28f), RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = toPersianDigits(label),
            color = fg,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold
        )
    }
}
