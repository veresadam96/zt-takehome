package veresadam.takehome;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import veresadam.takehome.config.ApplicationProperties;
import veresadam.takehome.domain.edfparseresult.EDFFileParserService;

@Component
@RequiredArgsConstructor
@Slf4j
public class EDFFileReaderApplicationRunner implements ApplicationRunner {

	private final ApplicationProperties properties;
	private final EDFFileParserService fileParserService;

	/**
	 * Collects a List of Paths from a root folder. Doesn't traverse subfolders.
	 */
	private List<Path> collectEDFFiles(String path) throws IOException {
		Path edfDir = Path.of(path);
		try (var stream = Files.walk(edfDir, 1)) {
			return stream.filter(Files::isRegularFile)
				.toList();
		}
	}

	@Override
	public void run(ApplicationArguments args) throws Exception {
		var path = properties.edfPath();
		if (path == null || path.isBlank()) {
			throw new IllegalArgumentException("app.edfPath is empty");
		}

		collectEDFFiles(path).parallelStream().forEach(fileParserService::parse);
		log.info("EDFFileReaderApplicationRunner.run() finished");
	}

}
