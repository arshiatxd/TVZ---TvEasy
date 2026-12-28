package com.tveasy.app.ui.movies

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.tveasy.app.R
import com.tveasy.app.TvEasyApp
import com.tveasy.app.data.SweetFoxItem
import com.tveasy.app.databinding.FragmentMoviesBinding
import com.tveasy.app.databinding.ItemPortalBookmarkBinding
import com.tveasy.app.databinding.ItemSweetfoxBinding
import com.tveasy.app.model.WebPortalBookmark
import com.tveasy.app.ui.web.WebPortalActivity
import com.tveasy.app.util.DeviceUtils
import kotlinx.coroutines.launch

class MoviesFragment : Fragment() {

    private var _binding: FragmentMoviesBinding? = null
    private val binding get() = _binding!!
    private lateinit var app: TvEasyApp
    private lateinit var sweetFoxAdapter: SweetFoxAdapter
    private lateinit var bookmarkAdapter: BookmarkAdapter

    private var allItems: List<SweetFoxItem> = emptyList()
    private var currentQuery: String = ""

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentMoviesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        app = requireActivity().application as TvEasyApp

        binding.btnOpenSweetfox.setOnClickListener {
            openPortal(getString(R.string.sweetfox_title), app.prefs.sweetfoxUrl)
        }
        binding.btnEditSweetfox.setOnClickListener { showEditSweetfoxDialog() }
        binding.btnAddPortal.setOnClickListener { showAddBookmarkDialog() }

