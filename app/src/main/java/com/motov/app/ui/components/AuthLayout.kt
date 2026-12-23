package com.motov.app.ui.components


import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.motov.app.R
import com.motov.app.ui.theme.Hitam
import com.motov.app.ui.theme.Putih

@Composable
fun AuthLayout(content: @Composable ColumnScope.() -> Unit) {
    // Ikon status bar putih selama header hitam tampil
    val window = LocalActivity.current?.window
    DisposableEffect(window) {
        val bar = window?.let { WindowCompat.getInsetsController(it, it.decorView) }
        bar?.isAppearanceLightStatusBars = false
        onDispose { bar?.isAppearanceLightStatusBars = true }
    }

    BoxWithConstraints(Modifier.fillMaxSize().background(Hitam).imePadding()) {
        val tinggiHeader = 260.dp
        val tinggiKartu = maxHeight - tinggiHeader

        Column(Modifier.verticalScroll(rememberScrollState())) {
            Box(
                Modifier.fillMaxWidth().height(tinggiHeader).statusBarsPadding(),
                contentAlignment = Alignment.Center
            ) {
                Box(Modifier.size(160.dp).background(Putih, CircleShape), Alignment.Center) {
                    Image(painterResource(R.drawable.ic_motor), contentDescription = "MOTOV")
                }
            }
            Surface(
                modifier = Modifier.fillMaxWidth().heightIn(min = tinggiKartu),
                shape = RoundedCornerShape(topStart = 36.dp, topEnd = 36.dp),
                color = MaterialTheme.colorScheme.surface
            ) {
                Column(
                    Modifier.navigationBarsPadding().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    content = content
                )
            }
        }
    }
}