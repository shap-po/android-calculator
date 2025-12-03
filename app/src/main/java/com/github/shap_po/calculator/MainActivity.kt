package com.github.shap_po.calculator

import android.os.Bundle
import android.view.View
import android.widget.Button
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.github.shap_po.calculator.databinding.ActivityMainBinding
import kotlin.getValue
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan


class MainActivity : AppCompatActivity(), View.OnClickListener {
    private lateinit var binding: ActivityMainBinding
    val viewModel by viewModels<MainViewModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val buttons = listOf<Button>(
            binding.button0,
            binding.button1,
            binding.button2,
            binding.button3,
            binding.button4,
            binding.button5,
            binding.button6,
            binding.button7,
            binding.button8,
            binding.button9,
            binding.buttonDot,
            binding.buttonAdd,
            binding.buttonSub,
            binding.buttonMul,
            binding.buttonDiv,
            binding.buttonEq,
            binding.buttonDel,
            binding.buttonClear,
            binding.buttonPar1,
            binding.buttonPar2,
        )

        for (button in buttons) {
            button.setOnClickListener(this)
        }

        viewModel.resultLiveData.observe(this) {
            binding.result.text = it
        }
    }

    override fun onClick(view: View?) {
        val button = view as? Button ?: return

        when (button) {
            binding.buttonClear -> viewModel.resultLiveData.value = ""
            binding.buttonDel -> viewModel.resultLiveData.value =
                viewModel.resultLiveData.value?.dropLast(1)

            binding.buttonEq -> {
                val expression = viewModel.resultLiveData.value ?: ""
                try {
                    val result = eval(expression)
                    val resultStr = result.toString().removeSuffix(".0")
                    viewModel.resultLiveData.value = resultStr
                } catch (_: Exception) {
                    viewModel.resultLiveData.value = "Error"
                }
            }

            else -> {
                var expression = viewModel.resultLiveData.value
                if (expression == "Error" || expression == "0") {
                    expression = ""
                }
                expression += button.text.toString()
                viewModel.resultLiveData.value = expression
            }
        }
    }


    // Source - https://stackoverflow.com/a
    // Posted by Boann, modified by community. See post 'Timeline' for change history
    // Retrieved 2025-11-29, License - CC BY-SA 4.0
    fun eval(str: String): Double {
        return object : Any() {
            var pos: Int = -1
            var ch: Int = 0

            fun nextChar() {
                ch = if (++pos < str.length) str.get(pos).code else -1
            }

            fun eat(charToEat: Int): Boolean {
                while (ch == ' '.code) nextChar()
                if (ch == charToEat) {
                    nextChar()
                    return true
                }
                return false
            }

            fun parse(): Double {
                nextChar()
                val x = parseExpression()
                if (pos < str.length) throw java.lang.RuntimeException("Unexpected: " + ch.toChar())
                return x
            }

            // Grammar:
            // expression = term | expression `+` term | expression `-` term
            // term = factor | term `*` factor | term `/` factor
            // factor = `+` factor | `-` factor | `(` expression `)` | number
            //        | functionName `(` expression `)` | functionName factor
            //        | factor `^` factor
            fun parseExpression(): Double {
                var x = parseTerm()
                while (true) {
                    if (eat('+'.code)) x += parseTerm() // addition
                    else if (eat('-'.code)) x -= parseTerm() // subtraction
                    else return x
                }
            }

            fun parseTerm(): Double {
                var x = parseFactor()
                while (true) {
                    if (eat('×'.code)) x *= parseFactor() // multiplication
                    else if (eat('÷'.code)) x /= parseFactor() // division
                    else return x
                }
            }

            fun parseFactor(): Double {
                if (eat('+'.code)) return +parseFactor() // unary plus

                if (eat('-'.code)) return -parseFactor() // unary minus


                var x: Double
                val startPos = this.pos
                if (eat('('.code)) { // parentheses
                    x = parseExpression()
                    if (!eat(')'.code)) throw java.lang.RuntimeException("Missing ')'")
                } else if ((ch >= '0'.code && ch <= '9'.code) || ch == '.'.code) { // numbers
                    while ((ch >= '0'.code && ch <= '9'.code) || ch == '.'.code) nextChar()
                    x = str.substring(startPos, this.pos).toDouble()
                } else if (ch >= 'a'.code && ch <= 'z'.code) { // functions
                    while (ch >= 'a'.code && ch <= 'z'.code) nextChar()
                    val func = str.substring(startPos, this.pos)
                    if (eat('('.code)) {
                        x = parseExpression()
                        if (!eat(')'.code)) throw java.lang.RuntimeException("Missing ')' after argument to " + func)
                    } else {
                        x = parseFactor()
                    }
                    if (func == "sqrt") x = sqrt(x)
                    else if (func == "sin") x = sin(Math.toRadians(x))
                    else if (func == "cos") x = cos(Math.toRadians(x))
                    else if (func == "tan") x = tan(Math.toRadians(x))
                    else throw java.lang.RuntimeException("Unknown function: " + func)
                } else {
                    throw java.lang.RuntimeException("Unexpected: " + ch.toChar())
                }

                if (eat('^'.code)) x = x.pow(parseFactor()) // exponentiation


                return x
            }
        }.parse()
    }

}
