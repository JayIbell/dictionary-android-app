package com.example.assignment1

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.os.CountDownTimer
import android.util.Log
import android.view.View
import android.widget.*
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.assignment1.databinding.ActivityMainBinding
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import org.json.JSONTokener
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.util.*
import javax.net.ssl.HttpsURLConnection
import java.io.Serializable
import java.lang.Compiler.enable
import java.time.Duration
import kotlin.collections.ArrayList

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        val view = binding.root
        setContentView(view)

        val letters = resources.getStringArray(R.array.letters)
        val spinner = findViewById<Spinner>(R.id.spinner)
        "Spinners. (n.d.). Android Developers. https://developer.android.com/develop/ui/views/components/spinner"
            val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, letters)
            spinner.adapter = adapter
            spinner.onItemSelectedListener = object :
                AdapterView.OnItemSelectedListener {
                override fun onItemSelected(p0: AdapterView<*>?, p1: View?, p2: Int, p3: Long) {
                    val option = spinner.selectedItem.toString().lowercase()
                    val button = findViewById<Button>(R.id.button)
                    button.setOnClickListener {
                        button.isEnabled = false
                        fetchData("https://random-word-api.herokuapp.com/word?length=$option")


                    }

                }

                override fun onNothingSelected(p0: AdapterView<*>?) {

                }
            }
    }
    private fun processWordJson(jsonString: String): String {
        val jsonArray = JSONArray(jsonString)
        return jsonArray[0].toString()

    }

    private fun processDictionaryJson(jsonString: String): String {
        //Codeos, J. (2021, April 12). How to parse JSON in Android using Kotlin | John Codeos - Blog with Free iOS & Android Development Tutorials. How to Parse JSON in Android Using Kotlin. https://johncodeos.com/how-to-parse-json-in-android-using-kotlin/
        var phonetics: String? = ""
        var partOfSpeech: String? = ""
        var definition: String? = ""
        var words: String? = ""
        val jsonArray = JSONArray(jsonString)

        val full = jsonArray.getJSONObject(0)

        try {
                phonetics = full.getString("phonetic")
            if(phonetics == null){
                phonetics = "N/A"
            }
        } catch (e: JSONException) {
            phonetics = "N/A"
        }
        try {
            words = full.getString("word")
            if(words == null){
                words = "N/A"
            }
        } catch (e: JSONException) {
            words = "N/A"
        }
        val word = jsonArray.getJSONObject(0)
        val meanings = word.getJSONArray("meanings")
        try {
            partOfSpeech = meanings.getJSONObject(0).getString("partOfSpeech")
            if(partOfSpeech == null){
                partOfSpeech = "N/A"
            }
        } catch(e: JSONException) {
            partOfSpeech = "N/A"
        }
        try{
            val meaningWanted = meanings.getJSONObject(0)
            val definitions = meaningWanted.getJSONArray("definitions")
            definition = definitions.getJSONObject(0).getString("definition")
            if(definition == null){
                definition = "N/A"
            }
        } catch(e: JSONException) {
            definition = "N/A"
        }




        return "Word: $words\nPhonetics: $phonetics \nPart Of Speech: $partOfSpeech\nDefinition: $definition"
    }

    private fun fetchData(urlString: String) {
        val thread = Thread {
            try {
                val url = URL(urlString)
                val connection: HttpURLConnection = url.openConnection() as HttpURLConnection
                connection.connectTimeout = 10000
                connection.readTimeout = 10000
                connection.requestMethod = "GET"
                connection.connect()
                val responseCode = connection.responseCode
                if (responseCode == HttpsURLConnection.HTTP_OK) {
                    val scanner = Scanner(connection.inputStream).useDelimiter("\\A")
                    val text = if (scanner.hasNext()) scanner.next() else ""
                    if (urlString.startsWith("https://random-word-api.herokuapp.com/")) {
                        val word = processWordJson(text)
                        updateTextView(word)
                    }
                    if (urlString.startsWith("https://api.dictionaryapi.dev/api/v2/entries/en/")) {
                            val dictionary = processDictionaryJson(text)
                            updateTextView2(dictionary)


                    }
                } else {
                    updateTextView2("The server returned an error: $responseCode\nGenerated word has no Definition")
                    runOnUiThread {
                        val button = findViewById<Button>(R.id.button)
                        button.isEnabled = true
                    }
                }
            } catch (e: IOException) {
                updateTextView2("An error occurred retrieving data from the server")
                runOnUiThread {
                    val button = findViewById<Button>(R.id.button)
                    button.isEnabled = true
                }
            }

        }
        thread.start()
    }

    private fun updateTextView(text: String) {
        runOnUiThread {
            binding.textView.text = text
            fetchData("https://api.dictionaryapi.dev/api/v2/entries/en/$text")


        }
    }

    private fun updateTextView2(text: String) {
        runOnUiThread {
            binding.textView2.text = text
            val button = findViewById<Button>(R.id.button)
            button.isEnabled = true
        }
    }
}
