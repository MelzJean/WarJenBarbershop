package com.business.haircut.warjenbarbershop.core.platform

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.CalendarContract

/**
 * Launches external Google Maps and Google Calendar intents safely.
 */
object ExternalAppLauncher {

    fun openMapsDirections(context: Context, addressQuery: String): Boolean {
        val uri = if (addressQuery.startsWith("http://") || addressQuery.startsWith("https://")) {
            Uri.parse(addressQuery)
        } else {
            Uri.parse("geo:0,0?q=${Uri.encode(addressQuery)}")
        }
        val intent = Intent(Intent.ACTION_VIEW, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching { context.startActivity(intent) }.isSuccess
    }

    fun openCalendarInsert(
        context: Context,
        title: String,
        location: String,
        description: String
    ): Boolean {
        val intent = Intent(Intent.ACTION_INSERT).apply {
            data = CalendarContract.Events.CONTENT_URI
            putExtra(CalendarContract.Events.TITLE, title)
            putExtra(CalendarContract.Events.EVENT_LOCATION, location)
            putExtra(CalendarContract.Events.DESCRIPTION, description)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching { context.startActivity(intent) }.isSuccess
    }

    fun hasDialablePhone(rawPhone: String): Boolean =
        rawPhone.count { it.isDigit() } >= 3

    fun openDialer(context: Context, phone: String): Boolean {
        val clean = phone.filter { it.isDigit() || it == '+' || it == '*' || it == '#' }
        if (clean.count { it.isDigit() } < 3) return false
        val intent = Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", clean, null)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching { context.startActivity(intent) }.isSuccess
    }
}
