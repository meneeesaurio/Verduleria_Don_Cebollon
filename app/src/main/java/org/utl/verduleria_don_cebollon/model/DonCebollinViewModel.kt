package org.utl.verduleria_don_cebollon.model

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import org.utl.verduleria_don_cebollon.data.AppDatabase
import org.utl.verduleria_don_cebollon.data.CuentasDatabase

class DonCebollinViewModel(
    application: Application,
    systemDark: Boolean,
) : AndroidViewModel(application) {

    val state = DonCebollinState(
        systemDark = systemDark,
        cuentasDb = CuentasDatabase.obtenerInstancia(application),
        abrirBaseDeUsuario = { usuarioId, sembrarEjemplo ->
            AppDatabase.paraUsuario(application, usuarioId, sembrarEjemplo)
        },
        scope = viewModelScope,
    )
}
