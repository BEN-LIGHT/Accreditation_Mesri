package univ.gov.campusfaso.dgri_accreditation.config;

import io.netty.handler.ssl.SslContext;
import io.netty.handler.ssl.SslContextBuilder;
import io.netty.handler.ssl.util.InsecureTrustManagerFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.netty.http.client.HttpClient;

import javax.net.ssl.SSLException;

@Configuration
@RequiredArgsConstructor
public class SmsClientConfig {

    private final SmsProperties smsProperties;

    @Bean
    public WebClient smsProxyWebClient(WebClient.Builder builder) throws SSLException {
        SslContext sslContext = SslContextBuilder.forClient()
                .trustManager(InsecureTrustManagerFactory.INSTANCE)
                .build();

        HttpClient httpClient = HttpClient.create()
                .secure(sslSpec -> sslSpec.sslContext(sslContext));

        return builder
                .clientConnector(new ReactorClientHttpConnector(httpClient))
                .baseUrl(smsProperties.getBaseUrl())
                .defaultHeader("X-API-KEY", smsProperties.getApiKey() != null ? smsProperties.getApiKey() : "")
                .build();
    }
}
