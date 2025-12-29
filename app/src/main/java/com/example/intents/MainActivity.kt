package com.example.intents

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import coil.compose.AsyncImage
import com.example.intents.ui.theme.IntentsTheme

class MainActivity : ComponentActivity() {
    private val viewModel by viewModels<imageViewModel>()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContent {
            IntentsTheme {
                androidx.compose.runtime.LaunchedEffect(Unit) {
                    handleIntent(intent)
                }
                Column(
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
                ) {
                    Button(onClick = {
                        Intent(applicationContext, SecondActivity::class.java).also {
                            startActivity(it)
                        }
                    }) {
                        Text("Open Another Activity!")//explicit intent
                    }

                    Button(onClick = {
                        Intent(Intent.ACTION_MAIN).also {
                            it.`package` = "com.google.android.youtube"
                            try {
                                startActivity(it)
                            }catch (e: ActivityNotFoundException){
                                e.printStackTrace()
                            }
                        }
                    }) {
                        Text("Open YouTube!")//explicit intent
                    }

                    Button(onClick = {
                        val intent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                            putExtra(Intent.EXTRA_EMAIL, arrayOf("aalokedas07@gmail.com"))
                            putExtra(Intent.EXTRA_SUBJECT,"This is my subject")
                            putExtra(Intent.EXTRA_TEXT,"This is a text for my email, Thank you.")
                        }
                        if(intent.resolveActivity(packageManager)!= null){
                            startActivity(intent)
                        }
                    }) {
                        Text("Open Text in any app!")//implicit intent
                    }

                    Button(onClick = {
                        sendBroadcast(
                            Intent("Test_Receiver")
                        )
                    }) {
                        Text(text = "Send Broadcast")
                    }

                    viewModel.uri?.let {
                        AsyncImage(
                            model = it,
                            contentDescription = null,
                            modifier = Modifier
                                .padding(top = 16.dp)
                                .clip(RoundedCornerShape(16.dp))
                        )
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)          // 🔥 VERY IMPORTANT
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?) {
        if (intent?.action == Intent.ACTION_SEND &&
            intent.type?.startsWith("image/") == true
        ) {
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)

            @Suppress("DEPRECATION")
            val uri = intent.getParcelableExtra<Uri>(Intent.EXTRA_STREAM)

            uri?.let {
                viewModel.updateUri(it)
            }
        }
    }





}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    IntentsTheme {
        Greeting("Android")
    }
}