package com.example.appentreno1.ui.home

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.fragment.findNavController
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.setupActionBarWithNavController
import androidx.navigation.ui.setupWithNavController
import com.example.appentreno1.R
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.bottomnavigation.BottomNavigationView
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private lateinit var toolbar: MaterialToolbar
    private lateinit var bottomNav: BottomNavigationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // 1) Referencias
        toolbar = findViewById(R.id.toolbar_main)
        bottomNav = findViewById(R.id.bottom_navigation)

        // 2) Registrar el toolbar como ActionBar para NavigationUI
        setSupportActionBar(toolbar)

        // 3) Obtener NavController del NavHostFragment
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment)
        val navController = navHostFragment!!.findNavController()

        // 4) Configurar AppBarConfiguration (destinos top-level)
        val appBarConfig = AppBarConfiguration(
            setOf(
                R.id.rutinasFragment,
                R.id.nutricionFragment,
                R.id.actividadFisicaFragment
            )
        )
        // Esto enlaza la flecha “Up” (si algún destino no es top-level)
        setupActionBarWithNavController(navController, appBarConfig)

        // 5) Conectar el BottomNavigationView con NavController
        bottomNav.setupWithNavController(navController)

        // 6) Mostrar/ocultar barra superior e inferior según el fragment destino
        navController.addOnDestinationChangedListener { _, destination, _ ->
            when (destination.id) {
                R.id.splashFragment,
                R.id.registerAuthFragment -> {
                    // En Splash / Registro NO queremos la toolbar ni la bottom nav
                    toolbar.visibility = android.view.View.GONE
                    bottomNav.visibility = android.view.View.GONE
                }
                else -> {
                    // En cualquier otro fragment, mostramos la toolbar y bottom nav
                    toolbar.visibility = android.view.View.VISIBLE
                    bottomNav.visibility = android.view.View.VISIBLE
                }
            }
        }
    }

    // Soporte para la flecha “Up” en la toolbar
    override fun onSupportNavigateUp(): Boolean {
        val navController = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment)!!
            .findNavController()
        return navController.navigateUp() || super.onSupportNavigateUp()
    }
}
