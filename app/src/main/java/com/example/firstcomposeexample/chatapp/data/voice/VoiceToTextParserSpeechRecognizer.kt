package com.example.firstcomposeexample.chatapp.data.voice

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.util.Log
class VoiceToTextParserSpeechRecognizer(private val context: Context) {

    fun startListening(onResult: (String) -> Unit) {

        // ✅ Create NEW instance every time
        val recognizer = SpeechRecognizer.createSpeechRecognizer(context)

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )
            // ✅ VERY IMPORTANT (Fix your issue)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-US")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak now...")
        }

        recognizer.setRecognitionListener(object : RecognitionListener {

            override fun onReadyForSpeech(params: Bundle?) {
                Log.d("VOICE", "Ready for speech")
            }
            override fun onBeginningOfSpeech() {
                Log.d("VOICE", "Speech started")
            }
            override fun onEndOfSpeech() {
                Log.d("VOICE", "Speech ended")
            }
            override fun onError(error: Int) {
                Log.e("VOICE", "Error: $error")
            }

            override fun onResults(results: Bundle?) {
                val text = results
                    ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull() ?: ""

                Log.d("VOICE", "Final Result: $text")
                onResult(text)

                // ✅ release after use
                recognizer.destroy()
            }
            override fun onPartialResults(partialResults: Bundle?) {
                Log.d("VOICE", "Partial results")
            }
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        recognizer.startListening(intent)
    }
}