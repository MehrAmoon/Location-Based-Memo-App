package com.sap.codelab.view.detail

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.sap.codelab.R
import com.sap.codelab.databinding.ActivityViewMemoBinding
import com.sap.codelab.model.Memo
import com.sap.codelab.view.home.Home
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

internal const val BUNDLE_MEMO_ID: String = "memoId"

/**
 * Activity that allows a user to see the details of a memo.
 */
internal class ViewMemo : AppCompatActivity() {

    private lateinit var binding: ActivityViewMemoBinding
    private lateinit var model: ViewMemoViewModel
    private var currentMemoId: Long = -1
    private var currentMemo: Memo? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityViewMemoBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)
        
        // Initialize views with the passed memo id
        model = ViewModelProvider(this)[ViewMemoViewModel::class.java]
        currentMemoId = intent.getLongExtra(BUNDLE_MEMO_ID, -1)
        
        if (savedInstanceState == null) {
            // Observe the memo state flow for changes
            lifecycleScope.launch {
                model.memo.collect { value ->
                    value?.let { memo ->
                        currentMemo = memo
                        // Update the UI whenever the memo changes
                        updateUI(memo)
                        // Invalidate menu to update visibility
                        invalidateOptionsMenu()
                    }
                }
            }
            model.loadMemo(currentMemoId)
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_view_memo, menu)
        return true
    }

    override fun onPrepareOptionsMenu(menu: Menu): Boolean {
        // Show/hide the Done button based on memo completion status
        val markDoneItem = menu.findItem(R.id.action_mark_done)
        markDoneItem.isVisible = currentMemo?.isDone == false
        return super.onPrepareOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            // Mark memo as done
            R.id.action_mark_done -> {
                markMemoAsDone()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun markMemoAsDone() {
        if (currentMemoId != -1L) {
            // Mark memo as done and immediately go to home screen
            model.markMemoAsDone(currentMemoId)
            
            // Navigate to home screen
            val intent = Intent(this, Home::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
            }
            startActivity(intent)
            finish()
        }
    }

    /**
     * Updates the UI with the given memo details.
     *
     * @param memo - the memo whose details are to be displayed.
     */
    private fun updateUI(memo: Memo) {
        binding.contentViewMemo.run {
            // Display memo title and description
            memoTitleDisplay.text = memo.title
            memoDescriptionDisplay.text = memo.description
            
            // Display created date
            val dateFormat = SimpleDateFormat(getString(R.string.memo_date_format), Locale.getDefault())
            val formattedDate = dateFormat.format(Date(memo.reminderDate))
            memoCreatedDateDisplay.text = formattedDate
            
            // Handle location information (check if location coordinates exist)
            if (memo.reminderLatitude != null && memo.reminderLongitude != null) {
                // Show location card
                locationInfoCard.visibility = View.VISIBLE
                
                // Display location address or coordinates
                if (!memo.locationName.isNullOrBlank()) {
                    locationAddressDisplay.text = memo.locationName
                } else {
                    locationAddressDisplay.text = getString(R.string.address_resolution_failed_fallback)
                }
                
                // Display coordinates with proper formatting
                val lat = memo.reminderLatitude!!
                val lng = memo.reminderLongitude!!
                locationCoordinatesDisplay.text = getString(R.string.coordinates_format, lat, lng)
            } else {
                // Hide location card if no location reminder
                locationInfoCard.visibility = View.GONE
            }
        }
        
        // Set toolbar title
        supportActionBar?.title = memo.title
    }
    
    /**
     * Extension function to format Double with specified decimal places
     */
    private fun Double.format(digits: Int) = "%.${digits}f".format(this)
}
