package com.edu.utfpr.core.security;

import org.mindrot.jbcrypt.BCrypt;

// ========================================
// SEGURANÇA - CRIPTOGRAFIA DE SENHAS
// ========================================
// IMPORTANTE PARA APRESENTAÇÃO:
// - BCrypt é um algoritmo de hash UNIDIRECIONAL (não pode ser descriptografado)
// - Gera SALT automático (valor aleatório único para cada senha)
// - 10 rounds = 2^10 = 1024 iterações (proteção contra brute force)
// - Mesmo senhas iguais geram hashes diferentes devido ao salt
// - Usado no registro (hashPassword) e no login (verifyPassword)
// ========================================

/**
 * Classe utilitária para criptografia de senhas usando BCrypt.
 * BCrypt é um algoritmo de hash adaptativo que inclui salt automaticamente.
 */
public class PasswordEncryption {
    
    // Número de rounds para o algoritmo BCrypt (10 é um bom equilíbrio entre segurança e performance)
    private static final int BCRYPT_ROUNDS = 10;
    
    /**
     * Criptografa uma senha em texto plano usando BCrypt.
     * IMPORTANTE: Usado no REGISTRO de novos usuários.
     * 
     * @param plainPassword A senha em texto plano (ex: "senha123")
     * @return O hash BCrypt da senha (ex: "$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy")
     */
    public static String hashPassword(String plainPassword) {
        return BCrypt.hashpw(plainPassword, BCrypt.gensalt(BCRYPT_ROUNDS));
    }
    
    /**
     * Verifica se uma senha em texto plano corresponde ao hash armazenado.
     * IMPORTANTE: Usado no LOGIN de usuários.
     * 
     * @param plainPassword A senha em texto plano fornecida pelo usuário
     * @param hashedPassword O hash armazenado no servidor (Map userCredentials)
     * @return true se a senha corresponder, false caso contrário
     */
    public static boolean verifyPassword(String plainPassword, String hashedPassword) {
        try {
            return BCrypt.checkpw(plainPassword, hashedPassword);
        } catch (IllegalArgumentException e) {
            // Hash inválido ou senha nula
            return false;
        }
    }
}
