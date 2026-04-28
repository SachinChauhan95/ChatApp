package com.example.firstcomposeexample
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.combine
import com.example.firstcomposeexample.modellayer.MvvmUser

class OpViewModel : ViewModel() {

    // Private mutable state
     val _state = MutableStateFlow("Idle")
     val users = MutableStateFlow<List<MvvmUser>>(emptyList())

    val nameFlow = MutableStateFlow("Sachin")
    val ageFlow = MutableStateFlow(35)

   // val state: StateFlow<String> = _state

    fun loadMultiple() {
        viewModelScope.launch {
            _state.value = "Loading..."
            val job1 = async(Dispatchers.IO) {
                delay(2000)
                "Result 1"
            }
            val job2 = async(Dispatchers.IO) {
                delay(1000)
                "Result 2"
            }
            val final = job1.await() + " & " + job2.await()
           // output : result 1 & Result 2
            _state.value = final
        }
    }

    fun loadUsers() {
        viewModelScope.launch {
            _state.value = "Loading..."
            delay(1000)
            users.value = listOf(
                MvvmUser(1, "Sachin", 48),
                MvvmUser(2, "Rahul", 49),
                MvvmUser(3, "Sourav", 50),
                MvvmUser(4, "Laxman", 47),
                MvvmUser(2, "Ram", 40),
                MvvmUser(3, "Sonu", 70),
                MvvmUser(4, "Lata", 43)
            )
            _state.value = "Data Loaded"
        }
    }

    fun flowOperators() {
        viewModelScope.launch {
            nameFlow
                .combine(ageFlow) { name, age ->
                    "$name is $age years old"
                }
                .collect {
                    println(it)
                }
        }
    }
}
