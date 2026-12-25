package javax.crypto;

import java.nio.charset.StandardCharsets;
import java.security.NoSuchAlgorithmException;
import java.security.spec.KeySpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;

public class SecretKeyFactory {
    private static final String PBKDF2 = "PBKDF2With";
    private final String algorithm;

    protected SecretKeyFactory(String algorithm) { this.algorithm = algorithm; }

    public static SecretKeyFactory getInstance(String algorithm) throws NoSuchAlgorithmException {
        if (!algorithm.regionMatches(true, 0, PBKDF2, 0, PBKDF2.length())) throw new NoSuchAlgorithmException(algorithm);
        return new SecretKeyFactory(algorithm);
    }

    public final String getAlgorithm() { return algorithm; }

    public final SecretKey generateSecret(KeySpec keySpec) {
        PBEKeySpec spec = (PBEKeySpec) keySpec;
        Mac mac = Mac.getInstance(algorithm.substring(PBKDF2.length()));
        mac.init(new SecretKeySpec(new String(spec.getPassword()).getBytes(StandardCharsets.UTF_8), algorithm));
        byte[] key = new byte[spec.getKeyLength() / 8];
        byte[] salt = spec.getSalt();
        int size = mac.getMacLength();
        for (int block = 1, at = 0; at < key.length; block++, at += size) {
            mac.update(salt);
            byte[] u = mac.doFinal(new byte[] { (byte) (block >> 24), (byte) (block >> 16), (byte) (block >> 8), (byte) block });
            byte[] out = u.clone();
            for (int i = 1; i < spec.getIterationCount(); i++) {
                u = mac.doFinal(u);
                for (int j = 0; j < size; j++) out[j] ^= u[j];
            }
            System.arraycopy(out, 0, key, at, Math.min(size, key.length - at));
        }
        return new SecretKeySpec(key, algorithm);
    }
}
