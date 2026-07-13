package br.com.wallmeter

import android.content.Context
import br.com.wallmeter.data.local.AppDatabase
import br.com.wallmeter.data.repository.ProjectRepositoryImpl
import br.com.wallmeter.domain.ProjectRepository

/** Service locator simples (decisão D5 do PLAN.md). */
object AppGraph {

    lateinit var repository: ProjectRepository
        private set

    fun init(context: Context) {
        if (::repository.isInitialized) return
        val database = AppDatabase.build(context)
        repository = ProjectRepositoryImpl(database.projectDao())
    }
}
