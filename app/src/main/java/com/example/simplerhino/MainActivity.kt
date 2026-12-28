package com.example.simplerhino

import android.app.Activity
import android.os.Bundle
import android.widget.TextView
import org.mozilla.javascript.Context as RhinoContext
import org.mozilla.javascript.RhinoException

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val textView = TextView(this).apply {
            textSize = 18f
            setPadding(48, 48, 48, 48)
        }
        setContentView(textView)

        val script = """
            var values = [1, 2, 3, 4];
            var total = 0;

            for (var i = 0; i < values.length; i++) {
                total += values[i];
            }

            'Rhino ' + '1.9.1' + '\n' +
            'Sum: ' + total + '\n' +
            'Average: ' + (total / values.length);
        """.trimIndent()

        textView.text = executeJavaScript(script)
    }

    private fun executeJavaScript(source: String): String {
        val context = RhinoContext.enter()

        return try {
            // Android cannot generate JVM bytecode, so use interpreted mode.
            context.optimizationLevel = -1

            val scope = context.initStandardObjects()

            val result = context.evaluateString(
                scope,
                source,
                "example.js",
                1,
                null
            )

            RhinoContext.toString(result)
        } catch (e: RhinoException) {
            "JavaScript error:\n${e.details()}"
        } finally {
            RhinoContext.exit()
        }
    }
}
