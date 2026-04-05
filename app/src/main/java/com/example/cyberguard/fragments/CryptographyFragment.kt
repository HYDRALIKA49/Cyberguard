package com.example.cyberguard.fragments

import android.animation.Animator
import android.animation.AnimatorInflater
import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AccelerateDecelerateInterpolator
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.core.animation.doOnEnd
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.example.cyberguard.R
import com.example.cyberguard.databinding.FragmentCryptographyBinding
import java.security.MessageDigest
import javax.crypto.Cipher
import javax.crypto.spec.SecretKeySpec

class CryptographyFragment : Fragment() {

    private var _binding: FragmentCryptographyBinding? = null
    private val binding get() = _binding!!
    private lateinit var stepHandler: Handler
    private var stepIndex = 0
    private var stepTexts = mutableListOf<String>()
    private var isAnimating = false
    private var fullText = ""  // Store the full text to display after animation

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentCryptographyBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        stepHandler = Handler(Looper.getMainLooper())
        setupSpinner()
        setupButtons()
        setupStepAnimation()
    }

    private fun setupSpinner() {
        val algorithms = arrayOf("Caesar Cipher", "Rail Fence Cipher", "Columnar Transposition", "AES Encryption", "SHA-256 Hash")
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, algorithms)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerAlgorithm.adapter = adapter

        binding.spinnerAlgorithm.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                hideAllLayouts()
                when (position) {
                    0 -> binding.layoutCaesar.visibility = View.VISIBLE
                    1 -> binding.layoutRailFence.visibility = View.VISIBLE
                    2 -> binding.layoutColumnar.visibility = View.VISIBLE
                    3 -> binding.layoutAES.visibility = View.VISIBLE
                    4 -> binding.layoutHash.visibility = View.VISIBLE
                }
                clearStepAnimation()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun hideAllLayouts() {
        binding.layoutCaesar.visibility = View.GONE
        binding.layoutRailFence.visibility = View.GONE
        binding.layoutColumnar.visibility = View.GONE
        binding.layoutAES.visibility = View.GONE
        binding.layoutHash.visibility = View.GONE
    }

    private fun setupStepAnimation() {
        binding.tvStepProcess.setOnClickListener {
            if (!isAnimating && stepTexts.isNotEmpty()) {
                startStepAnimation()
            }
        }
    }

    private fun startStepAnimation() {
        isAnimating = true
        stepIndex = 0
        fullText = stepTexts.joinToString("\n\n")
        binding.tvStepProcess.text = ""
        binding.tvStepProcess.visibility = View.VISIBLE
        typeNextStep()
    }

    private fun typeNextStep() {
        if (stepIndex < stepTexts.size) {
            val currentText = stepTexts[stepIndex]
            var charIndex = 0

            val typingRunnable = object : Runnable {
                override fun run() {
                    if (charIndex <= currentText.length) {
                        val displayText = currentText.substring(0, charIndex)
                        // Update the current line while keeping previous lines
                        val previousText = if (stepIndex > 0) {
                            stepTexts.subList(0, stepIndex).joinToString("\n\n") + "\n\n"
                        } else {
                            ""
                        }
                        binding.tvStepProcess.text = previousText + displayText
                        charIndex++
                        stepHandler.postDelayed(this, 30)
                    } else {
                        stepIndex++
                        if (stepIndex < stepTexts.size) {
                            stepHandler.postDelayed({ typeNextStep() }, 300)
                        } else {
                            isAnimating = false
                            // Show the FULL text with a highlight effect
                            showFullTextWithHighlight()
                        }
                    }
                }
            }
            stepHandler.post(typingRunnable)
        }
    }

    private fun showFullTextWithHighlight() {
        // Display the complete text
        binding.tvStepProcess.text = fullText

        // Add a highlight/pulse effect to indicate completion
        val pulseAnim = ObjectAnimator.ofFloat(binding.tvStepProcess, "alpha", 1f, 0.7f, 1f)
        pulseAnim.duration = 500
        pulseAnim.repeatCount = 2
        pulseAnim.start()

        // Add a checkmark icon or completion indicator
        binding.tvStepProcess.append("\n\n✅ Step-by-step process completed!")
    }

    private fun clearStepAnimation() {
        stepHandler.removeCallbacksAndMessages(null)
        isAnimating = false
        stepIndex = 0
        stepTexts.clear()
        fullText = ""
        binding.tvStepProcess.text = ""
        binding.tvStepProcess.visibility = View.GONE
    }

    private fun addStep(text: String) {
        stepTexts.add(text)
    }

    private fun setupButtons() {
        // Caesar Cipher
        binding.btnCaesarEncrypt.setOnClickListener { performCaesarEncrypt() }
        binding.btnCaesarDecrypt.setOnClickListener { performCaesarDecrypt() }

        // Rail Fence
        binding.btnRailFenceEncrypt.setOnClickListener { performRailFenceEncrypt() }
        binding.btnRailFenceDecrypt.setOnClickListener { performRailFenceDecrypt() }

        // Columnar
        binding.btnColumnarEncrypt.setOnClickListener { performColumnarEncrypt() }

        // AES
        binding.btnAESEncrypt.setOnClickListener { performAESEncrypt() }
        binding.btnAESDecrypt.setOnClickListener { performAESDecrypt() }

        // Hash
        binding.btnHash.setOnClickListener { generateHash() }
    }

    // ==================== CAESAR CIPHER ====================

    private fun performCaesarEncrypt() {
        val text = binding.etCaesarPlain.text.toString()
        val key = binding.etCaesarKey.text.toString().toIntOrNull() ?: 3

        if (text.isEmpty()) {
            Toast.makeText(context, "Enter text to encrypt", Toast.LENGTH_SHORT).show()
            return
        }

        stepTexts.clear()
        addStep("📜 CAESAR CIPHER ENCRYPTION")
        addStep("=================================")
        addStep("Plain Text: \"$text\"")
        addStep("Shift Key: $key")
        addStep("")

        val result = StringBuilder()
        for ((index, char) in text.withIndex()) {
            val originalPos = when {
                char in 'A'..'Z' -> char.code - 'A'.code
                char in 'a'..'z' -> char.code - 'a'.code
                else -> -1
            }

            if (originalPos != -1) {
                val newPos = (originalPos + key) % 26
                val newChar = if (char.isUpperCase()) ('A'.code + newPos).toChar() else ('a'.code + newPos).toChar()
                result.append(newChar)
                addStep("Step ${index + 1}: '${char}' (${originalPos}) + $key = ${newPos} → '${newChar}'")
            } else {
                result.append(char)
                addStep("Step ${index + 1}: '${char}' (not a letter, unchanged)")
            }
        }

        addStep("")
        addStep("✅ FINAL CIPHER TEXT: \"$result\"")

        binding.tvCaesarResult.text = "Cipher: $result"
        binding.tvCaesarResult.visibility = View.VISIBLE
        startStepAnimation()
    }

    private fun performCaesarDecrypt() {
        val text = binding.etCaesarPlain.text.toString()
        val key = binding.etCaesarKey.text.toString().toIntOrNull() ?: 3

        if (text.isEmpty()) {
            Toast.makeText(context, "Enter text to decrypt", Toast.LENGTH_SHORT).show()
            return
        }

        stepTexts.clear()
        addStep("📜 CAESAR CIPHER DECRYPTION")
        addStep("=================================")
        addStep("Cipher Text: \"$text\"")
        addStep("Shift Key: $key")
        addStep("")

        val result = StringBuilder()
        for ((index, char) in text.withIndex()) {
            val originalPos = when {
                char in 'A'..'Z' -> char.code - 'A'.code
                char in 'a'..'z' -> char.code - 'a'.code
                else -> -1
            }

            if (originalPos != -1) {
                val newPos = (originalPos - key + 26) % 26
                val newChar = if (char.isUpperCase()) ('A'.code + newPos).toChar() else ('a'.code + newPos).toChar()
                result.append(newChar)
                addStep("Step ${index + 1}: '${char}' (${originalPos}) - $key = ${newPos} → '${newChar}'")
            } else {
                result.append(char)
                addStep("Step ${index + 1}: '${char}' (not a letter, unchanged)")
            }
        }

        addStep("")
        addStep("✅ FINAL PLAIN TEXT: \"$result\"")

        binding.tvCaesarResult.text = "Plain: $result"
        binding.tvCaesarResult.visibility = View.VISIBLE
        startStepAnimation()
    }

    // ==================== RAIL FENCE CIPHER ====================

    private fun performRailFenceEncrypt() {
        val text = binding.etRailFencePlain.text.toString().replace(" ", "")
        val depth = binding.etRailFenceDepth.text.toString().toIntOrNull() ?: 3

        if (text.isEmpty()) {
            Toast.makeText(context, "Enter text to encrypt", Toast.LENGTH_SHORT).show()
            return
        }

        stepTexts.clear()
        addStep("🚂 RAIL FENCE CIPHER ENCRYPTION")
        addStep("=================================")
        addStep("Plain Text: \"$text\"")
        addStep("Number of Rails: $depth")
        addStep("")

        val fence = Array(depth) { StringBuilder() }
        var rail = 0
        var direction = 1

        addStep("Writing pattern (zig-zag):")
        for ((index, char) in text.withIndex()) {
            fence[rail].append(char)
            addStep("  Position ${index + 1}: '$char' → Rail ${rail + 1}")
            rail += direction
            if (rail == 0 || rail == depth - 1) direction = -direction
        }

        addStep("")
        addStep("Reading row-wise:")
        val result = StringBuilder()
        for (i in 0 until depth) {
            addStep("  Rail ${i + 1}: ${fence[i].toString()}")
            result.append(fence[i])
        }

        addStep("")
        addStep("✅ FINAL CIPHER TEXT: \"$result\"")

        binding.tvRailFenceResult.text = "Cipher: $result"
        binding.tvRailFenceResult.visibility = View.VISIBLE
        startStepAnimation()
    }

    private fun performRailFenceDecrypt() {
        val text = binding.etRailFencePlain.text.toString().replace(" ", "")
        val depth = binding.etRailFenceDepth.text.toString().toIntOrNull() ?: 3

        if (text.isEmpty()) {
            Toast.makeText(context, "Enter text to decrypt", Toast.LENGTH_SHORT).show()
            return
        }

        stepTexts.clear()
        addStep("🚂 RAIL FENCE CIPHER DECRYPTION")
        addStep("=================================")
        addStep("Cipher Text: \"$text\"")
        addStep("Number of Rails: $depth")
        addStep("")

        val fence = Array(depth) { CharArray(text.length) { ' ' } }
        val pos = IntArray(depth)
        var rail = 0
        var direction = 1

        // Mark positions
        for (i in text.indices) {
            pos[rail]++
            rail += direction
            if (rail == 0 || rail == depth - 1) direction = -direction
        }

        addStep("Position pattern created:")
        for (i in 0 until depth) {
            addStep("  Rail ${i + 1}: ${pos[i]} characters")
        }

        // Fill fence
        var index = 0
        for (i in 0 until depth) {
            for (j in 0 until pos[i]) {
                fence[i][j] = text[index++]
            }
        }

        // Read diagonally
        rail = 0
        direction = 1
        val counters = IntArray(depth)
        val result = StringBuilder()

        addStep("")
        addStep("Reading diagonally:")
        for (i in text.indices) {
            result.append(fence[rail][counters[rail]++])
            addStep("  Step ${i + 1}: Rail ${rail + 1} → '${fence[rail][counters[rail] - 1]}'")
            rail += direction
            if (rail == 0 || rail == depth - 1) direction = -direction
        }

        addStep("")
        addStep("✅ FINAL PLAIN TEXT: \"$result\"")

        binding.tvRailFenceResult.text = "Plain: $result"
        binding.tvRailFenceResult.visibility = View.VISIBLE
        startStepAnimation()
    }

    // ==================== COLUMNAR TRANSPOSITION ====================

    private fun performColumnarEncrypt() {
        val text = binding.etColumnarPlain.text.toString().replace(" ", "")
        val key = binding.etColumnarKey.text.toString()

        if (text.isEmpty() || key.isEmpty()) {
            Toast.makeText(context, "Enter text and key", Toast.LENGTH_SHORT).show()
            return
        }

        stepTexts.clear()
        addStep("📊 COLUMNAR TRANSPOSITION ENCRYPTION")
        addStep("=================================")
        addStep("Plain Text: \"$text\"")
        addStep("Key: \"$key\"")
        addStep("")

        val cols = key.length
        val rows = (text.length + cols - 1) / cols
        val grid = Array(rows) { CharArray(cols) { 'X' } }

        addStep("Grid size: $rows rows × $cols columns")
        addStep("")

        // Fill grid
        var index = 0
        for (i in 0 until rows) {
            val rowContent = StringBuilder()
            for (j in 0 until cols) {
                if (index < text.length) {
                    grid[i][j] = text[index++]
                }
                rowContent.append(grid[i][j]).append(" ")
            }
            addStep("Row ${i + 1}: $rowContent")
        }

        // Get column order
        val order = key.mapIndexed { i, c -> i to c }.sortedBy { it.second }.map { it.first }
        addStep("")
        addStep("Column order (by alphabetical key):")
        for ((pos, col) in order.withIndex()) {
            addStep("  Position ${pos + 1}: Column ${col + 1} (Key letter: ${key[col]})")
        }

        // Read columns
        addStep("")
        addStep("Reading columns in order:")
        val result = StringBuilder()
        for (col in order) {
            val colContent = StringBuilder()
            for (row in 0 until rows) {
                result.append(grid[row][col])
                colContent.append(grid[row][col])
            }
            addStep("  Column ${col + 1}: $colContent")
        }

        addStep("")
        addStep("✅ FINAL CIPHER TEXT: \"$result\"")

        binding.tvColumnarResult.text = "Cipher: $result"
        binding.tvColumnarResult.visibility = View.VISIBLE
        startStepAnimation()
    }

    // ==================== AES ENCRYPTION ====================

    private fun performAESEncrypt() {
        val text = binding.etAESPlain.text.toString()
        val key = binding.etAESKey.text.toString().padEnd(16, ' ').take(16)

        if (text.isEmpty()) {
            Toast.makeText(context, "Enter text to encrypt", Toast.LENGTH_SHORT).show()
            return
        }

        stepTexts.clear()
        addStep("🔒 AES-128 ENCRYPTION (Simulated)")
        addStep("=================================")
        addStep("Plain Text: \"$text\"")
        addStep("Key: \"$key\" (16 bytes)")
        addStep("")
        addStep("AES Encryption Process:")
        addStep("  1. Convert plaintext to bytes")
        addStep("  2. Create 4×4 state matrix")
        addStep("  3. AddRoundKey (XOR with initial key)")
        addStep("")

        for (round in 1..10) {
            addStep("Round $round:")
            addStep("  → SubBytes (S-box substitution)")
            addStep("  → ShiftRows (row shifting)")
            if (round < 10) addStep("  → MixColumns (column mixing)")
            addStep("  → AddRoundKey (XOR with round key $round)")
            addStep("")
        }

        try {
            val keySpec = SecretKeySpec(key.toByteArray(), "AES")
            val cipher = Cipher.getInstance("AES/ECB/PKCS5Padding")
            cipher.init(Cipher.ENCRYPT_MODE, keySpec)
            val encrypted = cipher.doFinal(text.toByteArray())
            val hexResult = encrypted.joinToString("") { "%02x".format(it) }

            addStep("✅ ENCRYPTION COMPLETE")
            addStep("")
            addStep("Cipher Text (Hex): $hexResult")
            addStep("")
            addStep("Note: AES is a symmetric block cipher")
            addStep("Uses 128-bit blocks and 10/12/14 rounds")

            binding.tvAESResult.text = "Encrypted (Hex): $hexResult"
        } catch (e: Exception) {
            addStep("❌ Encryption failed: ${e.message}")
            binding.tvAESResult.text = "Encryption failed"
        }

        binding.tvAESResult.visibility = View.VISIBLE
        startStepAnimation()
    }

    private fun performAESDecrypt() {
        Toast.makeText(context, "Enter the hex output from encryption to decrypt", Toast.LENGTH_SHORT).show()
    }

    // ==================== HASH FUNCTIONS ====================

    private fun generateHash() {
        val text = binding.etHashInput.text.toString()

        if (text.isEmpty()) {
            Toast.makeText(context, "Enter text to hash", Toast.LENGTH_SHORT).show()
            return
        }

        stepTexts.clear()
        addStep("📝 HASH FUNCTION DEMONSTRATION")
        addStep("=================================")
        addStep("Input: \"$text\"")
        addStep("")

        // MD5
        addStep("🔹 MD5 (Message Digest 5)")
        addStep("  • Output size: 128 bits (16 bytes)")
        addStep("  • Process: Padding → Append Length → 64 rounds")
        val md5 = MessageDigest.getInstance("MD5").digest(text.toByteArray()).joinToString("") { "%02x".format(it) }
        addStep("  • Result: $md5")
        addStep("")

        // SHA-1
        addStep("🔹 SHA-1 (Secure Hash Algorithm 1)")
        addStep("  • Output size: 160 bits (20 bytes)")
        addStep("  • Process: Padding → 80 rounds")
        val sha1 = MessageDigest.getInstance("SHA-1").digest(text.toByteArray()).joinToString("") { "%02x".format(it) }
        addStep("  • Result: $sha1")
        addStep("")

        // SHA-256
        addStep("🔹 SHA-256 (Secure Hash Algorithm 256)")
        addStep("  • Output size: 256 bits (32 bytes)")
        addStep("  • Process: Padding → 64 rounds")
        addStep("  • Current industry standard")
        val sha256 = MessageDigest.getInstance("SHA-256").digest(text.toByteArray()).joinToString("") { "%02x".format(it) }
        addStep("  • Result: $sha256")
        addStep("")

        addStep("✅ AVALANCHE EFFECT DEMONSTRATION")
        addStep("  Small change in input → completely different hash!")
        addStep("  Example: 'Hello' vs 'hello' produce entirely different hashes")

        binding.tvHashResult.text = "MD5: $md5\n\nSHA-1: $sha1\n\nSHA-256: $sha256"
        binding.tvHashResult.visibility = View.VISIBLE
        startStepAnimation()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        stepHandler.removeCallbacksAndMessages(null)
        _binding = null
    }
}
