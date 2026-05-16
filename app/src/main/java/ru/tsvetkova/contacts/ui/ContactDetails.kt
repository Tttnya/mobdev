package ru.tsvetkova.contacts.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.activity.compose.BackHandler
import ru.tsvetkova.contacts.Contact
import ru.tsvetkova.contacts.R

/**
 * Экран деталей контакта. Методичка разрешает делать это
 * в той же Activity, поэтому просто переключаем состояние в ContactsApp.
 *
 * Внутри показываем имя, телефон, email и кнопку «назад».
 * Системную кнопку «Назад» тоже перехватываем — иначе она закроет приложение.
 */
@Composable
fun ContactDetails(
    padding: PaddingValues,
    contact: Contact,
    onBack: () -> Unit,
) {
    // Без этого хендлера системный back закроет всё приложение
    // вместо возврата к списку.
    BackHandler(onBack = onBack)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.Start,
    ) {
        Text(
            text = contact.name ?: stringResource(R.string.contact_no_name),
            fontWeight = FontWeight.Bold,
        )

        // У контакта может не быть телефона или почты — рисуем заглушку,
        // чтобы пустые поля не выглядели как баг.
        Text(
            text = stringResource(
                R.string.details_phone,
                contact.phoneNumber ?: stringResource(R.string.dash)
            )
        )
        Text(
            text = stringResource(
                R.string.details_email,
                contact.email ?: stringResource(R.string.dash)
            )
        )

        Spacer(Modifier.height(16.dp))
        Button(onClick = onBack) {
            Text(stringResource(R.string.back))
        }
    }
}
