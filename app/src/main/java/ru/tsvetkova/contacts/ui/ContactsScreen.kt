package ru.tsvetkova.contacts.ui

import android.Manifest
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.PermissionStatus
import com.google.accompanist.permissions.rememberPermissionState
import ru.tsvetkova.contacts.Contact
import ru.tsvetkova.contacts.R
import ru.tsvetkova.contacts.fetchAllContacts

/**
 * Корневой экран приложения.
 *
 * Логика:
 *  1. Спрашиваем у Accompanist состояние разрешения READ_CONTACTS.
 *  2. Если разрешения нет — показываем экран-заглушку с кнопкой запроса.
 *     По методичке тут НЕЛЬЗЯ показывать «пустой список контактов»,
 *     надо явно объяснить, что нет разрешения.
 *  3. Если разрешение есть — открываем сам список.
 *  4. Клик по строке переключает экран на детали (без отдельной Activity —
 *     методичка разрешает «в той же Activity или иной»).
 */
@OptIn(ExperimentalPermissionsApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ContactsApp() {
    val permission = rememberPermissionState(Manifest.permission.READ_CONTACTS)

    // Выбранный контакт для экрана деталей. null = показываем список.
    // rememberSaveable можно было бы взять, но Contact — обычный data class
    // без Parcelable; для лабы хватит remember.
    var selected by remember { mutableStateOf<Contact?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text(stringResource(R.string.app_name)) })
        }
    ) { innerPadding ->
        // innerPadding — отступы под TopAppBar / системные бары.
        // Прокидываем их во вложенные экраны, чтобы интерфейс не «наползал»
        // под статус-бар (минус в методичке).
        when (val status = permission.status) {
            is PermissionStatus.Granted -> {
                if (selected == null) {
                    ContactsList(
                        padding = innerPadding,
                        onClick = { selected = it },
                    )
                } else {
                    ContactDetails(
                        padding = innerPadding,
                        contact = selected!!,
                        onBack = { selected = null },
                    )
                }
            }
            is PermissionStatus.Denied -> {
                NoPermissionScreen(
                    padding = innerPadding,
                    // shouldShowRationale = true означает, что пользователь
                    // отказался один раз, но систему ещё можно попросить снова.
                    showRationale = status.shouldShowRationale,
                    onRequest = { permission.launchPermissionRequest() },
                )
            }
        }
    }
}

/**
 * Сам список. Грузим контакты ОДИН раз — через remember(ctx),
 * чтобы при каждой рекомпозиции не дёргать ContentResolver
 * (повторная загрузка списка — минус по методичке).
 */
@Composable
private fun ContactsList(
    padding: PaddingValues,
    onClick: (Contact) -> Unit,
) {
    val ctx = LocalContext.current
    // remember(ctx) — ключ. Если контекст не меняется, лямбда не выполняется
    // повторно, и fetchAllContacts() вызывается ровно один раз за время жизни
    // композиции этого экрана.
    val contacts = remember(ctx) { ctx.fetchAllContacts() }

    if (contacts.isEmpty()) {
        // Контакты есть разрешение читать, но их физически нет в телефоне.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.Center,
        ) {
            Text(stringResource(R.string.contacts_empty))
        }
        return
    }

    // LazyColumn — ленивый контейнер. По методичке нельзя класть все элементы
    // в один Column сразу, нужен именно LazyList / RecyclerView.
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding),
    ) {
        items(
            items = contacts,
            // Ключ помогает Compose не пересоздавать строку при изменениях.
            // Имя + телефон — достаточно уникальная связка для лабы.
            key = { c -> "${c.name}|${c.phoneNumber}" },
        ) { contact ->
            ContactRow(contact = contact, onClick = { onClick(contact) })
            HorizontalDivider()
        }
    }
}

@Composable
private fun ContactRow(contact: Contact, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        // Если имя пустое — показываем плейсхолдер из ресурсов.
        Text(
            text = contact.name ?: stringResource(R.string.contact_no_name),
            fontWeight = FontWeight.SemiBold,
        )
        contact.phoneNumber?.let { Text(text = it) }
    }
}

/**
 * Экран «нет разрешения». По методичке тут именно про разрешение,
 * а не «список пуст».
 */
@Composable
private fun NoPermissionScreen(
    padding: PaddingValues,
    showRationale: Boolean,
    onRequest: () -> Unit,
) {
    // При первом заходе на экран сразу просим разрешение — чтобы пользователь
    // не нажимал кнопку без необходимости. Если откажет — кнопка останется
    // на экране и он сможет попробовать ещё раз.
    LaunchedEffect(Unit) { onRequest() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        val msg = if (showRationale) {
            stringResource(R.string.permission_rationale)
        } else {
            stringResource(R.string.permission_needed)
        }
        Text(text = msg)
        Spacer(Modifier.height(16.dp))
        Button(onClick = onRequest) {
            Text(stringResource(R.string.permission_grant))
        }
    }
}
