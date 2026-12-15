package com.example.movieslookupmanual.fragments

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import com.example.movieslookupmanual.R
import com.example.movieslookupmanual.databinding.FragmentSelectionsBinding
import com.example.movieslookupmanual.utils.AnimationHelper

class SelectionsFragment : Fragment(R.layout.fragment_selections) {
    private var _binding: FragmentSelectionsBinding? = null
    private val binding get() = _binding!!

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentSelectionsBinding.bind(view)
        AnimationHelper.performFragmentCircularRevealAnimation(binding.root, 4)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}