package com.poc_itesm.miquod2

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.sp
import androidx.fragment.app.Fragment
import androidx.navigation.NavController
import androidx.navigation.Navigation


class ConfigurationFragment : Fragment() {
    private var navController: NavController? = null
    private var textError ="Error"
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflate the layout for this fragment
        return ComposeView(requireContext()).apply {
            setContent {
                navController = Navigation.findNavController(this)
                Main("Parameters")
            }
        }
    }
    @Composable
    private fun Main(title: String) {
        Column (
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth()
        ) {
            Title(title = title)
            ThresholdInput()

        }
    }

    @Composable
    private fun ThresholdInput() {
//        var text by remember { mutableStateOf("80") }
        val openDialog by helloViewModel.stateThreshold.observeAsState(initial = false)
        val text by helloViewModel.stateThresholdValue.observeAsState(initial = "80")
        val localFocusManager = LocalFocusManager.current
        TextField(
            value = text,
            onValueChange = { newValue ->
                helloViewModel.onChangeThreshold(newValue)
            },
            label = {
                Text("Threshold value")
                    },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Done
            ),
            leadingIcon = {
                Icon(Icons.Filled.Edit, "Icon threshold")
            },
            keyboardActions = KeyboardActions(
                onDone = {
                    if(text.isNotEmpty()) {
                        try{
                            val valueT = text.toDouble()
                            if (!valueT.isNaN()) {
                                if (valueT>0 && valueT<100) {
                                    thresholdValue = valueT
                                    helloViewModel.onThresholdError(false)
                                }else{
                                    println("Invalid values")
                                    textError = "Invalid value, it must be between 0 and 100, so value set to default"
                                    helloViewModel.onThresholdError(true)
                                }
                            } else {
                                println("Invalid Threshold Value signs")
                                helloViewModel.onThresholdError(true)
                            }
                        }catch(e: Exception){
                            println("Exception on conversion: $e")
                            textError = "Error on conversion: $e, so value set to default"
                            helloViewModel.onThresholdError(true)
                        }

                    }else{
                        println("Invalid Threshold Value")
                        textError = "Threshold value is empty, so default value assigned"
                        helloViewModel.onThresholdError(true)
                        helloViewModel.onChangeThreshold("80")
                    }
                    localFocusManager.clearFocus()
                }
            )
        )
        if (openDialog){
            PopMessage(text = textError, 80.0)
        }
    }

    @Composable
    fun PopMessage(text: String, argDefault: Double){
        AlertDialog(
            onDismissRequest = {
                println(text)
            },
            title = {
                Text(text = "Alert Message")
            },
            text = {
                Text(text = text)
            },
            buttons = {
                Button(
                    onClick = {
                        thresholdValue = argDefault
                        helloViewModel.onChangeThreshold("80")
                        helloViewModel.onThresholdError(false)
                              },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = "Dismiss")
                }
            }
        )
    }

    @Composable
    private fun Title(title: String) {
        Text(text = title,
            fontSize = 30.sp,
            style = MaterialTheme.typography.h6
        )
    }
}


