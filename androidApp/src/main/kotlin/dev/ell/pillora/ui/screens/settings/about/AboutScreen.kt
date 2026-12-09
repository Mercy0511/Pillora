package dev.ell.pillora.ui.screens.settings.about

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.ell.pillora.ui.components.AppCard
import dev.ell.pillora.ui.screens.settings.components.SettingsClickableRow
import dev.ell.pillora.ui.screens.settings.components.SettingsInfoRow
import dev.ell.pillora.ui.theme.PilloraTheme

@Composable
fun AboutSection(
    onViewPrivacy: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AppCard(modifier = modifier) {
        Column(modifier = Modifier.padding(2.dp)) {
            SettingsInfoRow("App Version", "1.0.0 (Build 2026)")

            HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

            SettingsClickableRow(
                title = "Privacy Policy",
                value = "View Details",
                onClick = onViewPrivacy,
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

            SettingsInfoRow("Storage Engine", "Room Local SQLite")
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AboutSectionPreview() {
    PilloraTheme {
        AboutSection(onViewPrivacy = {})
    }
}
