package com.luckskn.escalafe.ui.perfil

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.luckskn.escalafe.R
import com.luckskn.escalafe.databinding.ActivityPerfilBinding
import com.luckskn.escalafe.ui.login.LoginActivity

class PerfilFragment : Fragment() {

    private var _binding: ActivityPerfilBinding? = null
    private val binding get() = _binding!!
    private lateinit var db: FirebaseFirestore
    private lateinit var auth: FirebaseAuth

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = ActivityPerfilBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        carregarPerfil()

        binding.btnSalvar.setOnClickListener { salvar() }
        binding.btnVoltar.setOnClickListener { requireActivity().onBackPressed() }
        binding.btnDeletarConta.setOnClickListener { confirmarDeletar() }
    }

    private fun carregarPerfil() {
        val uid = auth.currentUser?.uid ?: return
        db.collection("usuarios").document(uid).get()
            .addOnSuccessListener { doc ->
                if (doc.exists()) {
                    binding.etNome.setText(doc.getString("nome") ?: "")
                    binding.etFuncao.setText(doc.getString("funcao") ?: "")
                }
            }
    }

    private fun salvar() {
        val uid = auth.currentUser?.uid ?: return
        val nome = binding.etNome.text.toString().trim()
        val funcao = binding.etFuncao.text.toString().trim()

        if (nome.isEmpty() || funcao.isEmpty()) {
            Toast.makeText(requireContext(), "Preencha todos os campos", Toast.LENGTH_SHORT).show()
            return
        }

        val dados = hashMapOf(
            "nome" to nome,
            "funcao" to funcao,
            "email" to (auth.currentUser?.email ?: ""),
            "perfil" to "voluntario"
        )

        db.collection("usuarios").document(uid).set(dados)
            .addOnSuccessListener {
                Toast.makeText(requireContext(), "Perfil salvo!", Toast.LENGTH_SHORT).show()
            }
    }

    private fun confirmarDeletar() {
        val dialog = AlertDialog.Builder(requireContext())
            .setTitle("Deletar conta")
            .setMessage("Tem certeza? Essa ação não pode ser desfeita.")
            .setPositiveButton("Deletar") { _, _ -> deletarConta() }
            .setNegativeButton("Cancelar", null)
            .create()

        dialog.show()
        dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            .setTextColor(resources.getColor(android.R.color.holo_red_light, requireActivity().theme))
        dialog.getButton(AlertDialog.BUTTON_NEGATIVE)
            .setTextColor(resources.getColor(R.color.marrom_medio, requireActivity().theme))
    }

    private fun deletarConta() {
        val uid = auth.currentUser?.uid ?: return
        val user = auth.currentUser ?: return

        db.collection("usuarios").document(uid).delete()
            .addOnSuccessListener {
                user.delete().addOnSuccessListener {
                    val intent = Intent(requireContext(), LoginActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                }
            }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}