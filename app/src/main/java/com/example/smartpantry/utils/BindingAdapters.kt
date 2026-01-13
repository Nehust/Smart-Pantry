package com.example.smartpantry.utils

import android.widget.ImageView
import androidx.databinding.BindingAdapter
import com.bumptech.glide.Glide
import com.example.smartpantry.R

@BindingAdapter("imageUrl")
fun bindImage(view: ImageView, url: String?) {
    if (!url.isNullOrEmpty()) {
        Glide.with(view.context)
            .load(url)
            .placeholder(R.drawable.ic_launcher_foreground)
            .error(R.drawable.ic_launcher_background)
            .into(view)
    } else {
        view.setImageResource(R.drawable.ic_launcher_foreground)
    }
}