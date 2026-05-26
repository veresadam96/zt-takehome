package veresadam.takehome.controller;

import veresadam.takehome.domain.edfparseresult.EDFFileParseStatus;

public record EDFFileParseStatusDTO(
	String status,
	String name
) {
	public static final EDFFileParseStatusDTO fromDomain(EDFFileParseStatus domain) {
		return new EDFFileParseStatusDTO(
			domain.name(),
			domain.getValue()
		);
	}
}
