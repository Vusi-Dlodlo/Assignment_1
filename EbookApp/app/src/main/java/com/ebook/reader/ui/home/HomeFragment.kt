package com.ebook.reader.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.ebook.reader.R
import com.ebook.reader.adapters.BookAdapter
import com.ebook.reader.databinding.FragmentHomeBinding
import com.ebook.reader.viewmodels.LibraryViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@AndroidEntryPoint
class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    
    private val viewModel: LibraryViewModel by viewModels()
    private lateinit var recentBooksAdapter: BookAdapter
    private lateinit var recommendedBooksAdapter: BookAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerViews()
        observeData()
    }

    private fun setupRecyclerViews() {
        // Recent Books
        recentBooksAdapter = BookAdapter(
            onBookClick = { book ->
                val action = HomeFragmentDirections.actionHomeToReader(book.id)
                findNavController().navigate(action)
            },
            onFavoriteClick = { book ->
                viewModel.toggleFavorite(book.id, !book.isFavorite)
            }
        )
        
        binding.recentBooksRecyclerView.apply {
            layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
            adapter = recentBooksAdapter
        }

        // Recommended Books
        recommendedBooksAdapter = BookAdapter(
            onBookClick = { book ->
                val action = HomeFragmentDirections.actionHomeToReader(book.id)
                findNavController().navigate(action)
            },
            onFavoriteClick = { book ->
                viewModel.toggleFavorite(book.id, !book.isFavorite)
            }
        )
        
        binding.recommendedBooksRecyclerView.apply {
            layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
            adapter = recommendedBooksAdapter
        }

        binding.viewAllRecentButton.setOnClickListener {
            findNavController().navigate(R.id.action_home_to_library)
        }
    }

    private fun observeData() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.recentBooks.collectLatest { books ->
                recentBooksAdapter.submitList(books.take(10))
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.books.collectLatest { books ->
                // Show random selection as recommendations
                recommendedBooksAdapter.submitList(books.shuffled().take(10))
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
