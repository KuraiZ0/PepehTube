package io.freetubeapp.freetube.helpers

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri

/** Ouvre un lien hors de l'app, seulement s'il est web ou mail (pas intent:, file:, etc.) */
fun Context.openSafeLink(uri: Uri) {
  if (uri.scheme?.lowercase() !in listOf("https", "http", "mailto")) return
  try {
    startActivity(Intent(Intent.ACTION_VIEW, uri))
  } catch (_: ActivityNotFoundException) {
    // aucune app pour ouvrir ce lien
  }
}
