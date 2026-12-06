package com.example.poem.ui

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.poem.PoemDetailActivity
import com.example.poem.R
import com.example.poem.adapter.PoemAdapter
import com.example.poem.data.PoemRepository
import com.example.poem.data.UserManager
import com.example.poem.model.Poem

class FavoriteFragment : Fragment() {

    private var allFavorites: List<Poem> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_favorite, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val input = view.findViewById<EditText>(R.id.searchFavorite)

        input.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun afterTextChanged(s: Editable?) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterFavorites(s.toString().trim())
            }
        })
    }

    override fun onResume() {
        super.onResume()
        showFavorites()
    }

    private fun showFavorites() {

        val root = view ?: return
        val userName = UserManager(requireContext()).getCurrentUser()

        val storage = requireContext()
            .getSharedPreferences("UserData", Context.MODE_PRIVATE)

        allFavorites = PoemRepository.getPoems(requireContext()).filter { poem ->
            storage.getBoolean("favorite_${userName}_${poem.id}", false)
        }

        val keyword = root.findViewById<EditText>(R.id.searchFavorite)
            .text.toString().trim()

        if (keyword.isEmpty()) {
            showList(allFavorites)
        } else {
            filterFavorites(keyword)
        }
    }

    private fun filterFavorites(keyword: String) {

        if (keyword.isEmpty()) {
            showList(allFavorites)
            return
        }

        val result = allFavorites.filter { poem ->
            poem.title.contains(keyword) ||
                    poem.author.contains(keyword) ||
                    poem.content.contains(keyword)
        }

        showList(result)
    }

    private fun showList(items: List<Poem>) {

        val root = view ?: return

        val list = root.findViewById<RecyclerView>(R.id.favoriteList)
        val emptyText = root.findViewById<TextView>(R.id.textEmpty)

        if (items.isEmpty()) {
            list.visibility = View.GONE
            emptyText.visibility = View.VISIBLE

            if (allFavorites.isEmpty()) {
                emptyText.text = "你还没有收藏过诗句哦！"
            } else {
                emptyText.text = "没有找到相关诗词"
            }
        } else {
            list.visibility = View.VISIBLE
            emptyText.visibility = View.GONE
        }

        list.layoutManager = LinearLayoutManager(requireContext())
        list.adapter = PoemAdapter(items) { poem ->
            val intent = Intent(requireContext(), PoemDetailActivity::class.java)
            intent.putExtra("poem_id", poem.id)
            startActivity(intent)
        }
    }
}