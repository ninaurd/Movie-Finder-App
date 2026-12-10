package com.example.movieslookupmanual.fragments

import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.ImageView
import androidx.appcompat.widget.SearchView
import androidx.core.view.doOnPreDraw
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.FragmentNavigatorExtras
import androidx.navigation.fragment.findNavController
import androidx.transition.Fade
import androidx.transition.Scene
import androidx.transition.Slide
import androidx.transition.TransitionManager
import androidx.transition.TransitionSet
import com.example.movieslookupmanual.R
import com.example.movieslookupmanual.adapters.RVAdapter
import com.example.movieslookupmanual.data.FilmData
import com.example.movieslookupmanual.data.GeneralRVType
import com.example.movieslookupmanual.data.SeriesData
import com.example.movieslookupmanual.databinding.FragmentMainBinding
import com.example.movieslookupmanual.databinding.MergeHomeScreenContentBinding
import java.util.Locale

class MainFragment : Fragment(R.layout.fragment_main) {

    private var isFirstAppearance = true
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
                getString(R.string.fight_club)
            ),
            FilmData(
                2,
                getString(R.string.matrix_title),
                1999,
                R.drawable.movie_ic_matrix,
                getString(R.string.matrix)
            ),
            FilmData(
                3,
                getString(R.string.the_housemaid_title),
                2025,
                R.drawable.movie_ic_the_housemaid,
                getString(R.string.the_housemaid)
            ),
            SeriesData(
                4,
                getString(R.string.money_heist_title),
                "(2017-2021)",
                5,
                R.drawable.movie_ic_money_heist,
                getString(R.string.money_heist)
            ),
            SeriesData(
                5,
                getString(R.string.squid_game_title),
                "(2021-2025)",
                3,
                R.drawable.movie_ic_squid_game,
                getString(R.string.squid_game)
            ),
            FilmData(
                6,
                getString(R.string.the_substance_title),
                2024,
                R.drawable.movie_ic_the_substance,
                getString(R.string.the_substance)
            ),
            FilmData(
                7,
                getString(R.string.untouchable_title),
                2011,
                R.drawable.movie_ic_untouchable,
                getString(R.string.untouchable)
            ),
            SeriesData(
                8,
                getString(R.string.blacklist_title),
                "(2013-2023)",
                10,
                R.drawable.movie_ic_blacklist,
                getString(R.string.blacklist)
            ),
            FilmData(
                9,
                getString(R.string.up_title),
                2009,
                R.drawable.movie_ic_up,
                getString(R.string.up)
            ),
            FilmData(
                10,
                getString(R.string.wicker_park_title),
                2004,
                R.drawable.movie_ic_wicker_park,
                getString(R.string.wicker_park)
            )
        )
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        // pausing enter transition
        postponeEnterTransition()
        _binding = FragmentMainBinding.bind(view)

        val scene = Scene.getSceneForLayout(
            binding.fragmentMainRoot,
            R.layout.merge_home_screen_content,
            requireContext()
        )

        val customTransition = TransitionSet().apply {
            duration = 800
            addTransition(Slide(Gravity.BOTTOM).addTarget(R.id.recycler))
            addTransition(Slide(Gravity.TOP).addTarget(R.id.search_view))
        }

        if (isFirstAppearance) {
            TransitionManager.go(scene, customTransition)
            isFirstAppearance = false
        } else {
            scene.enter()
        }

        val mergedContentBinding =
            MergeHomeScreenContentBinding.bind(binding.fragmentMainRoot)

        // setting up the RV adapter and action on click
        val adapter = RVAdapter { item: GeneralRVType, image: ImageView ->
            openDetails(item, image)
        }

        // a separate binder for the merged content
        mergedContentBinding.recycler.adapter = adapter
        adapter.setItems(items)

        // making searchbar clickable entirely and setting the listener
        mergedContentBinding.searchView.apply {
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
        // starting postponed reenter animation when all the elements on the screen are ready
        mergedContentBinding.recycler.doOnPreDraw {
            startPostponedEnterTransition()
        }
    }

    // removing binding when done
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    // moving to the DetailsFragment carrying the data with Safe Args
    fun openDetails(item: GeneralRVType, image: ImageView) {
        val extras = FragmentNavigatorExtras(
            image to "poster_shared"
        )
        findNavController().navigate(MainFragmentDirections.actionMainToDetails(item), extras)
    }
}