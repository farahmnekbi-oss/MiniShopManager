package com.example.minishopmanager

import android.content.ContentValues
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ImageView
import android.widget.ListView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONObject

data class Produit(val nom: String, val prix: Int, val image: String)

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val listView = findViewById<ListView>(R.id.listViewproduct)
        val btnPanier = findViewById<Button>(R.id.btnPanier)

        val produits = lireProduitsDepuisJSON()
        val noms = produits.map { it.nom }

        val adapter = object : ArrayAdapter<String>(
            this, R.layout.item_produit, R.id.tvNomProduit, noms
        ) {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                val view = super.getView(position, convertView, parent)
                val resId = resources.getIdentifier(
                    produits[position].image, "drawable", packageName
                )
                view.findViewById<ImageView>(R.id.imgProduit).setImageResource(
                    if (resId != 0) resId else android.R.drawable.ic_menu_gallery
                )
                return view
            }
        }
        listView.adapter = adapter

        // Clic produit : Toast + insertion dans panier
        listView.setOnItemClickListener { _, _, position, _ ->
            val p = produits[position]
            Toast.makeText(this, "${p.nom} ajouté au panier", Toast.LENGTH_SHORT).show()

            val db = DBHelper(this).writableDatabase
            val values = ContentValues().apply {
                put("nom", p.nom)
                put("prix", p.prix)
            }
            db.insert("panier", null, values)
            db.close()
        }

        // Bouton : ouvrir la page panier
        btnPanier.setOnClickListener {
            startActivity(Intent(this, PanierActivity::class.java))
        }
    }

    private fun lireProduitsDepuisJSON(): ArrayList<Produit> {
        val liste = ArrayList<Produit>()
        val json = assets.open("produits.json").bufferedReader().use { it.readText() }
        val array = JSONObject(json).getJSONArray("produits")
        for (i in 0 until array.length()) {
            val p = array.getJSONObject(i)
            liste.add(Produit(p.getString("nom"), p.getInt("prix"), p.getString("image")))
        }
        return liste
    }
}