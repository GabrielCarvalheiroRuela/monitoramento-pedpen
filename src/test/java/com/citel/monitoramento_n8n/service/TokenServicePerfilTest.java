package com.citel.monitoramento_n8n.service;

import com.auth0.jwt.JWT;
import com.citel.monitoramento_n8n.model.Usuario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class TokenServicePerfilTest {

    private TokenService service;

    @BeforeEach
    void iniciar() {
        service = new TokenService();
        ReflectionTestUtils.setField(service, "secret", "segredo-de-teste-com-mais-de-32-caracteres");
        ReflectionTestUtils.setField(service, "issuer", "API de Teste");
    }

    private static Usuario usuario(String perfil) {
        Usuario usuario = new Usuario();
        usuario.setId(1L);
        usuario.setEmail("pessoa@citelsoftware.com.br");
        usuario.setPerfil(perfil);
        return usuario;
    }

    private String perfilDoToken(String perfil) {
        String token = service.gerarTokenUsuario(usuario(perfil));
        return JWT.decode(token).getClaim(TokenService.CLAIM_PERFIL).asString();
    }

    @Test
    void tokenLevaOPerfilDeCadaUm() {
        assertThat(perfilDoToken("ADM")).isEqualTo("ADM");
        assertThat(perfilDoToken("DEV")).isEqualTo("DEV");
        assertThat(perfilDoToken("USR")).isEqualTo("USR");
    }

    @Test
    void oClaimVaiNormalizadoEnaoComoEstaNoBanco() {
        assertThat(perfilDoToken(" adm ")).isEqualTo("ADM");
        assertThat(perfilDoToken(" dev ")).isEqualTo("DEV");
        assertThat(perfilDoToken("ADMIN")).isEqualTo("USR");
        assertThat(perfilDoToken("ADMN")).isEqualTo("USR");
        assertThat(perfilDoToken(null)).isEqualTo("USR");
    }

    private static final ZoneId FUSO = ZoneId.of("America/Sao_Paulo");

    @Test
    void sessaoDoPortalExpiraNaProximaSextaAs22h() {
        // 2026-12-02 é quarta-feira.
        Instant esperado = ZonedDateTime.of(2026, 12, 4, 22, 0, 0, 0, FUSO).toInstant();

        assertThat(TokenService.expiracaoDaSessaoDoPortal(ZonedDateTime.of(2026, 12, 2, 9, 0, 0, 0, FUSO)))
                .isEqualTo(esperado);
        assertThat(TokenService.expiracaoDaSessaoDoPortal(ZonedDateTime.of(2026, 12, 4, 21, 59, 0, 0, FUSO)))
                .isEqualTo(esperado);
    }

    @Test
    void loginNaSextaDepoisDas22hVaiAteASextaSeguinte() {
        Instant esperado = ZonedDateTime.of(2026, 12, 11, 22, 0, 0, 0, FUSO).toInstant();

        assertThat(TokenService.expiracaoDaSessaoDoPortal(ZonedDateTime.of(2026, 12, 4, 22, 0, 0, 0, FUSO)))
                .isEqualTo(esperado);
        assertThat(TokenService.expiracaoDaSessaoDoPortal(ZonedDateTime.of(2026, 12, 5, 8, 0, 0, 0, FUSO)))
                .isEqualTo(esperado);
    }

    @Test
    void oTokenDoUsuarioInternoExpiraEmUmaSextaAs22h() {
        Instant expiraEm = JWT.decode(service.gerarTokenUsuario(usuario("USR"))).getExpiresAtAsInstant();
        ZonedDateTime local = expiraEm.atZone(FUSO);

        assertThat(local.getDayOfWeek()).isEqualTo(DayOfWeek.FRIDAY);
        assertThat(local.toLocalTime()).isEqualTo(LocalTime.of(22, 0));
        assertThat(expiraEm).isAfter(Instant.now());
    }

    @Test
    void oTokenContinuaIdentificandoOUsuarioInterno() {
        String token = service.gerarTokenUsuario(usuario("ADM"));

        TokenService.Identidade identidade = service.decodificar(token);

        assertThat(identidade).isNotNull();
        assertThat(identidade.subject()).isEqualTo("pessoa@citelsoftware.com.br");
        assertThat(identidade.tipo()).isEqualTo(TokenService.TIPO_USUARIO);
    }
}
