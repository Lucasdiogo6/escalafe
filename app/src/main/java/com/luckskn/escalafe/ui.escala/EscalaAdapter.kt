package com.luckskn.escalafe.ui.escala

import android.app.AlertDialog
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore
import com.luckskn.escalafe.R

class EscalaAdapter(
    private val lista: List<Map<String, String>>,
    private val isAdmin: Boolean,
    private val onClick: (String) -> Unit
) : RecyclerView.Adapter<EscalaAdapter.ViewHolder>() {

    private val db = FirebaseFirestore.getInstance()

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvData: TextView = view.findViewById(R.id.tvData)
        val tvFuncao: TextView = view.findViewById(R.id.tvFuncao)
        val tvVoluntario: TextView = view.findViewById(R.id.tvVoluntario)
        val tvStatus: TextView = view.findViewById(R.id.tvStatus)
        val btnDeletar: ImageButton = view.findViewById(R.id.btnDeletar)
        val layoutBotoes: LinearLayout = view.findViewById(R.id.layoutBotoesConfirmacao)
        val btnConfirmar: Button = view.findViewById(R.id.btnConfirmar)
        val btnRecusar: Button = view.findViewById(R.id.btnRecusar)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_escala, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = lista[position]
        val id = item["id"] ?: ""
        val status = item["status"] ?: "pendente"

        holder.tvData.text = item["data"]
        holder.tvFuncao.text = item["funcao"]
        holder.tvVoluntario.text = item["voluntario"]

        when (status) {
            "confirmado" -> {
                holder.tvStatus.text = "Confirmado"
                holder.tvStatus.setBackgroundColor(Color.parseColor("#2ECC71"))
                holder.tvStatus.setTextColor(Color.WHITE)
            }
            "recusado" -> {
                holder.tvStatus.text = "Recusado"
                holder.tvStatus.setBackgroundColor(Color.parseColor("#E74C3C"))
                holder.tvStatus.setTextColor(Color.WHITE)
            }
            else -> {
                holder.tvStatus.text = "Pendente"
                holder.tvStatus.setBackgroundColor(Color.parseColor("#F39C12"))
                holder.tvStatus.setTextColor(Color.WHITE)
            }
        }

        if (isAdmin) {
            holder.btnDeletar.visibility = View.VISIBLE
            holder.layoutBotoes.visibility = View.GONE
            holder.itemView.setOnClickListener { onClick(id) }
        } else {
            holder.btnDeletar.visibility = View.GONE
            holder.layoutBotoes.visibility = if (status == "pendente") View.VISIBLE else View.GONE
        }

        holder.btnConfirmar.setOnClickListener {
            val ctx = holder.itemView.context
            db.collection("escalas").document(id)
                .update("status", "confirmado")
                .addOnSuccessListener {
                    Toast.makeText(ctx, "Presença confirmada! ✅", Toast.LENGTH_SHORT).show()
                }
                .addOnFailureListener { e ->
                    Toast.makeText(ctx, "Erro: ${e.message}", Toast.LENGTH_LONG).show()
                }
        }

        holder.btnRecusar.setOnClickListener {
            val ctx = holder.itemView.context
            db.collection("escalas").document(id)
                .update("status", "recusado")
                .addOnSuccessListener {
                    Toast.makeText(ctx, "Presença recusada.", Toast.LENGTH_SHORT).show()
                }
                .addOnFailureListener { e ->
                    Toast.makeText(ctx, "Erro: ${e.message}", Toast.LENGTH_LONG).show()
                }
        }

        holder.btnDeletar.setOnClickListener {
            val ctx = holder.itemView.context
            val dialog = AlertDialog.Builder(ctx)
                .setTitle("Remover escala")
                .setMessage("Tem certeza que deseja remover a escala de ${item["voluntario"]} em ${item["data"]}?")
                .setPositiveButton("Remover") { _, _ ->
                    db.collection("escalas").document(id).delete()
                }
                .setNegativeButton("Cancelar", null)
                .create()

            dialog.show()
            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setTextColor(ctx.resources.getColor(R.color.dourado, ctx.theme))
            dialog.getButton(AlertDialog.BUTTON_NEGATIVE)
                .setTextColor(ctx.resources.getColor(R.color.marrom_medio, ctx.theme))
        }
    }

    override fun getItemCount() = lista.size
}