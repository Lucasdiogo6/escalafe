package com.luckskn.escalafe.ui.perfil

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.luckskn.escalafe.R
import com.luckskn.escalafe.databinding.ActivityPerfilBinding
import com.luckskn.escalafe.ui.login.LoginActivity

class PerfilActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPerfilBinding
    private lateinit var db: FirebaseFirestore
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPerfilBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        carregarPerfil()

        binding.btnSalvar.setOnClickListener { salvar() }
        binding.btnVoltar.setOnClickListener { finish() }
        binding.btnDeletarConta.setOnClickListener { confirmarDeletar() }
    }

    private fun carregarPerfil() {
        val uid = auth.currentUser?.uid ?: return

        db.collection("usuarios").document(uid).get()
            .addOnSuccessListener { doc ->
                if (doc.exists()) {
                    binding.etNome.setText(doc.getString("nome") ?: "")
                    binding.etFuncao.setText(doc.getString("funcao") ?: "")
                } else {
                    val dados = hashMapOf(
                        "nome" to "",
                        "email" to (auth.currentUser?.email ?: ""),
                        "funcao" to "",
                        "perfil" to "voluntario"
                    )
                    db.collection("usuarios").document(uid).set(dados)
                }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Erro ao carregar perfil", Toast.LENGTH_SHORT).show()
            }
    }

    private fun salvar() {
        val uid = auth.currentUser?.uid ?: return
        val nome = binding.etNome.text.toString().trim()
        val funcao = binding.etFuncao.text.toString().trim()

        if (nome.isEmpty() || funcao.isEmpty()) {
            Toast.makeText(this, "Preencha todos os campos", Toast.LENGTH_SHORT).show()
            return
        }

        // Busca o perfil atual antes de salvar
        db.collection("usuarios").document(uid).get()
            .addOnSuccessListener { doc ->
                val perfilAtual = doc.getString("perfil") ?: "voluntario"

                val dados = hashMapOf(
                    "nome" to nome,
                    "funcao" to funcao,
                    "email" to (auth.currentUser?.email ?: ""),
                    "perfil" to perfilAtual // mantém o perfil original
                )

                db.collection("usuarios").document(uid).set(dados)
                    .addOnSuccessListener {
                        Toast.makeText(this, "Perfil salvo!", Toast.LENGTH_SHORT).show()
                        finish()
                    }
                    .addOnFailureListener {
                        Toast.makeText(this, "Erro ao salvar", Toast.LENGTH_SHORT).show()
                    }
            }
    }

    private fun confirmarDeletar() {
        val dialog = AlertDialog.Builder(this)
            .setTitle("Deletar conta")
            .setMessage("Tem certeza? Essa ação não pode ser desfeita. Sua conta e dados serão removidos permanentemente.")
            .setPositiveButton("Deletar") { _, _ -> deletarConta() }
            .setNegativeButton("Cancelar", null)
            .create()

        dialog.show()

        dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            .setTextColor(resources.getColor(android.R.color.holo_red_light, theme))
        dialog.getButton(AlertDialog.BUTTON_NEGATIVE)
            .setTextColor(resources.getColor(R.color.marrom_medio, theme))
    }

    private fun deletarConta() {
        val uid = auth.currentUser?.uid ?: return
        val user = auth.currentUser ?: return

        db.collection("usuarios").document(uid).delete()
            .addOnSuccessListener {
                user.delete()
                    .addOnSuccessListener {
                        Toast.makeText(this, "Conta deletada.", Toast.LENGTH_SHORT).show()
                        startActivity(Intent(this, LoginActivity::class.java))
                        finish()
                    }
                    .addOnFailureListener {
                        Toast.makeText(this, "Erro ao deletar conta. Faça login novamente e tente de novo.", Toast.LENGTH_LONG).show()
                    }
            }
    }
}