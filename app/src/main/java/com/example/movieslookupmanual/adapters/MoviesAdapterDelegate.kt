package com.example.movieslookupmanual.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.example.movieslookupmanual.data.FilmData
import com.example.movieslookupmanual.data.GeneralRVType
import com.example.movieslookupmanual.databinding.RvItemFilmDataBinding
import com.hannesdorfmann.adapterdelegates4.AbsListItemAdapterDelegate

class MoviesAdapterDelegate(private val onItemClick: (FilmData, ImageView) -> Unit) :
    AbsListItemAdapterDelegate<FilmData, GeneralRVType, MoviesAdapterDelegate.MoviesVH>() {
    override fun isForViewType(item: GeneralRVType, list: List<GeneralRVType?>, pos: Int): Boolean {
        return item is FilmData
    }

    override fun onCreateViewHolder(parent: ViewGroup): MoviesVH {
        val binding = RvItemFilmDataBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return MoviesVH(binding)
    }

    override fun onBindViewHolder(dataClass: FilmData, vh: MoviesVH, payloads: List<Any?>) {
        vh.binding.apply {
            moviesIcon.setImageResource(dataClass.poster)
            moviesTitleText.text = dataClass.title
            yearsText.text = dataClass.year.toString()
            descText.text = dataClass.desc
            moviesIcon.transitionName = "poster_${dataClass.id}"
            root.setOnClickListener {
                onItemClick(dataClass, moviesIcon)
            }
        }
    }

    class MoviesVH(
        val binding: RvItemFilmDataBinding
    ) : RecyclerView.ViewHolder(binding.root)
}