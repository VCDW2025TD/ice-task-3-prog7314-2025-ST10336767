package com.example.memestreamapp.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.memestreamapp.Adapters.UserMemeAdapter
import com.example.memestreamapp.Data.model.Meme
import com.example.memestreamapp.Data.model.MemeEntity
import com.example.memestreamapp.Data.model.toMeme
import com.example.memestreamapp.Data.model.toEntity
import com.example.memestreamapp.MemeApp
import com.example.memestreamapp.R
import com.example.memestreamapp.api.ApiService
import com.example.memestreamapp.databinding.FragmentProfileBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ProfileFragment : Fragment(R.layout.fragment_profile) {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private val apiService by lazy { ApiService.create() }
    private val memeDao by lazy { (requireActivity().application as MemeApp).database.memeDao() }

    private val userId = "some_user_id" // Replace with logged-in user ID

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentProfileBinding.bind(view)

        binding.recyclerUserMemes.layoutManager = LinearLayoutManager(context)

        loadUserMemes()
    }

    private fun loadUserMemes() {
        lifecycleScope.launch {
            // 1️⃣ Load cached memes from Room first
            val cachedEntities = withContext(Dispatchers.IO) { memeDao.getUserMemes(userId) }
            val cachedMemes = cachedEntities.map { it.toMeme() }
            binding.recyclerUserMemes.adapter = UserMemeAdapter(cachedMemes) { meme -> shareMeme(meme) }

            // 2️⃣ Fetch latest memes from API
            try {
                val response = apiService.getMemes(userId)
                if (response.isSuccessful) {
                    val apiMemes = response.body()?.memes ?: emptyList()

                    // Update RecyclerView
                    binding.recyclerUserMemes.adapter = UserMemeAdapter(apiMemes) { meme -> shareMeme(meme) }

                    // Save API memes locally (Room)
                    val entities = apiMemes.map { it.toEntity() }
                    withContext(Dispatchers.IO) { memeDao.insertMemes(entities) }

                    Toast.makeText(context, "Loaded ${apiMemes.size} memes", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "API fetch failed: ${response.code()}", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(context, "API error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun shareMeme(meme: Meme) {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, "${meme.caption}\n${meme.imageUrl}")
        }
        startActivity(Intent.createChooser(shareIntent, "Share meme via"))
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
