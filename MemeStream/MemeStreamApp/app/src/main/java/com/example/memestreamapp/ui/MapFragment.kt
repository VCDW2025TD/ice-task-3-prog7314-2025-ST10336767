package com.example.memestreamapp.ui

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.fragment.app.Fragment
import com.bumptech.glide.Glide
import com.bumptech.glide.request.target.CustomTarget
import com.bumptech.glide.request.transition.Transition
import com.example.memestreamapp.R
import com.example.memestreamapp.api.ApiService
import com.example.memestreamapp.Data.model.Meme
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.gms.maps.model.LatLngBounds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MapFragment : Fragment(R.layout.fragment_map), OnMapReadyCallback {

    private lateinit var googleMap: GoogleMap

    // Base URL for your server to handle relative image paths
    private val baseUrl = "https://yourserver.com" // <-- change to your backend

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val mapFragment =
            childFragmentManager.findFragmentById(R.id.mapFragment) as SupportMapFragment
        mapFragment.getMapAsync(this)
    }

    override fun onMapReady(map: GoogleMap) {
        googleMap = map

        enableUserLocation()
        fetchAndDisplayMemes()
    }

    private fun enableUserLocation() {
        if (ActivityCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            googleMap.isMyLocationEnabled = true

            val fusedLocationClient =
                LocationServices.getFusedLocationProviderClient(requireContext())

            fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                val targetLatLng = if (location != null) {
                    LatLng(location.latitude, location.longitude)
                } else {
                    LatLng(-33.9249, 18.4241) // fallback to Cape Town
                }

                googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(targetLatLng, 12f))
            }
        } else {
            ActivityCompat.requestPermissions(
                requireActivity(),
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                100
            )
        }
    }

    private fun fetchAndDisplayMemes() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val userId = "some_user_id"
                val response = ApiService.create().getMemes(userId)
                if (response.isSuccessful) {
                    val memes = response.body()?.memes ?: emptyList()

                    withContext(Dispatchers.Main) {
                        Toast.makeText(
                            context,
                            "Connected! ${memes.size} memes",
                            Toast.LENGTH_SHORT
                        ).show()
                    }

                    memes.forEach { meme ->
                        val position = LatLng(meme.lat, meme.lng)

                        Glide.with(this@MapFragment)
                            .asBitmap()
                            .load(meme.fullImageUrl)  // 👈 use helper to fix /uploads
                            .override(100, 100)
                            .centerCrop()
                            .into(object : CustomTarget<Bitmap>() {
                                override fun onResourceReady(
                                    resource: Bitmap,
                                    transition: Transition<in Bitmap>?
                                ) {
                                    val markerOptions = MarkerOptions()
                                        .position(position)
                                        .title(meme.caption)
                                        .icon(BitmapDescriptorFactory.fromBitmap(resource))

                                    googleMap.addMarker(markerOptions)
                                }

                                override fun onLoadCleared(placeholder: android.graphics.drawable.Drawable?) {}
                            })
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Failed: ${e.message}", Toast.LENGTH_LONG).show()
                    Log.e("MapFragment", "Error fetching memes", e)
                }
            }
        }
    }


    // Helper: load thumbnail
    private fun loadThumbnail(url: String, size: Int, onReady: (Bitmap?) -> Unit) {
        Glide.with(this)
            .asBitmap()
            .load(url)
            .override(size, size)
            .centerCrop()
            .into(object : CustomTarget<Bitmap>() {
                override fun onResourceReady(resource: Bitmap, transition: Transition<in Bitmap>?) {
                    onReady(resource)
                }
                override fun onLoadCleared(placeholder: android.graphics.drawable.Drawable?) {
                    onReady(null)
                }
            })
    }
    }
