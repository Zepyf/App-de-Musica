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
import com.example.zepyfyv2.adapters.ArtistAdapter
import com.example.zepyfyv2.data.Artist
import com.example.zepyfyv2.data.MusicCatalog
import com.google.android.material.chip.ChipGroup

class ArtistsFragment : Fragment(), SearchableFragment {

    /** Qué se muestra: artistas con foto, sin foto o los marcados como favoritos. */
    private enum class Filter { WITH_PHOTO, WITHOUT_PHOTO, FAVORITES }

    private lateinit var artistsRecyclerView: RecyclerView
    private lateinit var artistAdapter: ArtistAdapter
    private lateinit var filterChipGroup: ChipGroup
    private lateinit var emptyTextView: TextView
    private var allArtists = listOf<Artist>()
    private var currentQuery = ""
    private var filter = Filter.WITH_PHOTO

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_artists, container, false)
        artistsRecyclerView = view.findViewById(R.id.artistsRecyclerView)
        filterChipGroup = view.findViewById(R.id.filterChipGroup)
        emptyTextView = view.findViewById(R.id.emptyTextView)

        setupRecyclerView()
        setupFilter()

        return view
    }

    private fun setupRecyclerView() {
        artistAdapter = ArtistAdapter(emptyList()) { artist ->
            val action = MainFragmentDirections.actionMainFragmentToArtistDetailFragment(artist)
            findNavController().navigate(action)
        }
        artistsRecyclerView.layoutManager = GridLayoutManager(context, 2)
        artistsRecyclerView.adapter = artistAdapter
    }

    private fun setupFilter() {
        // Al recrearse la vista (p. ej. al volver de un artista) se conserva el filtro elegido
        filterChipGroup.check(
            when (filter) {
                Filter.WITH_PHOTO -> R.id.filterWithPhotoChip
                Filter.WITHOUT_PHOTO -> R.id.filterWithoutPhotoChip
                Filter.FAVORITES -> R.id.filterFavoritesChip
            }
        )
        filterChipGroup.setOnCheckedStateChangeListener { _, checkedIds ->
            filter = when (checkedIds.firstOrNull()) {
                R.id.filterWithoutPhotoChip -> Filter.WITHOUT_PHOTO
                R.id.filterFavoritesChip -> Filter.FAVORITES
                else -> Filter.WITH_PHOTO
            }
            applyFilters()
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        collectWhileStarted(MusicCatalog.artists) { artists ->
            allArtists = artists
            applyFilters()
        }
    }

    private fun applyFilters() {
        var filteredList = when (filter) {
            Filter.WITH_PHOTO -> allArtists.filter { !it.url_fotoartista.isNullOrBlank() }
            Filter.WITHOUT_PHOTO -> allArtists.filter { it.url_fotoartista.isNullOrBlank() }
            Filter.FAVORITES -> allArtists.filter { it.favorito }
        }

        if (currentQuery.isNotEmpty()) {
            filteredList = filteredList.filter { it.nombre.contains(currentQuery, ignoreCase = true) }
        }

        artistAdapter.updateArtists(filteredList)
        // Explicar cómo se añaden favoritos cuando todavía no hay ninguno
        emptyTextView.isVisible = filter == Filter.FAVORITES && filteredList.isEmpty() && currentQuery.isEmpty()
    }

    override fun search(query: String) {
        currentQuery = query
        if (view != null) applyFilters()
    }
}
