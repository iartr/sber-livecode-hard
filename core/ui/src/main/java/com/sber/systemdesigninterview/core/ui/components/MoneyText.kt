package com.sber.systemdesigninterview.core.ui.components

import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import com.sber.systemdesigninterview.core.common.Money

@Composable
fun MoneyText(
    money: Money,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.titleLarge,
    color: Color = LocalContentColor.current,
    currencySymbol: String = "₽",
) {
    Text(
        text = money.format(currencySymbol),
        style = style,
        color = color,
        modifier = modifier,
    )
}
