package com.luckskn.escalafe.ui.escala

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.luckskn.escalafe.R
import com.luckskn.escalafe.databinding.ActivityVoluntarioBinding
import com.luckskn.escalafe.ui.perfil.PerfilFragment

class VoluntarioActivity : AppCompatActivity() {

    private lateinit var binding: ActivityVoluntarioBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityVoluntarioBinding.inflate(layoutInflater)
        setContentView(binding.root)

        trocarFragment(HomeVoluntarioFragment())

        binding.bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> { trocarFragment(HomeVoluntarioFragment()); true }
                R.id.nav_escala -> { trocarFragment(EscalaSemanalFragment()); true }
                R.id.nav_perfil -> { trocarFragment(PerfilFragment()); true }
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