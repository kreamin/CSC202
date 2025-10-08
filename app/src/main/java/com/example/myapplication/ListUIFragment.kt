package com.example.myapplication

import com.example.myapplication.AppDatabase
import com.example.myapplication.PetEntryAdapter
import com.example.myapplication.PetEntryDao
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.myapplication.databinding.ListUiBinding
import androidx.room.Room
import kotlinx.coroutines.launch
import androidx.lifecycle.lifecycleScope

class ListUiFragment : Fragment() {
    private var _binding: ListUiBinding? = null
    private val binding get() = _binding!!

    private lateinit var petAdapter: PetEntryAdapter
    private lateinit var db: AppDatabase
    private lateinit var petEntryDao: PetEntryDao

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = ListUiBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val db = DatabaseProvider.getDatabase(requireContext())
        petEntryDao = db.petEntryDao()

        petAdapter = PetEntryAdapter { petEntry ->
            // Open NewPetEntryFragment in view/edit mode with entry ID
            val fragment = NewPetEntryFragment()
            val args = Bundle()
            args.putLong("petEntryId", petEntry.id.toLong())
            fragment.arguments = args
            requireActivity().supportFragmentManager.beginTransaction()
                .replace((view.parent as ViewGroup).id, fragment)
                .addToBackStack(null)
                .commit()
        }
        binding.petRecyclerView.adapter = petAdapter
        binding.petRecyclerView.layoutManager = LinearLayoutManager(requireContext())

        // Load data from database
        loadPetEntries()
    }

    private fun loadPetEntries() {
        // Use coroutine to fetch data from Room
        viewLifecycleOwner.lifecycleScope.launch {
            val entries = petEntryDao.getAll()
            petAdapter.submitList(entries)
        }
    }

    override fun onResume() {
        super.onResume()
        loadPetEntries()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}