package com.tor07.lab2mobile

import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import com.google.android.material.button.MaterialButton

class MainActivity : AppCompatActivity() {

    // Коллекция произведений искусства
    private val artworks = listOf(
        Artwork(
            R.drawable.mona_lisa,
            R.string.mona_lisa_title,
            R.string.leonardo_da_vinci,
            1503
        ),
        Artwork(
            R.drawable.starry_night,
            R.string.starry_night_title,
            R.string.vincent_van_gogh,
            1889
        ),
        Artwork(
            R.drawable.the_scream,
            R.string.the_scream_title,
            R.string.edvard_munch,
            1893
        ),
        Artwork(
            R.drawable.the_ninth_wave,
            R.string.the_ninth_wave_title,
            R.string.ivan_aivazovsky,
            1850
        ),
        Artwork(
            R.drawable.impression_sunrise,
            R.string.impression_sunrise_title,
            R.string.claude_monet,
            1872
        )
    )

    // Индекс текущего произведения
    private var currentIndex = 0

    // Элементы пользовательского интерфейса
    private lateinit var artworkImage: ImageView
    private lateinit var artworkTitle: TextView
    private lateinit var artworkAuthor: TextView
    private lateinit var artworkCounter: TextView
    private lateinit var previousButton: MaterialButton
    private lateinit var nextButton: MaterialButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        // Настройка отступов системных панелей
        val root = findViewById<android.view.View>(R.id.main)

        val initialLeft = root.paddingLeft
        val initialTop = root.paddingTop
        val initialRight = root.paddingRight
        val initialBottom = root.paddingBottom

        ViewCompat.setOnApplyWindowInsetsListener(root) { view, insets ->

            val systemBars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or
                        WindowInsetsCompat.Type.displayCutout()
            )

            view.updatePadding(
                left = initialLeft + systemBars.left,
                top = initialTop + systemBars.top,
                right = initialRight + systemBars.right,
                bottom = initialBottom + systemBars.bottom
            )

            insets
        }

        // Получение элементов интерфейса
        artworkImage = findViewById(R.id.artworkImage)
        artworkTitle = findViewById(R.id.artworkTitle)
        artworkAuthor = findViewById(R.id.artworkAuthor)
        artworkCounter = findViewById(R.id.artworkCounter)
        previousButton = findViewById(R.id.previousButton)
        nextButton = findViewById(R.id.nextButton)

        // Восстановление выбранного произведения
        currentIndex = (
                savedInstanceState?.getInt(KEY_CURRENT_INDEX) ?: 0
                ).coerceIn(0, artworks.lastIndex)

        // Обработчик кнопки Назад
        previousButton.setOnClickListener {
            if (currentIndex > 0) {
                currentIndex--
                updateArtwork()
            }
        }

        // Обработчик кнопки Вперёд
        nextButton.setOnClickListener {
            if (currentIndex < artworks.lastIndex) {
                currentIndex++
                updateArtwork()
            }
        }

        // Озвучивание изменения названия картины
        artworkTitle.accessibilityLiveRegion =
            android.view.View.ACCESSIBILITY_LIVE_REGION_POLITE

        // Первоначальное отображение произведения
        updateArtwork()
    }

    // Обновление информации о текущем произведении
    private fun updateArtwork() {

        val artwork = artworks[currentIndex]

        // Отображение изображения
        artworkImage.setImageResource(artwork.imageResId)

        // Получение локализованного названия
        val title = getString(artwork.titleResId)

        // Отображение названия произведения
        artworkTitle.text = title

        // Отображение автора и года создания
        artworkAuthor.text = getString(
            R.string.author_and_year,
            getString(artwork.authorResId),
            artwork.year
        )

        // Отображение порядкового номера
        artworkCounter.text = getString(
            R.string.artwork_counter,
            currentIndex + 1,
            artworks.size
        )

        // Описание изображения для TalkBack
        artworkImage.contentDescription = getString(
            R.string.artwork_description,
            title
        )

        // Управление доступностью кнопок
        previousButton.isEnabled = currentIndex > 0
        nextButton.isEnabled = currentIndex < artworks.lastIndex
    }

    // Сохранение состояния при пересоздании Activity
    override fun onSaveInstanceState(outState: Bundle) {
        outState.putInt(KEY_CURRENT_INDEX, currentIndex)
        super.onSaveInstanceState(outState)
    }

    companion object {
        private const val KEY_CURRENT_INDEX = "current_artwork_index"
    }
}
