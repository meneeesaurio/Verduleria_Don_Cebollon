package org.utl.verduleria_don_cebollon.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import org.utl.verduleria_don_cebollon.ui.components.DonCebollinTheme

@Composable
fun Verduleria_Don_CebollonTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    DonCebollinTheme(darkTheme = darkTheme, content = content)
}
