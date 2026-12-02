package app.morphe.extension.newx.addon;

import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.Base64;
import java.security.KeyStore;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

/** Encrypts API keys at rest with an Android Keystore AES/GCM key. */
public final class SecureKeyStore {
    private static final String ALIAS="piko_addon_keys";
    private static SecretKey key() throws Exception {
        KeyStore ks=KeyStore.getInstance("AndroidKeyStore"); ks.load(null);
        if(ks.containsAlias(ALIAS)) return (SecretKey)ks.getKey(ALIAS,null);
        KeyGenerator kg=KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES,"AndroidKeyStore");
        kg.init(new KeyGenParameterSpec.Builder(ALIAS,KeyProperties.PURPOSE_ENCRYPT|KeyProperties.PURPOSE_DECRYPT)
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM).setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).build());
        return kg.generateKey();
    }
    public static String encrypt(String plain) throws Exception {
        Cipher c=Cipher.getInstance("AES/GCM/NoPadding"); c.init(Cipher.ENCRYPT_MODE,key());
        byte[] iv=c.getIV(); byte[] ct=c.doFinal(plain.getBytes("UTF-8"));
        byte[] out=new byte[1+iv.length+ct.length]; out[0]=(byte)iv.length;
        System.arraycopy(iv,0,out,1,iv.length); System.arraycopy(ct,0,out,1+iv.length,ct.length);
        return Base64.encodeToString(out,Base64.NO_WRAP);
    }
    public static String decrypt(String enc) throws Exception {
        byte[] in=Base64.decode(enc,Base64.NO_WRAP); int ivl=in[0]&0xff;
        byte[] iv=new byte[ivl]; System.arraycopy(in,1,iv,0,ivl);
        Cipher c=Cipher.getInstance("AES/GCM/NoPadding"); c.init(Cipher.DECRYPT_MODE,key(),new GCMParameterSpec(128,iv));
        return new String(c.doFinal(in,1+ivl,in.length-1-ivl),"UTF-8");
    }
    private SecureKeyStore(){}
}
