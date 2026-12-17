package vi.al.ro.service.key.asymmetric;

import lombok.Getter;
import org.bouncycastle.asn1.x500.X500Name;
import org.bouncycastle.cert.X509CertificateHolder;
import org.bouncycastle.cert.jcajce.JcaX509CertificateConverter;
import org.bouncycastle.cert.jcajce.JcaX509v3CertificateBuilder;
import org.bouncycastle.operator.ContentSigner;
import org.bouncycastle.operator.OperatorCreationException;
import org.bouncycastle.operator.jcajce.JcaContentSignerBuilder;

import java.math.BigInteger;
import java.security.*;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;

/**
 * Module-Lattice-Based Digital Signature Algorithm for Digital Signatures PQC
 */
@Getter
public class MlDsaKeyGeneratorService implements AsymmetricKeyService {

    private final X509Certificate certificate;

    private final PrivateKey privateKey;

    private final PublicKey publicKey;

    public MlDsaKeyGeneratorService() throws NoSuchAlgorithmException, OperatorCreationException, CertificateException, SignatureException, InvalidKeyException, NoSuchProviderException {
        // 1. Генерируем пару ключей ML-DSA нативным JDK 24+
        // ML-DSA-44 — открытый ключ 1312 байт, закрытый 2560 байт, подпись 2420 байт.
        // ML-DSA-65 — открытый ключ 1952 байта, закрытый 4032 байт, подпись 3309 байт.
        // ML-DSA-87 — открытый ключ 2592 байта, закрытый 4896 байт, подпись 4627 байт.
        KeyPairGenerator kpg = KeyPairGenerator.getInstance("ML-DSA-65");
        KeyPair keyPair = kpg.generateKeyPair();
        this.privateKey = keyPair.getPrivate();
        this.publicKey = keyPair.getPublic();

        // 2. Задаем параметры сертификата
        X500Name issuer = new X500Name("CN=ML-DSA Test CA, O=MyOrg");
        BigInteger serial = BigInteger.valueOf(System.currentTimeMillis());
        Date notBefore = Date.from(Instant.now());
        Date notAfter = Date.from(Instant.now().plus(365, ChronoUnit.DAYS));

        // 3. Собираем X.509 сертификат с помощью Bouncy Castle
        JcaX509v3CertificateBuilder certBuilder = new JcaX509v3CertificateBuilder(
                issuer,
                serial,
                notBefore,
                notAfter,
                issuer, // Для самоподписанного сертификата subject == issuer
                keyPair.getPublic()
        );

        // Подписываем сертификат нашим приватным ключом ML-DSA-65
        ContentSigner signer = new JcaContentSignerBuilder("ML-DSA-65").build(keyPair.getPrivate());

        X509CertificateHolder certHolder = certBuilder.build(signer);

        // 4. Конвертируем в стандартный java.security.cert.X509Certificate
        this.certificate = new JcaX509CertificateConverter().getCertificate(certHolder);

        // Проверка подписи сертификата его же публичным ключом
        certificate.verify(keyPair.getPublic());
    }
}
