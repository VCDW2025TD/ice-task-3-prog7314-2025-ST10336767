package com.example.memestreamapp.ui

import android.Manifest
import android.R
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.util.Base64
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.example.memestreamapp.Data.model.MemeEntity
import com.example.memestreamapp.Data.model.MemePost
import com.example.memestreamapp.Data.model.scheduleMemeSync
import com.example.memestreamapp.MemeApp
import com.example.memestreamapp.api.ApiService
import com.example.memestreamapp.databinding.FragmentCreateMemeBinding
import com.example.memestreamapp.databinding.FragmentFeedBinding
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.UUID
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody

class CreateMemeFragment : Fragment() {
    private lateinit var memeImageView: ImageView
    private lateinit var captionEditText: EditText
    private lateinit var uploadButton: Button
    private lateinit var selectMemeButton: Button
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private var selectedImageUri: Uri? = null

    private  var _binding: FragmentCreateMemeBinding? = null

    private val binding get() = _binding!!


    companion object {
        private const val PICK_IMAGE_REQUEST = 1
        private const val LOCATION_PERMISSION_REQUEST_CODE = 2
        // Replace with your API base URL
        private const val BASE_URL = "http://10.0.2.2:5000/"
    }

    // Retrofit service setup
    private val gson: Gson = GsonBuilder().setLenient().create()
    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    private val apiService = retrofit.create(ApiService::class.java)

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
//        val view = inflater.inflate(R.layout.fragment_create_meme, container, false)
        _binding = FragmentCreateMemeBinding.inflate(inflater, container, false)

        memeImageView = binding.memeImageView
        captionEditText = binding.captionEditText
        uploadButton = binding.uploadButton
        selectMemeButton = binding.selectMemeButton

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity())

        selectMemeButton.setOnClickListener {
            // Pick image from gallery
            val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
            startActivityForResult(intent, PICK_IMAGE_REQUEST)
        }

        uploadButton.setOnClickListener {
            // Trigger the upload process
            if (selectedImageUri != null) {
                uploadMeme()
            } else {
                Toast.makeText(context, "Please select an image first.", Toast.LENGTH_SHORT).show()
            }
        }

//        return view }
            return binding.root

    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == Activity.RESULT_OK) {
            data?.data?.let { uri ->
                selectedImageUri = uri
                memeImageView.setImageURI(uri)
                // You would use this URI to load the image for caption overlay
            }
        }
    }

    private fun uploadMeme() {
        val caption = captionEditText.text.toString()

        if (selectedImageUri == null) {
            Toast.makeText(context, "Please select an image first.", Toast.LENGTH_SHORT).show()
            return
        }

        // Check location permission
        if (ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.ACCESS_FINE_LOCATION
            )
            != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                requireActivity(),
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                LOCATION_PERMISSION_REQUEST_CODE
            )
            return
        }

        fusedLocationClient.lastLocation.addOnSuccessListener { location ->
            val lat = location?.latitude ?: 0.0
            val lng = location?.longitude ?: 0.0

            // Convert URI to Bitmap
            val bitmap = MediaStore.Images.Media.getBitmap(
                requireContext().contentResolver,
                selectedImageUri
            )
            val captionedBitmap = overlayCaptionOnBitmap(bitmap, caption)

            // Save bitmap to a temporary file
            val file = File(requireContext().cacheDir, "meme_${UUID.randomUUID()}.png")
            file.outputStream().use { out ->
                captionedBitmap.compress(Bitmap.CompressFormat.PNG, 80, out)
            }

            val meme = MemeEntity(
                id = UUID.randomUUID().toString(),
                userId = "some_user_id",
                imageUri = file.absolutePath, // ✅ now 'file' exists
                caption = caption,
                lat = lat,
                lng = lng,
                timestamp = System.currentTimeMillis(),
                isSynced = false
            )

            // Save locally
            CoroutineScope(Dispatchers.IO).launch {
                (requireActivity().application as MemeApp).database.memeDao().insertMeme(meme)
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Meme saved offline!", Toast.LENGTH_SHORT).show()
                    scheduleMemeSync(requireContext()) // ✅ schedules sync
                    memeImageView.setImageResource(0)
                    captionEditText.text.clear()
                    selectedImageUri = null
                }
            }
            }
        }






    /**
     * Option 2: Overlays a caption on a bitmap using a Canvas.
     */
    private fun overlayCaptionOnBitmap(originalBitmap: Bitmap, caption: String): Bitmap {
        val mutableBitmap = originalBitmap.copy(Bitmap.Config.ARGB_8888, true)
        val canvas = Canvas(mutableBitmap)
        val paint = Paint().apply {
            color = Color.WHITE
            textSize = 50f
            isFakeBoldText = true
            // Add a stroke for better visibility against various backgrounds
            style = Paint.Style.FILL_AND_STROKE
            strokeWidth = 2f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }

        // Draw the text in a strategic location (e.g., bottom-center)
        val xPos = (mutableBitmap.width / 2).toFloat()
        val yPos = mutableBitmap.height - 50f

        // Draw the black outline first
        val blackPaint = Paint(paint).apply {
            color = Color.BLACK
            style = Paint.Style.STROKE
            strokeWidth = 6f
        }
        canvas.drawText(caption, xPos, yPos, blackPaint)

        // Then draw the white text
        canvas.drawText(caption, xPos, yPos, paint)

        return mutableBitmap
    }
}