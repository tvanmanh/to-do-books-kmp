package com.books.composeapp

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.books.di.ensureKoinStarted
import com.books.navigation.BooksNavGraph
import com.books.shared.rsc.color.BooksColors
import com.books.shared.bridge.sync.SyncRuntime
import com.books.shared.widgets.theme.AppTheme
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
@Preview
fun BooksApp() {
    ensureKoinStarted()

    LaunchedEffect(Unit) {
        SyncRuntime.ensureAutomaticSync()
    }

    AppTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(BooksColors.Paper)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(16.dp),
        ) {
            BooksNavGraph()
        }
    }
}
