package com.example.myapplication

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.myapplication.databinding.ListUiBinding
import kotlinx.coroutines.launch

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

        loadPetEntries()
    }

    private fun loadPetEntries() {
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