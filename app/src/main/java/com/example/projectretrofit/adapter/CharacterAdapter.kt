package com.example.projectretrofit.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.projectretrofit.R
import com.example.projectretrofit.data.Character
import com.example.projectretrofit.databinding.CharacterBinding
import com.example.projectretrofit.utils.TraductorDatos

/**
 * Adapter del catalogo. ListAdapter + DiffUtil calculan que tarjetas cambiaron
 * y solo redibujan esas (util al filtrar con el buscador).
 */
class CharacterAdapter(
    private val onClick: (Character) -> Unit
) : ListAdapter<Character, CharacterAdapter.CharacterViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CharacterViewHolder {
        val binding = CharacterBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CharacterViewHolder(binding, onClick)
    }

    override fun onBindViewHolder(holder: CharacterViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class CharacterViewHolder(
        private val binding: CharacterBinding,
        private val onClick: (Character) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(personaje: Character) {
            val context = binding.root.context
            val noDisponible = context.getString(R.string.dato_no_disponible)

            binding.txtNombre.text = personaje.nombre
            binding.txtRaza.text = TraductorDatos.raza(context, personaje.raza)
            binding.txtKi.text = context.getString(R.string.item_ki, personaje.ki ?: noDisponible)
            binding.imgPersonaje.contentDescription =
                context.getString(R.string.foto_personaje_desc, personaje.nombre)

            Glide.with(binding.imgPersonaje)
                .load(personaje.imagen)
                .placeholder(R.drawable.ic_logo)
                .error(R.drawable.ic_logo)
                .into(binding.imgPersonaje)

            binding.root.setOnClickListener { onClick(personaje) }
        }
    }

    private object DiffCallback : DiffUtil.ItemCallback<Character>() {
        override fun areItemsTheSame(oldItem: Character, newItem: Character) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Character, newItem: Character) = oldItem == newItem
    }
}
