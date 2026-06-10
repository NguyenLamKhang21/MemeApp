package com.example.memeapppjetpack

import android.net.http.HttpException
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresExtension
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.memeapppjetpack.models.Meme
import com.example.memeapppjetpack.screens.DetailsScreen
import com.example.memeapppjetpack.screens.MainScreen
import com.example.memeapppjetpack.ui.theme.MemeApppJetpackTheme
import com.example.memeapppjetpack.utils.RetrofitInstance
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okio.IOException

class MainActivity : ComponentActivity() {
    @RequiresExtension(extension = Build.VERSION_CODES.S, version = 7)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MemeApppJetpackTheme {
                val navController = rememberNavController()
                var memesList by remember {
                    mutableStateOf(listOf<Meme>())
                }
                val scope = rememberCoroutineScope()

                LaunchedEffect(key1 = true) {
                    scope.launch(Dispatchers.IO) {
                        val res = try {
                            RetrofitInstance.api.getMemesList()
                        } catch (e: IOException) {
                            Toast.makeText(
                                this@MainActivity,
                                "app error: ${e.message}",
                                Toast.LENGTH_SHORT).show()
                            return@launch
                        } catch (e: HttpException){
                            Toast.makeText(
                                this@MainActivity,
                                "http error: ${e.message}",
                                Toast.LENGTH_SHORT).show()
                            return@launch
                        }

                        if (res.isSuccessful && res.body() != null) {
                            withContext(Dispatchers.Main) {
                                memesList = res.body()!!.data.memes
                            }
                        }

                    }
                }


                NavHost(navController = navController, startDestination = "MainScreen") {
                    composable(route = "MainScreen") {
                        MainScreen(modifier = Modifier, memesList = memesList, navController = navController)
                    }

                    composable(route = "DetailsScreen?name={name}&url={url}",
                        arguments = listOf(
                            navArgument(name = "name") {
                                type = NavType.StringType
                            },
                            navArgument(name = "url"){
                                type = NavType.StringType
                            }
                        )
                    ) {
                        DetailsScreen(
                            name = it.arguments?.getString("name"),
                            url = it.arguments?.getString("url")

                        )
                    }
                }

            }
        }
    }
}

