package dev.cankolay.trash.server.config

import dev.cankolay.trash.server.common.service.I18nService
import dev.cankolay.trash.server.common.web.ApiResponseFactory
import dev.cankolay.trash.server.module.auth.security.ApiAccessDeniedHandler
import dev.cankolay.trash.server.module.auth.security.ApiAuthenticationEntryPoint
import dev.cankolay.trash.server.module.image.dto.CreateImageUploadRequest
import dev.cankolay.trash.server.module.user.dto.request.ProfileRequestDto
import jakarta.validation.Validator
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Test
import org.springframework.boot.autoconfigure.AutoConfigurations
import org.springframework.boot.autoconfigure.context.MessageSourceAutoConfiguration
import org.springframework.boot.test.context.runner.ApplicationContextRunner
import org.springframework.context.MessageSource
import org.springframework.context.i18n.LocaleContextHolder
import org.springframework.mock.web.MockHttpServletRequest
import org.springframework.mock.web.MockHttpServletResponse
import org.springframework.security.access.AccessDeniedException
import org.springframework.security.authentication.InsufficientAuthenticationException
import org.springframework.web.servlet.LocaleResolver
import tools.jackson.databind.ObjectMapper
import java.nio.file.Files
import java.nio.file.Path
import java.util.*

class TranslationTest {
    private val turkish = Locale.forLanguageTag("tr")
    private val contextRunner = ApplicationContextRunner()
        .withConfiguration(AutoConfigurations.of(MessageSourceAutoConfiguration::class.java))
        .withUserConfiguration(LocaleConfig::class.java)
        .withPropertyValues(
            "spring.messages.basename=i18n/messages",
            "spring.messages.encoding=UTF-8",
            "spring.messages.fallback-to-system-locale=false"
        )

    @AfterEach
    fun resetLocale() = LocaleContextHolder.resetLocaleContext()

    @Test
    fun `all catalogs cover API codes and validation constraints`() {
        val english = catalog("_en")
        val translated = catalog("_tr")
        assertThat(translated.stringPropertyNames()).isEqualTo(english.stringPropertyNames())
        assertThat(catalog("")).isEqualTo(english)
        english.stringPropertyNames().forEach { key ->
            assertThat(english.getProperty(key)).isNotBlank()
            assertThat(translated.getProperty(key)).isNotBlank()
            val placeholders = Regex("\\{[^}]+}")
            assertThat(placeholders.findAll(translated.getProperty(key)).map { it.value }.toSet())
                .isEqualTo(placeholders.findAll(english.getProperty(key)).map { it.value }.toSet())
        }

        Files.walk(Path.of("src/main/kotlin")).use { files ->
            files.filter { it.toString().endsWith(".kt") }.forEach { file ->
                val source = Files.readString(file)
                // API exception codes, response codes, image failures and the success constant.
                Regex("(?:code\\s*=|fail\\(HttpStatus\\.\\w+,|const val SUCCESS\\s*=)\\s*\"([^\"]+)\"")
                    .findAll(source).forEach { match ->
                        assertThat(english.containsKey(match.groupValues[1]))
                            .describedAs("Translation for %s in %s", match.groupValues[1], file).isTrue()
                    }
                Regex("@field:(\\w+)").findAll(source).forEach { match ->
                    val key = "jakarta.validation.constraints.${match.groupValues[1]}.message"
                    assertThat(english.containsKey(key)).describedAs("Translation for %s", key).isTrue()
                }
            }
        }
    }

    @Test
    fun `message source loads all catalogs and falls back to English`() {
        contextRunner.run { context ->
            val source = context.getBean(MessageSource::class.java)
            catalog("_en").stringPropertyNames().forEach { key ->
                assertThat(source.getMessage(key, null, turkish)).isEqualTo(catalog("_tr").getProperty(key))
                assertThat(source.getMessage(key, null, Locale.ENGLISH)).isEqualTo(catalog("_en").getProperty(key))
                assertThat(source.getMessage(key, null, Locale.FRENCH)).isEqualTo(catalog("_en").getProperty(key))
            }
        }
    }

    @Test
    fun `locale resolver supports regional and weighted language preferences`() {
        contextRunner.run { context ->
            val resolver = context.getBean(LocaleResolver::class.java)
            mapOf(
                null to Locale.ENGLISH, "tr-TR" to turkish, "en-US" to Locale.ENGLISH,
                "fr" to Locale.ENGLISH, "fr, tr;q=0.9, en;q=0.8" to turkish
            ).forEach { (header, expected) ->
                val request = MockHttpServletRequest()
                if (header != null) request.addHeader("Accept-Language", header)
                assertThat(resolver.resolveLocale(request)).isEqualTo(expected)
            }
        }
    }

    @Test
    fun `validation interpolates Turkish image limits and gender messages`() {
        contextRunner.run { context ->
            LocaleContextHolder.setLocale(turkish)
            val validator = context.getBean(Validator::class.java)
            val tooSmall = validator.validate(CreateImageUploadRequest("", 0))
            assertThat(tooSmall.map { it.message }).containsExactlyInAnyOrder(
                "Bu alan zorunludur",
                "0’dan büyük olmalıdır"
            )
            assertThat(validator.validate(CreateImageUploadRequest("image/png", 5 * 1024 * 1024 + 1L)).single().message)
                .isEqualTo("5242880 veya daha küçük olmalıdır")
            assertThat(validator.validate(ProfileRequestDto(null, "invalid")).single().message)
                .isEqualTo("Cinsiyet erkek (male) veya kadın (female) olmalıdır")
        }
    }

    @Test
    fun `security errors use the request language before MVC and preserve UTF-8`() {
        contextRunner.run { context ->
            LocaleContextHolder.setLocale(Locale.ENGLISH)
            val responses = ApiResponseFactory(I18nService(context.getBean(MessageSource::class.java)))
            val resolver = context.getBean(LocaleResolver::class.java)
            val mapper = ObjectMapper()
            val request = MockHttpServletRequest().apply { addHeader("Accept-Language", "tr-TR") }
            val unauthorized = MockHttpServletResponse()
            ApiAuthenticationEntryPoint(responses, mapper, resolver).commence(
                request, unauthorized, InsufficientAuthenticationException("Authentication required")
            )
            assertThat(unauthorized.status).isEqualTo(401)
            assertThat(
                mapper.readTree(unauthorized.contentAsString).get("message").asString()
            ).isEqualTo("Yetkisiz erişim")
            val forbidden = MockHttpServletResponse()
            ApiAccessDeniedHandler(responses, mapper, resolver).handle(
                request,
                forbidden,
                AccessDeniedException("Forbidden")
            )
            assertThat(forbidden.status).isEqualTo(403)
            assertThat(mapper.readTree(forbidden.contentAsString).get("message").asString()).isEqualTo("Yetersiz izin")
            assertThat(unauthorized.characterEncoding).isEqualTo("UTF-8")
            assertThat(forbidden.characterEncoding).isEqualTo("UTF-8")
        }
    }

    private fun catalog(suffix: String): Properties = Properties().apply {
        TranslationTest::class.java.getResourceAsStream("/i18n/messages$suffix.properties")!!.reader(Charsets.UTF_8)
            .use { load(it) }
    }
}
