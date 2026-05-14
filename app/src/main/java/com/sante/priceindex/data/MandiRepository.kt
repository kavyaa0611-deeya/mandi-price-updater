package com.sante.priceindex.data

import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.sante.priceindex.model.Category
import com.sante.priceindex.model.MandiItem
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flow

val trendHistory: Map<String, List<Double>> = mapOf(
    "onion"   to listOf(20.0, 21.0, 21.5, 22.0, 23.0, 22.5, 24.0),
    "tomato"  to listOf(22.0, 21.5, 20.0, 19.5, 19.0, 18.5, 18.0),
    "potato"  to listOf(21.0, 21.5, 21.0, 21.5, 21.0, 21.5, 21.0),
    "brinjal" to listOf(22.0, 23.0, 25.0, 26.0, 27.0, 29.0, 30.0),
    "beans"   to listOf(62.0, 60.0, 59.0, 58.5, 57.0, 56.0, 55.0),
    "carrot"  to listOf(36.0, 37.0, 37.5, 38.0, 39.0, 40.0, 40.0),
)

class MandiRepository {

    private val database = FirebaseDatabase.getInstance()
        .getReference("mandi_prices")

    fun getMandiItems(): Flow<List<MandiItem>> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val items = snapshot.children.mapNotNull { child ->
                    try {
                        val id       = child.child("id").getValue(String::class.java) ?: return@mapNotNull null
                        val name     = child.child("name").getValue(String::class.java) ?: return@mapNotNull null
                        val emoji    = child.child("emoji").getValue(String::class.java) ?: "🛒"
                        val mandi    = child.child("mandiPricePerKg").getValue(Double::class.java) ?: 0.0
                        val prev     = child.child("previousPrice").getValue(Double::class.java) ?: 0.0
                        val catStr   = child.child("category").getValue(String::class.java) ?: "VEGETABLE"
                        val category = if (catStr == "FRUIT") Category.FRUIT else Category.VEGETABLE

                        MandiItem(
                            id                = id,
                            name              = name,
                            emoji             = emoji,
                            mandiPricePerKg   = mandi,
                            previousPrice     = prev,
                            category          = category
                        )
                    } catch (e: Exception) { null }
                }
                trySend(items)
            }

            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }

        database.addValueEventListener(listener)
        awaitClose { database.removeEventListener(listener) }
    }

    fun getTrendHistory(itemId: String): List<Double> =
        trendHistory[itemId] ?: emptyList()
}