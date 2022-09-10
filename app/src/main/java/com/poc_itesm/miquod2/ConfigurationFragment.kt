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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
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
            DisplayCirBlobFilter()
            DisplayConBlobFilter()
            DisplayInertiaBlobFilter()
            DisplayColorBlobFilter()
        }
    }

    @Composable
    fun DisplayColorBlobFilter() {
        val filterFlagColorBlob by helloViewModel.stateColorBlob.observeAsState(initial = false)
        val localFocusManager = LocalFocusManager.current
        Text(text = "Inertia blob filters")
        Row {
            IconToggleButton(
                checked = filterFlagColorBlob,
                onCheckedChange = {
                    println("Filtered by Con changed to: $it")
                    flagBlobColor = it
                    helloViewModel.onColorBlobSelected(it)
                }) {
                Icon(
                    imageVector = if (filterFlagColorBlob) Icons.Filled.CheckCircle else Icons.Outlined.CheckCircle,
                    contentDescription = //4
                    if (filterFlagColorBlob) "Filtered by Con"
                    else "Not filtered by Con",
                    tint = Color(0xFF26C6DA)
                )
            }
            Spacer(modifier = Modifier.size(14.dp))
            Text(
                text = if (filterFlagColorBlob) "Clear dyes" else "Dark dyes",
                color = if (filterFlagColorBlob) Color.LightGray else Color.DarkGray,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
        }
    }

    @Composable
    fun DisplayInertiaBlobFilter() {
        val filterFlagIneBlob by helloViewModel.stateIneBlob.observeAsState(initial = false)
        val openDialogMin by helloViewModel.stateIneBlobMin.observeAsState(initial = false)
        val textMin by helloViewModel.stateIneBlobMinValue.observeAsState(initial = "0.01")
        val openDialogMax by helloViewModel.stateIneBlobMax.observeAsState(initial = false)
        val textMax by helloViewModel.stateIneBlobMaxValue.observeAsState(initial = "1.0")
//        var checked by remember { mutableStateOf(false) } //1
        val localFocusManager = LocalFocusManager.current
        Text(text = "Inertia blob filters")
        Row {
            IconToggleButton(
                checked = filterFlagIneBlob,
                onCheckedChange = {
                    println("Filtered by Con changed to: $it")
                    flagBlobConvexity = it
                    helloViewModel.onIneBlobSelected(it)
                }) {
                Icon(
                    imageVector = if (filterFlagIneBlob) Icons.Filled.CheckCircle else Icons.Outlined.CheckCircle,
                    contentDescription = //4
                    if (filterFlagIneBlob) "Filtered by Con"
                    else "Not filtered by Con",
                    tint = Color(0xFF26C6DA)
                )
            }
            Spacer(modifier = Modifier.size(14.dp))
            TextField(
                modifier = Modifier.width(100.dp),
                value = textMin,
                onValueChange = { newValue ->
                    helloViewModel.onChangeIneBlobMin(newValue)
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
                                    if (valueT in 0.0..1.0) {
                                        limitConvMin= valueT.toFloat()
                                        helloViewModel.onIneBlobMinError(false)
                                    }else{
                                        println("Invalid values 10")
                                        typeErr = 10
                                        textError = "Invalid value, it must be between 0 and 1.0, so value set to default"
                                        helloViewModel.onIneBlobMinError(true)
                                    }
                                } else {
                                    println("Invalid Threshold Value signs 10")
                                    typeErr = 10
                                    helloViewModel.onIneBlobMinError(true)
                                }
                            }catch(e: Exception){
                                println("Exception on conversion 10 : $e")
                                typeErr = 10
                                textError = "Error on conversion: $e, so value set to default"
                                helloViewModel.onIneBlobMinError(true)
                            }

                        }else{
                            println("Invalid Threshold Value 10")
                            typeErr = 10
                            textError = "Threshold value is empty, so default value assigned"
                            helloViewModel.onIneBlobMinError(true)
                            helloViewModel.onChangeIneBlobMin("0.01")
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
                    helloViewModel.onChangeIneBlobMax(newValue)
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
                                    if (valueT in thresholdBlobMin..1.0) {
                                        limitConvMax = valueT.toFloat()
                                        helloViewModel.onIneBlobMaxError(false)
                                    }else{
                                        println("Invalid values 11")
                                        typeErr = 11
                                        textError = "Invalid value, it must be between Min and 1.0, so value set to default"
                                        helloViewModel.onIneBlobMaxError(true)
                                    }
                                } else {
                                    println("Invalid Threshold Value signs 11")
                                    typeErr = 11
                                    helloViewModel.onIneBlobMaxError(true)
                                }
                            }catch(e: Exception){
                                println("Exception on conversion 11: $e")
                                typeErr = 11
                                textError = "Error on conversion: $e, so value set to default"
                                helloViewModel.onIneBlobMaxError(true)
                            }

                        }else{
                            println("Invalid Threshold Value 11")
                            typeErr = 11
                            textError = "Threshold value is empty, so default value assigned"
                            helloViewModel.onIneBlobMaxError(true)
                            helloViewModel.onChangeIneBlobMax("1.0")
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
    fun DisplayConBlobFilter() {
        val filterFlagConBlob by helloViewModel.stateConBlob.observeAsState(initial = false)
        val openDialogMin by helloViewModel.stateConBlobMin.observeAsState(initial = false)
        val textMin by helloViewModel.stateConBlobMinValue.observeAsState(initial = "0.01")
        val openDialogMax by helloViewModel.stateConBlobMax.observeAsState(initial = false)
        val textMax by helloViewModel.stateConBlobMaxValue.observeAsState(initial = "1.0")
//        var checked by remember { mutableStateOf(false) } //1
        val localFocusManager = LocalFocusManager.current
        Text(text = "Convexity blob filters")
        Row {
            IconToggleButton(
                checked = filterFlagConBlob,
                onCheckedChange = {
                    println("Filtered by Con changed to: $it")
                    flagBlobConvexity = it
                    helloViewModel.onConBlobSelected(it)
                }) {
                Icon(
                    imageVector = if (filterFlagConBlob) Icons.Filled.CheckCircle else Icons.Outlined.CheckCircle,
                    contentDescription = //4
                    if (filterFlagConBlob) "Filtered by Con"
                    else "Not filtered by Con",
                    tint = Color(0xFF26C6DA)
                )
            }
            Spacer(modifier = Modifier.size(14.dp))
            TextField(
                modifier = Modifier.width(100.dp),
                value = textMin,
                onValueChange = { newValue ->
                    helloViewModel.onChangeConBlobMin(newValue)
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
                                    if (valueT in 0.0..1.0) {
                                        limitConvMin= valueT.toFloat()
                                        helloViewModel.onConBlobMinError(false)
                                    }else{
                                        println("Invalid values 8")
                                        typeErr = 8
                                        textError = "Invalid value, it must be between 0 and 1.0, so value set to default"
                                        helloViewModel.onConBlobMinError(true)
                                    }
                                } else {
                                    println("Invalid Threshold Value signs 8")
                                    typeErr = 8
                                    helloViewModel.onConBlobMinError(true)
                                }
                            }catch(e: Exception){
                                println("Exception on conversion 8 : $e")
                                typeErr = 8
                                textError = "Error on conversion: $e, so value set to default"
                                helloViewModel.onConBlobMinError(true)
                            }

                        }else{
                            println("Invalid Threshold Value 8")
                            typeErr = 8
                            textError = "Threshold value is empty, so default value assigned"
                            helloViewModel.onConBlobMinError(true)
                            helloViewModel.onChangeConBlobMin("0.01")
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
                    helloViewModel.onChangeConBlobMax(newValue)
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
                                    if (valueT in thresholdBlobMin..1.0) {
                                        limitConvMax = valueT.toFloat()
                                        helloViewModel.onConBlobMaxError(false)
                                    }else{
                                        println("Invalid values 9")
                                        typeErr = 9
                                        textError = "Invalid value, it must be between Min and 1.0, so value set to default"
                                        helloViewModel.onConBlobMaxError(true)
                                    }
                                } else {
                                    println("Invalid Threshold Value signs 9")
                                    typeErr = 9
                                    helloViewModel.onConBlobMaxError(true)
                                }
                            }catch(e: Exception){
                                println("Exception on conversion 9: $e")
                                typeErr = 9
                                textError = "Error on conversion: $e, so value set to default"
                                helloViewModel.onConBlobMaxError(true)
                            }

                        }else{
                            println("Invalid Threshold Value 9")
                            typeErr = 9
                            textError = "Threshold value is empty, so default value assigned"
                            helloViewModel.onConBlobMaxError(true)
                            helloViewModel.onChangeConBlobMax("1.0")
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
    private fun DisplayCirBlobFilter() {
        val filterFlagCirBlob by helloViewModel.stateCirBlob.observeAsState(initial = false)
        val openDialogMin by helloViewModel.stateCirBlobMin.observeAsState(initial = false)
        val textMin by helloViewModel.stateCirBlobMinValue.observeAsState(initial = "0.5")
        val openDialogMax by helloViewModel.stateCirBlobMax.observeAsState(initial = false)
        val textMax by helloViewModel.stateCirBlobMaxValue.observeAsState(initial = "1.0")
//        var checked by remember { mutableStateOf(false) } //1
        val localFocusManager = LocalFocusManager.current
        Text(text = "Circularity blob filters")
        Row {
            IconToggleButton(
                checked = filterFlagCirBlob,
                onCheckedChange = {
                    println("Filtered by Cir changed to: $it")
                    flagBlobCircularity = it
                    helloViewModel.onCirBlobSelected(it)
                }) {
                Icon(
                    imageVector = if (filterFlagCirBlob) Icons.Filled.CheckCircle else Icons.Outlined.CheckCircle,
                    contentDescription = //4
                    if (filterFlagCirBlob) "Filtered by Cir"
                    else "Not filtered by Cir",
                    tint = Color(0xFF26C6DA)
                )
            }
            Spacer(modifier = Modifier.size(14.dp))
            TextField(
                modifier = Modifier.width(100.dp),
                value = textMin,
                onValueChange = { newValue ->
                    helloViewModel.onChangeCirBlobMin(newValue)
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
                                    if (valueT in 0.0..1.0) {
                                        minCircularity = valueT.toFloat()
                                        helloViewModel.onCirBlobMinError(false)
                                    }else{
                                        println("Invalid values 6")
                                        typeErr = 6
                                        textError = "Invalid value, it must be between 0 and 1.0, so value set to default"
                                        helloViewModel.onCirBlobMinError(true)
                                    }
                                } else {
                                    println("Invalid Threshold Value signs 6")
                                    typeErr = 6
                                    helloViewModel.onCirBlobMinError(true)
                                }
                            }catch(e: Exception){
                                println("Exception on conversion 6 : $e")
                                typeErr = 6
                                textError = "Error on conversion: $e, so value set to default"
                                helloViewModel.onCirBlobMinError(true)
                            }

                        }else{
                            println("Invalid Threshold Value 6")
                            typeErr = 6
                            textError = "Threshold value is empty, so default value assigned"
                            helloViewModel.onCirBlobMinError(true)
                            helloViewModel.onChangeCirBlobMin("0.5")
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
                    helloViewModel.onChangeCirBlobMax(newValue)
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
                                    if (valueT in thresholdBlobMin..1.0) {
                                        maxCircularity = valueT.toFloat()
                                        helloViewModel.onCirBlobMaxError(false)
                                    }else{
                                        println("Invalid values 7")
                                        typeErr = 7
                                        textError = "Invalid value, it must be between Min and 1.0, so value set to default"
                                        helloViewModel.onCirBlobMaxError(true)
                                    }
                                } else {
                                    println("Invalid Threshold Value signs 7")
                                    typeErr = 7
                                    helloViewModel.onCirBlobMaxError(true)
                                }
                            }catch(e: Exception){
                                println("Exception on conversion 7: $e")
                                typeErr = 7
                                textError = "Error on conversion: $e, so value set to default"
                                helloViewModel.onCirBlobMaxError(true)
                            }

                        }else{
                            println("Invalid Threshold Value 7")
                            typeErr = 7
                            textError = "Threshold value is empty, so default value assigned"
                            helloViewModel.onCirBlobMaxError(true)
                            helloViewModel.onChangeCirBlobMax("1.0")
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
                                        limitAreaMin = valueT.toFloat()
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
                                        limitAreaMax = valueT.toFloat()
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
                                limitAreaMin = argDefault.toFloat()
                                helloViewModel.onChangeAreaBlobMin("25")
                                helloViewModel.onAreaBlobMinError(false)
                            }
                            5->{
                                println("error type: $typeError")
                                limitAreaMax = argDefault.toFloat()
                                helloViewModel.onChangeAreaBlobMax("875")
                                helloViewModel.onAreaBlobMaxError(false)
                            }
                            6->{
                                println("error type: $typeError")
                                minCircularity = argDefault.toFloat()
                                helloViewModel.onChangeCirBlobMin("0.5")
                                helloViewModel.onCirBlobMinError(false)
                            }
                            7->{
                                println("error type: $typeError")
                                maxCircularity = argDefault.toFloat()
                                helloViewModel.onChangeCirBlobMax("1.0")
                                helloViewModel.onCirBlobMaxError(false)
                            }
                            8->{
                                println("error type: $typeError")
                                limitConvMin = argDefault.toFloat()
                                helloViewModel.onChangeConBlobMin("0.01")
                                helloViewModel.onConBlobMinError(false)
                            }
                            9->{
                                println("error type: $typeError")
                                limitConvMax = argDefault.toFloat()
                                helloViewModel.onChangeConBlobMax("1.0")
                                helloViewModel.onConBlobMaxError(false)
                            }
                            10->{
                                println("error type: $typeError")
                                limitRatioInertiaMin = argDefault.toFloat()
                                helloViewModel.onChangeIneBlobMin("0.1")
                                helloViewModel.onIneBlobMinError(false)
                            }
                            11->{
                                println("error type: $typeError")
                                limitRatioInertiaMax = argDefault.toFloat()
                                helloViewModel.onChangeIneBlobMax("1.0")
                                helloViewModel.onIneBlobMaxError(false)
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


