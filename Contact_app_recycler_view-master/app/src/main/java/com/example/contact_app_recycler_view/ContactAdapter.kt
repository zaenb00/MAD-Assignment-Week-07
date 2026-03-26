package com.example.contact_app_recycler_view

import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ContactAdapter(
    private val listener: OnContactActionListener
) : RecyclerView.Adapter<ContactAdapter.ContactViewHolder>() {

    private val allContacts = mutableListOf<Contact>()
    private var displayedContacts = mutableListOf<Contact>()
    private var currentQuery = ""
    private var isSorted = false

    private val avatarColors = intArrayOf(
        0xFFF44336.toInt(), 0xFFE91E63.toInt(), 0xFF9C27B0.toInt(),
        0xFF3F51B5.toInt(), 0xFF2196F3.toInt(), 0xFF009688.toInt(),
        0xFF4CAF50.toInt(), 0xFFFF5722.toInt(), 0xFF795548.toInt(),
        0xFF607D8B.toInt()
    )

    interface OnContactActionListener {
        fun onItemClick(contact: Contact)
        fun onEditClick(contact: Contact)
        fun onDeleteClick(contact: Contact)
    }

    class ContactViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvProfileInitial: TextView = itemView.findViewById(R.id.tvProfileInitial)
        val tvContactName: TextView = itemView.findViewById(R.id.tvContactName)
        val tvContactPhone: TextView = itemView.findViewById(R.id.tvContactPhone)
        val btnEdit: Button = itemView.findViewById(R.id.btnEdit)
        val btnDelete: Button = itemView.findViewById(R.id.btnDelete)
    }

    // ── Public API ─────────────────────────────────────────────────────────────

    fun setContacts(contacts: List<Contact>) {
        allContacts.clear()
        allContacts.addAll(contacts)
        refresh()
    }

    fun addContact(contact: Contact) {
        allContacts.add(contact)
        refresh()
    }

    fun updateContact(contact: Contact, newName: String, newPhone: String) {
        contact.name = newName
        contact.phone = newPhone
        refresh()
    }

    fun removeContact(contact: Contact) {
        allContacts.remove(contact)
        refresh()
    }

    /** Call this from the SearchView listener */
    fun filter(query: String) {
        currentQuery = query.trim()
        refresh()
    }

    /** Toggles A-Z sort on/off. Returns true if sorting is now active. */
    fun toggleSort(): Boolean {
        isSorted = !isSorted
        refresh()
        return isSorted
    }

    // ── RecyclerView overrides ─────────────────────────────────────────────────

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ContactViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.activity_item_contact, parent, false)
        return ContactViewHolder(view)
    }

    override fun onBindViewHolder(holder: ContactViewHolder, position: Int) {
        val contact = displayedContacts[position]

        // Name & phone
        holder.tvContactName.text = contact.name
        holder.tvContactPhone.text = contact.phone

        // Profile avatar: first letter + unique colour
        val initial = contact.name.firstOrNull()?.uppercaseChar()?.toString() ?: "?"
        holder.tvProfileInitial.text = initial
        val color = avatarColors[contact.name.length % avatarColors.size]
        (holder.tvProfileInitial.background as? GradientDrawable)?.setColor(color)

        // Listeners — pass the Contact object so MainActivity always has the right reference
        holder.itemView.setOnClickListener { listener.onItemClick(contact) }
        holder.btnEdit.setOnClickListener { listener.onEditClick(contact) }
        holder.btnDelete.setOnClickListener { listener.onDeleteClick(contact) }
    }

    override fun getItemCount(): Int = displayedContacts.size

    // ── Internal helpers ───────────────────────────────────────────────────────

    private fun refresh() {
        var result = if (currentQuery.isEmpty()) {
            allContacts.toMutableList()
        } else {
            allContacts.filter { contact ->
                contact.name.contains(currentQuery, ignoreCase = true)
            }.toMutableList()
        }

        if (isSorted) {
            result = result.sortedBy { it.name.lowercase() }.toMutableList()
        }

        displayedContacts = result
        notifyDataSetChanged()
    }
}