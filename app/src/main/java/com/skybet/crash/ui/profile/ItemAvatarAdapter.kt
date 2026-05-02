package com.skybet.crash.ui.profile

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.skybet.crash.data.model.ItemAvatar
import com.skybet.crash.databinding.ItemAvatarBinding

class ItemAvatarAdapter(
    private val selectAvatar: (Int) -> Unit
) :
    androidx.recyclerview.widget.ListAdapter<ItemAvatar, ItemAvatarAdapter.ViewHolder>(
        DiffCallback
    ) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemAvatarBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding, selectAvatar, parent.context)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item: ItemAvatar = currentList[position]
        holder.bind(item)
    }

    class ViewHolder(
        private val binding: ItemAvatarBinding,
        private val selectAvatar: (Int) -> Unit,
        private val context: Context
    ) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: ItemAvatar) {
            binding.apply {
                iconCheck.isVisible = item.isSelected
                if (item.isSelected) {
                    avatar.setImageBitmap(toGrayscale(item.avatar))
                } else {
                    avatar.setImageResource(item.avatar)
                }
                avatar.setOnClickListener {
                    selectAvatar(item.avatar)
                    avatar.setOnClickListener(null)
                }
            }
        }

        private fun toGrayscale(originalImageResources: Int): Bitmap {
            val originalBitmap =
                BitmapFactory.decodeResource(context.resources, originalImageResources)
            val width = originalBitmap.width
            val height = originalBitmap.height

            val bwBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bwBitmap)
            val paint = Paint()

            val colorMatrix = ColorMatrix()
            colorMatrix.setSaturation(0f) // Set saturation to 0 for grayscale

            val colorMatrixFilter = ColorMatrixColorFilter(colorMatrix)
            paint.colorFilter = colorMatrixFilter

            canvas.drawBitmap(originalBitmap, 0f, 0f, paint)

            return bwBitmap
        }
    }

    companion object DiffCallback : DiffUtil.ItemCallback<ItemAvatar>() {

        override fun areItemsTheSame(
            oldItem: ItemAvatar,
            newItem: ItemAvatar
        ): Boolean {
            return oldItem.avatar == newItem.avatar
        }

        override fun areContentsTheSame(
            oldItem: ItemAvatar,
            newItem: ItemAvatar
        ): Boolean {
            return oldItem == newItem
        }
    }
}