        binding.btnSearchSweetfoxWeb.setOnClickListener {
            launchSweetFoxSearch()
        }
        binding.btnClearSweetfoxSearch.setOnClickListener {
            binding.sweetfoxSearchInput.setText("")
        }
        binding.sweetfoxSearchInput.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                launchSweetFoxSearch()
                true
            } else {
                false
            }
        }
        binding.sweetfoxSearchInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
            override fun afterTextChanged(s: Editable?) {
                currentQuery = s?.toString().orEmpty().trim()
                binding.btnClearSweetfoxSearch.visibility = if (currentQuery.isNotEmpty()) View.VISIBLE else View.GONE
                applyLocalFilter()
            }
        })

        val isTv = DeviceUtils.isTv(requireContext())
        val isLandscape = resources.configuration.screenWidthDp > resources.configuration.screenHeightDp
        val cols = if (isTv || isLandscape) 5 else 2

        sweetFoxAdapter = SweetFoxAdapter { item ->
            val base = app.prefs.sweetfoxUrl.trimEnd('/')
            val searchUrl = "$base/search/${Uri.encode(item.title)}"
            openPortal(item.title, searchUrl)
        }
        binding.sweetfoxGrid.layoutManager = GridLayoutManager(requireContext(), cols)
        binding.sweetfoxGrid.adapter = sweetFoxAdapter
        binding.sweetfoxGrid.itemAnimator = null

        bookmarkAdapter = BookmarkAdapter(
            onClick = { bm -> openPortal(bm.name, bm.url) },
            onDelete = { bm ->
                app.repository.deleteWebBookmark(bm.id)
                loadBookmarks()
            }
        )
        binding.bookmarksList.layoutManager = LinearLayoutManager(requireContext())
        binding.bookmarksList.adapter = bookmarkAdapter

        loadBookmarks()
        loadSweetFoxCatalog()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun launchSweetFoxSearch() {
        val base = app.prefs.sweetfoxUrl.trimEnd('/')
        val q = binding.sweetfoxSearchInput.text?.toString().orEmpty().trim()
        val url = if (q.isNotBlank()) "$base/search/${Uri.encode(q)}" else base
        val title = if (q.isNotBlank()) "SweetFox: $q" else getString(R.string.sweetfox_title)
        openPortal(title, url)
    }

    private fun applyLocalFilter() {
        if (_binding == null) return
        val q = currentQuery.lowercase()
        val filtered = if (q.isBlank()) {
            allItems
        } else {
            allItems.filter {
                it.title.lowercase().contains(q) ||
                    it.type.lowercase().contains(q) ||
                    it.year.contains(q)
            }
        }
        sweetFoxAdapter.submit(filtered)
        binding.moviesEmptyText.visibility =
            if (filtered.isEmpty() && currentQuery.isNotBlank() && binding.moviesProgress.visibility != View.VISIBLE) {
                View.VISIBLE
            } else {
                View.GONE
            }
    }

    private fun loadSweetFoxCatalog() {
        viewLifecycleOwner.lifecycleScope.launch {
            _binding?.moviesProgress?.visibility = View.VISIBLE
            val res = app.sweetFoxClient.fetchCatalog()
            if (_binding == null) return@launch
            binding.moviesProgress.visibility = View.INVISIBLE
            res.onSuccess { list ->
                allItems = list
                applyLocalFilter()
            }
        }
    }

    private fun loadBookmarks() {
        val list = app.repository.getWebBookmarks("MOVIES")
        bookmarkAdapter.submit(list)
        binding.bookmarksList.visibility = if (list.isEmpty()) View.GONE else View.VISIBLE
    }

    private fun openPortal(title: String, url: String) {
        startActivity(
            Intent(requireContext(), WebPortalActivity::class.java).apply {
                putExtra(WebPortalActivity.EXTRA_TITLE, title)
                putExtra(WebPortalActivity.EXTRA_URL, url)
                putExtra(WebPortalActivity.EXTRA_REFERER, app.prefs.sweetfoxUrl)
            }
        )
    }

    private fun showEditSweetfoxDialog() {
        val ctx = requireContext()
        val input = EditText(ctx).apply {
            setText(app.prefs.sweetfoxUrl)
            hint = getString(R.string.portal_url_hint)
            setPadding(36, 28, 36, 28)
        }
        AlertDialog.Builder(ctx)
            .setTitle(R.string.settings_sweetfox_url)
            .setView(input)
            .setPositiveButton(R.string.save) { _, _ ->
                app.prefs.sweetfoxUrl = input.text.toString()
                loadSweetFoxCatalog()
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun showAddBookmarkDialog() {
        val ctx = requireContext()
        val layout = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 24, 40, 12)
        }
        val nameInput = EditText(ctx).apply { hint = getString(R.string.portal_name_hint) }
        val urlInput = EditText(ctx).apply { hint = getString(R.string.portal_url_hint) }
        layout.addView(nameInput)
        layout.addView(urlInput)

        AlertDialog.Builder(ctx)
            .setTitle(R.string.add_portal)
            .setView(layout)
            .setPositiveButton(R.string.save) { _, _ ->
                val name = nameInput.text.toString().trim()
                val rawUrl = urlInput.text.toString().trim()
                val url = if (rawUrl.startsWith("http://", true) || rawUrl.startsWith("https://", true)) rawUrl else "https://$rawUrl"
                if (name.isBlank() || url.length < 10) {
                    Toast.makeText(ctx, R.string.invalid_url, Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                app.repository.addWebBookmark(name, url, "MOVIES")
                loadBookmarks()
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private class SweetFoxAdapter(
        private val onClick: (SweetFoxItem) -> Unit
    ) : RecyclerView.Adapter<SweetFoxAdapter.VH>() {

        private var items: List<SweetFoxItem> = emptyList()

        fun submit(newItems: List<SweetFoxItem>) {
            items = newItems
            notifyDataSetChanged()
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            return VH(ItemSweetfoxBinding.inflate(LayoutInflater.from(parent.context), parent, false))
        }

        override fun getItemCount(): Int = items.size

        override fun onBindViewHolder(holder: VH, position: Int) {
            val item = items[position]
            holder.binding.movieTitle.text = item.title
            val meta = listOf(item.type, item.year, if (item.rating.isNotBlank()) "★ ${item.rating}" else "")
                .filter { it.isNotBlank() }
                .joinToString(" • ")
            holder.binding.movieMeta.text = meta
            if (item.posterUrl.isNotBlank()) {
                holder.binding.moviePoster.load(item.posterUrl) {
                    size(220, 320)
                }
            } else {
                holder.binding.moviePoster.setImageDrawable(null)
            }
            holder.binding.root.setOnClickListener { onClick(item) }
        }

        class VH(val binding: ItemSweetfoxBinding) : RecyclerView.ViewHolder(binding.root)
    }

    private class BookmarkAdapter(
        private val onClick: (WebPortalBookmark) -> Unit,
        private val onDelete: (WebPortalBookmark) -> Unit
    ) : RecyclerView.Adapter<BookmarkAdapter.VH>() {

        private var items: List<WebPortalBookmark> = emptyList()

        fun submit(newItems: List<WebPortalBookmark>) {
            items = newItems
            notifyDataSetChanged()
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            return VH(ItemPortalBookmarkBinding.inflate(LayoutInflater.from(parent.context), parent, false))
        }

        override fun getItemCount(): Int = items.size

        override fun onBindViewHolder(holder: VH, position: Int) {
            val bm = items[position]
            holder.binding.bookmarkName.text = bm.name
            holder.binding.bookmarkUrl.text = bm.url
            holder.binding.root.setOnClickListener { onClick(bm) }
            holder.binding.btnDeleteBookmark.setOnClickListener { onDelete(bm) }
        }

        class VH(val binding: ItemPortalBookmarkBinding) : RecyclerView.ViewHolder(binding.root)
    }
}
