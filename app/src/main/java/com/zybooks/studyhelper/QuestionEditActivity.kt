package com.zybooks.studyhelper

import android.os.Bundle
import android.widget.EditText
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.ViewModelProvider
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.zybooks.studyhelper.model.Question
import com.zybooks.studyhelper.viewmodel.QuestionDetailViewModel

class QuestionEditActivity : AppCompatActivity() {

    private lateinit var questionEditText: EditText
    private lateinit var answerEditText: EditText

    private var questionId = 0L
    private lateinit var question: Question
    private val questionDetailViewModel: QuestionDetailViewModel by lazy {
        ViewModelProvider(this).get(QuestionDetailViewModel::class.java)
    }

    companion object {
        const val EXTRA_QUESTION_ID = "com.zybooks.studyhelper.question_id"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_question_edit)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        questionEditText = findViewById(R.id.question_edit_text)
        answerEditText = findViewById(R.id.answer_edit_text)

        findViewById<FloatingActionButton>(R.id.save_button).setOnClickListener {
            saveButtonClick()
        }

        // Get question ID from QuestionActivity
        questionId = intent.getLongExtra(EXTRA_QUESTION_ID, -1L)

        if (questionId == -1L) {
            // Add new question
            question = Question()
            question.subjectId = intent.getLongExtra(QuestionActivity.EXTRA_SUBJECT_ID, 0)

            setTitle(R.string.add_question)
        } else {
            // Display existing question from ViewModel
            questionDetailViewModel.loadQuestion(questionId)
            questionDetailViewModel.questionLiveData.observe(this) { question ->
                this.question = question!!
                updateUI()
            }

            setTitle(R.string.edit_question)
        }
    }

    private fun updateUI() {
        questionEditText.setText(question.text)
        answerEditText.setText(question.answer)
    }

    private fun saveButtonClick() {
        question.text = questionEditText.text.toString()
        question.answer = answerEditText.text.toString()

        // Save new or existing question
        if (questionId == -1L) {
            questionDetailViewModel.addQuestion(question)
        } else {
            questionDetailViewModel.updateQuestion(question)
        }

        // Send back OK result
        setResult(RESULT_OK)
        finish()
    }
}
