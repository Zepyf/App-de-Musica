package com.example.zepyfyv2.data

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore

/**
 * Favoritos de álbumes y artistas.
 *
 * Un favorito es el campo booleano `favorito` del propio documento, así que llega
 * a las pantallas por los listeners de [MusicCatalog] como cualquier otro cambio
 * y se sincroniza entre dispositivos sin lecturas extra.
 */
object FavoritesRepository {

    private const val TAG = "FavoritesRepository"
    private const val FAVORITE_FIELD = "favorito"

    fun setAlbumFavorite(albumId: String, favorite: Boolean, onError: () -> Unit) =
        setFavorite(MusicCatalog.ALBUMS_COLLECTION, albumId, favorite, onError)

    fun setArtistFavorite(artistId: String, favorite: Boolean, onError: () -> Unit) =
        setFavorite(MusicCatalog.ARTISTS_COLLECTION, artistId, favorite, onError)

    /**
     * No se espera a la respuesta: Firestore aplica el cambio en local al momento
     * (la pantalla se actualiza enseguida, también sin conexión) y lo envía al
     * servidor cuando puede. [onError] solo se llama si el servidor lo rechaza.
     */
    private fun setFavorite(collection: String, id: String, favorite: Boolean, onError: () -> Unit) {
        FirebaseFirestore.getInstance().collection(collection).document(id)
            .update(FAVORITE_FIELD, favorite)
            .addOnFailureListener { e ->
                Log.e(TAG, "No se pudo actualizar el favorito de $collection/$id", e)
                onError()
            }
    }
}
