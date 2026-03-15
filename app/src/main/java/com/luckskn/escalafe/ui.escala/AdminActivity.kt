package com.luckskn.escalafe.ui.escala

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.luckskn.escalafe.R
import com.luckskn.escalafe.databinding.ActivityAdminBinding
import com.luckskn.escalafe.ui.perfil.PerfilFragment

class AdminActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminBinding.inflate(layoutInflater)
        setContentView(binding.root)

        trocarFragment(HomeAdminFragment())

        binding.bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> { trocarFragment(HomeAdminFragment()); true }
                R.id.nav_escala -> { trocarFragment(EscalaSemanalFragment()); true }
                R.id.nav_equipe -> { trocarFragment(EquipeAdminFragment()); true }
                else -> false
            }
        }
    }

    private fun trocarFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()
    }
}