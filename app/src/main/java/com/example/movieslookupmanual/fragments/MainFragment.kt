package com.example.movieslookupmanual.fragments

import android.os.Bundle
import android.view.View
import androidx.appcompat.widget.SearchView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.movieslookupmanual.R
import com.example.movieslookupmanual.adapters.RVAdapter
import com.example.movieslookupmanual.data.FilmData
import com.example.movieslookupmanual.data.GeneralRVType
import com.example.movieslookupmanual.data.SeriesData
import com.example.movieslookupmanual.databinding.FragmentMainBinding
import com.example.movieslookupmanual.utils.AnimationHelper
import java.util.Locale

class MainFragment : Fragment(R.layout.fragment_main) {
    private var _binding: FragmentMainBinding? = null
    private val binding get() = _binding!!

    // temporary fixed movies and series list - will be replaced with some server import
    val items: List<GeneralRVType> by lazy {
        listOf(
            FilmData(
                1,
                getString(R.string.fight_club_title),
                1999,
                R.drawable.movie_ic_fight_club,
                getString(R.string.fight_club),
                8.8f
            ), FilmData(
                2,
                getString(R.string.matrix_title),
                1999,
                R.drawable.movie_ic_matrix,
                getString(R.string.matrix),
                8.7f
            ), FilmData(
                3,
                getString(R.string.the_housemaid_title),
                2025,
                R.drawable.movie_ic_the_housemaid,
                getString(R.string.the_housemaid),
                6.7f
            ), SeriesData(
                4,
                getString(R.string.money_heist_title),
                "(2017-2021)",
                5,
                R.drawable.movie_ic_money_heist,
                getString(R.string.money_heist),
                8.2f
            ), SeriesData(
                5,
                getString(R.string.squid_game_title),
                "(2021-2025)",
                3,
                R.drawable.movie_ic_squid_game,
                getString(R.string.squid_game),
                7.9f
            ), FilmData(
                6,
                getString(R.string.the_substance_title),
                2024,
                R.drawable.movie_ic_the_substance,
                getString(R.string.the_substance),
                7.2f
            ), FilmData(
                7,
                getString(R.string.untouchable_title),
                2011,
                R.drawable.movie_ic_untouchable,
                getString(R.string.untouchable),
                8.5f
            ), SeriesData(
                8,
                getString(R.string.blacklist_title),
                "(2013-2023)",
                10,
                R.drawable.movie_ic_blacklist,
                getString(R.string.blacklist),
                7.9f
            ), FilmData(
                9,
                getString(R.string.up_title),
                2009,
                R.drawable.movie_ic_up,
                getString(R.string.up),
                8.3f
            ), FilmData(
                10,
                getString(R.string.wicker_park_title),
                2004,
                R.drawable.movie_ic_wicker_park,
                getString(R.string.wicker_park),
                6.9f
            )
        )
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentMainBinding.bind(view)
        AnimationHelper.performFragmentCircularRevealAnimation(binding.root, 1)

        // setting up the RV adapter and action on click
        val adapter = RVAdapter { item: GeneralRVType ->
            openDetails(item)
        }

        binding.recycler.adapter = adapter
        adapter.setItems(items)

        // making searchbar clickable entirely and setting the listener
        binding.searchView.apply {
            setOnClickListener { isIconified = false }
            setOnQueryTextListener(object : SearchView.OnQueryTextListener {
                override fun onQueryTextSubmit(query: String?): Boolean {
                    return true
                }

                override fun onQueryTextChange(newText: String?): Boolean {
                    if (newText.isNullOrBlank()) {
                        adapter.setItems(items)
                        return true
                    }
                    val result = items.filter {
                        it.title.lowercase(Locale.getDefault())
                            .contains(newText.lowercase(Locale.getDefault()))
                    }
                    adapter.setItems(result)
                    return true
                }
            })
        }
    }

    // removing binding when done
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    // moving to the DetailsFragment carrying the item
    fun openDetails(item: GeneralRVType) {
        findNavController().navigate(MainFragmentDirections.actionMainToDetails(item))
    }
}