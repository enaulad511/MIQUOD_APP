package com.poc_itesm.miquod2

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.Fragment
import androidx.navigation.NavController
import androidx.navigation.Navigation


class ConfigurationFragment : Fragment() {
    private var navController: NavController? = null
    private var textError ="Error"
    var typeErr = 2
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
            ThresholdBlobInput()
            DisplayAreaBlobFilter()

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
                Text("Threshold value gray filter")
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
                                    println("Invalid values 1")
                                    textError = "Invalid value, it must be between 0 and 100, so value set to default"
                                    helloViewModel.onThresholdError(true)
                                }
                            } else {
                                println("Invalid Threshold Value signs 1")
                                helloViewModel.onThresholdError(true)
                            }
                        }catch(e: Exception){
                            println("Exception on conversion 1: $e")
                            textError = "Error on conversion: $e, so value set to default"
                            helloViewModel.onThresholdError(true)
                        }

                    }else{
                        println("Invalid Threshold Value 1")
                        textError = "Threshold value is empty, so default value assigned"
                        helloViewModel.onThresholdError(true)
                        helloViewModel.onChangeThreshold("80")
                    }
                    localFocusManager.clearFocus()
                }
            )
        )
        if (openDialog){
            println("text: $text")
            PopMessage(text = textError, 80.0, 1)
        }
    }

    @Composable
    private fun ThresholdBlobInput() {
//        var text by remember { mutableStateOf("80") }
        val openDialogMin by helloViewModel.stateThresholdMin.observeAsState(initial = false)
        val textMin by helloViewModel.stateThresholdMinValue.observeAsState(initial = "120")
        val openDialogMax by helloViewModel.stateThresholdMax.observeAsState(initial = false)
        val textMax by helloViewModel.stateThresholdMaxValue.observeAsState(initial = "255")
        val localFocusManager = LocalFocusManager.current
        Text(text = "Threshold blob filters")
        Row {
            TextField(
                modifier = Modifier.width(100.dp),
                value = textMin,
                onValueChange = { newValue ->
                    helloViewModel.onChangeThresholdMin(newValue)
                },
                label = {
                    Text("Min")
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
                        if(textMin.isNotEmpty()) {
                            try{
                                val valueT = textMin.toDouble()
                                if (!valueT.isNaN()) {
                                    if (valueT>0 && valueT<255) {
                                        thresholdBlobMin = valueT
                                        helloViewModel.onThresholdMinError(false)
                                    }else{
                                        println("Invalid values 2")
                                        typeErr = 2
                                        textError = "Invalid value, it must be between 0 and 255, so value set to default"
                                        helloViewModel.onThresholdMinError(true)
                                    }
                                } else {
                                    println("Invalid Threshold Value signs 2")
                                    typeErr = 2
                                    helloViewModel.onThresholdMinError(true)
                                }
                            }catch(e: Exception){
                                println("Exception on conversion2 : $e")
                                typeErr = 2
                                textError = "Error on conversion: $e, so value set to default"
                                helloViewModel.onThresholdMinError(true)
                            }
    
                        }else{
                            println("Invalid Threshold Value 2")
                            typeErr = 2
                            textError = "Threshold value is empty, so default value assigned"
                            helloViewModel.onThresholdMinError(true)
                            helloViewModel.onChangeThresholdMin("120")
                        }
                        localFocusManager.clearFocus()
                    }
                )
            )
            Spacer(modifier = Modifier.size(4.dp))
            TextField(
                modifier = Modifier.width(100.dp),
                value = textMax,
                onValueChange = { newValue ->
                    helloViewModel.onChangeThresholdMax(newValue)
                },
                label = {
                    Text("Max")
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
                        if(textMax.isNotEmpty()) {
                            try{
                                val valueT = textMax.toDouble()
                                if (!valueT.isNaN()) {
                                    if (valueT> thresholdBlobMin && valueT<100) {
                                        thresholdBlobMax = valueT
                                        helloViewModel.onThresholdMaxError(false)
                                    }else{
                                        println("Invalid values 3")
                                        typeErr = 3
                                        textError = "Invalid value, it must be between Min and 255, so value set to default"
                                        helloViewModel.onThresholdMaxError(true)
                                    }
                                } else {
                                    println("Invalid Threshold Value signs 3")
                                    typeErr = 3
                                    helloViewModel.onThresholdMaxError(true)
                                }
                            }catch(e: Exception){
                                println("Exception on conversion 3: $e")
                                typeErr = 3
                                textError = "Error on conversion: $e, so value set to default"
                                helloViewModel.onThresholdMaxError(true)
                            }

                        }else{
                            println("Invalid Threshold Value 3")
                            typeErr = 3
                            textError = "Threshold value is empty, so default value assigned"
                            helloViewModel.onThresholdMaxError(true)
                            helloViewModel.onChangeThresholdMax("255")
                        }
                        localFocusManager.clearFocus()
                    }
                )
            )
        }
        if (openDialogMin || openDialogMax){
            println("textMin: $textMin")
            println(openDialogMin)
            println("textMax: $textMax")
            println(openDialogMax)
            PopMessage(text = textError, 255.0, typeErr)
        }
    }

    @Composable
    private fun DisplayAreaBlobFilter() {
//        var text by remember { mutableStateOf("80") }
        val filterFlagAreaBlob by helloViewModel.stateAreaBlob.observeAsState(initial = false)
        val openDialogMin by helloViewModel.stateAreaBlobMin.observeAsState(initial = false)
        val textMin by helloViewModel.stateAreaBlobMinValue.observeAsState(initial = "25")
        val openDialogMax by helloViewModel.stateAreaBlobMax.observeAsState(initial = false)
        val textMax by helloViewModel.stateAreaBlobMaxValue.observeAsState(initial = "875")
//        var checked by remember { mutableStateOf(false) } //1
        val localFocusManager = LocalFocusManager.current
        Text(text = "Area blob filters")
        Row {
            IconToggleButton(
                checked = filterFlagAreaBlob,
                onCheckedChange = {
                    println("Filtered by area changed to: $it")
                    flagBlobArea = it
                    helloViewModel.onAreaBlobSelected(it)
                }) {
                Icon(
                    imageVector = if (filterFlagAreaBlob) Icons.Filled.CheckCircle else Icons.Outlined.CheckCircle,
                    contentDescription = //4
                    if (filterFlagAreaBlob) "Filtered by area"
                    else "Not filtered by area",
                    tint = Color(0xFF26C6DA)
                )
            }
            Spacer(modifier = Modifier.size(14.dp))
            TextField(
                modifier = Modifier.width(100.dp),
                value = textMin,
                onValueChange = { newValue ->
                    helloViewModel.onChangeAreaBlobMin(newValue)
                },
                label = {
                    Text("Min")
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done
                ),
                leadingIcon = {
                    Icon(Icons.Filled.Edit, "Icon min")
                },
                keyboardActions = KeyboardActions(
                    onDone = {
                        if(textMin.isNotEmpty()) {
                            try{
                                val valueT = textMin.toDouble()
                                if (!valueT.isNaN()) {
                                    if (valueT>0 && valueT<2055) {
                                        limitAreMin = valueT.toFloat()
                                        helloViewModel.onAreaBlobMinError(false)
                                    }else{
                                        println("Invalid values 4")
                                        typeErr = 4
                                        textError = "Invalid value, it must be between 0 and n, so value set to default"
                                        helloViewModel.onAreaBlobMinError(true)
                                    }
                                } else {
                                    println("Invalid Threshold Value signs 4")
                                    typeErr = 4
                                    helloViewModel.onAreaBlobMinError(true)
                                }
                            }catch(e: Exception){
                                println("Exception on conversion 4 : $e")
                                typeErr = 4
                                textError = "Error on conversion: $e, so value set to default"
                                helloViewModel.onAreaBlobMinError(true)
                            }

                        }else{
                            println("Invalid Threshold Value 4")
                            typeErr = 4
                            textError = "Threshold value is empty, so default value assigned"
                            helloViewModel.onAreaBlobMinError(true)
                            helloViewModel.onChangeAreaBlobMin("875")
                        }
                        localFocusManager.clearFocus()
                    }
                )
            )
            Spacer(modifier = Modifier.size(4.dp))
            TextField(
                modifier = Modifier.width(100.dp),
                value = textMax,
                onValueChange = { newValue ->
                    helloViewModel.onChangeAreaBlobMax(newValue)
                },
                label = {
                    Text("Max")
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done
                ),
                leadingIcon = {
                    Icon(Icons.Filled.Edit, "Icon max")
                },
                keyboardActions = KeyboardActions(
                    onDone = {
                        if(textMax.isNotEmpty()) {
                            try{
                                val valueT = textMax.toDouble()
                                if (!valueT.isNaN()) {
                                    if (valueT> thresholdBlobMin && valueT<10000) {
                                        thresholdBlobMax = valueT
                                        helloViewModel.onAreaBlobMaxError(false)
                                    }else{
                                        println("Invalid values 5")
                                        typeErr = 5
                                        textError = "Invalid value, it must be between Min and 255, so value set to default"
                                        helloViewModel.onAreaBlobMaxError(true)
                                    }
                                } else {
                                    println("Invalid Threshold Value signs 5")
                                    typeErr = 5
                                    helloViewModel.onAreaBlobMaxError(true)
                                }
                            }catch(e: Exception){
                                println("Exception on conversion 5: $e")
                                typeErr = 5
                                textError = "Error on conversion: $e, so value set to default"
                                helloViewModel.onAreaBlobMaxError(true)
                            }

                        }else{
                            println("Invalid Threshold Value 5")
                            typeErr = 5
                            textError = "Threshold value is empty, so default value assigned"
                            helloViewModel.onAreaBlobMaxError(true)
                            helloViewModel.onChangeAreaBlobMax("255")
                        }
                        localFocusManager.clearFocus()
                    }
                )
            )
        }
        if (openDialogMin || openDialogMax){
            println("textMin: $textMin")
            println(openDialogMin)
            println("textMax: $textMax")
            println(openDialogMax)
            PopMessage(text = textError, 255.0, typeErr)
        }
    }

    @Composable
    fun PopMessage(text: String, argDefault: Double, typeError: Int){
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
                        println("error type: $typeError")
                        when (typeError){
                            1->{
                                println("error type: $typeError")
                                thresholdValue = argDefault
                                helloViewModel.onChangeThreshold("80")
                                helloViewModel.onThresholdError(false)
                            }
                            2->{
                                println("error type: $typeError")
                                thresholdBlobMin = argDefault
                                helloViewModel.onChangeThresholdMin("120")
                                helloViewModel.onThresholdMinError(false)
                            }
                            3->{
                                println("error type: $typeError")
                                thresholdBlobMax = argDefault
                                helloViewModel.onChangeThresholdMax("255")
                                helloViewModel.onThresholdMaxError(false)
                            }
                            4->{
                                println("error type: $typeError")
                                limitAreMin = argDefault.toFloat()
                                helloViewModel.onChangeAreaBlobMin("25")
                                helloViewModel.onAreaBlobMinError(false)
                            }
                            5->{
                                println("error type: $typeError")
                                limitAreMax = argDefault.toFloat()
                                helloViewModel.onChangeAreaBlobMax("875")
                                helloViewModel.onAreaBlobMaxError(false)
                            }
                        }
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


