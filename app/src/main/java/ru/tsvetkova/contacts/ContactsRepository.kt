package ru.tsvetkova.contacts

import android.annotation.SuppressLint
import android.content.Context
import android.database.Cursor
import android.provider.ContactsContract
import android.util.Log
import androidx.core.database.getStringOrNull

/**
 * Тянем контакты прямо из ContentProvider'а системы.
 *
 * Способ из методички — «неэффективно, но очень просто»: один проход
 * по таблице телефонов, имя и номер берём из той же строки.
 * Email в этой таблице обычно отсутствует — там вернётся null, это нормально.
 */
@SuppressLint("Range")
fun Context.fetchAllContacts(): List<Contact> {
    // Лог нужен, чтобы наглядно убедиться: список не перезагружается
    // на каждой рекомпозиции — это явный минус в методичке.
    Log.d("FETCH", "fetchAllContacts called")

    // contentResolver.query(...) возвращает Cursor.
    // .use { } гарантированно закроет курсор после выхода из лямбды,
    // иначе будет утечка дескриптора.
    return contentResolver.query(
        ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
        null, null, null, null,
    ).use { cursor: Cursor? ->
        if (cursor == null) return@use emptyList()

        buildList {
            // moveToNext() двигает курсор и возвращает false, когда строки кончились.
            while (cursor.moveToNext()) {
                val name = cursor.stringOrNull(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
                val phoneNumber = cursor.stringOrNull(ContactsContract.CommonDataKinds.Phone.NUMBER)
                val email = cursor.stringOrNull(ContactsContract.CommonDataKinds.Email.ADDRESS)

                add(Contact(name, phoneNumber, email))
            }
        }
    }
}

/**
 * Безопасный доступ к колонке: если колонки в таблице нет,
 * getColumnIndex вернёт -1, а getStringOrNull на таком индексе упадёт.
 * Поэтому сначала проверяем индекс.
 */
private fun Cursor.stringOrNull(columnName: String): String? {
    val idx = getColumnIndex(columnName)
    return if (idx >= 0) getStringOrNull(idx) else null
}
