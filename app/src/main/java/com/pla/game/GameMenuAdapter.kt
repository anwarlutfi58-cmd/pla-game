package com.pla.game

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.TextView

/** Adapter daftar menu gaya WhatsApp: satu baris satu permainan, dibaca TalkBack sebagai satu pengumuman utuh. */
class GameMenuAdapter(
    private val context: Context,
    private val items: List<GameMenuItem>,
    private val onItemOpen: (GameMenuItem) -> Unit
) : BaseAdapter() {
    override fun getCount(): Int = items.size
    override fun getItem(position: Int): GameMenuItem = items[position]
    override fun getItemId(position: Int): Long = position.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val view = convertView ?: LayoutInflater.from(context).inflate(R.layout.item_game, parent, false)
        val item = items[position]
        val txtTitle = view.findViewById<TextView>(R.id.itemGameTitle)
        val txtDesc = view.findViewById<TextView>(R.id.itemGameDesc)
        txtTitle.text = item.title
        txtDesc.text = item.description
        // Satu pengumuman utuh untuk TalkBack pada seluruh baris.
        view.contentDescription = "${item.title}, ${item.description}, ketuk dua kali untuk membuka"
        txtTitle.importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
        txtDesc.importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
        view.isFocusable = true
        // WAJIB agar baris bisa diaktifkan TalkBack: ketuk-dua-kali TalkBack
        // mengirim ACTION_CLICK ke view baris ini sendiri (performClick),
        // BUKAN sentuhan fisik ke ListView — jadi baris harus clickable dan
        // punya OnClickListener sendiri yang langsung membuka permainan.
        // (Tanpa ini, OnItemClickListener ListView tidak pernah terpicu dan
        // menu hanya seperti daftar yang tidak bisa dipencet.)
        view.isClickable = true
        view.setOnClickListener { onItemOpen(item) }
        return view
    }
}
