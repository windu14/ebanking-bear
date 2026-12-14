// File: app/src/main/java/com/ebanking/bear/ui/components/BearCurrencyIcon.kt
@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.ebanking.bear.ui.components

import android.content.res.Configuration
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.ebanking.bear.ui.theme.BearNumericStyles
import com.ebanking.bear.ui.theme.BearTheme
import com.ebanking.bear.ui.theme.EBankingBearTheme
import com.ebanking.bear.util.CurrencyFormatter
import com.example.R
import kotlin.math.abs

@Composable
fun BearCurrencyIcon(
    modifier: Modifier = Modifier,
    size: Dp = 20.dp,
    contentDescription: String? = "Mata uang Bear"
) {
    Image(
        painter = painterResource(id = R.drawable.ic_bear_currency),
        contentDescription = contentDescription,
        contentScale = ContentScale.Fit,
        modifier = modifier.size(size)
    )
}

@Composable
fun BearAmountText(
    amount: Double,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.titleMedium,
    color: Color = MaterialTheme.colorScheme.onSurface,
    fontWeight: FontWeight? = null,
    iconSize: Dp = 20.dp,
    iconSpacing: Dp = 4.dp,
    signed: Boolean = false,
    isIncoming: Boolean = true,
    wholeNumberOnly: Boolean = false,
    hidden: Boolean = false,
    maxLines: Int = 1,
    overflow: TextOverflow = TextOverflow.Ellipsis
) {
    val tabularStyle = style.copy(
        fontWeight = fontWeight ?: style.fontWeight,
        fontFeatureSettings = "tnum"
    )
    val formattedDigits = when {
        hidden -> "••••••"
        wholeNumberOnly -> CurrencyFormatter.formatBearWhole(abs(amount))
        else -> CurrencyFormatter.formatBear(abs(amount)).removePrefix("B ")
    }

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(iconSpacing)
    ) {
        if (signed && !hidden) {
            Text(
                text = if (isIncoming) "+" else "-",
                style = tabularStyle,
                color = color,
                maxLines = 1,
                softWrap = false
            )
        }
        BearCurrencyIcon(
            size = iconSize,
            contentDescription = null
        )
        Text(
            text = formattedDigits,
            style = tabularStyle,
            color = color,
            maxLines = maxLines,
            softWrap = maxLines > 1,
            overflow = overflow
        )
    }
}

@Preview(name = "Bear Currency Light", showBackground = true)
@Composable
private fun BearCurrencyLightPreview() {
    EBankingBearTheme(darkTheme = false) {
        Surface(color = MaterialTheme.colorScheme.background) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                BearAmountText(
                    amount = 150.0,
                    style = BearNumericStyles.balancePrimary,
                    color = MaterialTheme.colorScheme.primary,
                    iconSize = 32.dp
                )
                BearAmountText(
                    amount = 50.0,
                    signed = true,
                    isIncoming = true,
                    style = BearNumericStyles.transactionAmount,
                    color = BearTheme.extendedColors.incomingAmount,
                    iconSize = 18.dp
                )
                BearAmountText(
                    amount = 45.0,
                    signed = true,
                    isIncoming = false,
                    style = BearNumericStyles.transactionAmount,
                    color = BearTheme.extendedColors.outgoingAmount,
                    iconSize = 18.dp
                )
                BearAmountText(
                    amount = 150.0,
                    hidden = true,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    iconSize = 24.dp
                )
            }
        }
    }
}

@Preview(name = "Bear Currency Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun BearCurrencyDarkPreview() {
    EBankingBearTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.background) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                BearAmountText(
                    amount = 150.0,
                    style = BearNumericStyles.balancePrimary,
                    color = BearTheme.extendedColors.debitCardTextPrimary,
                    iconSize = 32.dp
                )
                BearAmountText(
                    amount = 4000.0,
                    wholeNumberOnly = true,
                    style = MaterialTheme.typography.titleMedium,
                    color = BearTheme.extendedColors.debitCardGold,
                    iconSize = 20.dp
                )
            }
        }
    }
}
