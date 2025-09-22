package com.example.memestreamapp.ui.feed

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.memestreamapp.databinding.FragmentFeedBinding
import com.example.memestreamapp.ui.common.FeedAdapter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.navigation.fragment.findNavController
import com.example.memestreamapp.R
import com.example.memestreamapp.data.network.RetrofitClients
import com.example.memestreamapp.data.model.GifObject
import com.example.memestreamapp.data.model.toGifObject

class FeedFragment : Fragment() {
    private var _vb: FragmentFeedBinding? = null
    private val vb get() = _vb!!

    private lateinit var adapter: FeedAdapter

    private val giphyApiKey = "rpH644XhdiCzPvLF5aaLEDvk1aeohiFx"

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _vb = FragmentFeedBinding.inflate(inflater, container, false)
        return vb.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        adapter = FeedAdapter { gif ->
            val url = gif.images.fixed_width?.url ?: gif.images.original.url
            val args = Bundle().apply { putString("imageUrl", url) }
            findNavController().navigate(R.id.createMemeFragment, args)
        }

        vb.recyclerFeed.layoutManager = LinearLayoutManager(requireContext())
        vb.recyclerFeed.adapter = adapter

        loadBackendFirstThenFallback()
    }

    private fun loadBackendFirstThenFallback() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                // 1) backend first
                val backend = withContext(Dispatchers.IO) {
                    RetrofitClients.backend.getMemes() // returns List<MemeDto>
                }
                val mapped: List<GifObject> = backend.map { it.toGifObject() }

                if (mapped.isNotEmpty()) {
                    adapter.submit(mapped)
                    return@launch
                }

                // 2) fallback if empty
                loadTrendingFallback()

            } catch (e: Exception) {
                e.printStackTrace()
                // 3) fallback on error
                loadTrendingFallback()
            }
        }
    }

    private suspend fun fetchTrending(): List<GifObject> =
        withContext(Dispatchers.IO) {
            RetrofitClients.giphy.trending(apiKey = giphyApiKey, limit = 25).data
        }

    private fun loadTrendingFallback() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val trending = fetchTrending()
                adapter.submit(trending)
            } catch (e: Exception) {
                e.printStackTrace()
                // TODO: show a Toast/Snackbar if you want
            }
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _vb = null }
}
