package com.wikiaioffline

import android.text.format.Formatter
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

@Composable
internal fun NetworkZimDialog(
    onClose: () -> Unit,
    onImport: (NetworkZimLocation, List<NetworkZimEntry>) -> Unit
) {
    var ip by remember { mutableStateOf("") }
    var share by remember { mutableStateOf("") }
    var folder by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var domain by remember { mutableStateOf("") }
    var credentials by remember { mutableStateOf(false) }
    var location by remember { mutableStateOf<NetworkZimLocation?>(null) }
    var entries by remember { mutableStateOf(emptyList<NetworkZimEntry>()) }
    var selected by remember { mutableStateOf(emptySet<String>()) }
    var loading by remember { mutableStateOf(false) }
    var notice by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    fun browse(target: NetworkZimLocation) {
        if (loading) return
        loading = true
        notice = null
        scope.launch {
            try {
                entries = NetworkZimFolder.list(target)
                selected = entries.filterNot { it.isDirectory }.mapTo(HashSet()) { it.name }
                location = target
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                notice = error.message ?: "Não foi possível abrir a pasta SMB."
            } finally {
                loading = false
            }
        }
    }

    Dialog(onDismissRequest = onClose) {
        Surface(shape = RoundedCornerShape(22.dp)) {
            Column(Modifier.fillMaxWidth().heightIn(max = 670.dp).padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Pasta da rede", style = MaterialTheme.typography.titleLarge)
                        Text("Compartilhamento SMB", style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(onClick = onClose) { Icon(Icons.Filled.Close, "Fechar pasta da rede") }
                }
                val current = location
                if (current == null) {
                    Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        NetworkField(ip, { ip = it }, "IP do servidor", "192.168.1.20", !loading)
                        NetworkField(share, { share = it }, "Compartilhamento", "Acervos", !loading)
                        NetworkField(folder, { folder = it }, "Subpasta (opcional)", "Wikipedia/Mini", !loading)
                        TextButton(enabled = !loading, onClick = {
                            credentials = !credentials
                            if (!credentials) {
                                username = ""
                                password = ""
                                domain = ""
                            }
                        }) { Text(if (credentials) "Usar acesso de convidado" else "Informar usuário e senha") }
                        if (credentials) {
                            NetworkField(username, { username = it }, "Usuário", "", !loading)
                            OutlinedTextField(password, { password = it.take(256) }, Modifier.fillMaxWidth(),
                                label = { Text("Senha") }, enabled = !loading, singleLine = true,
                                visualTransformation = PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password))
                            NetworkField(domain, { domain = it }, "Domínio (opcional)", "", !loading)
                        }
                        Text("Use a mesma rede do computador ou NAS. A cópia ficará disponível offline neste Android.",
                            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Button(enabled = !loading && ip.isNotBlank() && share.isNotBlank(), onClick = {
                        browse(NetworkZimLocation(ip.trim(), share.trim(), folder.trim(), username, password, domain))
                    }) { Text("Abrir pasta compartilhada") }
                } else {
                    val files = entries.filterNot { it.isDirectory }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        val up = current.parent()
                        Text(smbFolderLabel(current), Modifier.weight(1f), maxLines = 2,
                            overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodySmall)
                        if (up != null) TextButton(enabled = !loading, onClick = { browse(up) }) { Text("Subir") }
                        TextButton(enabled = !loading, onClick = { location = null; notice = null }) { Text("Editar") }
                    }
                    HorizontalDivider()
                    if (entries.isEmpty()) {
                        Text("Nenhum arquivo ZIM ou subpasta disponível.", style = MaterialTheme.typography.bodySmall)
                    } else {
                        LazyColumn(Modifier.weight(1f, fill = false).heightIn(max = 390.dp)) {
                            items(entries, key = { it.name }) { entry ->
                                if (entry.isDirectory) {
                                    TextButton(enabled = !loading, onClick = {
                                        try {
                                            browse(current.child(entry.name))
                                        } catch (error: IllegalArgumentException) {
                                            notice = error.message
                                        }
                                    }) {
                                        Icon(Icons.Filled.FolderOpen, contentDescription = null)
                                        Text(entry.name, Modifier.padding(start = 8.dp),
                                            maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    }
                                } else {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Checkbox(checked = entry.name in selected, enabled = !loading,
                                            onCheckedChange = { checked ->
                                                selected = if (checked) selected + entry.name else selected - entry.name
                                            })
                                        Column {
                                            Text(entry.name, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                            entry.size?.let {
                                                Text(Formatter.formatShortFileSize(context, it),
                                                    style = MaterialTheme.typography.bodySmall)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    if (files.isNotEmpty()) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            val all = files.all { it.name in selected }
                            TextButton(enabled = !loading, onClick = {
                                selected = if (all) emptySet() else files.mapTo(HashSet()) { it.name }
                            }) { Text(if (all) "Desmarcar" else "Selecionar todos") }
                            Button(enabled = !loading && selected.isNotEmpty(), onClick = {
                                onImport(current, files.filter { it.name in selected })
                            }) { Text("Importar (${selected.size})") }
                        }
                    } else if (entries.isNotEmpty()) {
                        Text("Abra uma subpasta para encontrar arquivos ZIM.", style = MaterialTheme.typography.bodySmall)
                    }
                }
                if (loading) {
                    LinearProgressIndicator(Modifier.fillMaxWidth())
                    Text("Consultando compartilhamento…", style = MaterialTheme.typography.bodySmall)
                }
                notice?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            }
        }
    }
}

@Composable
private fun NetworkField(value: String, onChange: (String) -> Unit, label: String, example: String, enabled: Boolean) {
    OutlinedTextField(value, { onChange(it.take(512)) }, Modifier.fillMaxWidth(),
        label = { Text(label) }, placeholder = if (example.isNotEmpty()) ({ Text(example) }) else null,
        enabled = enabled, singleLine = true)
}

private fun smbFolderLabel(location: NetworkZimLocation): String =
    listOf(location.ip, location.share, location.folder).filter(String::isNotBlank).joinToString(" / ")
