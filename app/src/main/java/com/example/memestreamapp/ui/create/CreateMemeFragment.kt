package com.example.memestreamapp.ui.create
import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.*
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.example.memestreamapp.data.model.MemePost
import com.example.memestreamapp.data.network.RetrofitClients
import com.example.memestreamapp.databinding.FragmentCreateMemeBinding
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.example.memestreamapp.data.local.UserId
import com.example.memestreamapp.data.model.toDto

class CreateMemeFragment : Fragment() {

    private var _vb: FragmentCreateMemeBinding? = null
    private val vb get() = _vb!!

    private var imageUrl: String? = null
    private var lastLat: Double? = null
    private var lastLng: Double? = null

    // TODO: later replace with FirebaseAuth.getInstance().currentUser?.uid
    private val fakeUserId = "demo_user_123"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        imageUrl = arguments?.getString("imageUrl")
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _vb = FragmentCreateMemeBinding.inflate(inflater, container, false)
        return vb.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        // show selected image
        imageUrl?.let { Glide.with(this).load(it).into(vb.ivPreview) }

        // try fetch location (permission first)
        fetchLocationIfPermitted()

        vb.btnPost.setOnClickListener { onPostClicked() }
    }
    private fun onPostClicked() {
        val url = imageUrl
        if (url.isNullOrBlank()) {
            Toast.makeText(requireContext(), "No image selected", Toast.LENGTH_SHORT).show()
            return
        }

        val caption = vb.etCaption.text?.toString()?.takeIf { it.isNotBlank() }

        // prefer Firebase UID if signed in, else stable local anon id
        val firebaseUid = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid
        val userId = firebaseUid ?: UserId.get(requireContext())

        val payload = MemePost(
            userId = userId,
            imageUrl = url,
            caption = caption,
            lat = lastLat,
            lng = lastLng
        )


        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val created = withContext(Dispatchers.IO) {
                    RetrofitClients.backend.postMeme(payload.toDto())  // 👈 map here
                }
                Toast.makeText(requireContext(), "Posted! id=${created._id}", Toast.LENGTH_SHORT).show()
                vb.etCaption.setText("")
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(requireContext(), "Post failed: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun fetchLocationIfPermitted() {
        val fineOk = ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val coarseOk = ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (!fineOk && !coarseOk) {
            requestPermissions(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION), 42)
            return
        }

        val client = LocationServices.getFusedLocationProviderClient(requireActivity())
        client.lastLocation
            .addOnSuccessListener { loc ->
                if (loc != null) {
                    lastLat = loc.latitude
                    lastLng = loc.longitude
                }
            }
            .addOnFailureListener {
                // ignore, posting will still work without coords
            }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 42 && grantResults.any { it == PackageManager.PERMISSION_GRANTED }) {
            fetchLocationIfPermitted()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _vb = null
    }
}
