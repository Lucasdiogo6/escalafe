package com.luckskn.escalafe.ui.escala

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.google.firebase.firestore.FirebaseFirestore
import com.luckskn.escalafe.R
import com.luckskn.escalafe.databinding.ActivityEscalaBinding

class EscalaAdminFragment : Fragment() {

    private var _binding: ActivityEscalaBinding? = null
    private val binding get() = _binding!!
    private lateinit var db: FirebaseFirestore

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = ActivityEscalaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        db = FirebaseFirestore.getInstance()

        binding.rvEscalas.layoutManager = LinearLayoutManager(requireContext())

        binding.swipeRefresh.setColorSchemeColors(
            resources.getColor(R.color.dourado, requireActivity().theme)
        )
        binding.swipeRefresh.setOnRefreshListener { carregarEscalas() }

        binding.fabNovaEscala.visibility = View.VISIBLE
        binding.fabNovaEscala.setOnClickListener {
            startActivity(Intent(requireContext(), NovaEscalaActivity::class.java))
        }

        binding.btnVoluntarios.visibility = View.GONE
        binding.btnPerfil.visibility = View.GONE
        binding.btnSair.visibility = View.GONE

        carregarEscalas()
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
                    binding.tvVazioTitulo.text = "Nenhuma escala criada"
                    binding.tvVazioSubtitulo.text = "Toque no + para criar"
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