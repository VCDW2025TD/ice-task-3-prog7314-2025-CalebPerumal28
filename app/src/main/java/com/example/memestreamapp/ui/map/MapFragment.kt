package com.example.memestreamapp.ui.map

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.memestreamapp.databinding.FragmentMapBinding
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions

class MapFragment : Fragment() {
    private var _vb: FragmentMapBinding? = null
    private val vb get() = _vb!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _vb = FragmentMapBinding.inflate(inflater, container, false)
        return vb.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        // Inflate a SupportMapFragment into our container (only once)
        val tag = "map"
        var mapFrag = childFragmentManager.findFragmentByTag(tag) as? SupportMapFragment
        if (mapFrag == null) {
            mapFrag = SupportMapFragment.newInstance()
            childFragmentManager
                .beginTransaction()
                .replace(vb.mapContainer.id, mapFrag, tag)
                .commitNow()
        }

        mapFrag.getMapAsync { googleMap ->
            // Example: drop a marker at your campus/city
            val start = LatLng(-29.8587, 31.0218)
            googleMap.addMarker(MarkerOptions().position(start).title("Hello MemeStream"))
            googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(start, 12f))
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _vb = null
    }
}
