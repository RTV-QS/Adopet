package Utils;

import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.util.logging.Logger;
import javax.crypto.SecretKey;

/**
 * Chave usada para assinar e para validar o token de autenticação.
 *
 * O segredo era um literal repetido em AuthenticationResource e em
 * AuthorizeFilter. Qualquer pessoa com acesso ao repositório podia assinar um
 * token válido, e trocá-lo exigia alterar o código. O SonarQube marcava as duas
 * ocorrências como BLOCKER (java:S6437, "Credentials should not be hard-coded").
 *
 * Agora o segredo vem de fora, nesta ordem:
 *
 * <ol>
 *   <li>a propriedade de sistema {@value #PROPRIEDADE};</li>
 *   <li>a variável de ambiente {@value #VARIAVEL};</li>
 *   <li>não havendo nenhuma das duas, uma chave aleatória criada ao iniciar.</li>
 * </ol>
 *
 * O terceiro caso mantém a aplicação funcionando sem configuração, mas os
 * tokens deixam de valer quando o processo reinicia, porque a chave muda. Por
 * isso ele registra um aviso: é aceitável em desenvolvimento e não em produção,
 * onde o segredo deve ser configurado e girado fora do código.
 *
 * A chave é resolvida uma única vez e guardada, de modo que todos os tokens de
 * uma mesma execução são assinados e verificados com o mesmo segredo.
 */
public final class ChaveJwt {

    /** Propriedade de sistema consultada primeiro. */
    public static final String PROPRIEDADE = "adopet.jwt.secret";

    /** Variável de ambiente consultada quando a propriedade não está definida. */
    public static final String VARIAVEL = "ADOPET_JWT_SECRET";

    /** HS256 exige uma chave de pelo menos 256 bits. */
    private static final int MINIMO_DE_BYTES = 32;

    private static final Logger LOGGER = Logger.getLogger(ChaveJwt.class.getName());

    private static volatile SecretKey chave;

    private ChaveJwt() {
    }

    /** Devolve a chave em uso, resolvendo-a na primeira chamada. */
    public static SecretKey get() {
        SecretKey resolvida = chave;
        if (resolvida == null) {
            synchronized (ChaveJwt.class) {
                resolvida = chave;
                if (resolvida == null) {
                    resolvida = resolver();
                    chave = resolvida;
                }
            }
        }
        return resolvida;
    }

    private static SecretKey resolver() {
        String segredo = System.getProperty(PROPRIEDADE);

        if (!ValidationWrapper.isSet(segredo)) {
            segredo = System.getenv(VARIAVEL);
        }

        if (!ValidationWrapper.isSet(segredo)) {
            LOGGER.warning(() -> "Nenhum segredo configurado em " + PROPRIEDADE + " nem em "
                    + VARIAVEL + ". Uma chave aleatoria foi gerada para esta execucao: "
                    + "os tokens emitidos agora deixam de valer quando a aplicacao reiniciar. "
                    + "Configure o segredo fora do codigo antes de usar em producao.");
            return Keys.secretKeyFor(SignatureAlgorithm.HS256);
        }

        byte[] bytes = segredo.getBytes(StandardCharsets.UTF_8);

        if (bytes.length < MINIMO_DE_BYTES) {
            throw new IllegalStateException("O segredo configurado em " + PROPRIEDADE + " ou em "
                    + VARIAVEL + " tem " + bytes.length + " bytes. HS256 exige pelo menos "
                    + MINIMO_DE_BYTES + ".");
        }

        return Keys.hmacShaKeyFor(bytes);
    }
}
