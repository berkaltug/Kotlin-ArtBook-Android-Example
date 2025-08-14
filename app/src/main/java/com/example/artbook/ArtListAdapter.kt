package com.example.artbook

import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.artbook.databinding.RecyclerRowBinding

class ArtListAdapter(val artList:ArrayList<Art>): RecyclerView.Adapter<ArtListAdapter.ArtHolder>() {
    class ArtHolder(val binding:RecyclerRowBinding):RecyclerView.ViewHolder(binding.root){

    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ArtHolder {
        val binding=RecyclerRowBinding.inflate(LayoutInflater.from(parent.context),parent,false)
        return ArtHolder(binding)
    }

    override fun getItemCount(): Int {
        return artList.size
    }

    override fun onBindViewHolder(holder: ArtHolder, position: Int) {
        holder.binding.textView.text=artList[position].name
        holder.itemView.setOnClickListener { it->
            val intent= Intent(holder.itemView.context,AddArtActivity::class.java)
            intent.putExtra("for","view")
            intent.putExtra("id",artList[position].id)
            holder.itemView.context.startActivity(intent)
        }
    }
}