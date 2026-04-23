package com.books.shared.widgets.state

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.books.shared.utils.Resource

/**
 * Renders a [Resource] with small state-specific composable lambdas.
 *
 * This mirrors the screen style used in NutritionSport so screens can describe
 * state rendering declaratively instead of owning a large inline `when` block.
 */
@Composable
fun <T> Resource<T>.DisplayView(
    modifier: Modifier = Modifier,
    onIdle: (@Composable () -> Unit)? = null,
    onLoading: (@Composable () -> Unit)? = null,
    onError: (@Composable (String) -> Unit)? = null,
    onSuccess: @Composable (T) -> Unit,
    transitionSpec: ContentTransform? = scaleIn(tween(durationMillis = 220)) +
        fadeIn(tween(durationMillis = 220)) togetherWith
        scaleOut(tween(durationMillis = 160)) + fadeOut(tween(durationMillis = 160)),
    backgroundColor: Color? = null,
) {
    AnimatedContent(
        modifier = modifier.background(backgroundColor ?: Color.Unspecified),
        targetState = this,
        transitionSpec = {
            transitionSpec ?: (EnterTransition.None togetherWith ExitTransition.None)
        },
        label = "Resource Display View",
    ) { state ->
        when (state) {
            Resource.Idle -> onIdle?.invoke()
            Resource.Loading -> onLoading?.invoke()
            is Resource.Error -> onError?.invoke(state.message)
            is Resource.Success -> onSuccess(state.data)
        }
    }
}

/**
 * Lazy-list variant of [DisplayView] that preserves item virtualization for large result lists.
 */
fun <T> Resource<T>.DisplayView(
    lazyListScope: LazyListScope,
    onIdle: (@Composable () -> Unit)? = null,
    onLoading: (@Composable () -> Unit)? = null,
    onError: (@Composable (String) -> Unit)? = null,
    onSuccess: LazyListScope.(T) -> Unit,
) {
    with(lazyListScope) {
        when (this@DisplayView) {
            Resource.Idle -> onIdle?.let { item { it() } }
            Resource.Loading -> onLoading?.let { item { it() } }
            is Resource.Error -> onError?.let { item { it(message) } }
            is Resource.Success -> onSuccess(data)
        }
    }
}

/**
 * LazyColumn-backed resource renderer for screens that need shared header rows before state content.
 */
@Composable
fun <T> Resource<T>.DisplayLazyColumn(
    state: LazyListState,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    verticalArrangement: Arrangement.Vertical = Arrangement.Top,
    headerContent: LazyListScope.() -> Unit = {},
    onIdle: (@Composable () -> Unit)? = null,
    onLoading: (@Composable () -> Unit)? = null,
    onError: (@Composable (String) -> Unit)? = null,
    onSuccess: LazyListScope.(T) -> Unit,
) {
    LazyColumn(
        state = state,
        modifier = modifier,
        contentPadding = contentPadding,
        verticalArrangement = verticalArrangement,
    ) {
        headerContent()
        DisplayView(
            lazyListScope = this,
            onIdle = onIdle,
            onLoading = onLoading,
            onError = onError,
            onSuccess = onSuccess,
        )
    }
}
