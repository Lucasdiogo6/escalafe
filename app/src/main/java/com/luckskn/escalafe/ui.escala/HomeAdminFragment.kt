package com.luckskn.escalafe.ui.escala

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.luckskn.escalafe.R
import com.luckskn.escalafe.databinding.FragmentHomeAdminBinding
import com.luckskn.escalafe.ui.login.LoginActivity
import com.luckskn.escalafe.ui.perfil.PerfilActivity
import java.util.Calendar

class HomeAdminFragment : Fragment() {

    private var _binding: FragmentHomeAdminBinding? = null
    private val binding get() = _binding!!
    private lateinit var db: FirebaseFirestore
    private lateinit var auth: FirebaseAuth

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeAdminBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        binding.rvEscalas.layoutManager = LinearLayoutManager(requireContext())

        binding.swipeRefresh.setColorSchemeColors(
            resources.getColor(R.color.dourado, requireActivity().theme)
        )
        binding.swipeRefresh.setOnRefreshListener {
            carregarKPIs()
            carregarEscalas()
        }

        carregarPerfil()
        carregarKPIs()
        carregarEscalas()

        binding.btnPerfil.setOnClickListener {
            startActivity(Intent(requireContext(), PerfilActivity::class.java))
        }

        binding.btnSair.setOnClickListener {
            auth.signOut()
            val intent = Intent(requireContext(), LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }

        binding.fabNovaEscala.setOnClickListener {
            startActivity(Intent(requireContext(), NovaEscalaActivity::class.java))
        }
    }

    private fun carregarPerfil() {
        val uid = auth.currentUser?.uid ?: return
        val hora = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val saudacao = when (hora) {
            in 5..11 -> "Bom dia,"
            in 12..17 -> "Boa tarde,"
            in 18..23 -> "Boa noite,"
            else -> "Olá,"
        }
        binding.tvSaudacao.text = saudacao

        db.collection("usuarios").document(uid).get()
            .addOnSuccessListener { doc ->
                val nome = doc.getString("nome")?.split(" ")?.first() ?: "Coordenador"
                binding.tvNome.text = nome
                binding.tvInicialPerfil.text = nome.first().uppercaseChar().toString()
            }
    }

    private fun carregarKPIs() {
        db.collection("usuarios").get()
            .addOnSuccessListener { usuarios ->
                val total = usuarios.documents.count {
                    it.getString("perfil") != "admin"
                }
                binding.tvTotalVoluntarios.text = total.toString()
            }

        db.collection("escalas").get()
            .addOnSuccessListener { escalas ->
                val confirmados = escalas.documents.count {
                    it.getString("status") == "confirmado"
                }
                val pendentes = escalas.documents.count {
                    it.getString("status") == "pendente"
                }
                binding.tvConfirmados.text = confirmados.toString()
                binding.tvPendentes.text = pendentes.toString()
            }
    }

    private fun carregarEscalas() {
        db.collection("escalas")
            .orderBy("data")
            .addSnapshotListener { snapshot, erro ->
                binding.swipeRefresh.isRefreshing = false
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
                } else {
                    binding.rvEscalas.visibility = View.VISIBLE
                    binding.layoutVazio.visibility = View.GONE
                }

                binding.rvEscalas.adapter = EscalaAdapter(lista, true) { escalaId ->
                    val intent = Intent(requireContext(), NovaEscalaActivity::class.java)
                    intent.putExtra("escalaId", escalaId)
                    startActivity(intent)
                }
            }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}