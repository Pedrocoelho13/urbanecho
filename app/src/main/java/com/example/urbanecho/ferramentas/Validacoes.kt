package com.example.urbanecho.ferramentas

/**
 * Reúne as validações obrigatórias dos dados introduzidos e editados pelos utilizadores.
 */
object Validacoes {
    fun validarDescricaoLocal(descricao: String): String? {
        val textoLimpo = descricao.trim()
        return when {
            textoLimpo.isEmpty() -> "Por favor, introduza a descrição do local."
            textoLimpo.length < 3 -> "A descrição deve ter pelo menos 3 caracteres."
            textoLimpo.length > 100 -> "A descrição não pode ultrapassar os 100 caracteres."
            else -> null
        }
    }

    fun validarNivelRuido(decibeis: Double): String? {
        return if (decibeis <= 0.0 || decibeis > 150.0) {
            "Leitura sonora inválida ($decibeis dB). Efetue uma nova medição."
        } else {
            null
        }
    }

    fun validarCredenciaisLogin(email: String, palavraPasse: String): String? {
        return when {
            email.trim().isEmpty() -> "O endereço de correio eletrónico é obrigatório."
            !android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() -> "Formato de correio eletrónico inválido."
            palavraPasse.length < 4 -> "A palavra-passe deve ter pelo menos 4 caracteres."
            else -> null
        }
    }
}