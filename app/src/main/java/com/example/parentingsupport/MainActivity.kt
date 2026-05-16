/*package com.example.parentingsupport

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.rememberNavController
import com.example.parentingsupport.navigation.AppNavGraph
import com.example.parentingsupport.ui.theme.The_firstTheme
import com.example.parentingsupport.R
import com.google.android.libraries.places.api.Places


class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            The_firstTheme {
                val navController = rememberNavController()
                AppNavGraph(navController = navController)
            }
        }
    }
}*/
package com.example.parentingsupport

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.rememberNavController
import com.example.parentingsupport.navigation.AppNavGraph
import com.example.parentingsupport.ui.theme.The_firstTheme
import com.google.android.libraries.places.api.Places
import com.example.parentingsupport.R

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        if (!Places.isInitialized()) {
            Places.initializeWithNewPlacesApiEnabled(
                applicationContext,
                getString(R.string.google_maps_key)
            )
        }

        setContent {
            The_firstTheme {
                val navController = rememberNavController()
                AppNavGraph(navController = navController)
            }
        }
    }
}

