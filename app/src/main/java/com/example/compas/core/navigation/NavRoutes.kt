package com.example.compas.core.navigation

import kotlinx.serialization.Serializable

@Serializable
data object HomeRoute

@Serializable
data class EditorRoute(val profileId: String? = null)

@Serializable
data class EventEditorRoute(
    val profileId: String,
    val maxDurationMinutes: Int,
    val eventIndex: Int? = null
)

@Serializable
data object ActiveSessionRoute
