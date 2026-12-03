package no.uutilsynet.testlab2testing.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.MediaType
import org.springframework.http.converter.ByteArrayHttpMessageConverter
import org.springframework.web.client.RestClient
import tools.jackson.databind.DeserializationFeature
import tools.jackson.databind.json.JsonMapper
import tools.jackson.module.kotlin.KotlinModule

@Configuration
class RestClientConfig {
  @Bean
  fun restClient(
      builder: RestClient.Builder): RestClient {
    return builder
        .configureMessageConverters { messageConverterBuilder ->
          messageConverterBuilder.registerDefaults()
          // Add support for application/octet-stream
          val byteArrayConverter = ByteArrayHttpMessageConverter()
          byteArrayConverter.supportedMediaTypes =
              listOf(MediaType.APPLICATION_OCTET_STREAM, MediaType.APPLICATION_JSON, MediaType.TEXT_PLAIN)
          messageConverterBuilder.addCustomConverter(byteArrayConverter)
        }
        .bufferContent { _, _ -> true }
        .requestInterceptor { request, body, execution -> execution.execute(request, body) }
        .build()
  }

  @Bean
  fun jsonMapper(): JsonMapper {
    return JsonMapper.builder()
        .addModule(KotlinModule.Builder().build())
        .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
        .build()
  }
}
