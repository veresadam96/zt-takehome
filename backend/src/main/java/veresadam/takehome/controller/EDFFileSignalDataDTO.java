package veresadam.takehome.controller;

import veresadam.takehome.domain.edfparseresult.EDFFileSignalData;

public record EDFFileSignalDataDTO(
	String name,
	String type
) {
	public static final EDFFileSignalDataDTO fromDomain(EDFFileSignalData domain) {
		return new EDFFileSignalDataDTO(
			domain.getName(),
			domain.getType()
		);
	}
}
