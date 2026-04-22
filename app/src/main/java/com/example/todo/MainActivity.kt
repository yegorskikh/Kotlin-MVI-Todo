package com.example.todo

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

/**
 * MainActivity — "хост" для Fragment'ов.
 *
 * В новом подходе Activity практически пустая:
 * она только устанавливает XML-layout с NavHostFragment,
 * который сам управляет какой Fragment показывать.
 *
 * Аналог iOS: UINavigationController или просто корневой UIViewController,
 * который содержит дочерние контроллеры.
 *
 * AppCompatActivity (вместо ComponentActivity):
 * — нужен для поддержки Fragment'ов и Navigation Component.
 */
class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Устанавливаем XML-layout.
        // NavHostFragment внутри автоматически покажет стартовый Fragment из nav_graph.xml.
        setContentView(R.layout.activity_main)
    }
}
