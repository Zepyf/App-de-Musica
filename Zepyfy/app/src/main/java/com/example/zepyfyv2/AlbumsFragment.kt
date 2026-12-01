package com.example.zepyfyv2

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.zepyfyv2.adapters.AlbumAdapter
import com.example.zepyfyv2.data.Album
import com.example.zepyfyv2.data.MusicCatalog
import com.example.zepyfyv2.data.Song
import com.google.android.material.chip.ChipGroup
import kotlinx.coroutines.flow.combine

class AlbumsFragment : Fragment(), SearchableFragment {

    /** Qué se muestra: álbumes (más de una canción), sencillos (una) o los marcados como favoritos. */
    private enum class Filter { ALBUMS, SINGLES, FAVORITES }

    private lateinit var albumsRecyclerView: RecyclerView
    private lateinit var albumAdapter: AlbumAdapter
    private lateinit var filterChipGroup: ChipGroup
    private lateinit var emptyTextView: TextView
    private var allSongs = listOf<Song>()
    private var allAlbums = mapOf<String, Album>()
    private var currentQuery = ""
    private var filter = Filter.ALBUMS

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_albums, container, false)
        albumsRecyclerView = view.findViewById(R.id.albumsRecyclerView)
        filterChipGroup = view.findViewById(R.id.filterChipGroup)
        emptyTextView = view.findViewById(R.id.emptyTextView)
        setupRecyclerView()
        setupFilter()
        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        // Las canciones se usan para separar álbumes (más de una canción) de sencillos;
        // ambas colecciones salen del catálogo compartido, sin lecturas propias.
        collectWhileStarted(
            combine(MusicCatalog.songs, MusicCatalog.albums) { songs, albums ->
                if (songs == null || albums == null) null else songs to albums
            }
        ) { (songs, albums) ->
            allSongs = songs
            allAlbums = albums.associateBy { it.id }
            applyFilters()
        }
    }

    private fun setupRecyclerView() {
        albumAdapter = AlbumAdapter(emptyList()) { album ->
            val action = MainFragmentDirections.actionMainFragmentToAlbumDetailFragment(album)
            findNavController().navigate(action)
        }
        albumsRecyclerView.layoutManager = GridLayoutManager(context, 2)
        albumsRecyclerView.adapter = albumAdapter
    }

    private fun setupFilter() {
        // Al recrearse la vista (p. ej. al volver de un álbum) se conserva el filtro elegido
        filterChipGroup.check(
            when (filter) {
                Filter.ALBUMS -> R.id.filterAlbumsChip
                Filter.SINGLES -> R.id.filterSinglesChip
                Filter.FAVORITES -> R.id.filterFavoritesChip
            }
        )
        filterChipGroup.setOnCheckedStateChangeListener { _, checkedIds ->
            filter = when (checkedIds.firstOrNull()) {
                R.id.filterSinglesChip -> Filter.SINGLES
                R.id.filterFavoritesChip -> Filter.FAVORITES
                else -> Filter.ALBUMS
            }
            applyFilters()
        }
    }

    private fun applyFilters() {
        var displayAlbums = when (filter) {
            Filter.FAVORITES -> allAlbums.values.filter { it.favorito }
            else -> {
                // Número de canciones de cada álbum: una sola = sencillo
                val songCountByAlbum = allSongs.groupingBy { it.album }.eachCount()
                val wantAlbums = filter == Filter.ALBUMS
                allAlbums.values.filter { album ->
                    val count = songCountByAlbum[album.id] ?: 0
                    if (wantAlbums) count > 1 else count == 1
                }
            }
        }

        if (currentQuery.isNotEmpty()) {
            displayAlbums = displayAlbums.filter { it.titulo.contains(currentQuery, ignoreCase = true) }
        }

        albumAdapter.updateAlbums(displayAlbums.sortedBy { it.titulo })
        // Explicar cómo se añaden favoritos cuando todavía no hay ninguno
        emptyTextView.isVisible = filter == Filter.FAVORITES && displayAlbums.isEmpty() && currentQuery.isEmpty()
    }

    override fun search(query: String) {
        currentQuery = query
        if (view != null) { // Ensure fragment is attached
            applyFilters()
        }
    }
}
