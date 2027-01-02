package com.himnario.iglesia.ui

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.himnario.iglesia.HimnarioApp
import com.himnario.iglesia.ui.churches.ChurchViewModel
import com.himnario.iglesia.ui.hymns.HymnDetailViewModel
import com.himnario.iglesia.ui.hymns.HymnEditorViewModel
import com.himnario.iglesia.ui.hymns.HymnListViewModel
import com.himnario.iglesia.ui.services.ServiceEditorViewModel
import com.himnario.iglesia.ui.services.ServiceListViewModel
import com.himnario.iglesia.ui.services.ServicePresentViewModel
import com.himnario.iglesia.ui.stats.StatsViewModel

/** Fábrica única de ViewModels; usa la inyección manual de [HimnarioApp]. */
object AppViewModelProvider {
    val Factory = viewModelFactory {
        initializer {
            val container = himnarioApp().container
            HymnListViewModel(
                churchRepository = container.churchRepository,
                hymnRepository = container.hymnRepository,
                worshipServiceRepository = container.worshipServiceRepository,
                activeChurchStore = container.activeChurchStore
            )
        }
        initializer {
            val container = himnarioApp().container
            HymnDetailViewModel(
                hymnRepository = container.hymnRepository,
                churchRepository = container.churchRepository,
                savedStateHandle = createSavedStateHandle()
            )
        }
        initializer {
            val container = himnarioApp().container
            HymnEditorViewModel(
                churchRepository = container.churchRepository,
                hymnRepository = container.hymnRepository,
                activeChurchStore = container.activeChurchStore,
                savedStateHandle = createSavedStateHandle()
            )
        }
        initializer {
            val container = himnarioApp().container
            ChurchViewModel(
                churchRepository = container.churchRepository,
                hymnRepository = container.hymnRepository,
                activeChurchStore = container.activeChurchStore
            )
        }
        initializer {
            val container = himnarioApp().container
            ServiceListViewModel(
                churchRepository = container.churchRepository,
                serviceRepository = container.worshipServiceRepository,
                activeChurchStore = container.activeChurchStore
            )
        }
        initializer {
            val container = himnarioApp().container
            ServiceEditorViewModel(
                churchRepository = container.churchRepository,
                hymnRepository = container.hymnRepository,
                serviceRepository = container.worshipServiceRepository,
                activeChurchStore = container.activeChurchStore,
                savedStateHandle = createSavedStateHandle()
            )
        }
        initializer {
            val container = himnarioApp().container
            ServicePresentViewModel(
                serviceRepository = container.worshipServiceRepository,
                churchRepository = container.churchRepository,
                savedStateHandle = createSavedStateHandle()
            )
        }
        initializer {
            val container = himnarioApp().container
            StatsViewModel(
                churchRepository = container.churchRepository,
                serviceRepository = container.worshipServiceRepository,
                activeChurchStore = container.activeChurchStore
            )
        }
    }
}

private fun CreationExtras.himnarioApp(): HimnarioApp =
    this[APPLICATION_KEY] as HimnarioApp
