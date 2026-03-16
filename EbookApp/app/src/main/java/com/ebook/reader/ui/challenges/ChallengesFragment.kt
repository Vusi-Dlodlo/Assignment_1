package com.ebook.reader.ui.challenges

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.ebook.reader.adapters.ChallengeAdapter
import com.ebook.reader.databinding.FragmentChallengesBinding
import com.ebook.reader.viewmodels.ChallengeViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@AndroidEntryPoint
class ChallengesFragment : Fragment() {

    private var _binding: FragmentChallengesBinding? = null
    private val binding get() = _binding!!
    
    private val viewModel: ChallengeViewModel by viewModels()
    private lateinit var activeChallengesAdapter: ChallengeAdapter
    private lateinit var completedChallengesAdapter: ChallengeAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentChallengesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerViews()
        observeData()
    }

    private fun setupRecyclerViews() {
        activeChallengesAdapter = ChallengeAdapter(
            onChallengeClick = { challenge ->
                // Navigate to challenge details
            }
        )
        
        binding.activeChallengesRecyclerView.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = activeChallengesAdapter
        }

        completedChallengesAdapter = ChallengeAdapter(
            onChallengeClick = { challenge ->
                // Navigate to challenge details
            }
        )
        
        binding.completedChallengesRecyclerView.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = completedChallengesAdapter
        }

        binding.createChallengeButton.setOnClickListener {
            // Open create challenge dialog
        }

        binding.activeTab.setOnClickListener {
            binding.activeChallengesRecyclerView.visibility = View.VISIBLE
            binding.completedChallengesRecyclerView.visibility = View.GONE
            binding.activeTab.isSelected = true
            binding.completedTab.isSelected = false
        }

        binding.completedTab.setOnClickListener {
            binding.activeChallengesRecyclerView.visibility = View.GONE
            binding.completedChallengesRecyclerView.visibility = View.VISIBLE
            binding.activeTab.isSelected = false
            binding.completedTab.isSelected = true
        }
    }

    private fun observeData() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.activeChallenges.collectLatest { challenges ->
                activeChallengesAdapter.submitList(challenges)
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.completedChallenges.collectLatest { challenges ->
                completedChallengesAdapter.submitList(challenges)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
