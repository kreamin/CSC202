package com.example.myapplication

import PetEntryAdapter
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.myapplication.databinding.ListUiBinding

class ListUiFragment : Fragment() {

    private var _binding: ListUiBinding? = null
    private val binding get() = _binding!!

    private lateinit var petAdapter: PetEntryAdapter
    private val petEntries = mutableListOf<PetEntry>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = ListUiBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        petAdapter = PetEntryAdapter(petEntries)
        binding.petRecyclerView.adapter = petAdapter
        binding.petRecyclerView.layoutManager = LinearLayoutManager(requireContext())

        // Add sample data
        if (petEntries.isEmpty()) {
            petEntries.add(PetEntry("Lost Dog", "2024-06-01", "123 Main St"))
            petEntries.add(PetEntry("Found Cat", "2024-06-02", "456 Oak Ave"))
        }
        petAdapter.notifyDataSetChanged()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}