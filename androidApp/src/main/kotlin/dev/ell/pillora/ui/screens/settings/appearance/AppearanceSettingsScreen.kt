package dev.ell.pillora.ui.screens.settings.appearance

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.ell.pillora.ui.components.AppCard
import dev.ell.pillora.ui.screens.settings.components.SettingsClickableRow
import dev.ell.pillora.ui.theme.PilloraTheme

@Composable
fun AppearanceSettingsSection(
    themeLabel: String,
    onThemeClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AppCard(modifier = modifier) {
        Column(modifier = Modifier.padding(2.dp)) {
            SettingsClickableRow(
                title = "Theme Mode",
                value = themeLabel,
                onClick = onThemeClick,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AppearanceSettingsSectionPreview() {
    PilloraTheme {
        AppearanceSettingsSection(
            themeLabel = "System Default",
            onThemeClick = {},
        )
    }
}
