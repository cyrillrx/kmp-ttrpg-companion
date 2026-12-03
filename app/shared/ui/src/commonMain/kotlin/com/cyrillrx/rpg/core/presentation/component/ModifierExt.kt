package com.cyrillrx.rpg.core.presentation.component

import androidx.compose.ui.Modifier

/**
 * Exposes the `testTag`s of this subtree to UI testing tools that target nodes by id (Maestro,
 * UiAutomator). On Android, it sets `testTagsAsResourceId`; elsewhere, a `testTag` is already
 * exposed, so it does nothing.
 *
 * A dialog or a bottom sheet renders in its own Android window, out of reach of the flag set on
 * the screen root: apply it again inside it.
 */
expect fun Modifier.exposeTestTags(): Modifier
