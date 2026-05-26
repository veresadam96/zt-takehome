package veresadam.takehome.controller;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import veresadam.takehome.domain.edfparseresult.EDFFileData;
import veresadam.takehome.domain.edfparseresult.EDFFileParserService;

@RestController
@RequiredArgsConstructor
@RequestMapping(path="/api")
public class EDFFileController {

	private final EDFFileParserService fileParserService;

	/**
	 * Returns the parsing job results in a list, sorted by recording time, empties first.
	 */
	@GetMapping(path = "/results", produces = MediaType.APPLICATION_JSON_VALUE)
	public List<EDFFileDataDTO> getEDFParseResults() {
		return fileParserService.getResults().stream()
			.sorted(Comparator.comparing(
				EDFFileData::getStartDateTime,
				Comparator.nullsLast(Comparator.naturalOrder())))
			.map(EDFFileDataDTO::new)
			.toList();
	}

	/**
	 * Returns all distinct parse statuses that appear in the results. Any statuses not found in the results are left out.
	 */
	@GetMapping(path = "/statuses", produces = MediaType.APPLICATION_JSON_VALUE)
	public List<EDFFileParseStatusDTO> getEDFParseStatuses() {
		return fileParserService.getResults().stream()
			.map(EDFFileData::getStatus)
			.collect(Collectors.toSet())
			.stream()
			.map(domain -> EDFFileParseStatusDTO.fromDomain(domain))
			.toList();
	}
}
