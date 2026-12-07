package com.example.finaltask



import android.graphics.Color
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ChatMessageAdapter(
    private val list: List<ChatMessage>,
    private val myUid: String
) : RecyclerView.Adapter<ChatMessageAdapter.VH>() {

    class VH(view: View) : RecyclerView.ViewHolder(view) {
        val tvMessage: TextView = view.findViewById(R.id.tvMessage)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_chat_message, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val msg = list[position]
        holder.tvMessage.text = msg.text

        val params = holder.tvMessage.layoutParams as LinearLayout.LayoutParams
        if (msg.senderId == myUid) {
            // Meri message: right side
            params.gravity = Gravity.END
            holder.tvMessage.setBackgroundColor(Color.parseColor("#37474F"))
            holder.tvMessage.setTextColor(Color.WHITE)
        } else {
            // Samne wale ki message: left side
            params.gravity = Gravity.START
            holder.tvMessage.setBackgroundColor(Color.parseColor("#E0E0E0"))
            holder.tvMessage.setTextColor(Color.BLACK)
        }
        holder.tvMessage.layoutParams = params
    }

    override fun getItemCount() = list.size
}