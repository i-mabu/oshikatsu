package jp.yoru.oshikatsu

/** 💡 依存ライブラリなしの最小 JSON パーサ。値は Map<String,Any?> / List<Any?> / String / Double / Boolean / null。 */
object MiniJson {
    fun parse(text: String): Any? {
        val p = Parser(text)
        p.skipWs()
        val v = p.parseValue()
        p.skipWs()
        return v
    }

    fun escape(s: String): String {
        val sb = StringBuilder()
        for (c in s) {
            when (c) {
                '"' -> sb.append("\\\"")
                '\\' -> sb.append("\\\\")
                '\n' -> sb.append("\\n")
                '\r' -> sb.append("\\r")
                '\t' -> sb.append("\\t")
                else -> if (c < ' ') sb.append(String.format("\\u%04x", c.code)) else sb.append(c)
            }
        }
        return sb.toString()
    }

    private class Parser(private val text: String) {
        private var i = 0
        fun skipWs() { while (i < text.length && text[i].isWhitespace()) i++ }
        fun parseValue(): Any? {
            if (i >= text.length) return null
            return when (text[i]) {
                '{' -> parseObject()
                '[' -> parseArray()
                '"' -> parseString()
                't' -> { expect("true"); true }
                'f' -> { expect("false"); false }
                'n' -> { expect("null"); null }
                else -> parseNumber()
            }
        }
        private fun expect(lit: String) { require(text.startsWith(lit, i)) { "expected $lit at $i" }; i += lit.length }
        private fun parseObject(): Map<String, Any?> {
            val map = LinkedHashMap<String, Any?>()
            i++; skipWs()
            if (i < text.length && text[i] == '}') { i++; return map }
            while (true) {
                skipWs(); val key = parseString(); skipWs()
                require(i < text.length && text[i] == ':') { "expected : at $i" }; i++; skipWs()
                map[key] = parseValue(); skipWs()
                if (i < text.length && text[i] == ',') { i++; continue }
                if (i < text.length && text[i] == '}') { i++; break }
            }
            return map
        }
        private fun parseArray(): List<Any?> {
            val list = ArrayList<Any?>()
            i++; skipWs()
            if (i < text.length && text[i] == ']') { i++; return list }
            while (true) {
                skipWs(); list.add(parseValue()); skipWs()
                if (i < text.length && text[i] == ',') { i++; continue }
                if (i < text.length && text[i] == ']') { i++; break }
            }
            return list
        }
        private fun parseString(): String {
            require(text[i] == '"'); i++
            val sb = StringBuilder()
            while (i < text.length) {
                val c = text[i++]
                when (c) {
                    '"' -> return sb.toString()
                    '\\' -> {
                        if (i >= text.length) break
                        when (val e = text[i++]) {
                            'n' -> sb.append('\n'); 't' -> sb.append('\t'); 'r' -> sb.append('\r')
                            'b' -> sb.append('\b'); 'f' -> sb.append('\u000C'); '/', '"', '\\' -> sb.append(e)
                            'u' -> { sb.append(text.substring(i, i + 4).toInt(16).toChar()); i += 4 }
                            else -> sb.append(e)
                        }
                    }
                    else -> sb.append(c)
                }
            }
            return sb.toString()
        }
        private fun parseNumber(): Double {
            val start = i
            while (i < text.length && text[i] in "-+0123456789.eE") i++
            return text.substring(start, i).toDoubleOrNull() ?: 0.0
        }
    }
}
