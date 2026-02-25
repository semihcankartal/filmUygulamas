package com.example.filmuygulamas.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.example.filmuygulamas.Constants
import com.example.filmuygulamas.R
import com.example.filmuygulamas.databinding.ItemCastMemberBinding // YENİ: item_cast_member.xml için binding
import com.example.filmuygulamas.model.CastMember

class CastAdapter(
    private var castMembers: List<CastMember>,
    private val onItemClick: (CastMember) -> Unit
) : RecyclerView.Adapter<CastAdapter.CastViewHolder>() {

    inner class CastViewHolder(private val binding: ItemCastMemberBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(castMember: CastMember) {
            binding.apply {
                textViewActorName.text = castMember.name
                textViewCharacterName.text = castMember.character

                castMember.profilePath?.let { path ->
                    imageViewActorPhoto.load("${Constants.IMAGE_BASE_URL_W185}$path") {
                        crossfade(true)
                        placeholder(R.drawable.ic_person_placeholder)
                        error(R.drawable.ic_person_placeholder)
                    }
                } ?: run {
                    imageViewActorPhoto.setImageResource(R.drawable.ic_person_placeholder)
                }

                root.setOnClickListener {
                    onItemClick(castMember)
                }
            }
        }
    }

    fun updateCast(newCastMembers: List<CastMember>) {
        castMembers = newCastMembers
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CastViewHolder {
        val binding = ItemCastMemberBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CastViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CastViewHolder, position: Int) {
        holder.bind(castMembers[position])
    }

    override fun getItemCount(): Int = castMembers.size
}