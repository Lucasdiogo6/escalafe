package com.luckskn.escalafe.ui.escala

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.firestore.FirebaseFirestore
import com.luckskn.escalafe.databinding.ActivityListaVoluntariosBinding

class EquipeAdminFragment : Fragment() {

    private var _binding: ActivityListaVoluntariosBinding? = null
    private val binding get() = _binding!!
    private lateinit var db: FirebaseFirestore

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = ActivityListaVoluntariosBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        db = FirebaseFirestore.getInstance()
        binding.rvVoluntarios.layoutManager = LinearLayoutManager(requireContext())
        binding.btnVoltar.visibility = View.GONE

        carregarEquipe()
    }

    private fun carregarEquipe() {
        db.collection("usuarios").get()
            .addOnSuccessListener { snapshot ->
                val voluntarios = snapshot.documents.filter {
                    it.getString("perfil") != "admin"
                }

                db.collection("escalas").get()
                    .addOnSuccessListener { escalasSnap ->
                        val dados = voluntarios.map { usuario ->
                            val uid = usuario.id
                            val nome = usuario.getString("nome") ?: ""
                            val funcao = usuario.getString("funcao") ?: "Sem função"
                            val total = escalasSnap.documents.count {
                                it.getString("voluntarioUid") == uid
                            }
                            val confirmados = escalasSnap.documents.count {
                                it.getString("voluntarioUid") == uid &&
                                        it.getString("status") == "confirmado"
                            }
                            val pendentes = escalasSnap.documents.count {
                                it.getString("voluntarioUid") == uid &&
                                        it.getString("status") == "pendente"
                            }
                            mapOf(
                                "nome" to nome,
                                "funcao" to funcao,
                                "total" to total.toString(),
                                "confirmados" to confirmados.toString(),
                                "pendentes" to pendentes.toString()
                            )
                        }

                        binding.rvVoluntarios.adapter =
                            PainelAdminFragment().VoluntariosAdapter(dados)
                    }
            }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}