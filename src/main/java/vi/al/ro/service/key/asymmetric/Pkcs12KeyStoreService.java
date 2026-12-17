package vi.al.ro.service.key.asymmetric;

import lombok.Getter;
import org.jspecify.annotations.NonNull;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.security.*;
import java.security.cert.Certificate;
import java.security.cert.CertificateException;
import java.util.Optional;

@Getter
public final class Pkcs12KeyStoreService implements AsymmetricKeyService {

    private final Certificate certificate;

    private final PrivateKey privateKey;

    private final PublicKey publicKey;

    public Pkcs12KeyStoreService(@NonNull final String alias, @NonNull final String password, @NonNull final File keyStoreFile) throws CertificateException, IOException, NoSuchAlgorithmException, KeyStoreException, UnrecoverableKeyException {
        KeyStore store;
        try (InputStream stream = new FileInputStream(keyStoreFile)) {
            store = KeyStore.getInstance("PKCS12");
            store.load(stream, password.toCharArray());
        }
        this.privateKey = (PrivateKey) store.getKey(alias, password.toCharArray());
        this.certificate = store.getCertificate(alias);
        this.publicKey = Optional.ofNullable(this.certificate).map(Certificate::getPublicKey).orElse(null);
    }
}
