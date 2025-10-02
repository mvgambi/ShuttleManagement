package com.example.shuttlemanagement.data

import android.content.Context
import android.net.Uri
import android.util.Log
import android.widget.Toast
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavController
import com.example.shuttlemanagement.models.Passenger
import com.example.shuttlemanagement.navigation.ROUTE_DASHBOARD
import com.example.shuttlemanagement.navigation.ROUTE_VIEW_PASSENGER
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.OkHttp
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody
import java.io.InputStream

class PassengerViewModel:ViewModel() {
    val cloudinaryUrl = "https://api.cloudinary.com/v1_1/dmv42qgpo/image/upload"
    val uploadPreset = "app_images"
    fun uploadPassenger(imageUri: Uri?,name:String,gender:String,nationality:String,age:String,diagnosis:String,context: Context,navController: NavController){

        viewModelScope.launch (Dispatchers.IO){
            try {
                val imageUrl = imageUri?.let { uploadToCloudinary(context,it) }
                val ref = FirebaseDatabase.getInstance().getReference("Passengers").push()
                val passengerData = mapOf(
                    "id" to ref.key,
                    "name" to name,
                    "gender" to gender,
                    "nationality" to nationality,
                    "age" to age,
                    "diagnosis" to diagnosis,
                    "imageUrl" to imageUrl
                )
                ref.setValue(passengerData).await()
                withContext(Dispatchers.Main){
                    Toast.makeText(context,"Passenger saved Successfully",Toast.LENGTH_LONG).show()
                    navController.navigate(ROUTE_VIEW_PASSENGER)
                }

            }catch (e: Exception){
                withContext(Dispatchers.Main){
                    Toast.makeText(context,"Passenger not saved",Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun uploadToCloudinary(context:Context,uri: Uri):String{
        val contentResolver = context.contentResolver
        val inputStream: InputStream? = contentResolver.openInputStream(uri)
        val fileBytes = inputStream?.readBytes() ?: throw  Exception("Image read failed")
        val requestBody = MultipartBody.Builder().setType(MultipartBody.FORM)
            .addFormDataPart("file","image.jpg",
                RequestBody.create("image/*".toMediaTypeOrNull(),fileBytes))
            .addFormDataPart("upload_preset",uploadPreset).build()
        val request = Request.Builder().url(cloudinaryUrl).post(requestBody).build()
        val response = OkHttpClient().newCall(request).execute()
        if(!response.isSuccessful) throw Exception("Upload failed")
        val responseBody = response.body?.string()
        val secureUrl = Regex("\"secure_url\":\"(.*?)\"")
            .find(responseBody ?: "")?.groupValues?.get(1)
        return secureUrl ?: throw Exception("Failed to get image URL")
    }
    private val _passengers = mutableStateListOf<Passenger>()
    val passengers:List<Passenger> = _passengers

    fun fetchPassengers(context: Context){
        val ref  = FirebaseDatabase.getInstance().getReference("Passengers")
        ref.get().addOnSuccessListener { snapshot ->
            _passengers.clear()
            for(child in snapshot.children){
                val passenger = child.getValue(Passenger::class.java)
                passenger?.let {
                    it.id = child.key
                    _passengers.add(it) }
            }
        }.addOnFailureListener{
            Toast.makeText(context,"Failed to load passengers",Toast.LENGTH_LONG).show()
        }
    }
    fun deletePassengers(passengerId: String,context: Context){
        val ref = FirebaseDatabase.getInstance()
            .getReference("Passengers").child(passengerId)
        ref.removeValue().addOnSuccessListener {
            _passengers.removeAll{it.id == passengerId}
        }.addOnFailureListener{
            Toast.makeText(context,"Passenger not deleted",Toast.LENGTH_LONG).show()
        }
    }
    fun updatePassengers(passengerId: String,
                      imageUri: Uri?,
                      name: String,
                      gender: String,
                      nationality: String,
                      age: String,
                      diagnosis: String,
                      context: Context,
                      navController: NavController){
        viewModelScope.launch (Dispatchers.IO){
            try {
                val imageurl = imageUri?.let { uploadToCloudinary(context,it) }
                val updatePassenger = mapOf(
                    "id" to passengerId,
                    "name" to name,
                    "gender" to gender,
                    "nationality" to nationality,
                    "age" to age,
                    "diagnosis" to diagnosis,
                    "imageUrl" to imageurl
                )
                val ref = FirebaseDatabase.getInstance()
                    .getReference("Passengers").child(passengerId)
                ref.setValue(updatePassenger).await()
                fetchPassengers(context)
                withContext(Dispatchers.Main){
                    Toast.makeText(context,"Passenger updated successfully",Toast.LENGTH_LONG).show()
                    navController.navigate(ROUTE_DASHBOARD)
                }
            }catch (e: Exception){
                withContext(Dispatchers.Main){
                    Toast.makeText(context,"Update failed",Toast.LENGTH_LONG).show()
                }
            }
        }

    }


}