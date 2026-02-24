package com.projectpilot.ai.ui.project

import android.view.Gravity
import android.view.LayoutInflater
import android.view.ViewGroup
import android.view.View
import android.widget.LinearLayout
import androidx.recyclerview.widget.RecyclerView
import com.projectpilot.ai.R
import com.projectpilot.ai.databinding.ItemChatMessageBinding
import com.projectpilot.ai.data.model.ChatMessage

class ChatAdapter : RecyclerView.Adapter<ChatAdapter.ChatViewHolder>() {

    private val messages = mutableListOf<ChatMessage>()

    fun submitList(newMessages: List<ChatMessage>) {
        messages.clear()
        messages.addAll(newMessages)
        notifyDataSetChanged()
    }

    fun addMessage(message: ChatMessage) {
        messages.add(message)
        notifyItemInserted(messages.size - 1)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChatViewHolder {
        val binding = ItemChatMessageBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ChatViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ChatViewHolder, position: Int) {
        holder.bind(messages[position])
    }

    override fun getItemCount(): Int = messages.size

    inner class ChatViewHolder(private val binding: ItemChatMessageBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(message: ChatMessage) {
            binding.tvMessage.text = message.message
            
            val params = binding.messageCard.layoutParams
            if (params is LinearLayout.LayoutParams) {
                params.gravity = if (message.isUser) Gravity.END else Gravity.START
                binding.messageCard.layoutParams = params
            }
            
            if (message.isUser) {
                binding.messageCard.setCardBackgroundColor(binding.root.context.getColor(R.color.accent))
                binding.tvMessage.setTextColor(binding.root.context.getColor(R.color.white))
            } else {
                binding.messageCard.setCardBackgroundColor(binding.root.context.getColor(R.color.surface))
                binding.tvMessage.setTextColor(binding.root.context.getColor(R.color.text_primary))
            }
        }
    }
}
