package com.example.movieslookupmanual.fragments

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.animation.AnimationUtils
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.core.view.doOnPreDraw
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.navArgs
import androidx.transition.ChangeBounds
import androidx.transition.ChangeImageTransform
import androidx.transition.ChangeTransform
import androidx.transition.Fade
import androidx.transition.TransitionSet
import com.bumptech.glide.Glide
import com.example.movieslookupmanual.R
import com.example.movieslookupmanual.databinding.FragmentDetailsBinding
import com.google.android.material.snackbar.Snackbar

class DetailsFragment : Fragment(R.layout.fragment_details) {
    private var _binding: FragmentDetailsBinding? = null
    private val binding get() = _binding!!

    private val args: DetailsFragmentArgs by navArgs()

    // shared element transition and other contents appearance animation with delay
    init {
        sharedElementEnterTransition = TransitionSet().apply {
            addTransition(ChangeBounds())
            addTransition(ChangeTransform())
            addTransition(ChangeImageTransform())
            ordering = TransitionSet.ORDERING_TOGETHER
            duration = 500L
        }
        enterTransition = Fade(Fade.IN).apply {
            startDelay = 500L
            duration = 300L
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentDetailsBinding.bind(view)

        // getting the parcelized object from Safe Args
        val item = args.item

        // displaying data in the Views
        binding.detailsDescription.text = item.desc
        binding.detailsToolbar.title = item.title
        // setting the image to the View with Glide
        Glide.with(binding.detailsPoster)
            .load(item.poster)
            .centerCrop()
            .into(binding.detailsPoster)

        // setting FAB icon and on click reaction
        binding.detailsFabFavorites.apply {
            setImageResource(
                if (item.isFav) R.drawable.ic_heart_full else R.drawable.ic_heart_empty
            )
            setOnClickListener {
                if (!item.isFav) {
                    setImageResource(R.drawable.ic_heart_full)
                    item.isFav = true
                    setSnackBar(
                        binding.detailsToolbar,
                        getString(R.string.added_to_fav)
                    )
                    {
                        item.isFav = false
                        binding.detailsFabFavorites.setImageResource(R.drawable.ic_heart_empty)
                        Toast.makeText(
                            requireContext(),
                            R.string.removed_from_fav,
                            Toast.LENGTH_SHORT
                        ).show()
                    }.show()
                } else {
                    setImageResource(R.drawable.ic_heart_empty)
                    item.isFav = false
                }
            }
        }

        // setting toolbar's title color in expanded and collapsed states
        binding.toolbarLayout.apply {
            setExpandedTitleColor(
                ContextCompat.getColor(
                    requireContext(),
                    R.color.white_day_night
                )
            )
            setCollapsedTitleTextColor(
                ContextCompat.getColor(
                    requireContext(),
                    R.color.white_day_night
                )
            )
        }

        // setting up share FAB with a text
        binding.detailsFabShare.setOnClickListener {
            val intent = Intent(Intent.ACTION_SEND).apply {
                putExtra(
                    Intent.EXTRA_TEXT,
                    getString(R.string.check_it_out, item.title, item.desc)
                )
                type = "text/plain"
            }
            startActivity(Intent.createChooser(intent, getString(R.string.share_via)))
        }


        // on click snackbars created via my custom method setSnackBar
        binding.detailsToolbar.setOnMenuItemClickListener {
            when (it.itemId) {
                R.id.details_favourites -> setSnackBar(
                    binding.detailsToolbar,
                    getString(R.string.added_to_fav)
                )
                    .show()

                R.id.details_for_later -> setSnackBar(
                    binding.detailsToolbar,
                    getString(R.string.saved_for_later)
                ).show()

                R.id.details_selections -> setSnackBar(
                    binding.detailsToolbar,
                    getString(R.string.saved_for_later)
                ).show()
            }
            true
        }

        // on create little animation for the box
        val giftBoxAnimation =
            AnimationUtils.loadAnimation(requireContext(), R.anim.gift_box_popping)
        binding.bottomSheetDetails.giftBox.startAnimation(giftBoxAnimation)

        // on click bottom sheet with a link to Google Play
        binding.bottomSheetDetails.rateUsImg.setOnClickListener {
            val intent = Intent(Intent.ACTION_VIEW, getString(R.string.link_to_google_play).toUri())
            startActivity(intent)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null }

    /* temporary method that prepares the snackbar and sets a default 'Cancel' toast - most probably
    will have to change this when actual actions on click will be implemented */
    private fun setSnackBar(
        parent: View, message: String, onUndo: () -> Unit = {
            Toast.makeText(
                requireContext(),
                R.string.undone,
                Toast.LENGTH_SHORT
            ).show()
        }
    ): Snackbar {
        val snackbar = Snackbar.make(parent, message, Snackbar.LENGTH_SHORT)
        snackbar.apply {
            // default toast on click
            setAction(R.string.undo) {
                onUndo()
            }
            // white button color
            setActionTextColor(
                ContextCompat.getColor(
                    requireContext(),
                    R.color.white_day_night
                )
            )
        }
        return snackbar
    }
}