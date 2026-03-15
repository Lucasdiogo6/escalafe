package com.luckskn.escalafe.ui.escala

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore
import com.luckskn.escalafe.R
import com.luckskn.escalafe.databinding.ActivityListaVoluntariosBinding

class PainelAdminFragment : Fragment() {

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

        carregarVoluntarios()
    }

    private fun carregarVoluntarios() {
        db.collection("usuarios").get()
            .addOnSuccessListener { usuariosSnap ->
                val voluntarios = usuariosSnap.documents.filter {
                    it.getString("perfil") != "admin"
                }

                db.collection("escalas").get()
                    .addOnSuccessListener { escalasSnap ->
                        val dados = voluntarios.map { usuario ->
                            val uid = usuario.id
                            val nome = usuario.getString("nome") ?: ""
                            val funcao = usuario.getString("funcao") ?: "Sem função"

                            val escalasDoVoluntario = escalasSnap.documents.filter {
                                it.getString("voluntarioUid") == uid
                            }

                            val total = escalasDoVoluntario.size
                            val confirmados = escalasDoVoluntario.count {
                                it.getString("status") == "confirmado"
                            }
                            val pendentes = escalasDoVoluntario.count {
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

                        binding.rvVoluntarios.adapter = VoluntariosAdapter(dados)
                    }
            }
    }

    inner class VoluntariosAdapter(
        private val lista: List<Map<String, String>>
    ) : RecyclerView.Adapter<VoluntariosAdapter.VH>() {

        inner class VH(view: View) : RecyclerView.ViewHolder(view) {
            val tvIniciais: TextView = view.findViewById(R.id.tvIniciais)
            val tvNome: TextView = view.findViewById(R.id.tvNome)
            val tvFuncao: TextView = view.findViewById(R.id.tvFuncao)
            val tvTotalEscalas: TextView = view.findViewById(R.id.tvTotalEscalas)
            val tvConfirmados: TextView = view.findViewById(R.id.tvConfirmados)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = VH(
            LayoutInflater.from(parent.context)
                .inflate(R.layout.item_voluntario, parent, false)
        )

        override fun onBindViewHolder(holder: VH, position: Int) {
            val item = lista[position]
            val nome = item["nome"] ?: ""
            val total = item["total"]?.toIntOrNull() ?: 0
            val confirmados = item["confirmados"]?.toIntOrNull() ?: 0
            val pendentes = item["pendentes"]?.toIntOrNull() ?: 0

            val iniciais = nome.split(" ").take(2)
                .mapNotNull { it.firstOrNull()?.uppercaseChar() }
                .joinToString("")
            holder.tvIniciais.text = iniciais
            holder.tvNome.text = nome
            holder.tvFuncao.text = item["funcao"]
            holder.tvTotalEscalas.text = "$total escala(s)"

            when {
                total == 0 -> {
                    holder.tvConfirmados.text = "Sem escalas"
                    holder.tvConfirmados.setTextColor(Color.parseColor("#888888"))
                }
                pendentes > 0 -> {
                    holder.tvConfirmados.text = "$pendentes pendente(s)"
                    holder.tvConfirmados.setTextColor(Color.parseColor("#F39C12"))
                }
                else -> {
                    holder.tvConfirmados.text = "$confirmados confirmado(s)"
                    holder.tvConfirmados.setTextColor(Color.parseColor("#2ECC71"))
                }
            }
        }

        override fun getItemCount() = lista.size
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}