package com.example.movieslookupmanual.adapters

import android.media.Image
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.example.movieslookupmanual.R
import com.example.movieslookupmanual.data.GeneralRVType
import com.example.movieslookupmanual.data.SeriesData
import com.example.movieslookupmanual.databinding.RvItemSeriesDataBinding
import com.hannesdorfmann.adapterdelegates4.AbsListItemAdapterDelegate

class SeriesAdapterDelegate(private val onItemClick: (SeriesData, ImageView) -> Unit) :
    AbsListItemAdapterDelegate<SeriesData, GeneralRVType, SeriesAdapterDelegate.SeriesVH>() {
    override fun isForViewType(item: GeneralRVType, list: List<GeneralRVType?>, pos: Int): Boolean {
        return item is SeriesData
    }

    override fun onCreateViewHolder(parent: ViewGroup): SeriesVH {
        val binding = RvItemSeriesDataBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return SeriesVH(binding)
    }

    override fun onBindViewHolder(dataClass: SeriesData, vh: SeriesVH, payloads: List<Any?>) {
        vh.binding.apply {
            seriesIcon.setImageResource(dataClass.poster)
            seriesTitleText.text = dataClass.title
            yearsText.text = dataClass.years
            seasonsText.text =
                seasonsText.context.resources.getQuantityString(
                    R.plurals.seasons,
                    dataClass.seasons,
                    dataClass.seasons
                )
            seriesIcon.transitionName = "poster_${dataClass.id}"
            root.setOnClickListener {
                onItemClick(dataClass, seriesIcon)
            }
        }
    }

    class SeriesVH(val binding: RvItemSeriesDataBinding) : RecyclerView.ViewHolder(binding.root)
}