package vi.al.ro.service.key.asymmetric;

import lombok.SneakyThrows;
import lombok.extern.log4j.Log4j2;
import org.assertj.core.api.SoftAssertions;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.bouncycastle.operator.OperatorCreationException;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.security.*;
import java.security.cert.CertificateException;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.fail;

@Log4j2
public class MlDsaKeyGeneratorServiceTests {

    private MlDsaKeyGeneratorService mlDsaKeyGeneratorService;

    @BeforeAll
    static void initResource() {
        var provider = Security.getProvider("BC");
        if (Objects.isNull(provider)) {
            Security.addProvider(new BouncyCastleProvider());
        }
    }

    @BeforeEach
    void initParam() {
        try {
            mlDsaKeyGeneratorService = new MlDsaKeyGeneratorService();
        } catch (CertificateException | NoSuchAlgorithmException | SignatureException | OperatorCreationException |
                 InvalidKeyException | NoSuchProviderException e) {
            fail(e);
        }
    }

    @SneakyThrows
    @Test
    @DisplayName("Проверка генератора ML ключей")
    void rsaKeyGeneratorMatches() {
        // GIVEN
        var publicKey = mlDsaKeyGeneratorService.getPublicKey();
        var privateKey = mlDsaKeyGeneratorService.getPrivateKey();
        var certificate = mlDsaKeyGeneratorService.getCertificate();
        final var value = "THIS IS A DATA".getBytes(StandardCharsets.UTF_8);

        // WHEN
        var signer = Signature.getInstance("ML-DSA");
        signer.initSign(privateKey);
        signer.update(value);
        byte[] signature = signer.sign();

        Signature verifier = Signature.getInstance("ML-DSA");
        verifier.initVerify(publicKey);
        verifier.update(value);
        final var keyPairMatches = verifier.verify(signature);

        // THEN
        SoftAssertions.assertSoftly(assertions -> {
            assertions.assertThat(certificate.getPublicKey()).isEqualTo(publicKey);
            assertions.assertThat(publicKey.getAlgorithm()).isEqualTo(privateKey.getAlgorithm());
            assertions.assertThat(keyPairMatches).isTrue();
        });
    }
}
