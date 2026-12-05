package br.ufu.facom.decideplus

import android.app.Application
import br.ufu.facom.decideplus.data.DecisionRepository
import br.ufu.facom.decideplus.data.remote.DecisionApi

/** Contêiner simples de dependências (injeção manual). */
class DecidePlusApplication : Application() {
    val repository: DecisionRepository by lazy {
        DecisionRepository(
            context = this,
            api = DecisionApi.create(),
            remoteUrl = BuildConfig.DATA_URL
        )
    }
}
