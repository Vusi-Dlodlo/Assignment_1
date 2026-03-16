package com.ebook.reader.ui.library

import android.os.Bundle
import android.view.*
import androidx.appcompat.widget.SearchView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import com.ebook.reader.R
import com.ebook.reader.adapters.BookAdapter
import com.ebook.reader.databinding.FragmentLibraryBinding
import com.ebook.reader.models.BookFormat
import com.ebook.reader.viewmodels.LibraryFilter
import com.ebook.reader.viewmodels.LibraryViewModel
import com.google.android.material.chip.Chip
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@AndroidEntryPoint
class LibraryFragment : Fragment() {

    private var _binding: FragmentLibraryBinding? = null
    private val binding get() = _binding!!
    
    private val viewModel: LibraryViewModel by viewModels()
    private lateinit var booksAdapter: BookAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLibraryBinding.inflate(inflater, container, false)
        setHasOptionsMenu(true)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupFilters()
        observeData()
    }

    private fun setupRecyclerView() {
        booksAdapter = BookAdapter(
            onBookClick = { book ->
                val action = LibraryFragmentDirections.actionLibraryToReader(book.id)
                findNavController().navigate(action)
            },
            onFavoriteClick = { book ->
                viewModel.toggleFavorite(book.id, !book.isFavorite)
            },
            onDeleteClick = { book ->
                viewModel.deleteBook(book)
            }
        )
        
        binding.booksRecyclerView.apply {
            layoutManager = GridLayoutManager(context, 2)
            adapter = booksAdapter
        }

        binding.addBookButton.setOnClickListener {
            // Open file picker or add book dialog
            findNavController().navigate(R.id.action_library_to_add_book)
        }
    }

    private fun setupFilters() {
        binding.filterChipGroup.setOnCheckedStateChangeListener { group, checkedIds ->
            if (checkedIds.isEmpty()) {
                viewModel.setFilter(LibraryFilter.ALL)
                return@setOnCheckedStateChangeListener
            }

            val checkedChip = group.findViewById<Chip>(checkedIds.first())
            when (checkedChip.text.toString()) {
                "All" -> viewModel.setFilter(LibraryFilter.ALL)
                "Favorites" -> viewModel.setFilter(LibraryFilter.FAVORITES)
                "Downloaded" -> viewModel.setFilter(LibraryFilter.DOWNLOADED)
                "EPUB" -> viewModel.setFilter(LibraryFilter.ByFormat(BookFormat.EPUB))
                "PDF" -> viewModel.setFilter(LibraryFilter.ByFormat(BookFormat.PDF))
                "MOBI" -> viewModel.setFilter(LibraryFilter.ByFormat(BookFormat.MOBI))
            }
        }
    }

    private fun observeData() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.books.collectLatest { books ->
                booksAdapter.submitList(books)
                binding.emptyStateLayout.visibility = if (books.isEmpty()) View.VISIBLE else View.GONE
            }
        }
    }

    override fun onCreateOptionsMenu(menu: Menu, inflater: MenuInflater) {
        inflater.inflate(R.menu.library_menu, menu)
        
        val searchItem = menu.findItem(R.id.action_search)
        val searchView = searchItem.actionView as SearchView
        
        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                query?.let { viewModel.setSearchQuery(it) }
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                newText?.let { viewModel.setSearchQuery(it) }
                return true
            }
        })
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
