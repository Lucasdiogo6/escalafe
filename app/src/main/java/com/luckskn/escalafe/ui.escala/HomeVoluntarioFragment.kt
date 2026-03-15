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
import com.luckskn.escalafe.databinding.FragmentHomeVoluntarioBinding
import com.luckskn.escalafe.ui.login.LoginActivity
import com.luckskn.escalafe.ui.perfil.PerfilActivity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class HomeVoluntarioFragment : Fragment() {

    private var _binding: FragmentHomeVoluntarioBinding? = null
    private val binding get() = _binding!!
    private lateinit var db: FirebaseFirestore
    private lateinit var auth: FirebaseAuth
    private var proximaEscalaId = ""
    private var proximoStatus = ""

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeVoluntarioBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        binding.rvMinhasEscalas.layoutManager = LinearLayoutManager(requireContext())

        carregarPerfil()
        carregarEscalas()

        binding.btnSair.setOnClickListener {
            auth.signOut()
            val intent = Intent(requireContext(), LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }

        binding.btnPerfil.setOnClickListener {
            startActivity(Intent(requireContext(), PerfilActivity::class.java))
        }

        binding.btnConfirmar.setOnClickListener {
            if (proximaEscalaId.isNotEmpty()) {
                db.collection("escalas").document(proximaEscalaId)
                    .update("status", "confirmado")
                    .addOnSuccessListener { carregarEscalas() }
            }
        }

        binding.btnCancelar.setOnClickListener {
            if (proximaEscalaId.isNotEmpty()) {
                db.collection("escalas").document(proximaEscalaId)
                    .update("status", "recusado")
                    .addOnSuccessListener { carregarEscalas() }
            }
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
                val nome = doc.getString("nome")?.split(" ")?.first() ?: "Voluntário"
                binding.tvNome.text = nome
                binding.tvInicialPerfil.text = nome.first().uppercaseChar().toString()
            }
    }

    private fun carregarEscalas() {
        val uid = auth.currentUser?.uid ?: return

        db.collection("escalas")
            .whereEqualTo("voluntarioUid", uid)
            .addSnapshotListener { snapshot, erro ->
                if (erro != null || snapshot == null) return@addSnapshotListener

                val lista = snapshot.documents.mapNotNull { doc ->
                    mapOf(
                        "id" to doc.id,
                        "data" to (doc.getString("data") ?: ""),
                        "funcao" to (doc.getString("funcao") ?: ""),
                        "voluntario" to (doc.getString("voluntario") ?: ""),
                        "status" to (doc.getString("status") ?: "pendente")
                    )
                }.sortedBy { it["data"] }

                if (lista.isNotEmpty()) {
                    val proximo = lista.first()
                    proximaEscalaId = proximo["id"] ?: ""
                    proximoStatus = proximo["status"] ?: "pendente"

                    binding.tvProximoMinisterio.text = proximo["funcao"]
                    binding.tvProximaData.text = proximo["data"]

                    try {
                        val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                        val dataEscala = sdf.parse(proximo["data"] ?: "")
                        val hoje = Calendar.getInstance().time
                        val diff = dataEscala!!.time - hoje.time
                        val dias = (diff / (1000 * 60 * 60 * 24)).toInt()
                        binding.tvDiasRestantes.text = if (dias >= 0) dias.toString() else "0"
                    } catch (e: Exception) {
                        binding.tvDiasRestantes.text = "—"
                    }

                    binding.layoutBotoes.visibility =
                        if (proximoStatus == "pendente") View.VISIBLE else View.GONE
                    binding.layoutVazio.visibility = View.GONE
                    binding.rvMinhasEscalas.visibility = View.VISIBLE
                } else {
                    binding.layoutVazio.visibility = View.VISIBLE
                    binding.rvMinhasEscalas.visibility = View.GONE
                    binding.cardProximoServico.visibility = View.GONE
                    binding.layoutBotoes.visibility = View.GONE
                }

                binding.rvMinhasEscalas.adapter = EscalaAdapter(lista, false) {}
            }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}