package com.luckskn.escalafe.ui.escala

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.luckskn.escalafe.R
import com.luckskn.escalafe.databinding.ActivityEscalaBinding
import com.luckskn.escalafe.ui.login.LoginActivity

class EscalaActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEscalaBinding
    private lateinit var db: FirebaseFirestore
    private lateinit var auth: FirebaseAuth
    private lateinit var swipeRefresh: SwipeRefreshLayout
    private var isAdmin = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEscalaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        binding.rvEscalas.layoutManager = LinearLayoutManager(this)

        swipeRefresh = binding.swipeRefresh
        swipeRefresh.setColorSchemeColors(
            resources.getColor(R.color.dourado, theme),
            resources.getColor(R.color.marrom_escuro, theme)
        )

        verificarPerfil()

        swipeRefresh.setOnRefreshListener {
            verificarPerfil()
        }

        binding.fabNovaEscala.setOnClickListener {
            startActivity(Intent(this, NovaEscalaActivity::class.java))
        }

        binding.btnSair.setOnClickListener {
            auth.signOut()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }

        binding.btnPerfil.setOnClickListener {
            startActivity(Intent(this, com.luckskn.escalafe.ui.perfil.PerfilActivity::class.java))
        }

        binding.btnVoluntarios.setOnClickListener {
            startActivity(Intent(this, ListaVoluntariosActivity::class.java))
        }
    }

    private fun verificarPerfil() {
        val uid = auth.currentUser?.uid ?: return

        db.collection("usuarios").document(uid).get()
            .addOnSuccessListener { doc ->
                isAdmin = doc.getString("perfil") == "admin"

                binding.fabNovaEscala.visibility =
                    if (isAdmin) View.VISIBLE else View.GONE

                binding.btnVoluntarios.visibility =
                    if (isAdmin) View.VISIBLE else View.GONE

                if (isAdmin) {
                    carregarTodasEscalas()
                } else {
                    carregarMinhasEscalas(uid)
                }
            }
    }

    private fun carregarTodasEscalas() {
        db.collection("escalas")
            .orderBy("data")
            .addSnapshotListener { snapshot, erro ->
                swipeRefresh.isRefreshing = false
                if (erro != null || snapshot == null) return@addSnapshotListener

                val lista = snapshot.documents.mapNotNull { doc ->
                    mapOf(
                        "id" to doc.id,
                        "data" to (doc.getString("data") ?: ""),
                        "funcao" to (doc.getString("funcao") ?: ""),
                        "voluntario" to (doc.getString("voluntario") ?: ""),
                        "status" to (doc.getString("status") ?: "pendente")
                    )
                }

                if (lista.isEmpty()) {
                    binding.rvEscalas.visibility = View.GONE
                    binding.layoutVazio.visibility = View.VISIBLE
                    binding.tvVazioTitulo.text = "Nenhuma escala criada"
                    binding.tvVazioSubtitulo.text = "Toque no botão + para criar\na primeira escala da semana"
                } else {
                    binding.rvEscalas.visibility = View.VISIBLE
                    binding.layoutVazio.visibility = View.GONE
                }

                binding.rvEscalas.adapter = EscalaAdapter(lista, isAdmin) { escalaId ->
                    val intent = Intent(this, NovaEscalaActivity::class.java)
                    intent.putExtra("escalaId", escalaId)
                    startActivity(intent)
                }
            }
    }

    private fun carregarMinhasEscalas(uid: String) {
        db.collection("escalas")
            .whereEqualTo("voluntarioUid", uid)
            .orderBy("data")
            .addSnapshotListener { snapshot, erro ->
                swipeRefresh.isRefreshing = false

                // Mostra tela vazia se der erro (ex: índice não criado)
                if (erro != null || snapshot == null) {
                    binding.rvEscalas.visibility = View.GONE
                    binding.layoutVazio.visibility = View.VISIBLE
                    binding.tvVazioTitulo.text = "Você não tem escalas"
                    binding.tvVazioSubtitulo.text = "Quando o coordenador te escalar\naparecerá aqui"
                    return@addSnapshotListener
                }

                val lista = snapshot.documents.mapNotNull { doc ->
                    mapOf(
                        "id" to doc.id,
                        "data" to (doc.getString("data") ?: ""),
                        "funcao" to (doc.getString("funcao") ?: ""),
                        "voluntario" to (doc.getString("voluntario") ?: ""),
                        "status" to (doc.getString("status") ?: "pendente")
                    )
                }

                if (lista.isEmpty()) {
                    binding.rvEscalas.visibility = View.GONE
                    binding.layoutVazio.visibility = View.VISIBLE
                    binding.tvVazioTitulo.text = "Você não tem escalas"
                    binding.tvVazioSubtitulo.text = "Quando o coordenador te escalar\naparecerá aqui"
                } else {
                    binding.rvEscalas.visibility = View.VISIBLE
                    binding.layoutVazio.visibility = View.GONE
                }

                binding.rvEscalas.adapter = EscalaAdapter(lista, isAdmin) {}
            }
    }
}