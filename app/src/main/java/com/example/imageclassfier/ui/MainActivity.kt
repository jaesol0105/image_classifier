package com.example.imageclassfier.ui

import android.Manifest
import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.ThumbnailUtils
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.util.Log
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.example.imageclassfier.R
import com.example.imageclassfier.databinding.ActivityMainBinding
import com.example.imageclassfier.network.ClassifierClient
import com.example.imageclassfier.repository.ClassifierRepository
import com.example.imageclassfier.utils.Constants
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.MultipartBody
import java.io.File
import java.io.FileOutputStream

private const val REQUEST_PHOTO = 0

class MainActivity : AppCompatActivity() {
    private lateinit var binding : ActivityMainBinding
    private lateinit var galleryLauncher: ActivityResultLauncher<Intent>
    private lateinit var cameraLauncher: ActivityResultLauncher<Intent>

    private val repository = ClassifierRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        galleryLauncher = registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            if (result.resultCode == Activity.RESULT_OK && result.data != null) {
                val uri = result.data!!.data ?: return@registerForActivityResult

                val imageFile = uriToFile(this, uri)
                val requestFile = imageFile.asRequestBody("image/*".toMediaTypeOrNull())
                val body = MultipartBody.Part.createFormData("image", imageFile.name, requestFile)

                lifecycleScope.launch {
                    try {
                        // val result = ClassifierClient.service.uploadImage(body)
                        val result = repository.imageClassify(body)!!
                        binding.tvClassificationResult.text = result.predictedStyle

                        var confidenceRate = ""
                        for (i in result.confidences.indices) {
                            confidenceRate += String.format("%s: %.1f%%\n", Constants.CLASSES[i], result.confidences[i] * 100)
                        }
                        binding.tvConfidencesResult.text = confidenceRate

                        var bitmap = if(Constants.CLASSES[result.classIndex] == Constants.CLASSES[0]) {
                            BitmapFactory.decodeResource(resources, R.drawable.casual1)}
                        else if(Constants.CLASSES[result.classIndex] == Constants.CLASSES[1]) {
                            BitmapFactory.decodeResource(resources, R.drawable.classic1)}
                        else if(Constants.CLASSES[result.classIndex] == Constants.CLASSES[2]) {
                            BitmapFactory.decodeResource(resources, R.drawable.modern1)}
                        else {
                            BitmapFactory.decodeResource(resources, R.drawable.natural1)}

                        binding.ivRecommendImg1.setImageBitmap(bitmap)
                        binding.ivClassificationResult.setImageBitmap(BitmapFactory.decodeFile(imageFile.path))

                        if (imageFile.exists()) {
                            imageFile.delete()
                        }

                    } catch (e: Exception) {
                        Log.e("res", "exception: ${e.message}")
                    }
                }
            }
        }

        cameraLauncher = registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                /*image = data?.getExtras()?.get("data") as Bitmap

                val dimension = Math.min(image.width, image.height)
                image = ThumbnailUtils.extractThumbnail(image, dimension, dimension)
                classification_image.setImageBitmap(image)
                image = Bitmap.createScaledBitmap(image, imageSize, imageSize, false)

                classifyImage(image)


                val photo = result.data?.extras?.get("data") as? Bitmap
                photo?.let {
                    // w
                    val dimension = Math.min(photo.width, photo.height)
                    val image = ThumbnailUtils.extractThumbnail(photo, dimension, dimension)

                    binding.ivClassificationResult.setImageBitmap(image)

                    val resized = Bitmap.createScaledBitmap(it, imageSize, imageSize, false)
                    classifyImage(resized)
                }*/
            }
        }


        binding.btnGallery.setOnClickListener {
            val intent = Intent(Intent.ACTION_PICK).apply {
                type = "image/*"
            }
            try {
                galleryLauncher.launch(intent)
            } catch (e: ActivityNotFoundException) {
                Toast.makeText(this, "갤러리 앱을 찾을 수 없습니다.", Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnCamera.setOnClickListener {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
                cameraLauncher.launch(intent)
            } else {
                ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.CAMERA), 100)
            }
        }

    }

    fun uriToFile(context: Context, uri: Uri): File {
        val inputStream = context.contentResolver.openInputStream(uri)!!
        val file = File.createTempFile("upload", ".jpg", context.cacheDir)
        val outputStream = FileOutputStream(file)

        inputStream.copyTo(outputStream)

        inputStream.close()
        outputStream.close()

        return file
    }
}