package com.example.myapplication

import android.Manifest
import android.annotation.SuppressLint
import android.app.DatePickerDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.annotation.RequiresPermission
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.app.ActivityCompat
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import com.example.myapplication.databinding.ItemUiBinding
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import java.io.File
import java.util.Calendar
import kotlinx.coroutines.launch
import androidx.lifecycle.lifecycleScope
import android.widget.ImageView
import android.view.MenuItem

class NewPetEntryFragment : Fragment() {
    private var _binding: ItemUiBinding? = null
    private val binding get() = _binding!!
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private var latitude: Double? = null
    private var longitude: Double? = null
    private val LOCATION_PERMISSION_REQUEST = 1001
    private var photoUri: Uri? = null
    private lateinit var takePictureLauncher: androidx.activity.result.ActivityResultLauncher<Uri>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        takePictureLauncher =
            registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
                if (success && photoUri != null) {
                    binding.imagePet.setImageURI(photoUri)
                }
            }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = ItemUiBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setHasOptionsMenu(true)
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
        var loadedEntry: PetEntry? = null
        if (petEntryId != -1L) {
            // View/Edit mode: load entry and show delete button
            binding.buttonDelete.visibility = View.VISIBLE
            binding.btnShare.text = "Update"
            val db = DatabaseProvider.getDatabase(requireContext())
            viewLifecycleOwner.lifecycleScope.launch {
                val entry = db.petEntryDao().getById(petEntryId)
                loadedEntry = entry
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
                    if (!it.imageUri.isNullOrEmpty()) {
                        photoUri = Uri.parse(it.imageUri)
                        binding.imagePet.setImageURI(photoUri)
                    }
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
            binding.btnShare.text = "Share"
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
            val imageURI = photoUri?.toString() ?: ""

            val db = DatabaseProvider.getDatabase(requireContext())
            viewLifecycleOwner.lifecycleScope.launch {
                if (petEntryId != -1L && loadedEntry != null) {
                    // Update existing entry
                    val updatedEntry = loadedEntry!!.copy(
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
                    db.petEntryDao().update(updatedEntry)
                } else {
                    // Insert new entry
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
                    db.petEntryDao().insert(newPetEntry)
                }
                requireActivity().onBackPressed()
            }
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
        binding.btnTakePhoto.setOnClickListener {
            val photoFile =
                File(requireContext().cacheDir, "pet_photo_${System.currentTimeMillis()}.jpg")
            photoUri = FileProvider.getUriForFile(
                requireContext(),
                requireContext().packageName + ".provider",
                photoFile
            )
            takePictureLauncher.launch(photoUri)
        }
        binding.imagePet.setOnClickListener {
            photoUri?.let {
                val dialog = ZoomImageDialogFragment.newInstance(it.toString())
                dialog.show(parentFragmentManager, "zoomImage")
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

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                requireActivity().onBackPressed()
                true
            }

            else -> super.onOptionsItemSelected(item)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

// DialogFragment for zooming image
class ZoomImageDialogFragment : androidx.fragment.app.DialogFragment() {
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val imageView = ImageView(requireContext())
        val uri = arguments?.getString("imageUri")
        imageView.layoutParams = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )
        imageView.scaleType = ImageView.ScaleType.FIT_CENTER
        if (uri != null) imageView.setImageURI(Uri.parse(uri))
        return imageView
    }

    companion object {
        fun newInstance(imageUri: String): ZoomImageDialogFragment {
            val fragment = ZoomImageDialogFragment()
            val args = Bundle()
            args.putString("imageUri", imageUri)
            fragment.arguments = args
            return fragment
        }
    }
}
