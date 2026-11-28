package utils;

import java.security.SecureRandom;
import java.security.MessageDigest;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class Senhas {

    private static byte[] derivar(String senha, byte[] sal) {

        PBEKeySpec spec = new PBEKeySpec(
            senha.toCharArray(), sal, 600000, 256
        );

        try {

            return SecretKeyFactory
                .getInstance("PBKDF2WithHmacSHA256")
                .generateSecret(spec)
                .getEncoded();

        } catch (Exception e) {

            throw new IllegalStateException(
                "Erro ao proteger senha", e
            );

        } finally {

            spec.clearPassword();
        }
    }

    public static String gerar(String senha) {

        byte[] sal = new byte[16];

        new SecureRandom().nextBytes(sal);

        return Base64.getEncoder().encodeToString(sal)
            + ":"
            + Base64.getEncoder().encodeToString(
                derivar(senha, sal)
            );
    }

    public static boolean verificar(String senha, String registro) {

        if (senha == null || senha.length() > 128 || registro == null) {
            return false;
        }

        try {

            String[] partes = registro.split(":");

            return partes.length == 2 &&
                MessageDigest.isEqual(
                    Base64.getDecoder().decode(partes[1]),
                    derivar(
                        senha,
                        Base64.getDecoder().decode(partes[0])
                    )
                );

        } catch (IllegalArgumentException e) {

            return false;
        }
    }
}
