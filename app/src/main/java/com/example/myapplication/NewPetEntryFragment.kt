package com.example.myapplication

import android.Manifest
import android.R
import android.app.DatePickerDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.SpinnerAdapter
import android.widget.Toast
import androidx.annotation.RequiresPermission
import androidx.core.app.ActivityCompat
import androidx.fragment.app.Fragment
import androidx.graphics.shapes.RoundedPolygon
import com.example.myapplication.databinding.ItemUiBinding
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import java.util.Calendar
import androidx.room.Room
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import androidx.lifecycle.lifecycleScope

class NewPetEntryFragment : Fragment() {
    private var _binding: ItemUiBinding? = null
    private val binding get() = _binding!!
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private var latitude: Double? = null
    private var longitude: Double? = null
    private val LOCATION_PERMISSION_REQUEST = 1001

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = ItemUiBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity())

        val speciesOptions = arrayOf("Dog", "Cat", "Bird", "Other")
        val statusOptions = arrayOf("Seen", "Found", "Returned")

        val speciesAdapter =
            ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, speciesOptions)
        speciesAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerSpecies.adapter = speciesAdapter

        val statusAdapter =
            ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, statusOptions)
        statusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerStatus.adapter = statusAdapter

        val petEntryId = arguments?.getLong("petEntryId", -1L) ?: -1L
        if (petEntryId != -1L) {
            // View/Edit mode: load entry and show delete button
            binding.buttonDelete.visibility = View.VISIBLE
            val db = DatabaseProvider.getDatabase(requireContext())
            viewLifecycleOwner.lifecycleScope.launch {
                val entry = db.petEntryDao().getById(petEntryId)
                entry?.let {
                    binding.editTitle.setText(it.title)
                    binding.editAddress.setText(it.address)
                    binding.btnDate.text = it.date
                    binding.spinnerSpecies.setSelection(
                        speciesOptions.indexOf(it.species).coerceAtLeast(0)
                    )
                    binding.editBreed.setText(it.breed)
                    binding.editColour.setText(it.colorMarkings)
                    binding.spinnerStatus.setSelection(
                        statusOptions.indexOf(it.status).coerceAtLeast(0)
                    )
                    binding.textGpsLocation.text = it.GPSLocation

                    val gpsRegex = Regex("(-?\\d+\\.\\d+),\\s*(-?\\d+\\.\\d+)")
                    val match = gpsRegex.find(it.GPSLocation)
                    if (match != null && match.groupValues.size == 3) {
                        latitude = match.groupValues[1].toDoubleOrNull()
                        longitude = match.groupValues[2].toDoubleOrNull()
                    }
                    // TODO: Load image if needed
                }
            }
            binding.buttonDelete.setOnClickListener {
                viewLifecycleOwner.lifecycleScope.launch {
                    db.petEntryDao().deleteById(petEntryId)
                    requireActivity().onBackPressed()
                }
            }
        } else {
            // New entry mode: hide delete button
            binding.buttonDelete.visibility = View.GONE
        }

        binding.btnShare.setOnClickListener {
            val title = binding.editTitle.text.toString()
            val address = binding.editAddress.text.toString()
            val date = binding.btnDate.text.toString()
            val species = binding.spinnerSpecies.selectedItem?.toString() ?: ""
            val breed = binding.editBreed.text.toString()
            val colour = binding.editColour.text.toString()
            val status = binding.spinnerStatus.selectedItem?.toString() ?: ""
            val gpsLocation = binding.textGpsLocation.text.toString()
            val imageURI = binding.imagePet.drawable.toString()

            val newPetEntry = PetEntry(
                title = title,
                date = date,
                address = address,
                species = species,
                breed = breed,
                colorMarkings = colour,
                status = status,
                GPSLocation = gpsLocation,
                imageUri = imageURI
            )

            PetRepository.petEntries.add(newPetEntry)

            val db = DatabaseProvider.getDatabase(requireContext())
            viewLifecycleOwner.lifecycleScope.launch {
                db.petEntryDao().insert(newPetEntry)
                requireActivity().onBackPressed()
            }

            val summary = "Pet: $title\nDate: $date\nAddress: $address\nStatus: $status"
            val shareIntent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(Intent.EXTRA_TEXT, summary)
                type = "text/plain"
            }
            startActivity(Intent.createChooser(shareIntent, "Share pet entry"))
        }
        binding.btnDate.setOnClickListener {
            val calendar = Calendar.getInstance()
            val year = calendar.get(Calendar.YEAR)
            val month = calendar.get(Calendar.MONTH)
            val day = calendar.get(Calendar.DAY_OF_MONTH)

            val datePickerDialog =
                DatePickerDialog(requireContext(), { _, selectedYear, selectedMonth, selectedDay ->
                    val dateString =
                        "%02d/%02d/%04d".format(selectedDay, selectedMonth + 1, selectedYear)
                    binding.btnDate.text = dateString
                }, year, month, day)

            datePickerDialog.show()
        }
        binding.btnGetGps.setOnClickListener {
            if (ActivityCompat.checkSelfPermission(
                    requireContext(),
                    Manifest.permission.ACCESS_FINE_LOCATION
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissions(
                    arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                    LOCATION_PERMISSION_REQUEST
                )
            } else {
                getGpsLocation()
            }
        }

        binding.btnShowMap.setOnClickListener {
            if (latitude != null && longitude != null) {
                val uriString = "geo:0,0?q=${latitude},${longitude}(Pet Location)"
                val uri = Uri.parse(uriString)
                val intent = Intent(Intent.ACTION_VIEW, uri)
                Toast.makeText(requireContext(), "Map intent: $uriString", Toast.LENGTH_LONG).show()
                try {
                    startActivity(intent)
                } catch (e: Exception) {
                    Toast.makeText(
                        requireContext(),
                        "No map app available for: $uriString",
                        Toast.LENGTH_LONG
                    ).show()
                }
            } else {
                Toast.makeText(requireContext(), "No GPS location available", Toast.LENGTH_SHORT)
                    .show()
            }
        }
    }

    @RequiresPermission(allOf = [Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION])
    private fun getGpsLocation() {
        val locationRequest = LocationRequest.create().apply {
            priority = LocationRequest.PRIORITY_HIGH_ACCURACY
            numUpdates = 1
            interval = 1000
        }
        val locationCallback = object : LocationCallback() {
            override fun onLocationResult(locationResult: LocationResult) {
                val location = locationResult.lastLocation
                if (location != null) {
                    latitude = location.latitude
                    longitude = location.longitude
                    binding.textGpsLocation.text = "GPS Location: $latitude, $longitude"
                } else {
                    Toast.makeText(requireContext(), "Unable to get location", Toast.LENGTH_SHORT)
                        .show()
                }
                fusedLocationClient.removeLocationUpdates(this)
            }
        }
        if (ActivityCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            fusedLocationClient.requestLocationUpdates(locationRequest, locationCallback, null)
        } else {
            Toast.makeText(requireContext(), "Location permission not granted", Toast.LENGTH_SHORT)
                .show()
        }
    }

    @RequiresPermission(allOf = [Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION])
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == LOCATION_PERMISSION_REQUEST && grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            getGpsLocation()
        } else {
            Toast.makeText(requireContext(), "Location permission denied", Toast.LENGTH_SHORT)
                .show()
        }
    }

    override fun onCreateOptionsMenu(menu: Menu, inflater: MenuInflater) {
        menu.clear()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}