package com.example.zepyfyv2

import android.content.Context
import android.view.MenuItem
import androidx.core.content.ContextCompat

/** Botón "corazón" del menú de los detalles de álbum y artista. */
object FavoriteMenu {

    /** Pinta el corazón relleno o vacío según [isFavorite]. */
    fun render(context: Context, item: MenuItem?, isFavorite: Boolean) {
        item ?: return
        item.title = context.getString(
            if (isFavorite) R.string.action_remove_favorite else R.string.action_add_favorite
        )
        item.icon = ContextCompat.getDrawable(
            context,
            if (isFavorite) R.drawable.ic_favorite else R.drawable.ic_favorite_border
        )?.mutate()?.apply { setTint(ContextCompat.getColor(context, R.color.zepyfy_accent)) }
    }
}
