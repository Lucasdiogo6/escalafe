package com.luckskn.escalafe.ui.escala

import android.content.Intent
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.luckskn.escalafe.R
import com.luckskn.escalafe.databinding.FragmentEscalaSemanalBinding
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class EscalaSemanalFragment : Fragment() {

    private var _binding: FragmentEscalaSemanalBinding? = null
    private val binding get() = _binding!!
    private lateinit var db: FirebaseFirestore
    private lateinit var auth: FirebaseAuth

    private var isAdmin = false
    private var diaSelecionado = ""
    private var filtroMinisterio = "Todos"
    private var todasEscalas = listOf<Map<String, String>>()
    private val dias = mutableListOf<Triple<String, String, String>>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEscalaSemanalBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        binding.rvEscalas.layoutManager = LinearLayoutManager(requireContext())
        binding.rvCalendario.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)

        binding.swipeRefresh.setColorSchemeColors(
            resources.getColor(R.color.dourado, requireActivity().theme)
        )
        binding.swipeRefresh.setOnRefreshListener { carregarEscalas() }

        val uid = auth.currentUser?.uid ?: return
        db.collection("usuarios").document(uid).get()
            .addOnSuccessListener { doc ->
                if (_binding == null) return@addOnSuccessListener
                isAdmin = doc.getString("perfil") == "admin"
                binding.fabNovaEscala.visibility =
                    if (isAdmin) View.VISIBLE else View.GONE
            }

        binding.fabNovaEscala.setOnClickListener {
            startActivity(Intent(requireContext(), NovaEscalaActivity::class.java))
        }

        gerarCalendario()
        carregarEscalas()
    }

    private fun gerarCalendario() {
        if (_binding == null) return

        val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        val cal = Calendar.getInstance()

        val mesAno = SimpleDateFormat("MMM yyyy", Locale("pt", "BR")).format(cal.time)
            .replaceFirstChar { it.uppercaseChar() }
        binding.tvMesAno.text = mesAno

        cal.set(Calendar.DAY_OF_WEEK, Calendar.SUNDAY)

        dias.clear()
        val diasSemana = listOf("DOM", "SEG", "TER", "QUA", "QUI", "SEX", "SÁB")

        for (i in 0..6) {
            val diaSemana = diasSemana[cal.get(Calendar.DAY_OF_WEEK) - 1]
            val diaMes = cal.get(Calendar.DAY_OF_MONTH).toString()
            val dataFormatada = sdf.format(cal.time)
            dias.add(Triple(diaSemana, diaMes, dataFormatada))
            cal.add(Calendar.DAY_OF_MONTH, 1)
        }

        val hoje = sdf.format(Calendar.getInstance().time)
        diaSelecionado = if (dias.any { it.third == hoje }) hoje else dias[0].third

        binding.rvCalendario.adapter = CalendarioAdapter()
    }

    private fun carregarEscalas() {
        db.collection("escalas")
            .get()
            .addOnSuccessListener { snapshot ->
                if (_binding == null) return@addOnSuccessListener

                binding.swipeRefresh.isRefreshing = false

                todasEscalas = snapshot.documents.mapNotNull { doc ->
                    mapOf(
                        "id" to doc.id,
                        "data" to (doc.getString("data") ?: ""),
                        "funcao" to (doc.getString("funcao") ?: ""),
                        "voluntario" to (doc.getString("voluntario") ?: ""),
                        "status" to (doc.getString("status") ?: "pendente")
                    )
                }

                atualizarChips()
                filtrarEExibir()
            }
            .addOnFailureListener {
                if (_binding == null) return@addOnFailureListener
                binding.swipeRefresh.isRefreshing = false
            }
    }

    private fun atualizarChips() {
        if (_binding == null) return

        binding.layoutChips.removeAllViews()

        val funcoes = mutableListOf("Todos")
        todasEscalas.map { it["funcao"] ?: "" }
            .distinct()
            .filter { it.isNotEmpty() }
            .forEach { funcoes.add(it) }

        funcoes.forEach { funcao ->
            val chip = TextView(requireContext()).apply {
                text = funcao
                textSize = 13f
                setPadding(32, 12, 32, 12)
                val isSelected = funcao == filtroMinisterio
                setTextColor(
                    if (isSelected)
                        resources.getColor(R.color.marrom_fundo, requireActivity().theme)
                    else
                        resources.getColor(R.color.marrom_escuro, requireActivity().theme)
                )
                val bg = GradientDrawable().apply {
                    shape = GradientDrawable.RECTANGLE
                    cornerRadius = 50f
                    setColor(
                        if (isSelected)
                            resources.getColor(R.color.dourado, requireActivity().theme)
                        else
                            resources.getColor(R.color.bege_escuro, requireActivity().theme)
                    )
                }
                background = bg
                val margin = (8 * resources.displayMetrics.density).toInt()
                layoutParams = ViewGroup.MarginLayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { setMargins(0, 0, margin, 0) }

                setOnClickListener {
                    filtroMinisterio = funcao
                    atualizarChips()
                    filtrarEExibir()
                }
            }
            binding.layoutChips.addView(chip)
        }
    }

    private fun filtrarEExibir() {
        if (_binding == null) return

        try {
            val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            val sdfOut = SimpleDateFormat("EEEE, dd 'de' MMM", Locale("pt", "BR"))
            val data = sdf.parse(diaSelecionado)
            binding.tvDataSelecionada.text =
                sdfOut.format(data!!).replaceFirstChar { it.uppercaseChar() }
        } catch (e: Exception) {
            binding.tvDataSelecionada.text = diaSelecionado
        }

        val lista = todasEscalas.filter { escala ->
            val matchDia = escala["data"] == diaSelecionado
            val matchFuncao = filtroMinisterio == "Todos" || escala["funcao"] == filtroMinisterio
            matchDia && matchFuncao
        }

        if (lista.isEmpty()) {
            binding.rvEscalas.visibility = View.GONE
            binding.layoutVazio.visibility = View.VISIBLE
        } else {
            binding.rvEscalas.visibility = View.VISIBLE
            binding.layoutVazio.visibility = View.GONE
        }

        binding.rvEscalas.adapter = EscalaAdapter(lista, isAdmin) { escalaId ->
            val intent = Intent(requireContext(), NovaEscalaActivity::class.java)
            intent.putExtra("escalaId", escalaId)
            startActivity(intent)
        }
    }

    inner class CalendarioAdapter : RecyclerView.Adapter<CalendarioAdapter.VH>() {

        inner class VH(view: View) : RecyclerView.ViewHolder(view) {
            val tvDiaSemana: TextView = view.findViewById(R.id.tvDiaSemana)
            val tvDiaMes: TextView = view.findViewById(R.id.tvDiaMes)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = VH(
            LayoutInflater.from(parent.context)
                .inflate(R.layout.item_dia_calendario, parent, false)
        )

        override fun onBindViewHolder(holder: VH, position: Int) {
            val (diaSemana, diaMes, dataFormatada) = dias[position]
            holder.tvDiaSemana.text = diaSemana

            val isSelected = dataFormatada == diaSelecionado
            holder.tvDiaMes.text = diaMes

            if (isSelected) {
                val bg = GradientDrawable().apply {
                    shape = GradientDrawable.OVAL
                    setColor(resources.getColor(R.color.dourado, requireActivity().theme))
                }
                holder.tvDiaMes.background = bg
                holder.tvDiaMes.setTextColor(
                    resources.getColor(R.color.marrom_fundo, requireActivity().theme)
                )
            } else {
                holder.tvDiaMes.background = null
                holder.tvDiaMes.setTextColor(
                    resources.getColor(R.color.bege, requireActivity().theme)
                )
            }

            holder.itemView.setOnClickListener {
                diaSelecionado = dataFormatada
                notifyDataSetChanged()
                filtrarEExibir()
            }
        }

        override fun getItemCount() = dias.size
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}