package com.luckskn.escalafe.ui.escala

import android.app.AlertDialog
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FirebaseFirestore
import com.luckskn.escalafe.R
import com.luckskn.escalafe.databinding.ActivityNovaEscalaBinding

class NovaEscalaActivity : AppCompatActivity() {

    private lateinit var binding: ActivityNovaEscalaBinding
    private lateinit var db: FirebaseFirestore
    private var escalaId: String? = null

    private val voluntariosMap = mutableMapOf<String, String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityNovaEscalaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = FirebaseFirestore.getInstance()
        escalaId = intent.getStringExtra("escalaId")

        if (escalaId != null) {
            binding.tvTitulo.text = "Editar Escala"
            carregarEscala(escalaId!!)
        }

        carregarVoluntarios()

        binding.btnSalvar.setOnClickListener { confirmarSalvar() }
        binding.btnCancelar.setOnClickListener { finish() }
    }

    private fun carregarVoluntarios() {
        db.collection("usuarios").get()
            .addOnSuccessListener { snapshot ->
                val nomes = snapshot.documents.mapNotNull { doc ->
                    val nome = doc.getString("nome") ?: return@mapNotNull null
                    val uid = doc.id
                    voluntariosMap[nome] = uid
                    nome
                }

                val adapter = ArrayAdapter(this, R.layout.item_dropdown, nomes)
                (binding.etVoluntario as? AutoCompleteTextView)?.setAdapter(adapter)
            }
    }

    private fun confirmarSalvar() {
        val data = binding.etData.text.toString().trim()
        val funcao = binding.etFuncao.text.toString().trim()
        val voluntarioNome = binding.etVoluntario.text.toString().trim()

        if (data.isEmpty() || funcao.isEmpty() || voluntarioNome.isEmpty()) {
            Toast.makeText(this, "Preencha todos os campos", Toast.LENGTH_SHORT).show()
            return
        }

        val mensagem = if (escalaId != null)
            "Confirma a alteração da escala de $voluntarioNome em $data?"
        else
            "Confirma o envio da escala de $voluntarioNome para $funcao em $data?"

        val dialog = AlertDialog.Builder(this)
            .setTitle("Confirmar escala")
            .setMessage(mensagem)
            .setPositiveButton("Confirmar") { _, _ ->
                val uid = voluntariosMap[voluntarioNome]
                salvar(data, funcao, voluntarioNome, uid ?: "")
            }
            .setNegativeButton("Cancelar", null)
            .create()

        dialog.show()
        dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            .setTextColor(resources.getColor(R.color.dourado, theme))
        dialog.getButton(AlertDialog.BUTTON_NEGATIVE)
            .setTextColor(resources.getColor(R.color.marrom_medio, theme))
    }

    private fun salvar(data: String, funcao: String, voluntario: String, voluntarioUid: String) {
        val escala = hashMapOf(
            "data" to data,
            "funcao" to funcao,
            "voluntario" to voluntario,
            "voluntarioUid" to voluntarioUid,
            "status" to "pendente"
        )

        if (escalaId != null) {
            db.collection("escalas").document(escalaId!!).set(escala)
                .addOnSuccessListener {
                    Toast.makeText(this, "Escala atualizada!", Toast.LENGTH_SHORT).show()
                    finish()
                }
        } else {
            db.collection("escalas").add(escala)
                .addOnSuccessListener {
                    Toast.makeText(this, "Escala salva!", Toast.LENGTH_SHORT).show()
                    finish()
                }
        }
    }

    private fun carregarEscala(id: String) {
        db.collection("escalas").document(id).get()
            .addOnSuccessListener { doc ->
                binding.etData.setText(doc.getString("data"))
                binding.etFuncao.setText(doc.getString("funcao"))
                binding.etVoluntario.setText(doc.getString("voluntario"))
            }
    }
}