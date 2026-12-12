package com.example.itantra.translator

import android.content.Context
import org.json.JSONObject

class BpeTokenizer(
    context: Context,
    assetPath: String
) {

    private val vocab = HashMap<String, Int>()
    private val idToToken = HashMap<Int, String>()
    private val mergeRanks = HashMap<String, Int>()

    private val unkId: Int
    private val eosId: Int
    private val specialTokens = HashMap<String, Int>()

    init {
        val jsonText = context.assets
            .open(assetPath)
            .bufferedReader()
            .use { it.readText() }

        val root = JSONObject(jsonText)
        val model = root.getJSONObject("model")
        val vocabJson = model.getJSONObject("vocab")

        val unkToken = model.getString("unk_token")
        unkId = vocabJson.getInt(unkToken)

        eosId = vocabJson.optInt("</s>", 2)

        val vocabKeys = vocabJson.keys()

        while (vocabKeys.hasNext()) {
            val token = vocabKeys.next()
            val id = vocabJson.getInt(token)

            vocab[token] = id
            idToToken[id] = token
        }

        val addedTokens = root.optJSONArray("added_tokens")

        if (addedTokens != null) {
            for (i in 0 until addedTokens.length()) {
                val item = addedTokens.getJSONObject(i)

                val content = item.getString("content")
                val id = item.getInt("id")

                specialTokens[content] = id
            }
        }

        val merges = model.getJSONArray("merges")

        for (i in 0 until merges.length()) {
            val merge = merges.getJSONArray(i)

            val left = merge.getString(0)
            val right = merge.getString(1)

            mergeRanks["$left $right"] = i
        }
    }

    fun encode(text: String): LongArray {

        if (text.isEmpty()) {
            return longArrayOf(
                unkId.toLong(),
                eosId.toLong()
            )
        }

        val output = mutableListOf<Long>()

        /*
         * Handle added/special tokens first.
         *
         * This is important for IndicTrans2 language tags such as:
         * tam_Taml
         * eng_Latn
         */
        var remaining = text

        while (remaining.isNotEmpty()) {

            val specialMatch = findSpecialTokenAtStart(remaining)

            if (specialMatch != null) {

                output.add(specialMatch.second.toLong())

                remaining = remaining
                    .substring(specialMatch.first.length)
                    .trimStart()

                continue
            }

            val nextSpecial = findNextSpecialToken(remaining)

            val normalText: String

            if (nextSpecial != null) {
                normalText = remaining.substring(0, nextSpecial.first)
                remaining = remaining.substring(nextSpecial.first)
            } else {
                normalText = remaining
                remaining = ""
            }

            if (normalText.isNotEmpty()) {
                encodeMetaspaceText(normalText, output)
            }
        }

        /*
         * IndicTrans tokenizer uses TemplateProcessing:
         *
         * Sequence A
         * </s>
         *
         * Therefore append EOS.
         */
        output.add(eosId.toLong())

        return output.toLongArray()
    }

    private fun encodeMetaspaceText(
        text: String,
        output: MutableList<Long>
    ) {

        if (text.isEmpty()) {
            return
        }

        /*
         * Metaspace:
         *
         * "hello world"
         *
         * becomes:
         *
         * "▁hello▁world"
         *
         * The ▁ symbol must remain part of the BPE symbols.
         */
        val metaspaceText =
            if (text.startsWith(" ")) {
                text.replace(" ", "▁")
            } else {
                "▁" + text.replace(" ", "▁")
            }

        val symbols = mutableListOf<String>()

        for (char in metaspaceText) {
            symbols.add(char.toString())
        }

        val merged = applyBpe(symbols)

        for (token in merged) {
            val id = vocab[token] ?: unkId
            output.add(id.toLong())
        }
    }

    private fun applyBpe(
        initialSymbols: MutableList<String>
    ): List<String> {

        val symbols = initialSymbols.toMutableList()

        while (symbols.size > 1) {

            var bestIndex = -1
            var bestRank = Int.MAX_VALUE

            for (i in 0 until symbols.size - 1) {

                val pair =
                    "${symbols[i]} ${symbols[i + 1]}"

                val rank =
                    mergeRanks[pair] ?: continue

                if (rank < bestRank) {
                    bestRank = rank
                    bestIndex = i
                }
            }

            if (bestIndex == -1) {
                break
            }

            val merged =
                symbols[bestIndex] +
                        symbols[bestIndex + 1]

            symbols[bestIndex] = merged

            symbols.removeAt(bestIndex + 1)
        }

        return symbols
    }

    private fun findSpecialTokenAtStart(
        text: String
    ): Pair<String, Int>? {

        for ((token, id) in specialTokens) {

            if (text.startsWith(token)) {
                return Pair(token, id)
            }
        }

        return null
    }

    private fun findNextSpecialToken(
        text: String
    ): Pair<Int, Int>? {

        var bestIndex = Int.MAX_VALUE
        var bestId = -1

        for ((token, id) in specialTokens) {

            val index = text.indexOf(token)

            if (index > 0 && index < bestIndex) {
                bestIndex = index
                bestId = id
            }
        }

        return if (bestIndex != Int.MAX_VALUE) {
            Pair(bestIndex, bestId)
        } else {
            null
        }
    }

    fun decode(tokenIds: LongArray): String {

        val pieces = StringBuilder()

        for (id in tokenIds) {

            if (
                id == 0L ||
                id == 1L ||
                id == 2L ||
                id == 3L
            ) {
                continue
            }

            val token =
                idToToken[id.toInt()]
                    ?: continue

            pieces.append(token)
        }

        return pieces
            .toString()
            .replace("▁", " ")
            .trim()
    }
}






































