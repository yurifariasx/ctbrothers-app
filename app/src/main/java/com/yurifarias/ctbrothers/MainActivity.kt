package com.yurifarias.ctbrothers

import android.graphics.Color
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.yurifarias.ctbrothers.databinding.ActivityMainBinding
import dagger.hilt.android.AndroidEntryPoint

/** Única Activity do app: hospeda as telas (fragments) e a barra de abas. */
@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    // A barra de abas só aparece nas telas principais e some com o teclado aberto.
    private var isTopLevelScreen = true
    private var isKeyboardVisible = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // O tema é sempre escuro, então os ícones da barra de status devem ser
        // sempre claros, mesmo se o celular estiver no modo claro.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Empurra o conteúdo para não ficar embaixo das barras do sistema nem do teclado.
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime(),
            )
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            isKeyboardVisible = insets.isVisible(WindowInsetsCompat.Type.ime())
            updateBottomNavVisibility()
            // Já aplicamos o espaço aqui: os filhos não precisam aplicar de novo.
            WindowInsetsCompat.CONSUMED
        }

        setupNavigation()
    }

    private fun setupNavigation() {
        val navHost = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHost.navController

        // Liga as abas ao grafo: tocar em uma aba troca de tela.
        binding.bottomNav.setupWithNavController(navController)

        navController.addOnDestinationChangedListener { _, destination, _ ->
            isTopLevelScreen = destination.id in TOP_LEVEL_SCREENS
            updateBottomNavVisibility()
        }
    }

    private fun updateBottomNavVisibility() {
        binding.bottomNav.isVisible = isTopLevelScreen && !isKeyboardVisible
    }

    private companion object {
        // Telas que mostram a barra de abas. As demais (formulários) a escondem.
        val TOP_LEVEL_SCREENS = setOf(R.id.studentListFragment, R.id.planListFragment)
    }
}