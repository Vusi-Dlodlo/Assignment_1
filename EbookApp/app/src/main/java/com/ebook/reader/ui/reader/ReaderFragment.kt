package com.ebook.reader.ui.reader

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowInsetsController
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.ebook.reader.databinding.FragmentReaderBinding
import com.ebook.reader.models.BookFormat
import com.ebook.reader.viewmodels.ReaderViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@AndroidEntryPoint
class ReaderFragment : Fragment() {

    private var _binding: FragmentReaderBinding? = null
    private val binding get() = _binding!!
    
    private val viewModel: ReaderViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentReaderBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupReader()
        setupControls()
        observeData()
    }

    private fun setupReader() {
        binding.readerContainer.setOnClickListener {
            toggleControls()
        }

        // Gesture detection for page turns
        binding.leftTapZone.setOnClickListener {
            viewModel.previousPage()
        }

        binding.rightTapZone.setOnClickListener {
            viewModel.nextPage()
        }
    }

    private fun setupControls() {
        binding.previousButton.setOnClickListener {
            viewModel.previousPage()
        }

        binding.nextButton.setOnClickListener {
            viewModel.nextPage()
        }

        binding.immersiveModeButton.setOnClickListener {
            viewModel.toggleImmersiveMode()
        }

        binding.bookmarkButton.setOnClickListener {
            // Add bookmark dialog
        }

        binding.settingsButton.setOnClickListener {
            // Open reader settings
        }

        binding.pageSlider.addOnChangeListener { _, value, fromUser ->
            if (fromUser) {
                viewModel.updatePage(value.toInt())
            }
        }
    }

    private fun observeData() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.book.collectLatest { book ->
                book?.let {
                    binding.bookTitleText.text = it.title
                    binding.pageSlider.valueTo = it.totalPages.toFloat()
                    loadBookContent(it)
                }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.currentPage.collectLatest { page ->
                binding.pageSlider.value = page.toFloat()
                binding.pageNumberText.text = "Page $page"
                renderPage(page)
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.isImmersiveMode.collectLatest { isImmersive ->
                if (isImmersive) {
                    enableImmersiveMode()
                } else {
                    disableImmersiveMode()
                }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.readingProgress.collectLatest { progress ->
                progress?.let {
                    binding.progressBar.progress = it.progress.toInt()
                }
            }
        }
    }

    private fun loadBookContent(book: com.ebook.reader.models.Book) {
        when (book.format) {
            BookFormat.EPUB -> {
                // Load EPUB using epublib
                loadEpub(book.localPath ?: "")
            }
            BookFormat.PDF -> {
                // Load PDF using PDFView
                loadPdf(book.localPath ?: "")
            }
            BookFormat.TXT -> {
                // Load text file
                loadText(book.localPath ?: "")
            }
            else -> {
                // Handle other formats
            }
        }
    }

    private fun loadEpub(path: String) {
        // Implementation for EPUB loading using nl.siegmann.epublib
        // This would parse the EPUB and display it in the reader view
    }

    private fun loadPdf(path: String) {
        // Implementation for PDF loading using AndroidPdfViewer
        // binding.pdfView.fromFile(File(path)).show()
    }

    private fun loadText(path: String) {
        // Implementation for text file loading
    }

    private fun renderPage(page: Int) {
        // Render the current page with page-turn animation
        // This would display the content for the current page
    }

    private fun toggleControls() {
        if (binding.readerControls.visibility == View.VISIBLE) {
            binding.readerControls.visibility = View.GONE
            binding.topBar.visibility = View.GONE
        } else {
            binding.readerControls.visibility = View.VISIBLE
            binding.topBar.visibility = View.VISIBLE
        }
    }

    private fun enableImmersiveMode() {
        activity?.window?.let { window ->
            WindowCompat.setDecorFitsSystemWindows(window, false)
            window.insetsController?.apply {
                hide(WindowInsetsCompat.Type.systemBars())
                systemBarsBehavior = WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            }
        }
        binding.readerControls.visibility = View.GONE
        binding.topBar.visibility = View.GONE
    }

    private fun disableImmersiveMode() {
        activity?.window?.let { window ->
            WindowCompat.setDecorFitsSystemWindows(window, true)
            window.insetsController?.show(WindowInsetsCompat.Type.systemBars())
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        disableImmersiveMode()
        _binding = null
    }
}
