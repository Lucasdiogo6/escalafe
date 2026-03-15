package com.luckskn.escalafe.ui.escala

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.luckskn.escalafe.R
import com.luckskn.escalafe.databinding.FragmentEscalaVoluntarioBinding

class EscalaVoluntarioFragment : Fragment() {

    private var _binding: FragmentEscalaVoluntarioBinding? = null
    private val binding get() = _binding!!
    private lateinit var db: FirebaseFirestore
    private lateinit var auth: FirebaseAuth

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEscalaVoluntarioBinding.inflate(inflater, container, false)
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
        binding.swipeRefresh.setOnRefreshListener { carregarEscalas() }

        carregarEscalas()
    }

    private fun carregarEscalas() {
        val uid = auth.currentUser?.uid ?: return

        db.collection("escalas")
            .whereEqualTo("voluntarioUid", uid)
            .addSnapshotListener { snapshot, erro ->
                binding.swipeRefresh.isRefreshing = false

                if (erro != null || snapshot == null) {
                    binding.layoutVazio.visibility = View.VISIBLE
                    binding.rvEscalas.visibility = View.GONE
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
                }.sortedBy { it["data"] }

                if (lista.isEmpty()) {
                    binding.layoutVazio.visibility = View.VISIBLE
                    binding.rvEscalas.visibility = View.GONE
                } else {
                    binding.layoutVazio.visibility = View.GONE
                    binding.rvEscalas.visibility = View.VISIBLE
                }

                binding.rvEscalas.adapter = EscalaAdapter(lista, false) {}
            }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}