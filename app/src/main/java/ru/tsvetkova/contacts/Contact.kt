package ru.tsvetkova.contacts

/**
 * Одна запись адресной книги.
 * Все поля nullable: у контакта вполне может не быть имени или почты,
 * а телефон в системной БД хранится отдельной строкой и тоже может
 * отсутствовать — лучше не падать на пустых ячейках курсора.
 */
data class Contact(
    val name: String?,
    val phoneNumber: String?,
    val email: String?,
)
