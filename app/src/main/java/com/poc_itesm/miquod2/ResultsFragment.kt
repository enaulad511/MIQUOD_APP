package com.poc_itesm.miquod2

import android.graphics.Bitmap
import android.os.Bundle
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.Button
import androidx.compose.material.MaterialTheme
import androidx.compose.material.OutlinedTextField
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.Fragment
import androidx.navigation.NavController
import androidx.navigation.Navigation
import java.io.File
import java.text.DateFormat.getDateInstance
import java.text.DateFormat.getTimeInstance
import java.util.*


@ExperimentalComposeUiApi
class ResultsFragment : Fragment() {
    private var navController: NavController? = null
    private lateinit var dataParameter: Results
    private lateinit var dataShow: List<Map<String, String>>
    private lateinit var targetsToShow: MutableList<String>
    private lateinit var imgUri: UriImg


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        dataParameter = requireArguments().getParcelable("data")!!
        imgUri = requireArguments().getParcelable("dataUri")!!
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?
    ): View {
        // Inflate the layout for this fragment
        dataShow = dataParameter.data
        targetsToShow = arrayListOf("Target 1")
        val targetSize = storeTargetAreas[0].size
        for ((i, item) in dataShow.withIndex()){
            when (i){
                0-> targetsToShow[i] = "Target ${i+1}"
                in 1 until targetSize -> targetsToShow.add(i, "Target ${i+1}")
            }
        }
        return ComposeView(requireContext()).apply {
            setContent {
                navController = Navigation.findNavController(this)
                Main("Results Display")
            }
        }
    }

    @Composable
    fun Main(title: String) {
        Column (
            verticalArrangement = Arrangement.SpaceEvenly,
            horizontalAlignment = Alignment.CenterHorizontally,
/*            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth()*/
        ) {
            Title(title = title)
            DisplayResultData(parameters = dataShow, flag = true)
        }
    }

    @Composable
    fun SaveDataButton() {
        Button(
            onClick = {
                saveDataText()
            }
        ){
            Text(text = "Save Data")
        }
    }

    private fun saveDataText() {
        val path = requireContext().getExternalFilesDir(null)
        val letDirectory = File(path, "/MIQUOD")
        letDirectory.mkdirs()
        val sdf = getDateInstance()
        val currentDate = sdf.format(Calendar.getInstance().time)
        val sdf1 = getTimeInstance()
        val currentTime = sdf1.format(Calendar.getInstance().time)
        println("saved at $letDirectory")
        val file = File(letDirectory, "Data_${currentDate}_out.txt")
        var text = "Data for $selectionCalculation calculations in $currentDate at $currentTime \n"
        file.appendText(text)
        text = "Key \t Value \n"
        file.appendText(text)
        var value = ""
        for (item in parametersResult[0]) {
            text = "${item.key} \t ${item.value}"
            for (j in 1 until parametersResult.size) {
                value = if (!parametersResult[j][item.key].isNullOrBlank()){
                    parametersResult[j][item.key]!!
                }else{
                    "0.0000"
                }
                text += "\t $value"
            }
            text += "\n"
            file.appendText(text)
        }
    }
    @Composable
    fun Title(title: String){
        Text(text = title, fontSize = 30.sp)
    }

    @Composable
    fun DisplayResultData(parameters: List<Map<String, String>>, flag: Boolean){
        val targetIndToShow by helloViewModel.indTargetShow.observeAsState(initial = 0)
        if (flag){
            Column(
                verticalArrangement = Arrangement.SpaceEvenly,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row (
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(
                        modifier = Modifier.width(200.dp)
                    ) {
                        Text("Result Data: ",
                            modifier = Modifier.padding(4.dp)
                        )
                        LazyColumn(
                            verticalArrangement = Arrangement.SpaceEvenly,
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.height(260.dp)
                        ) {
                            items(items = parameters[targetIndToShow].keys.toList()){
                                ResultText(key = it, parameters[targetIndToShow])
                            }
                        }
                    }
                    Spacer(modifier = Modifier.padding(15.dp))
                    Column(
                        modifier = Modifier.width(80.dp)
                    ) {
                        LazyColumn(
                            verticalArrangement = Arrangement.SpaceEvenly,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            items(items = targetsToShow){
                                TargetToShow(key = it, elements = targetsToShow)
                            }
                        }

                    }
                }
                DisplayImageTarget(targetIndToShow)
                SaveDataButton()
            }

        }else{
            Column {
                Text("Result data:",
                    modifier = Modifier.padding(4.dp)
                )
                Text(text = "Data not available")
            }
        }

    }

    @Composable
    fun DisplayImageTarget(targetInd: Int) {
        var bitmap = MediaStore.Images.Media.getBitmap(requireContext().contentResolver, imgUri.dataUri)
        val rectangle = storeTargetAreas[0][targetInd]
        bitmap = Bitmap.createBitmap(bitmap, rectangle.y.toInt(), rectangle.x.toInt(),
            rectangle.height.toInt(), rectangle.width.toInt())
        val widthImg = bitmap.width
        val heightImg = bitmap.height
        val arOriginal = widthImg.toFloat()/heightImg.toFloat()
        val screenWidthVerticalPosition = 360
        var scaleFlag = false
        if (widthImg>screenWidthVerticalPosition){
            scaleFlag = true
            println("scale activated targets")
            bitmap = Bitmap.createScaledBitmap(bitmap,
                screenWidthVerticalPosition, (screenWidthVerticalPosition/arOriginal).toInt(), false)
        }
        var ar = 1f
        if (scaleFlag){
            ar = arOriginal
        }
        Canvas(
            modifier = Modifier
                .fillMaxWidth(0.3f)
                .aspectRatio(ar)
//                .padding(5.dp)
        ){
            drawImage(
                image = bitmap.asImageBitmap()
            )
            when (selectionCalculation){
                "Concentration"-> {
                    println("Not particles to show")
                }
                "Particle"-> {
                    for (item in storeParticlePositions[0][targetInd]){
                        drawCircle(
                            color = Color(0xFFFF009C),
                            radius = 5f,
                            center = Offset(item.x.toFloat(), item.y.toFloat())
                        )
                    }

                }
            }

        }
    }

    @Composable
    fun TargetToShow(key: String, elements: List<String>){
        Text(text = key,
            style = MaterialTheme.typography.h6,
            modifier = Modifier.clickable(onClick = {
                for ((i,item) in  elements.withIndex()){
                    if (item == key){
                        helloViewModel.onSelectedTargetShow(i)
                        println("index to show: $i")
                    }
                }
            })
        )
    }



    @Composable
    fun ResultText(key: String, values: Map<String, String>){
        var text = ""
        Column {
            OutlinedTextField(value = values[key].toString(),
                onValueChange = {text = it},
                label = { Text("$key: ") }
            )
        }
    }

    @Preview(showBackground = true)
    @Composable
    fun DefaultPreview() {
        Main("Results")
    }
}