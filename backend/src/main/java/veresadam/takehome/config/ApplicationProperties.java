package veresadam.takehome.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix="app")
public record ApplicationProperties(
	String edfPath
) {}
