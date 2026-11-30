package com.example.minishopmanager

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class PanierActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_panier)

        val listView = findViewById<ListView>(R.id.listViewPanier)
        val tvTotal = findViewById<TextView>(R.id.tvTotal)
        val btnVider = findViewById<Button>(R.id.btnVider)

        val lignes = ArrayList<String>()
        val adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, lignes)
        listView.adapter = adapter

        fun charger() {
            lignes.clear()
            var total = 0
            val db = DBHelper(this).readableDatabase
            val c = db.rawQuery("SELECT nom, prix FROM panier", null)
            while (c.moveToNext()) {
                val nom = c.getString(0)
                val prix = c.getInt(1)
                lignes.add("$nom - $prix DT")
                total += prix
            }
            c.close()
            db.close()
            adapter.notifyDataSetChanged()
            tvTotal.text = "Total : $total DT"
        }

        charger()

        btnVider.setOnClickListener {
            val db = DBHelper(this).writableDatabase
            db.delete("panier", null, null)
            db.close()
            charger()
            Toast.makeText(this, "Panier vidé", Toast.LENGTH_SHORT).show()
        }
    }
}