package com.himnario.iglesia.di

import android.content.Context
import com.himnario.iglesia.data.local.AppDatabase
import com.himnario.iglesia.data.prefs.ActiveChurchStore
import com.himnario.iglesia.data.repository.ChurchRepositoryImpl
import com.himnario.iglesia.data.repository.HymnRepositoryImpl
import com.himnario.iglesia.data.repository.WorshipServiceRepositoryImpl
import com.himnario.iglesia.domain.repository.ChurchRepository
import com.himnario.iglesia.domain.repository.HymnRepository
import com.himnario.iglesia.domain.repository.WorshipServiceRepository

/** Inyección de dependencias manual: una sola instancia de cada repositorio. */
class AppContainer(context: Context) {
    private val database = AppDatabase.get(context)

    val activeChurchStore = ActiveChurchStore(context)
    val churchRepository: ChurchRepository =
        ChurchRepositoryImpl(database.churchDao(), database.hymnDao())
    val hymnRepository: HymnRepository = HymnRepositoryImpl(database.hymnDao())
    val worshipServiceRepository: WorshipServiceRepository =
        WorshipServiceRepositoryImpl(database)
}
