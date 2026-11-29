package com.example.ayoub

import android.content.ContentValues
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class SQLiteActivity : AppCompatActivity() {

    private lateinit var admin: AdminSQLiteOpenHelper
    private lateinit var etNombreBatallon: EditText
    private lateinit var etNumeroSoldados: EditText
    private lateinit var tvConsolaBD: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sqlite)

        admin = AdminSQLiteOpenHelper(this)
        etNombreBatallon = findViewById(R.id.etNombreBatallon)
        etNumeroSoldados = findViewById(R.id.etNumeroSoldados)
        tvConsolaBD = findViewById(R.id.tvConsolaBD)

        findViewById<Button>(R.id.btnRegistrar).setOnClickListener { registrarBatallon() }
        findViewById<Button>(R.id.btnLicenciar).setOnClickListener { licenciarBatallon() }
        findViewById<Button>(R.id.btnRevista).setOnClickListener { pasarRevista() }
    }

    private fun registrarBatallon() {
        val nombre = etNombreBatallon.text.toString().trim()

        if (nombre.isEmpty()) {
            etNombreBatallon.error = "Introduce el nombre del batallón"
            etNombreBatallon.requestFocus()
            return
        }

        val soldados = try {
            etNumeroSoldados.text.toString().trim().toInt()
        } catch (e: NumberFormatException) {
            etNumeroSoldados.error = "Introduce un número de soldados válido"
            etNumeroSoldados.requestFocus()
            return
        }

        val registro = ContentValues().apply {
            put("nombre", nombre)
            put("soldados", soldados)
        }

        val db = admin.writableDatabase
        try {
            db.insertWithOnConflict("batallones", null, registro, SQLiteDatabase.CONFLICT_REPLACE)
            limpiarCampos()
            mostrarAviso("Batallón registrado en el censo")
        } finally {
            db.close()
        }
    }

    private fun licenciarBatallon() {
        val nombre = etNombreBatallon.text.toString().trim()

        if (nombre.isEmpty()) {
            etNombreBatallon.error = "Indica qué batallón quieres licenciar"
            etNombreBatallon.requestFocus()
            return
        }

        val db = admin.writableDatabase
        try {
            val borrados = db.delete("batallones", "nombre = ?", arrayOf(nombre))
            if (borrados > 0) {
                limpiarCampos()
                mostrarAviso("Batallón licenciado")
            } else {
                etNombreBatallon.error = "No existe ningún batallón con ese nombre"
            }
        } finally {
            db.close()
        }
    }

    private fun pasarRevista() {
        val db = admin.readableDatabase
        var cursor: Cursor? = null
        try {
            cursor = db.rawQuery("SELECT nombre, soldados FROM batallones ORDER BY soldados DESC", null)
            val listado = StringBuilder()

            if (cursor.moveToFirst()) {
                do {
                    val nombre = cursor.getString(0)
                    val soldados = cursor.getInt(1)
                    listado.appendLine("$nombre: $soldados soldados")
                } while (cursor.moveToNext())
            } else {
                listado.append("No hay batallones registrados")
            }

            tvConsolaBD.text = listado.toString()
            limpiarCampos()
        } finally {
            cursor?.close()
            db.close()
        }
    }

    private fun limpiarCampos() {
        etNombreBatallon.text.clear()
        etNumeroSoldados.text.clear()
        etNombreBatallon.error = null
        etNumeroSoldados.error = null
    }

    private fun mostrarAviso(mensaje: String) {
        Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show()
    }
}
