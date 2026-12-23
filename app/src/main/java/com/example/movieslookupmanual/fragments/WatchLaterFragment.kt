package com.example.movieslookupmanual.fragments

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import com.example.movieslookupmanual.R
import com.example.movieslookupmanual.databinding.FragmentWatchLaterBinding
import com.example.movieslookupmanual.utils.AnimationHelper

class WatchLaterFragment : Fragment(R.layout.fragment_watch_later) {
    private var _binding: FragmentWatchLaterBinding? = null
    private val binding get() = _binding!!

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentWatchLaterBinding.bind(view)
        AnimationHelper.performFragmentCircularRevealAnimation(binding.root, 3)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}