package com.example.gymfit

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import androidx.fragment.app.Fragment
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions

class GymFragment : Fragment(R.layout.fragment_gym), OnMapReadyCallback {

    private val gymLocation = LatLng(37.622953, -0.999322)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val mapFragment = childFragmentManager.findFragmentById(R.id.map) as SupportMapFragment
        mapFragment.getMapAsync(this)

        view.findViewById<Button>(R.id.btnCall).setOnClickListener {
            startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:+34600000000")))
        }
        view.findViewById<Button>(R.id.btnEmail).setOnClickListener {
            startActivity(Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:info@gymfit.com")))
        }
    }

    override fun onMapReady(map: GoogleMap) {
        map.addMarker(MarkerOptions().position(gymLocation).title("GymFit"))
        map.moveCamera(CameraUpdateFactory.newLatLngZoom(gymLocation, 15f))
        map.uiSettings.isZoomControlsEnabled = true
    }
}