package com.luckskn.escalafe.ui.login

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.luckskn.escalafe.R
import com.luckskn.escalafe.databinding.ActivityLoginBinding
import com.luckskn.escalafe.ui.cadastro.CadastroActivity
import com.luckskn.escalafe.ui.escala.AdminActivity
import com.luckskn.escalafe.ui.escala.VoluntarioActivity

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        if (auth.currentUser != null) {
            irParaEscala()
        }

        binding.btnEntrar.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            val senha = binding.etSenha.text.toString().trim()

            if (email.isEmpty() || senha.isEmpty()) {
                Toast.makeText(this, "Preencha todos os campos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            auth.signInWithEmailAndPassword(email, senha)
                .addOnSuccessListener {
                    val uid = auth.currentUser?.uid ?: return@addOnSuccessListener
                    db.collection("usuarios").document(uid).get()
                        .addOnSuccessListener { doc ->
                            val nome = doc.getString("nome")?.split(" ")?.first() ?: ""
                            Toast.makeText(this, "Bem-vindo(a) de volta, $nome! 🙏", Toast.LENGTH_LONG).show()
                            irParaEscala()
                        }
                }
                .addOnFailureListener {
                    Toast.makeText(this, "E-mail ou senha incorretos", Toast.LENGTH_SHORT).show()
                }
        }

        binding.btnCadastro.setOnClickListener {
            startActivity(Intent(this, CadastroActivity::class.java))
        }

        binding.tvEsqueciSenha.setOnClickListener {
            mostrarDialogRecuperacao()
        }
    }

    private fun mostrarDialogRecuperacao() {
        val input = EditText(this).apply {
            hint = "Digite seu e-mail"
            inputType = android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
            setTextColor(resources.getColor(R.color.marrom_escuro, theme))
            setHintTextColor(resources.getColor(R.color.marrom_medio, theme))
            background.setTint(resources.getColor(R.color.dourado, theme))
            setPadding(48, 32, 48, 32)
        }

        val container = android.widget.LinearLayout(this).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            setPadding(48, 16, 48, 0)
            setBackgroundColor(resources.getColor(R.color.bege, theme))
            addView(input)
        }

        val dialog = AlertDialog.Builder(this, R.style.DialogClaro)
            .setTitle("Recuperar senha")
            .setMessage("Informe seu e-mail para receber o link de redefinição.")
            .setView(container)
            .setPositiveButton("Enviar") { _, _ ->
                val email = input.text.toString().trim()
                if (email.isEmpty()) {
                    Toast.makeText(this, "Digite seu e-mail", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                enviarEmailRecuperacao(email)
            }
            .setNegativeButton("Cancelar", null)
            .create()

        dialog.show()
        dialog.window?.setBackgroundDrawableResource(android.R.color.white)
        dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            .setTextColor(resources.getColor(R.color.dourado, theme))
        dialog.getButton(AlertDialog.BUTTON_NEGATIVE)
            .setTextColor(resources.getColor(R.color.marrom_medio, theme))
    }

    private fun enviarEmailRecuperacao(email: String) {
        auth.sendPasswordResetEmail(email)
            .addOnSuccessListener {
                Toast.makeText(
                    this,
                    "E-mail enviado! Verifique sua caixa de entrada.",
                    Toast.LENGTH_LONG
                ).show()
            }
            .addOnFailureListener {
                Toast.makeText(
                    this,
                    "Erro: verifique se o e-mail está correto.",
                    Toast.LENGTH_LONG
                ).show()
            }
    }

    private fun irParaEscala() {
        val uid = auth.currentUser?.uid ?: return
        db.collection("usuarios").document(uid).get()
            .addOnSuccessListener { doc ->
                val perfil = doc.getString("perfil") ?: "voluntario"
                if (perfil == "admin") {
                    startActivity(Intent(this, AdminActivity::class.java))
                } else {
                    startActivity(Intent(this, VoluntarioActivity::class.java))
                }
                finish()
            }
            .addOnFailureListener {
                startActivity(Intent(this, VoluntarioActivity::class.java))
                finish()
            }
    }
}