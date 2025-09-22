package com.example.memestreamapp.ui.profile

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.memestreamapp.databinding.FragmentProfileBinding
import com.example.memestreamapp.data.network.RetrofitClients
import com.example.memestreamapp.data.model.toGifObject
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.example.memestreamapp.data.local.UserId // your anon id helper

class ProfileFragment : Fragment() {
    private var _vb: FragmentProfileBinding? = null
    private val vb get() = _vb!!
    private lateinit var adapter: ProfileAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _vb = FragmentProfileBinding.inflate(inflater, container, false)
        return vb.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        adapter = ProfileAdapter()
        vb.recyclerProfile.layoutManager = LinearLayoutManager(requireContext())
        vb.recyclerProfile.adapter = adapter
        loadMine()
    }

    private fun loadMine() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val uid = FirebaseAuth.getInstance().currentUser?.uid
                    ?: UserId.get(requireContext())
                val memes = withContext(Dispatchers.IO) {
                    RetrofitClients.backend.getMemes(userId = uid)
                }
                adapter.submit(memes.map { it.toGifObject() })
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _vb = null }
}
