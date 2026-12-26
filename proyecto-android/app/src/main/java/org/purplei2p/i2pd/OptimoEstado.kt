package org.purplei2p.i2pd

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import org.purplei2p.i2pd.service.FailureReason
import org.purplei2p.i2pd.service.Lifecycle
import org.purplei2p.i2pd.service.RouterState

/** Fase de conexión de I2P, la que le importa a quien quiere navegar. */
private enum class Fase { APAGADO, ARRANCANDO, INTEGRANDO, LISTO, ERROR }

private fun faseDe(state: RouterState): Fase {
    val st = state.status
    return when (state.lifecycle) {
        Lifecycle.Stopped -> if (state.isActive) Fase.ARRANCANDO else Fase.APAGADO
        Lifecycle.Preparing, Lifecycle.Starting -> Fase.ARRANCANDO
        Lifecycle.Running, is Lifecycle.Draining ->
            // Se puede navegar cuando hay al menos un túnel de entrada y uno de salida construidos.
            if (st != null && st.tunnelsIn > 0 && st.tunnelsOut > 0) Fase.LISTO else Fase.INTEGRANDO
        Lifecycle.Stopping -> Fase.APAGADO
        is Lifecycle.Failed -> if (state.autoRestartAt != null) Fase.ARRANCANDO else Fase.ERROR
    }
}

/**
 * OptimoI2P: tarjeta de estado en lenguaje claro. Dice si I2P ya está listo para navegar y por dónde conectar Optimo
 * (los puertos son los de i2pd.conf: proxy HTTP 4444 y SOCKS 4447 por defecto).
 */
@Composable
fun OptimoEstado(state: RouterState, modifier: Modifier = Modifier) {
    val fase = faseDe(state)
    val st = state.status
    val titulo = when (fase) {
        Fase.APAGADO -> "I2P apagado"
        Fase.ARRANCANDO -> "Arrancando I2P…"
        Fase.INTEGRANDO -> "Conectando con la red I2P…"
        Fase.LISTO -> "Conectado a I2P · listo para navegar"
        Fase.ERROR -> "Error al arrancar I2P"
    }
    val detalle = when (fase) {
        Fase.APAGADO -> "Pulsa Iniciar para conectar."
        Fase.ARRANCANDO -> "Preparando el router."
        Fase.INTEGRANDO -> "Buscando routers y construyendo túneles. La primera vez puede tardar varios minutos."
        Fase.LISTO -> "Ya puedes abrir direcciones .i2p con el proxy local."
        Fase.ERROR -> ((state.lifecycle as? Lifecycle.Failed)?.reason?.let { motivo(it) }) ?: "Mira el registro para ver el motivo."
    }
    val colores = when (fase) {
        Fase.LISTO -> CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        )
        Fase.ERROR -> CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer,
            contentColor = MaterialTheme.colorScheme.onErrorContainer,
        )
        else -> CardDefaults.cardColors()
    }
    Card(modifier.fillMaxWidth(), colors = colores) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            // TalkBack anuncia el cambio de fase
            Text(
                titulo,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            )
            Text(detalle, style = MaterialTheme.typography.bodyMedium)
            if (st != null) {
                Text(
                    "Túneles: " + st.tunnelsIn + " de entrada · " + st.tunnelsOut + " de salida",
                    style = MaterialTheme.typography.bodyMedium,
                )
                Text("Routers conocidos: " + st.routers, style = MaterialTheme.typography.bodyMedium)
            }
            if (fase == Fase.LISTO || fase == Fase.INTEGRANDO) {
                Text("Proxy HTTP: 127.0.0.1:4444", style = MaterialTheme.typography.bodyMedium)
                Text("Proxy SOCKS: 127.0.0.1:4447", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

private fun motivo(r: FailureReason): String = when (r) {
    is FailureReason.PrepareFailed -> "No se pudo preparar la carpeta de datos: " + r.message
    is FailureReason.StartFailed -> "No se pudo iniciar: " + r.message
    is FailureReason.Fatal -> "Error fatal: " + r.message
    FailureReason.Crashed -> "El router se cerró de forma inesperada."
    FailureReason.StartTimeout -> "El router no arrancó a tiempo."
}
