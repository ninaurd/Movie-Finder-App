package com.example.movieslookupmanual.fragments

import android.os.Bundle
import android.view.View
import android.widget.ImageView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.movieslookupmanual.R
import com.example.movieslookupmanual.adapters.RVAdapter
import com.example.movieslookupmanual.data.GeneralRVType
import com.example.movieslookupmanual.databinding.FragmentFavBinding
import com.example.movieslookupmanual.utils.AnimationHelper

class FavFragment : Fragment(R.layout.fragment_fav) {

    private lateinit var myAdapter: RVAdapter
    private var _binding: FragmentFavBinding? = null
    private val binding get() = _binding!!

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentFavBinding.bind(view)

        AnimationHelper.performFragmentCircularRevealAnimation(binding.root, 2)

        // preparing an empty list for the favourites
        val favList: List<GeneralRVType> = emptyList()

        // setting up the adapter
        binding.favRecycler.apply {
            myAdapter =
                RVAdapter { item: GeneralRVType ->
                    findNavController().navigate(FavFragmentDirections.actionFavToDetails(item))
                }
            adapter = myAdapter
        }
        //Кладем нашу БД в RV
        myAdapter.setItems(favList)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}