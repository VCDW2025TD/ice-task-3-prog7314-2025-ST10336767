package com.example.memestreamapp.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.memestreamapp.Giphy.FeedViewModel
import com.example.memestreamapp.Giphy.MemeAdapter
import com.example.memestreamapp.databinding.FragmentFeedBinding

class FeedFragment : Fragment() {

    private var _binding: FragmentFeedBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: FeedViewModel
    private lateinit var memeAdapter: MemeAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFeedBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel = ViewModelProvider(this).get(FeedViewModel::class.java)

        setupRecyclerView()
        observeViewModel()

        viewModel.fetchTrendingMemes()
    }

    private fun setupRecyclerView() {
        // Initialize the adapter only once
        memeAdapter = MemeAdapter(emptyList())
        binding.memeListRecyclerView.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = memeAdapter
        }
    }

    private fun observeViewModel() {
        viewModel.trendingMemes.observe(viewLifecycleOwner) { memeUrls ->
            if (memeUrls != null) {
                // Instead of creating a new adapter, update the existing one
                memeAdapter.updateMemes(memeUrls)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}