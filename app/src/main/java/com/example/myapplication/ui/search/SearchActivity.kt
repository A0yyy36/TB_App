package com.example.myapplication.ui.search

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.R
import com.example.myapplication.auth.AuthManager
import com.example.myapplication.data.local.AppDatabase
import com.example.myapplication.data.remote.RetrofitInstance
import com.example.myapplication.data.repository.BookRepository
import com.example.myapplication.ui.login.LoginActivity
import kotlinx.coroutines.launch
import java.io.IOException
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException

class SearchActivity : AppCompatActivity() {

    private lateinit var repository: BookRepository
    private lateinit var adapter: SearchResultAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_search)

        val db = AppDatabase.getInstance(applicationContext)
        repository = BookRepository(db.bookDao(), RetrofitInstance.api)

        val editQuery = findViewById<EditText>(R.id.editSearchQuery)
        val buttonSearch = findViewById<Button>(R.id.buttonSearch)
        val progressBar = findViewById<ProgressBar>(R.id.progressBar)
        val recyclerView = findViewById<RecyclerView>(R.id.recyclerSearchResults)

        adapter = SearchResultAdapter(emptyList()) { bookItem ->
            lifecycleScope.launch {
                repository.addBook(bookItem)
                Toast.makeText(this@SearchActivity, "「${bookItem.volumeInfo.title}」を追加しました", Toast.LENGTH_SHORT).show()
            }
        }

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        buttonSearch.setOnClickListener {
            val query = editQuery.text.toString()
            if (query.isBlank()) {
                Toast.makeText(this, "検索キーワードを入力してください", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            progressBar.visibility = View.VISIBLE

            lifecycleScope.launch {
                try {
                    val results = repository.searchBooks(query)
                    adapter.updateList(results)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: HttpException) {
                    val body = e.response()?.errorBody()?.string()
                    Log.e("SearchActivity", "HTTP ${e.code()} body=$body", e)
                    if ( e.code() == 401) {
                        AuthManager.clear()
                        startActivity(
                            Intent(this@SearchActivity, LoginActivity::class.java)
                                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                        )
                        return@launch
                    }
                    val message = when {
                        e.code() == 401 -> "ログインが必要です"
                        e.code() == 403 && body?.contains("not_in_group") == true -> "利用が許可されていません"
                        else -> "検索に失敗しました"
                    }
                    Toast.makeText(this@SearchActivity, message, Toast.LENGTH_SHORT).show()
                } catch (e: IOException) {
                    Log.e("SearchActivity", "network error", e)
                    Toast.makeText(
                        this@SearchActivity,
                        "通信に失敗しました。接続を確認してください",
                        Toast.LENGTH_SHORT
                    ).show()

                } catch (e: Exception) {
                    Log.e("SearchActivity", "search failed", e)
                    Toast.makeText(this@SearchActivity, "検索に失敗しました", Toast.LENGTH_SHORT).show()
                } finally {
                    progressBar.visibility = View.GONE
                }
            }
        }
        findViewById<Button>(R.id.buttonBack).setOnClickListener {
            finish()
        }
    }

}